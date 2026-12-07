package app.morphe.patches.grindr.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal val COMPATIBILITY_GRINDR = Compatibility(
    name = "Grindr",
    packageName = "com.grindrapp.android",
    targets = listOf(
        AppTarget(version = "26.26.0"),
    ),
)
