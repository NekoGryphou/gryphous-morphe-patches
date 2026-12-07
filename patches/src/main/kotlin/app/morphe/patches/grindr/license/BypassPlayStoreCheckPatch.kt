package app.morphe.patches.grindr.license

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.grindr.shared.COMPATIBILITY_GRINDR

/**
 * PairIP wrapper methods invoked from `Application.attachBaseContext`. Both classes keep
 * their `com.pairip.*` names across releases, unlike the obfuscated app code around them.
 *
 * - [SIGNATURE_CHECK] throws `SignatureTamperedException` when the installed signature is not
 *   Google Play's, which breaks any re-signed (patched, sideloaded) build.
 * - [LICENSE_CLIENT] runs the Play licensing check; on failure it launches `LicenseActivity`,
 *   whose dialog tells the user to enable Google Play before opening the app.
 */
private const val SIGNATURE_CHECK = "Lcom/pairip/SignatureCheck;"

/** @see SIGNATURE_CHECK */
private const val LICENSE_CLIENT = "Lcom/pairip/licensecheck/LicenseClient;"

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
    }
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
