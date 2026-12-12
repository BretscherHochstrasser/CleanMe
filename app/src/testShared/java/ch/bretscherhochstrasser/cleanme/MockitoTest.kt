package ch.bretscherhochstrasser.cleanme

import android.Manifest
import android.os.Build
import androidx.test.rule.GrantPermissionRule
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.rules.TestRule
import org.mockito.MockitoAnnotations


/**
 * Handles initialization and closing of annotated mockito mocks
 */
open class MockitoTest {

    /**
     * Grant the notification permission on Android 13+. Otherwise the system shows a permission
     * dialog on app start (notification channel creation), which pauses the activity under test.
     */
    @get:Rule
    val notificationPermissionRule: TestRule =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            GrantPermissionRule.grant(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            TestRule { base, _ -> base }
        }

    private var closeable: AutoCloseable? = null

    @Before
    fun openMocks() {
        // Mocking final (Kotlin) classes on a device requires attaching a JVMTI agent at runtime
        // (dexmaker-mockito-inline), which is only supported on Android 9 (API 28) and newer.
        // Local unit tests (plain JVM or Robolectric) are not affected, regardless of the SDK.
        assumeTrue(
            "Mockito inline mocking requires API 28+ on a device",
            !isAndroidRuntime || Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
        )
        closeable = MockitoAnnotations.openMocks(this)
    }

    @After
    @Throws(Exception::class)
    fun releaseMocks() {
        // null if the test was skipped before the mocks were opened
        closeable?.close()
    }

    /** true on a device or emulator (ART reports itself as "Dalvik"), false on the JVM */
    private val isAndroidRuntime: Boolean
        get() = System.getProperty("java.vm.name") == "Dalvik"
}
