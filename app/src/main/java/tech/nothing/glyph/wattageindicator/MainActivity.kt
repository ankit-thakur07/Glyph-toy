package tech.nothing.glyph.wattageindicator

import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.GridLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.nothing.ketchum.GlyphMatrixFrame
import com.nothing.ketchum.GlyphMatrixObject
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var matrixDots: Array<View>
    private val matrixSize = 13

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        setupSimulator()
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<Button>(R.id.btn_open_settings).setOnClickListener {
            try {
                val intent = Intent()
                intent.component = ComponentName(
                    "com.nothing.thirdparty",
                    "com.nothing.thirdparty.matrix.toys.manager.ToysManagerActivity"
                )
                startActivity(intent)
            } catch (e: Exception) {
                // Fallback to system settings
                try {
                    startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))
                } catch (ex: Exception) {}
            }
        }

        // Add a click listener to the simulator card to refresh it
        findViewById<View>(R.id.card_simulator).setOnClickListener {
            simulateWattageUpdate()
        }
        
        simulateWattageUpdate()
    }

    private fun setupSimulator() {
        val grid = findViewById<GridLayout>(R.id.glyph_matrix_simulator)
        matrixDots = Array(matrixSize * matrixSize) {
            View(this).apply {
                val size = (resources.displayMetrics.density * 8).toInt()
                val margin = (resources.displayMetrics.density * 2).toInt()
                layoutParams = GridLayout.LayoutParams().apply {
                    width = size
                    height = size
                    setMargins(margin, margin, margin, margin)
                }
                setBackgroundResource(R.drawable.dot_off)
                grid.addView(this)
            }
        }
    }

    private fun simulateWattageUpdate() {
        val mockWattage = Random.nextInt(5, 65)
        findViewById<TextView>(R.id.tv_simulator_value).text = "Simulating: ${mockWattage}W (Tap to change)"
        updateSimulatorFrame(mockWattage.toString())
    }

    private fun updateSimulatorFrame(wattage: String) {
        try {
            // Match the logic in WattageGlyphService for centering
            val numberX = if (wattage.length > 1) 1 else 4
            
            val numberObject = GlyphMatrixObject.Builder()
                .setText(wattage)
                .setPosition(numberX, 0)
                .setScale(140)
                .build()

            val unitObject = GlyphMatrixObject.Builder()
                .setText("W")
                .setPosition(5, 9)
                .setScale(40)
                .build()

            val frame = GlyphMatrixFrame.Builder()
                .addTop(numberObject)
                .addMid(unitObject)
                .build(this)

            val renderedData = frame.render()
            
            // The SDK might render as 25x25 (625) or 13x13 (169)
            // We need to map the data correctly to our 13x13 simulator
            val dataWidth = if (renderedData.size > 169) 25 else 13
            
            for (y in 0 until matrixSize) {
                for (x in 0 until matrixSize) {
                    val dotIndex = y * matrixSize + x
                    val dataIndex = y * dataWidth + x
                    
                    if (dataIndex < renderedData.size) {
                        val brightness = renderedData[dataIndex]
                        if (brightness > 0) {
                            matrixDots[dotIndex].setBackgroundColor(Color.rgb(brightness, brightness, brightness))
                        } else {
                            matrixDots[dotIndex].setBackgroundResource(R.drawable.dot_off)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("Simulator", "Update failed", e)
        }
    }
}
