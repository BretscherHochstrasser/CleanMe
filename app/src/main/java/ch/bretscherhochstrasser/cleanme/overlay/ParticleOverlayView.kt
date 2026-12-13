package ch.bretscherhochstrasser.cleanme.overlay

import android.content.Context
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.util.TypedValue
import android.view.Surface
import android.view.View
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.graphics.withTranslation
import toothpick.InjectConstructor
import java.util.*

/**
 * View to render [Particle]s based on relative coordinates. The view adapts rendering depending on
 * screen rotation and tries to keep the particles on roughly fixed positions on the physical screen
 */
@InjectConstructor
class ParticleOverlayView(context: Context) : View(context) {

    private val particles = LinkedList<Particle>()

    private val drawableCache = EnumMap<ParticleType, Drawable>(ParticleType::class.java)

    val particleCount: Int
        get() {
            return particles.size
        }

    var alpha: Int = 255
        set(value) {
            check(alpha in 0..255)
            // invalidate if value has changed
            if (value != field) {
                field = value
                invalidate()
            }
        }

    var particleSize: Int = 24
        set(value) {
            check(value > 0)
            // invalidate if value has changed
            if (value != field) {
                field = value
                invalidate()
            }
        }

    fun pushParticle(particle: Particle) {
        particles.push(particle)
        invalidate()
    }

    fun popParticle(): Particle {
        val particle = particles.pop()
        invalidate()
        return particle
    }

    override fun draw(canvas: Canvas) {
        super.draw(canvas)
        val particleSize = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, particleSize.toFloat(), resources.displayMetrics
        ).toInt()
        val availableWidth = width - particleSize
        val availableHeight = height - particleSize
        // the view is attached to a display while it is drawn
        val rotationHelper =
            RotationHelper.fromScreenRotation(display?.rotation ?: Surface.ROTATION_0)

        particles.forEach {
            val particleDrawable = loadDrawable(it.type)
            particleDrawable.setBounds(0, 0, particleSize, particleSize)
            particleDrawable.alpha = alpha

            val drawPos = rotationHelper.calculateOrientationCorrectedPosition(
                it.relPosX, it.relPosY, availableWidth, availableHeight
            )

            // translate to center of particle to draw
            canvas.withTranslation(drawPos.x + particleSize / 2, drawPos.y + particleSize / 2) {
                // rotate to apply particle rotation and correct for screen rotation
                rotate(it.rotationAngle + rotationHelper.correctionAngle)
                // translate to top-left of particle position
                translate(-particleSize / 2f, -particleSize / 2f)
                // draw particle
                particleDrawable.draw(this)
            }
        }
    }

    private fun loadDrawable(type: ParticleType): Drawable {
        if (drawableCache[type] == null) {
            drawableCache[type] = AppCompatResources.getDrawable(context, type.icon)
        }
        return drawableCache[type]!!
    }

}