package ch.bretscherhochstrasser.cleanme.welcome

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

/**
 * A page of the welcome screen with an image, title and description text.
 */
data class WelcomePage(
    @param:DrawableRes val image: Int,
    @param:StringRes val title: Int,
    @param:StringRes val description: Int
)
