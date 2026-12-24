package tech.nothing.glyph.wattageindicator

import android.app.Service
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.util.Log
import com.nothing.ketchum.Glyph
import com.nothing.ketchum.GlyphMatrixFrame
import com.nothing.ketchum.GlyphMatrixManager
import com.nothing.ketchum.GlyphMatrixObject
import com.nothing.ketchum.GlyphToy
import kotlin.math.abs
import kotlin.math.roundToInt

class WattageGlyphService : Service() {

    private var glyphMatrixManager: GlyphMatrixManager? = null
    private val handler = Handler(Looper.getMainLooper())
    private var isUpdating = false

    private val serviceHandler = object : Handler(Looper.getMainLooper()) {
        override fun handleMessage(msg: Message) {
            when (msg.what) {
                GlyphToy.MSG_GLYPH_TOY -> {
                    val bundle: Bundle = msg.data
                    val event = bundle.getString(GlyphToy.MSG_GLYPH_TOY_DATA)
                    Log.d(TAG, "Received Glyph Toy event: $event")
                    if (GlyphToy.EVENT_AOD == event) {
                        updateWattageDisplay()
                    }
                }
                else -> super.handleMessage(msg)
            }
        }
    }
    private val serviceMessenger = Messenger(serviceHandler)

    private val updateRunnable = object : Runnable {
        override fun run() {
            updateWattageDisplay()
            if (isUpdating) {
                handler.postDelayed(this, 1500) // Refresh every 1.5 seconds while charging
            }
        }
    }

    private val powerConnectionReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_POWER_CONNECTED -> startWattageUpdates()
                Intent.ACTION_POWER_DISCONNECTED -> stopWattageUpdates()
            }
        }
    }

    override fun onCreate() {
        super.onCreate()

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
        }
        registerReceiver(powerConnectionReceiver, filter)
    }

    private fun initGlyphMatrix() {
        glyphMatrixManager = GlyphMatrixManager.getInstance(applicationContext)
        glyphMatrixManager?.init(object : GlyphMatrixManager.Callback {
            override fun onServiceConnected(name: ComponentName?) {
                Log.d(TAG, "Glyph Matrix Service connected")
                // Register target device
                glyphMatrixManager?.register(Glyph.DEVICE_25111p) // Phone (4a) Pro / Phone (3)
                startWattageUpdates()
            }

            override fun onServiceDisconnected(name: ComponentName?) {
                Log.d(TAG, "Glyph Matrix Service disconnected")
            }
        })
    }

    private fun startWattageUpdates() {
        if (!isUpdating) {
            isUpdating = true
            handler.post(updateRunnable)
        }
    }

    private fun stopWattageUpdates() {
        isUpdating = false
        handler.removeCallbacks(updateRunnable)
        clearGlyphDisplay()
    }

    private fun updateWattageDisplay() {
        val batteryStatusIntent = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val status = batteryStatusIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                        status == BatteryManager.BATTERY_STATUS_FULL

        if (!isCharging) {
            clearGlyphDisplay()
            return
        }

        val batteryManager = getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        // 1. Current in Microamperes (uA)
        val currentNowMicroAmps = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
        val currentAmps = abs(currentNowMicroAmps) / 1_000_000.0

        // 2. Voltage in Millivolts (mV)
        val voltageMilliVolts = batteryStatusIntent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
        val voltageVolts = voltageMilliVolts / 1000.0

        // 3. Power (Watts) = Voltage (V) * Current (A)
        val calculatedWattage = (voltageVolts * currentAmps).roundToInt()
        val wattageValue = if (calculatedWattage > 0) calculatedWattage else 0

        renderOnGlyphMatrix(wattageValue.toString())
    }

    private fun renderOnGlyphMatrix(wattage: String) {
        val matrixManager = glyphMatrixManager ?: return
        try {
            // Horizontal centering calculation for 13x13 matrix
            // Approximate widths: 1 digit ~ 5-6, 2 digits ~ 11-12
            val numberX = if (wattage.length > 1) 1 else 4
            
            // Main wattage number
            val numberObject = GlyphMatrixObject.Builder()
                .setText(wattage)
                .setPosition(numberX, 0) // Centered horizontally, at the top
                .setScale(140)
                .setBrightness(255)
                .build()

            // Unit 'W' - Very small and centered at the bottom
            val unitObject = GlyphMatrixObject.Builder()
                .setText("W")
                .setPosition(5, 6) // Positioned at the bottom (y=9 on a 13x13 matrix)
                .setScale(40)
                .setBrightness(150)
                .build()

            val frame = GlyphMatrixFrame.Builder()
                .addTop(numberObject)
                .addMid(unitObject)
                .build(this)

            matrixManager.setMatrixFrame(frame)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to render text to Glyph Matrix", e)
        }
    }

    private fun clearGlyphDisplay() {
        try {
            // To clear the matrix for a Toy, we send an empty frame
            val emptyFrame = GlyphMatrixFrame.Builder().build(this)
            glyphMatrixManager?.setMatrixFrame(emptyFrame)
            
            // Also try closing if it was registered as an app matrix
            glyphMatrixManager?.closeAppMatrix()
        } catch (e: Exception) {
            Log.e(TAG, "Error clearing Glyph Matrix", e)
        }
    }

    override fun onBind(intent: Intent?): IBinder? {
        initGlyphMatrix()
        return serviceMessenger.binder
    }

    override fun onUnbind(intent: Intent?): Boolean {
        stopWattageUpdates()
        glyphMatrixManager?.unInit()
        glyphMatrixManager = null
        return false
    }

    override fun onDestroy() {
        super.onDestroy()
        stopWattageUpdates()
        unregisterReceiver(powerConnectionReceiver)
        glyphMatrixManager?.unInit()
        glyphMatrixManager = null
    }

    companion object {
        private const val TAG = "WattageGlyphService"
    }
}
