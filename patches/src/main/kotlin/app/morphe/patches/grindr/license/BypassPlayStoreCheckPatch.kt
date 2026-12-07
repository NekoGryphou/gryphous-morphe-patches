package app.morphe.patches.grindr.license

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.grindr.shared.COMPATIBILITY_GRINDR
import com.android.tools.smali.dexlib2.Opcode

/**
 * PairIP wrapper methods invoked from `Application.attachBaseContext`. All three keep their
 * `com.pairip.*` names across releases, unlike the obfuscated app code around them.
 *
 * - [SIGNATURE_CHECK] throws `SignatureTamperedException` when the installed signature is not
 *   Google Play's, which breaks any re-signed (patched, sideloaded) build.
 * - [LICENSE_CLIENT] runs the Play licensing check; on failure it launches [LICENSE_ACTIVITY].
 * - [LICENSE_ACTIVITY] is the screen that shows the "enable Google Play" dialog or sends the
 *   paywall intent that redirects to the Play Store before closing the app.
 */
private const val SIGNATURE_CHECK = "Lcom/pairip/SignatureCheck;"

/** @see SIGNATURE_CHECK */
private const val LICENSE_CLIENT = "Lcom/pairip/licensecheck/LicenseClient;"

/** @see SIGNATURE_CHECK */
private const val LICENSE_ACTIVITY = "Lcom/pairip/licensecheck/LicenseActivity;"

@Suppress("unused")
val bypassPlayStoreCheckPatch = bytecodePatch(
    name = "Bypass Play Store requirement",
    description = "Lets the patched app run when it was not installed from the Play Store, " +
        "by neutralizing PairIP's signature and license checks.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GRINDR)

    execute {
        neutralize(SIGNATURE_CHECK, "verifyIntegrity")
        neutralize(LICENSE_CLIENT, "checkLicense")
        shortCircuitLicenseActivity()
    }
}

/**
 * Makes [LICENSE_ACTIVITY] close itself the moment it starts, so that even if some path still
 * launches it, it can neither redirect to the Play Store (paywall intent) nor kill the app
 * (error-dialog `System.exit`). The finish runs right after `super.onStart()`, which must stay
 * to satisfy the activity lifecycle; the original body becomes unreachable.
 */
private fun BytecodePatchContext.shortCircuitLicenseActivity() {
    val classDef = mutableClassDefByOrNull(LICENSE_ACTIVITY)
        ?: throw PatchException("$LICENSE_ACTIVITY not found; PairIP structure changed.")
    val onStart = classDef.methods.firstOrNull { it.name == "onStart" && it.parameterTypes.isEmpty() }
        ?: throw PatchException("$LICENSE_ACTIVITY->onStart()V not found; PairIP structure changed.")

    val superCall = onStart.implementation!!.instructions.indexOfFirst { it.opcode == Opcode.INVOKE_SUPER }
    if (superCall < 0) throw PatchException("$LICENSE_ACTIVITY->onStart()V has no super call; PairIP structure changed.")

    onStart.addInstructions(
        superCall + 1,
        """
            invoke-virtual {p0}, $LICENSE_ACTIVITY->finish()V
            return-void
        """,
    )
}

/**
 * Turns the named `void` method of [classType] into a no-op by returning before its body runs.
 *
 * @param classType Smali type of the class that declares the method.
 * @param methodName Name of the `void` method to neutralize.
 */
private fun BytecodePatchContext.neutralize(classType: String, methodName: String) {
    val classDef = mutableClassDefByOrNull(classType)
        ?: throw PatchException("$classType not found; PairIP structure changed.")
    val method = classDef.methods.firstOrNull { it.name == methodName && it.returnType == "V" }
        ?: throw PatchException("$classType->$methodName()V not found; PairIP structure changed.")

    // * A leading return-void stops the check before it can throw or launch LicenseActivity.
    method.addInstructions(0, "return-void")
}
