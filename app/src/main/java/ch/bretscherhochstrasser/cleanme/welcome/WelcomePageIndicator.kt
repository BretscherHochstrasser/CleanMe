package ch.bretscherhochstrasser.cleanme.welcome

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import androidx.core.graphics.ColorUtils

/**
 * Simple page indicator showing a dot per page, the current page is highlighted.
 */
class WelcomePageIndicator @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val dotRadius = 4f * resources.displayMetrics.density
    private val dotSpacing = 16f * resources.displayMetrics.density

    private val selectedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    private val unselectedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ColorUtils.setAlphaComponent(Color.WHITE, 0x80)
    }

    var pageCount: Int = 0
        set(value) {
            field = value
            invalidate()
        }

    var currentPage: Int = 0
        set(value) {
            field = value
            invalidate()
        }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (pageCount <= 0) return
        val totalWidth = (pageCount - 1) * dotSpacing
        val startX = (width - totalWidth) / 2f
        val y = height / 2f
        for (i in 0 until pageCount) {
            // mirror the order for right-to-left layouts
            val index = if (layoutDirection == LAYOUT_DIRECTION_RTL) pageCount - 1 - i else i
            canvas.drawCircle(
                startX + i * dotSpacing, y, dotRadius,
                if (index == currentPage) selectedPaint else unselectedPaint
            )
        }
    }
}
