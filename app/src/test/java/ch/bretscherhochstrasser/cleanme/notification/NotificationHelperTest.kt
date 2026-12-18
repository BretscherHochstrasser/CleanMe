    package ch.bretscherhochstrasser.cleanme.notification

import android.Manifest
import android.app.Application
import android.os.Build
import android.content.Context
import androidx.core.app.NotificationManagerCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ch.bretscherhochstrasser.cleanme.deviceusage.DeviceUsageStats
import ch.bretscherhochstrasser.cleanme.helper.OverlayPermissionWrapper
import ch.bretscherhochstrasser.cleanme.settings.AppSettings
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.threeten.bp.Duration

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.TIRAMISU])
class NotificationHelperTest {

    private lateinit var application: Application
    private lateinit var mockNotificationManager: NotificationManagerCompat
    private lateinit var notificationHelper: NotificationHelper

    private val deviceUsageStats = DeviceUsageStats(screenOnCount = 3, deviceUseDuration = 60_000)

    @Before
    fun setUp() {
        application = ApplicationProvider.getApplicationContext()
        mockNotificationManager = mock()
        val mockAppSettings = mock<AppSettings> {
            on { cleanInterval } doReturn Duration.ofHours(1)
        }
        val mockOverlayPermissionWrapper = mock<OverlayPermissionWrapper>()
        notificationHelper = NotificationHelper(
            application as Context,
            mockNotificationManager,
            mockAppSettings,
            mockOverlayPermissionWrapper
        )
    }

    @After
    fun tearDown() {
        shadowOf(application).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
    }

    @Test
    fun testReminderNotificationShownIfPermissionGranted() {
        shadowOf(application).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)

        notificationHelper.showReminderNotification()

        verify(mockNotificationManager)
            .notify(eq(NotificationHelper.NOTIFICATION_ID_REMINDER), any())
    }

    @Test
    fun testReminderNotificationNotShownIfPermissionDenied() {
        shadowOf(application).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)

        notificationHelper.showReminderNotification()

        verify(mockNotificationManager, never()).notify(any(), any())
    }

    @Test
    @Config(sdk = [Build.VERSION_CODES.S_V2])
    fun testReminderNotificationShownWithoutPermissionBeforeAndroid13() {
        notificationHelper.showReminderNotification()

        verify(mockNotificationManager)
            .notify(eq(NotificationHelper.NOTIFICATION_ID_REMINDER), any())
    }

    @Test
    fun testServiceNotificationUpdatedIfPermissionGranted() {
        shadowOf(application).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)

        notificationHelper.updateServiceNotification(deviceUsageStats)

        verify(mockNotificationManager)
            .notify(eq(NotificationHelper.NOTIFICATION_ID_SERVICE), any())
    }

    @Test
    fun testServiceNotificationNotUpdatedIfPermissionDenied() {
        shadowOf(application).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)

        notificationHelper.updateServiceNotification(deviceUsageStats)

        verify(mockNotificationManager, never()).notify(any(), any())
    }

    @Test
    @Config(sdk = [Build.VERSION_CODES.S_V2])
    fun testServiceNotificationUpdatedWithoutPermissionBeforeAndroid13() {
        notificationHelper.updateServiceNotification(deviceUsageStats)

        verify(mockNotificationManager)
            .notify(eq(NotificationHelper.NOTIFICATION_ID_SERVICE), any())
    }
}
