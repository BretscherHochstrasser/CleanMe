package ch.bretscherhochstrasser.cleanme

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.SystemClock
import android.view.View
import android.widget.ImageView
import android.widget.NumberPicker
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.ViewInteraction
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.intent.matcher.IntentMatchers.hasAction
import androidx.test.espresso.intent.matcher.IntentMatchers.hasExtra
import androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom
import androidx.test.espresso.matcher.ViewMatchers.isDisplayingAtLeast
import androidx.test.espresso.matcher.ViewMatchers.withText
import com.google.android.material.slider.Slider
import org.hamcrest.CoreMatchers.`is`
import org.hamcrest.CoreMatchers.allOf
import org.hamcrest.Description
import org.hamcrest.Matcher
import org.hamcrest.TypeSafeMatcher

/**
 * Checks if image view has same drawable as the one with the given resource ID.
 */
fun withDrawable(@DrawableRes id: Int) = object : TypeSafeMatcher<View>() {

    override fun describeTo(description: Description) {
        description.appendText("ImageView with same drawable as with id $id")
    }

    override fun matchesSafely(view: View): Boolean {
        if (view is ImageView) {
            val context = view.context
            val expectedDrawable = context.getDrawable(id) ?: return false
            val expectedBitmap = getBitmap(expectedDrawable)
            val actualBitmap = getBitmap(view.drawable)
            return actualBitmap.sameAs(expectedBitmap)
        } else {
            return false
        }
    }

    private fun getBitmap(drawable: Drawable): Bitmap {
        val bitmap = Bitmap.createBitmap(
            drawable.intrinsicWidth,
            drawable.intrinsicHeight, Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}

/**
 * Checks if the slider has the given value
 */
fun withSliderValue(value: Float) = object : TypeSafeMatcher<View>() {

    override fun describeTo(description: Description) {
        description.appendText("Material Slider with value $value")
    }

    override fun matchesSafely(view: View): Boolean {
        return view is Slider && view.value == value
    }
}

fun withFormattedText(@StringRes resId: Int, vararg formatArgs: Any): Matcher<View> {
    val appContext = ApplicationProvider.getApplicationContext<App>()
    val expectedText = appContext.getString(resId, *formatArgs)
    return withText(expectedText)
}

fun chooser(intentMatcher: Matcher<Intent>): Matcher<Intent> {
    return allOf(
        hasAction(Intent.ACTION_CHOOSER),
        hasExtra(`is`(Intent.EXTRA_INTENT), intentMatcher)
    )
}

fun getString(@StringRes resId: Int, vararg formatArgs: Any): String {
    val appContext = ApplicationProvider.getApplicationContext<App>()
    return appContext.getString(resId, *formatArgs)
}

/**
 * Checks if the number picker has the given value
 */
fun withNumberPickerValue(value: Int) = object : TypeSafeMatcher<View>() {

    override fun describeTo(description: Description) {
        description.appendText("NumberPicker with value $value")
    }

    override fun matchesSafely(view: View): Boolean {
        return view is NumberPicker && view.value == value
    }
}

/**
 * Sets the value of a number picker
 */
fun setNumberPickerValue(value: Int) = object : ViewAction {

    override fun getConstraints(): Matcher<View> = isAssignableFrom(NumberPicker::class.java)

    override fun getDescription(): String = "set NumberPicker value to $value"

    override fun perform(uiController: UiController, view: View) {
        (view as NumberPicker).value = value
    }
}

/**
 * true when running on a device or emulator (ART reports itself as "Dalvik"), false when running
 * as local unit test on the JVM (plain or Robolectric)
 */
val isRunningOnDevice: Boolean
    get() = System.getProperty("java.vm.name") == "Dalvik"

/**
 * Waits until the activity of the scenario is destroyed, after it finished itself. Fails if this
 * does not happen within the timeout.
 *
 * Call this before closing the scenario: if the activity is still finishing, ActivityScenario.close()
 * tries to finish it again and runs into a 45 second timeout in androidx.test (showing a white
 * screen meanwhile). Does nothing under Robolectric, which does not move finished activities to
 * the destroyed state (and closes the scenario without delay).
 */
fun ActivityScenario<*>.awaitDestroyed(timeoutMillis: Long = 5_000) {
    if (!isRunningOnDevice) return
    val deadline = SystemClock.uptimeMillis() + timeoutMillis
    // state is not available (throws) while a lifecycle transition is in progress
    while (runCatching { state }.getOrNull() != Lifecycle.State.DESTROYED) {
        check(SystemClock.uptimeMillis() < deadline) {
            "Activity was not destroyed within $timeoutMillis ms"
        }
        Thread.sleep(50)
    }
}

/**
 * Waits until the view is displayed to at least 90% of its area, which Espresso requires for
 * clicks. Fails with the last assertion error if this does not happen within the timeout.
 *
 * Espresso waits for the main thread to be idle, but not for views that only reach their final
 * position with the next drawn frame. On Android 6 to 8, for example, the overflow menu popup is
 * not fully visible yet right after opening it.
 */
fun ViewInteraction.awaitDisplayed(timeoutMillis: Long = 5_000): ViewInteraction {
    val deadline = SystemClock.uptimeMillis() + timeoutMillis
    while (true) {
        try {
            return check(matches(isDisplayingAtLeast(90)))
        } catch (e: Throwable) {
            if (SystemClock.uptimeMillis() >= deadline) throw e
            Thread.sleep(50)
        }
    }
}
