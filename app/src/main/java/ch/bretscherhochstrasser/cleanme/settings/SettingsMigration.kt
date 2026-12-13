package ch.bretscherhochstrasser.cleanme.settings

import android.content.Context
import android.os.Build
import androidx.core.content.edit
import ch.bretscherhochstrasser.cleanme.annotation.AppContext
import timber.log.Timber
import toothpick.InjectConstructor

/**
 * Migrates settings from older app versions to the current format. Runs on every app start,
 * each migration step must be cheap and idempotent.
 */
@InjectConstructor
class SettingsMigration(
    @AppContext private val context: Context,
    private val appSettings: AppSettings
) {

    companion object {
        // preferences of the former com.stephentuso:welcome library (app version <= 1.0.0)
        internal const val LEGACY_WELCOME_PREF_NAME = "com.stephentuso.welcome"
        internal const val LEGACY_WELCOME_PREF_COMPLETED = "welcome_screen_has_run"
    }

    fun migrate() {
        migrateLegacyWelcomeCompleted()
    }

    /**
     * Moves the "welcome completed" flag from the welcome library's preferences into the
     * app settings and removes the legacy preferences.
     */
    private fun migrateLegacyWelcomeCompleted() {
        val legacyPrefs =
            context.getSharedPreferences(LEGACY_WELCOME_PREF_NAME, Context.MODE_PRIVATE)
        if (legacyPrefs.all.isEmpty()) {
            return // nothing to migrate
        }
        if (legacyPrefs.getBoolean(LEGACY_WELCOME_PREF_COMPLETED, false)) {
            appSettings.welcomeCompleted = true
        }
        legacyPrefs.edit(commit = true) { clear() }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            context.deleteSharedPreferences(LEGACY_WELCOME_PREF_NAME)
        }
        Timber.i("Migrated legacy welcome screen preferences")
    }
}
