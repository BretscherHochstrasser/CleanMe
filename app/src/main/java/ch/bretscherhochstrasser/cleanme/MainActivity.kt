package ch.bretscherhochstrasser.cleanme

import ch.bretscherhochstrasser.cleanme.helper.applySystemBarInsetsAsPadding
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.annotation.ColorRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import ch.bretscherhochstrasser.cleanme.about.AboutActivity
import ch.bretscherhochstrasser.cleanme.annotation.ApplicationScope
import ch.bretscherhochstrasser.cleanme.databinding.ActivityMainBinding
import ch.bretscherhochstrasser.cleanme.deviceusage.DeviceUsageStats
import ch.bretscherhochstrasser.cleanme.deviceusage.DeviceUsageStatsManager
import ch.bretscherhochstrasser.cleanme.helper.formatCountdownHoursAndMinutes
import ch.bretscherhochstrasser.cleanme.notification.NotificationPermissionHelper
import ch.bretscherhochstrasser.cleanme.service.ReminderManager
import ch.bretscherhochstrasser.cleanme.service.ServiceHelper
import ch.bretscherhochstrasser.cleanme.settings.AppSettings
import ch.bretscherhochstrasser.cleanme.settings.SettingsActivity
import ch.bretscherhochstrasser.cleanme.welcome.WelcomeHelper
import ch.bretscherhochstrasser.cleanme.welcome.WelcomeWizardActivity
import toothpick.ktp.KTP
import toothpick.ktp.delegate.inject
import toothpick.smoothie.lifecycle.closeOnDestroy

class MainActivity : AppCompatActivity() {

    private val deviceUsageStatsManager: DeviceUsageStatsManager by inject<DeviceUsageStatsManager>()
    private val reminderManager: ReminderManager by inject<ReminderManager>()
    private val appSettings: AppSettings by inject<AppSettings>()
    private val serviceHelper: ServiceHelper by inject<ServiceHelper>()

    private val welcomeScreen = WelcomeHelper(this, WelcomeWizardActivity::class.java)
    private val notificationPermissionHelper = NotificationPermissionHelper(this)

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        KTP.openScopes(ApplicationScope::class.java, this)
            .closeOnDestroy(this)
            .inject(this)

        welcomeScreen.show(savedInstanceState, appSettings.welcomeCompleted)
        notificationPermissionHelper.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarInsetsAsPadding()

        deviceUsageStatsManager.deviceUsageStats.observe(this, {
            onUpdateDeviceStats(it)
        })

        binding.buttonReset.setOnClickListener {
            deviceUsageStatsManager.resetStats()
            reminderManager.reset()
        }

        binding.buttonSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        // make sure the service is running, starting it in the background may not have been allowed
        if (appSettings.serviceEnabled) {
            serviceHelper.startObserveDeviceUsage()
        }
        // ask for the notification permission after the welcome wizard was completed
        if (appSettings.welcomeCompleted) {
            notificationPermissionHelper.requestPermissionIfRequired()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.main_menu_about) {
            startActivity(Intent(this, AboutActivity::class.java))
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        welcomeScreen.onSaveInstanceState(outState)
        notificationPermissionHelper.onSaveInstanceState(outState)
    }

    private fun onUpdateDeviceStats(stats: DeviceUsageStats) {
        val timeUntilNextClean = appSettings.cleanInterval.toMillis() - stats.deviceUseDuration
        binding.textTimeUntilClean.text = formatCountdownHoursAndMinutes(timeUntilNextClean)

        val remainingPercent =
            (timeUntilNextClean.toFloat() / appSettings.cleanInterval.toMillis() * 100)
                .coerceAtMost(100f)

        val waveProgress = (100 - remainingPercent.toInt()).coerceAtLeast(0)
        binding.progressHourglass.setProgress(waveProgress)

        if (remainingPercent > 0) {
            binding.progressCircle.setProgressWithAnimation(remainingPercent, 750L)
            binding.progressCircle.backgroundProgressBarColor =
                getCompatColor(android.R.color.transparent)
            binding.labelTimeUntilClean.setText(R.string.main_label_time_until_clean)
            binding.progressHourglass.setAmplitudeRatio(0.03f)
        } else {
            binding.progressCircle.progress = 0f
            binding.progressCircle.backgroundProgressBarColor =
                getCompatColor(R.color.errorColor)
            binding.labelTimeUntilClean.setText(R.string.main_label_time_since_interval)
            binding.progressHourglass.setAmplitudeRatio(0f)
        }

        if (remainingPercent < 50) {
            binding.textTimeUntilClean.setTextColor(getCompatColor(R.color.onPrimaryColor))
        } else {
            binding.textTimeUntilClean.setTextColor(getCompatColor(R.color.onSecondaryColor))
        }

        if (remainingPercent < 25) {
            binding.labelTimeUntilClean.setTextColor(getCompatColor(R.color.onPrimaryColor))
        } else {
            binding.labelTimeUntilClean.setTextColor(getCompatColor(R.color.onSecondaryColor))
        }
    }

    private fun getCompatColor(@ColorRes color: Int): Int {
        return ContextCompat.getColor(this, color)
    }
}