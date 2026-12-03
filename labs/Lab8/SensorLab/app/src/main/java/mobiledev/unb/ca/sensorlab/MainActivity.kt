package mobiledev.unb.ca.sensorlab

import android.annotation.SuppressLint
import android.content.pm.ActivityInfo
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.os.SystemClock
import android.view.GestureDetector
import android.view.MotionEvent
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity(), SensorEventListener, BallListener {
    private lateinit var mainViewFrame: FrameLayout
    private lateinit var playerMessage: TextView
    private lateinit var gestureDetector: GestureDetector

    private var activeBall: BallView? = null
    private var currFilter = FilterMode.NONE

    // Variables used for SensorManager and Sensor
    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null

    // Variable used for storing the last upadate time
    private var lastUpdateMillis: Long = 0L

    // Variables used for the gravity and acceleration arrays
    private val gravity = FloatArray(3)
    private val acceleration = FloatArray(3)

    // Variable used for shaking attributes last update time
    private var lastShakeMillis: Long = 0L

    private enum class FilterMode(@get:StringRes val labelRes: Int) {
        NONE(R.string.no_filter_message),
        LOW_PASS(R.string.lowpass_filter_message),
        HIGH_PASS(R.string.highpass_filter_message);

        fun next(): FilterMode = entries[(ordinal + 1) % entries.size]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        setContentView(R.layout.activity_main)

        mainViewFrame = findViewById(R.id.main_view_frame)
        playerMessage = findViewById(R.id.player_message)

        ViewCompat.setOnApplyWindowInsetsListener(mainViewFrame) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initSensor()
        setupGestureDetector()
        setPlayerMessage()
    }

    private fun initSensor() {
        // TODO
        //  1. Get an instance of SensorManager and use it to get an accelerometer Sensor.
        //     Set the SensorManager and Sensor members that you defined above appropriately.
        //  2. If the device does not have an accelerometer, display a message indicating so and exit.
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupGestureDetector() {
        gestureDetector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent): Boolean = true

            override fun onSingleTapConfirmed(event: MotionEvent): Boolean {
                // NOTE: event.x and event.y are local to mainViewFrame
                val x = event.x
                val y = event.y
                val currentBall = activeBall

                if (currentBall != null) {
                    if (currentBall.intersects(x, y)) {
                        currentBall.stopMovement()
                    }
                } else {
                    val ballView = BallView(this@MainActivity).apply {
                        setListener(this@MainActivity)
                    }
                    activeBall = ballView
                    mainViewFrame.addView(ballView)

                    // Post ensures onSizeChanged() has set maxX/maxY before spawning
                    ballView.post {
                        ballView.startMovement(x, y)
                    }
                    setPlayerMessage()
                }
                return true
            }

            override fun onLongPress(e: MotionEvent) {
                currFilter = currFilter.next()
                if (currFilter == FilterMode.HIGH_PASS) {
                    activeBall?.stopVelocity()
                }
                setPlayerMessage()
            }
        })

        // Route touches directly through mainViewFrame so coordinates stay local
        mainViewFrame.setOnTouchListener { _, event ->
            gestureDetector.onTouchEvent(event)
        }
    }

    override fun onResume() {
        super.onResume()

        // TODO
        //  Register this Activity as a listener for the accelerometer
        //  using SensorManager.SENSOR_DELAY_GAME.

        lastUpdateMillis = SystemClock.elapsedRealtime()
    }

    override fun onPause() {
        super.onPause()

        // TODO
        //  Unregister the sensor event listener
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_ACCELEROMETER) {
            return
        }

        val actualTime = SystemClock.elapsedRealtime()
        if (actualTime - lastUpdateMillis < REFRESH_RATE_MS) {
            return
        }
        lastUpdateMillis = actualTime

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        // TODO
        //  Apply the low-pass filter against the x, y, and z event values

        // TODO
        //  Apply a high-pass filter against the x, y, and z event values

        val ballView = activeBall ?: return
        when (currFilter) {
            FilterMode.NONE -> ballView.setSpeedAndDirection(x, y)
            FilterMode.LOW_PASS -> {
                // TODO (Isolate Movement)
                //   Set the speed and direction for the ball using the gravity array x any y values
            }
            FilterMode.HIGH_PASS -> {
                // TODO (Shake Detection)
                //  1. Halt the ball's continuous tilt velocity using ballView.stopVelocity().
                //  2. Compute the squared linear acceleration magnitude (ax² + ay² + az²) from acceleration[0..2].
                //  3. If the squared magnitude exceeds SHAKE_THRESHOLD² AND at least SHAKE_COOLDOWN_MS
                //     has passed since lastShakeMillis:
                //       - Update lastShakeMillis
                //       - Call ballView.moveToRandomLocation().
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) = Unit

    // De-emphasize transient forces
    private fun applyLowPassFilter(current: Float, gravity: Float): Float {
        // TODO
        //  Isolate the force of gravity
        return 0f
    }

    // De-emphasize constant forces
    private fun applyHighPassFilter(current: Float, gravity: Float): Float {
        // TODO
        //  Remove the gravity contribution
        return 0f
    }

    private fun setPlayerMessage() {
        val resourceLabel = if (activeBall == null) {
            R.string.lbl_tap_to_create_ball
        } else {
            currFilter.labelRes
        }
        playerMessage.setText(resourceLabel)
    }

    override fun onBallViewRemoved(ballView: BallView) {
        if (activeBall === ballView) {
            activeBall = null
        }
        mainViewFrame.removeView(ballView)
        setPlayerMessage()
    }

    companion object {
        private const val ALPHA = 0.8f
        private const val REFRESH_RATE_MS = 16L
        private const val SHAKE_THRESHOLD = 12f     // m/s² above gravity (adjust 10f–15f for sensitivity)
        private const val SHAKE_COOLDOWN_MS = 500L  // Prevent rapid-fire jumps from one shake
    }
}
