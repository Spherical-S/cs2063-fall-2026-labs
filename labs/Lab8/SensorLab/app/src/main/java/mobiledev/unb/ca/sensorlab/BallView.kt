package mobiledev.unb.ca.sensorlab

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.Choreographer
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.core.graphics.scale
import androidx.core.graphics.withSave

class BallView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var listener: BallListener? = null

    private val scaledBitmap: Bitmap
    private val painter = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    // Location & dimensions
    private var xPosition = 0f
    private var yPosition = 0f
    private val radius = SCALED_BITMAP_SIZE / 2f
    private val radiusSquared = radius * radius

    private var maxX = 0f
    private var maxY = 0f

    // Velocity & rotation
    @Volatile private var mDx = 0f
    @Volatile private var mDy = 0f
    private var rotate = 0f
    private var isMoving = false

    // Animator used when the ball moves after a shake
    private var glideAnimator: ValueAnimator? = null

    // Frame-synced animation loop on the UI thread
    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!isMoving) {
                return
            }
            doMove()
            invalidate()
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    init {
        val rawBitmap = BitmapFactory.decodeResource(resources, R.drawable.ball)
        scaledBitmap = rawBitmap.scale(SCALED_BITMAP_SIZE, SCALED_BITMAP_SIZE)
        if (rawBitmap != scaledBitmap) {
            rawBitmap.recycle()
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        maxX = (w - SCALED_BITMAP_SIZE).coerceAtLeast(0).toFloat()
        maxY = (h - SCALED_BITMAP_SIZE).coerceAtLeast(0).toFloat()
    }

    fun setListener(listener: BallListener) {
        this.listener = listener
    }

    fun setSpeedAndDirection(x: Float, y: Float) {
        // Cancel an active glide if the user switches back to tilt mode mid-glide
        if (glideAnimator?.isRunning == true) {
            glideAnimator?.cancel()
        }
        mDx = 2f * y
        mDy = 2f * x
    }

    fun startMovement(startXPosition: Float, startYPosition: Float) {
        xPosition = (startXPosition - radius).coerceIn(0f, maxX)
        yPosition = (startYPosition - radius).coerceIn(0f, maxY)

        if (!isMoving) {
            isMoving = true
            Choreographer.getInstance().postFrameCallback(frameCallback)
        }
    }

    fun stopMovement() {
        if (isMoving) {
            isMoving = false
            glideAnimator?.cancel()
            Choreographer.getInstance().removeFrameCallback(frameCallback)
            listener?.onBallViewRemoved(this)
        }
    }

    fun intersects(x: Float, y: Float): Boolean {
        val dx = (xPosition + radius) - x
        val dy = (yPosition + radius) - y
        return (dx * dx + dy * dy) <= radiusSquared
    }

    private fun doMove() {
        // TODO (Wall Bounce & Haptics)
        //  1. Advance xPosition by mDx and yPosition by mDy.
        //  2. Clamp positions within [0f, maxX] and [0f, maxY].
        //  3. If the ball strikes an edge while moving faster than MIN_IMPACT_SPEED
        //     - Invert it
        //     - Dampen its velocity (-velocity * BOUNCE_FACTOR)
        //     - Trigger performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        //  4. Increment rotate by ROTATION_SPEED (wrapped modulo 360f).
    }

    override fun onDraw(canvas: Canvas) {
        canvas.withSave {
            rotate(rotate, xPosition + radius, yPosition + radius)
            drawBitmap(scaledBitmap, xPosition, yPosition, painter)
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        isMoving = false
        glideAnimator?.cancel()
        Choreographer.getInstance().removeFrameCallback(frameCallback)
    }

    // Used with shake gestures
    fun stopVelocity() {
        mDx = 0f
        mDy = 0f
    }

    fun moveToRandomLocation() {
        // TODO (Smooth Glide Animation)
        //  1. Call stopVelocity() and cancel any running glideAnimator.
        //  2. Pick random target coordinates within [0f, maxX] and [0f, maxY].
        //  3. Use a ValueAnimator (duration = GLIDE_DURATION_MS, DecelerateInterpolator) to smoothly
        //     interpolate xPosition and yPosition from their starting coordinates to the target.
    }

    companion object {
        private const val BITMAP_SIZE = 128
        private const val SCALED_BITMAP_SIZE = BITMAP_SIZE * 2
        private const val ROTATION_SPEED = 5f
        private const val GLIDE_DURATION_MS = 350L
        private const val MIN_IMPACT_SPEED = 1.5f  // Used with haptic feedback
        private const val BOUNCE_FACTOR = 0.6f // 0.0f = no bounce (stops at wall), 0.6f = realistic bounce
    }
}
