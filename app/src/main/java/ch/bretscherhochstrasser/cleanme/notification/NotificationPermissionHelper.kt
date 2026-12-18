package ch.bretscherhochstrasser.cleanme.notification

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import ch.bretscherhochstrasser.cleanme.R
import com.google.android.material.snackbar.Snackbar

/**
 * Requests the notification permission, which is required on Android 13+ to show the clean
 * reminder notifications. Must be created during the activity's initialization (before onStart).
 *
 * The [registry] can be replaced in tests to provide the permission request result.
 */
class NotificationPermissionHelper(
    private val activity: AppCompatActivity,
    registry: ActivityResultRegistry = activity.activityResultRegistry
) {

    companion object {
        private const val KEY_PERMISSION_REQUESTED = "notification_permission_requested"
    }

    private var permissionRequested = false

    private val requestPermissionLauncher =
        activity.registerForActivityResult(
            ActivityResultContracts.RequestPermission(), registry
        ) { granted ->
            if (!granted) {
                showPermissionDeniedInfo()
            }
        }

    private val permissionGranted: Boolean
        get() = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    activity, Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED

    fun onCreate(savedInstanceState: Bundle?) {
        permissionRequested = savedInstanceState?.getBoolean(KEY_PERMISSION_REQUESTED) ?: false
    }

    fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean(KEY_PERMISSION_REQUESTED, permissionRequested)
    }

    /**
     * Requests the notification permission if not granted yet. Requests at most once per
     * activity instance, to not annoy the user.
     */
    fun requestPermissionIfRequired() {
        if (permissionGranted || permissionRequested) {
            return
        }
        permissionRequested = true
        requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    private fun showPermissionDeniedInfo() {
        val contentView = activity.findViewById<View>(android.R.id.content)
        Snackbar.make(
            contentView, R.string.notification_permission_denied_info, Snackbar.LENGTH_LONG
        ).apply {
            // notification settings intent is only available after Android 8
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                setAction(R.string.notification_permission_denied_action_settings) {
                    activity.startActivity(
                        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                            .putExtra(Settings.EXTRA_APP_PACKAGE, activity.packageName)
                    )
                }
            }
        }.show()
    }
}
