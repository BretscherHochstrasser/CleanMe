package ch.bretscherhochstrasser.cleanme.welcome

import android.app.Activity
import android.content.Intent
import android.os.Bundle

/**
 * Starts the welcome screen, making sure it is not started again after a configuration change.
 *
 * Inspired by the WelcomeHelper from com.stephentuso:welcome
 * (https://github.com/stephentuso/welcome-android, Apache License 2.0), which is no longer
 * available since jcenter was shut down.
 */
class WelcomeHelper(
    private val activity: Activity,
    private val welcomeActivityClass: Class<out Activity>
) {

    companion object {
        private const val KEY_WELCOME_SCREEN_STARTED = "welcome_screen_started"
    }

    private var welcomeScreenStarted = false

    /**
     * Shows the welcome screen if it was not completed and not started yet (e.g. before a
     * configuration change).
     *
     * @return true if the welcome screen was shown
     */
    fun show(savedInstanceState: Bundle?, welcomeCompleted: Boolean): Boolean {
        if (!welcomeScreenStarted) {
            welcomeScreenStarted =
                savedInstanceState?.getBoolean(KEY_WELCOME_SCREEN_STARTED, false) ?: false
        }
        val shouldShow = !welcomeScreenStarted && !welcomeCompleted
        if (shouldShow) {
            welcomeScreenStarted = true
            startWelcomeActivity()
        }
        return shouldShow
    }

    /**
     * Shows the welcome screen, even if it was already completed.
     */
    fun forceShow() {
        startWelcomeActivity()
    }

    fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean(KEY_WELCOME_SCREEN_STARTED, welcomeScreenStarted)
    }

    private fun startWelcomeActivity() {
        activity.startActivity(Intent(activity, welcomeActivityClass))
    }
}
