package ch.bretscherhochstrasser.cleanme.settings

import android.content.Context
import androidx.core.content.edit
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.hamcrest.MatcherAssert.assertThat
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.hamcrest.CoreMatchers.`is` as Is

@RunWith(AndroidJUnit4::class)
class SettingsMigrationTest {

    private lateinit var context: Context
    private lateinit var appSettings: AppSettings
    private lateinit var migration: SettingsMigration

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        appSettings = AppSettings(context)
        migration = SettingsMigration(context, appSettings)
    }

    private val legacyWelcomePrefs
        get() = context.getSharedPreferences(
            SettingsMigration.LEGACY_WELCOME_PREF_NAME, Context.MODE_PRIVATE
        )

    @Test
    fun testMigrateWelcomeCompleted() {
        legacyWelcomePrefs.edit(commit = true) {
            putBoolean(SettingsMigration.LEGACY_WELCOME_PREF_COMPLETED, true)
        }

        migration.migrate()

        assertThat(appSettings.welcomeCompleted, Is(true))
        assertThat(legacyWelcomePrefs.all.isEmpty(), Is(true))
    }

    @Test
    fun testMigrateWelcomeNotCompleted() {
        legacyWelcomePrefs.edit(commit = true) {
            putBoolean(SettingsMigration.LEGACY_WELCOME_PREF_COMPLETED, false)
        }

        migration.migrate()

        assertThat(appSettings.welcomeCompleted, Is(false))
        assertThat(legacyWelcomePrefs.all.isEmpty(), Is(true))
    }

    @Test
    fun testNoLegacySettings() {
        migration.migrate()

        assertThat(appSettings.welcomeCompleted, Is(false))
    }

    @Test
    fun testDoesNotResetCompletedFlag() {
        appSettings.welcomeCompleted = true

        migration.migrate()

        assertThat(appSettings.welcomeCompleted, Is(true))
    }
}
