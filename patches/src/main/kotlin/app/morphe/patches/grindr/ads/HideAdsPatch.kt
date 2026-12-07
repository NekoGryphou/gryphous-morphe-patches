package app.morphe.patches.grindr.ads

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.grindr.shared.COMPATIBILITY_GRINDR
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.util.MethodUtil

/**
 * Entitlement constants that turn off ads. Enum constant names survive obfuscation,
 * while the enum class itself is renamed between releases (knc in 26.26.0).
 */
private val AD_PERKS = setOf("HideBannerAds", "HideFullScreenAds")

/** An sget of an ad perk may be followed by a field load and a cast before its check. */
private const val CHECK_WINDOW = 4

/** The move-result of an ad perk check, rewritten to a constant `true`. */
private data class PerkCheck(val classDef: ClassDef, val method: Method, val index: Int, val register: Int)

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide ads",
    description = "Hides banner, native, and full-screen ads in Grindr.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GRINDR)

    execute {
        val perkEnum = classDefBy { classDef ->
            AD_PERKS.all { perk -> classDef.staticFields.any { it.name == perk && it.type == classDef.type } }
        }.type

        val checks = mutableListOf<PerkCheck>()
        val seenPerks = mutableSetOf<String>()
        classDefForEach { classDef ->
            if (classDef.type == perkEnum) return@classDefForEach
            classDef.methods.forEach { method ->
                val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                instructions.forEachIndexed { index, instruction ->
                    val perk = instruction.adPerkRead(perkEnum) ?: return@forEachIndexed
                    seenPerks += perk
                    val register = (instruction as OneRegisterInstruction).registerA
                    val result = instructions.perkCheckResult(index, register, perkEnum)
                        ?: throw PatchException("Unrecognized Grindr ad perk check in ${classDef.type}->${method.name}")
                    checks += PerkCheck(classDef, method, result, (instructions[result] as OneRegisterInstruction).registerA)
                }
            }
        }
        if (seenPerks != AD_PERKS) throw PatchException("Grindr ad perk checks not found: ${AD_PERKS - seenPerks}")

        // - Every reader treats "has perk" as "no ads": force each check to true.
        checks.forEach { check ->
            val method = mutableClassDefBy(check.classDef).methods.first {
                MethodUtil.methodSignaturesMatch(it, check.method)
            }
            val constant = if (check.register < 16) "const/4" else "const/16"
            method.replaceInstruction(check.index, "$constant v${check.register}, 0x1")
        }
    }
}

/**
 * Returns the ad perk this sget-object loads, or `null` for any other instruction.
 *
 * @param perkEnum Type of the entitlement enum.
 */
private fun Instruction.adPerkRead(perkEnum: String): String? {
    if (opcode != Opcode.SGET_OBJECT) return null
    val field = (this as ReferenceInstruction).reference as FieldReference
    return field.name.takeIf { field.definingClass == perkEnum && it in AD_PERKS }
}

/**
 * Returns the index of the move-result of the boolean check that consumes a loaded ad perk
 * (the enum's own entitlement check or a `Set.contains` on the granted perks), or `null`
 * when the shape is not recognized.
 *
 * @param index Index of the sget-object that loads the perk.
 * @param register Register holding the perk.
 * @param perkEnum Type of the entitlement enum.
 */
private fun List<Instruction>.perkCheckResult(index: Int, register: Int, perkEnum: String): Int? {
    val invokeIndex = (index + 1..minOf(index + CHECK_WINDOW, lastIndex)).firstOrNull {
        (this[it] as? ReferenceInstruction)?.reference is MethodReference
    } ?: return null
    val invoke = this[invokeIndex] as? FiveRegisterInstruction ?: return null
    val target = (invoke as ReferenceInstruction).reference as MethodReference
    val arguments = listOf(invoke.registerC, invoke.registerD, invoke.registerE).take(invoke.registerCount)
    val isPerkCheck = target.returnType == "Z" && register in arguments && (
        target.definingClass == perkEnum ||
            (target.definingClass == "Ljava/util/Set;" && target.name == "contains")
        )
    val resultIndex = invokeIndex + 1
    return resultIndex.takeIf { isPerkCheck && getOrNull(it)?.opcode == Opcode.MOVE_RESULT }
}
