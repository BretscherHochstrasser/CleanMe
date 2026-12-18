package ch.bretscherhochstrasser.cleanme.helper

import android.content.Context
import android.provider.Settings
import ch.bretscherhochstrasser.cleanme.annotation.AppContext
import toothpick.InjectConstructor

/**
 * Wrapper to read the draw overlay permission to allow mocking in tests
 */
@InjectConstructor
class OverlayPermissionWrapper(@AppContext private val context: Context) {

    val canDrawOverlay: Boolean
        get() = Settings.canDrawOverlays(context)

}