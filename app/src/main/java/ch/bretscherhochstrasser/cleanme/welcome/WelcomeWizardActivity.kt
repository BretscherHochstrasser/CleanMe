package ch.bretscherhochstrasser.cleanme.welcome

import android.app.Activity
import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import ch.bretscherhochstrasser.cleanme.R
import ch.bretscherhochstrasser.cleanme.annotation.ApplicationScope
import ch.bretscherhochstrasser.cleanme.databinding.ActivityWelcomeBinding
import ch.bretscherhochstrasser.cleanme.settings.AppSettings
import toothpick.ktp.KTP
import toothpick.ktp.binding.bind
import toothpick.ktp.binding.module
import toothpick.ktp.delegate.inject
import toothpick.smoothie.lifecycle.closeOnDestroy

/**
 * Welcome wizard shown on first start of the app, explaining the app's features.
 *
 * Inspired by com.stephentuso:welcome (https://github.com/stephentuso/welcome-android,
 * Apache License 2.0), which is no longer available since jcenter was shut down.
 */
class WelcomeWizardActivity : AppCompatActivity() {

    private val appSettings: AppSettings by inject<AppSettings>()

    private lateinit var binding: ActivityWelcomeBinding
    private lateinit var pages: List<WelcomePage>

    override fun onCreate(savedInstanceState: Bundle?) {
        KTP.openScopes(ApplicationScope::class.java, this)
            .installModules(module {
                bind(Activity::class).toInstance(this@WelcomeWizardActivity)
            })
            .closeOnDestroy(this)
            .inject(this)
        super.onCreate(savedInstanceState)

        binding = ActivityWelcomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        pages = createPages()
        binding.welViewPager.adapter = WelcomePageAdapter(pages)
        binding.welPagerIndicator.pageCount = pages.size
        binding.welViewPager.registerOnPageChangeCallback(object :
            ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                updateBottomBar(position)
            }
        })

        binding.welButtonSkip.setOnClickListener { completeWelcomeScreen() }
        binding.welButtonDone.setOnClickListener { completeWelcomeScreen() }
        binding.welButtonNext.setOnClickListener {
            binding.welViewPager.currentItem = binding.welViewPager.currentItem + 1
        }

        // back navigates to the previous page, on the first page it skips the welcome screen
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (binding.welViewPager.currentItem > 0) {
                    binding.welViewPager.currentItem = binding.welViewPager.currentItem - 1
                } else {
                    completeWelcomeScreen()
                }
            }
        })

        updateBottomBar(binding.welViewPager.currentItem)
    }

    private fun createPages(): List<WelcomePage> {
        val pages = mutableListOf(
            WelcomePage(
                R.drawable.welcome_intro,
                R.string.welcome_intro_title,
                R.string.welcome_intro_text
            ),
            WelcomePage(
                R.drawable.welcome_track_use,
                R.string.welcome_track_use_title,
                R.string.welcome_track_use_text
            ),
            WelcomePage(
                R.drawable.welcome_clean_reminder,
                R.string.welcome_clean_reminder_title,
                R.string.welcome_clean_reminder_text
            ),
            WelcomePage(
                R.drawable.welcome_clean_and_reset,
                R.string.welcome_clean_and_reset_title,
                R.string.welcome_clean_and_reset_text
            )
        )
        if (appSettings.overlaySupported) {
            pages.add(
                WelcomePage(
                    R.drawable.welcome_overlay,
                    R.string.welcome_overlay_title,
                    R.string.welcome_overlay_text
                )
            )
        }
        return pages
    }

    private fun updateBottomBar(position: Int) {
        val isLastPage = position == pages.size - 1
        binding.welPagerIndicator.currentPage = position
        binding.welButtonNext.visibility = if (isLastPage) View.INVISIBLE else View.VISIBLE
        binding.welButtonDone.visibility = if (isLastPage) View.VISIBLE else View.INVISIBLE
        binding.welButtonSkip.visibility = if (isLastPage) View.INVISIBLE else View.VISIBLE
    }

    private fun completeWelcomeScreen() {
        appSettings.welcomeCompleted = true
        setResult(RESULT_OK)
        finish()
    }

}
