package ch.bretscherhochstrasser.cleanme.notification

import android.Manifest
import android.app.Application
import android.os.Build
import android.os.Bundle
import android.os.Looper
import android.provider.Settings
import android.widget.TextView
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.contract.ActivityResultContract
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityOptionsCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ch.bretscherhochstrasser.cleanme.R
import org.hamcrest.MatcherAssert.assertThat
import org.hamcrest.CoreMatchers.nullValue
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ActivityController
import org.robolectric.annotation.Config
import com.google.android.material.R as MaterialR
import org.hamcrest.CoreMatchers.`is` as Is

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.TIRAMISU])
class NotificationPermissionHelperTest {

    /**
     * Records permission requests and immediately answers them with [grantResult], instead of
     * showing the system permission dialog.
     */
    private class FakeActivityResultRegistry : ActivityResultRegistry() {
        var grantResult = false
        val requestedPermissions = mutableListOf<Any?>()

        override fun <I, O> onLaunch(
            requestCode: Int,
            contract: ActivityResultContract<I, O>,
            input: I,
            options: ActivityOptionsCompat?
        ) {
            requestedPermissions.add(input)
            dispatchResult(requestCode, grantResult)
        }
    }

    private lateinit var application: Application
    private lateinit var registry: FakeActivityResultRegistry
    private lateinit var activityController: ActivityController<AppCompatActivity>
    private lateinit var helper: NotificationPermissionHelper

    @Before
    fun setUp() {
        application = ApplicationProvider.getApplicationContext()
        shadowOf(application).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
        registry = FakeActivityResultRegistry()
        startActivity(savedInstanceState = null)
    }

    @After
    fun tearDown() {
        activityController.pause().stop().destroy()
    }

    private fun startActivity(savedInstanceState: Bundle?) {
        activityController = Robolectric.buildActivity(AppCompatActivity::class.java)
        // helper must be created before the activity is started, as in MainActivity
        helper = NotificationPermissionHelper(activityController.get(), registry)
        if (savedInstanceState != null) {
            activityController.setup(savedInstanceState)
        } else {
            activityController.setup()
        }
        helper.onCreate(savedInstanceState)
    }

    private val activity: AppCompatActivity
        get() = activityController.get()

    private val snackbarText: TextView?
        get() {
            shadowOf(Looper.getMainLooper()).idle()
            return activity.findViewById(MaterialR.id.snackbar_text)
        }

    @Test
    fun testPermissionRequestedIfNotGranted() {
        helper.requestPermissionIfRequired()

        assertThat(
            registry.requestedPermissions,
            Is(listOf<Any?>(Manifest.permission.POST_NOTIFICATIONS))
        )
    }

    @Test
    fun testPermissionNotRequestedIfGranted() {
        shadowOf(application).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)

        helper.requestPermissionIfRequired()

        assertThat(registry.requestedPermissions.isEmpty(), Is(true))
    }

    @Test
    @Config(sdk = [Build.VERSION_CODES.S_V2])
    fun testPermissionNotRequestedBeforeAndroid13() {
        helper.requestPermissionIfRequired()

        assertThat(registry.requestedPermissions.isEmpty(), Is(true))
    }

    @Test
    fun testPermissionRequestedOnlyOnce() {
        helper.requestPermissionIfRequired()
        helper.requestPermissionIfRequired()

        assertThat(registry.requestedPermissions.size, Is(1))
    }

    @Test
    fun testPermissionNotRequestedAgainAfterRecreation() {
        helper.requestPermissionIfRequired()
        val outState = Bundle()
        helper.onSaveInstanceState(outState)
        activityController.pause().stop().destroy()

        startActivity(savedInstanceState = outState)
        helper.requestPermissionIfRequired()

        assertThat(registry.requestedPermissions.size, Is(1))
    }

    @Test
    fun testNoInfoShownIfPermissionGrantedByUser() {
        registry.grantResult = true

        helper.requestPermissionIfRequired()

        assertThat(snackbarText, nullValue())
    }

    @Test
    fun testInfoShownIfPermissionDeniedByUser() {
        registry.grantResult = false

        helper.requestPermissionIfRequired()

        assertThat(
            snackbarText?.text?.toString(),
            Is(application.getString(R.string.notification_permission_denied_info))
        )
    }

    @Test
    fun testInfoActionOpensNotificationSettings() {
        registry.grantResult = false
        helper.requestPermissionIfRequired()
        shadowOf(Looper.getMainLooper()).idle()

        activity.findViewById<TextView>(MaterialR.id.snackbar_action).performClick()

        val startedIntent = shadowOf(activity).nextStartedActivity
        assertThat(startedIntent.action, Is(Settings.ACTION_APP_NOTIFICATION_SETTINGS))
        assertThat(
            startedIntent.getStringExtra(Settings.EXTRA_APP_PACKAGE),
            Is(application.packageName)
        )
    }
}
