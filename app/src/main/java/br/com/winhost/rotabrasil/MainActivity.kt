package br.com.winhost.rotabrasil

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import kotlin.math.roundToInt

class MainActivity : AppCompatActivity(), LocationListener {
    private lateinit var speedText: TextView
    private lateinit var statusText: TextView
    private lateinit var locationManager: LocationManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        locationManager = getSystemService(LOCATION_SERVICE) as LocationManager
        setContentView(buildUi())
        requestGps()
    }

    private fun buildUi(): FrameLayout {
        val root = FrameLayout(this).apply {
            setBackgroundColor(Color.rgb(224, 231, 235))
        }

        val road1 = TextView(this).apply {
            setBackgroundColor(Color.WHITE)
            rotation = -18f
        }
        root.addView(road1, FrameLayout.LayoutParams(-1, dp(28)).apply {
            gravity = Gravity.CENTER
        })

        val route = TextView(this).apply {
            setBackgroundColor(Color.rgb(22, 119, 255))
            rotation = -35f
        }
        root.addView(route, FrameLayout.LayoutParams(-1, dp(12)).apply {
            gravity = Gravity.CENTER
        })

        val search = TextView(this).apply {
            text = "🔎  Para onde você vai?"
            textSize = 17f
            setTextColor(Color.rgb(26, 38, 50))
            setBackgroundColor(Color.WHITE)
            setPadding(dp(18), 0, dp(18), 0)
            gravity = Gravity.CENTER_VERTICAL
            elevation = dp(8).toFloat()
        }
        root.addView(search, FrameLayout.LayoutParams(-1, dp(58)).apply {
            gravity = Gravity.TOP
            setMargins(dp(14), dp(18), dp(14), 0)
        })

        val speed = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.rgb(8, 17, 27))
            elevation = dp(8).toFloat()
        }
        speedText = TextView(this).apply {
            text = "0"
            textSize = 32f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        val unit = TextView(this).apply {
            text = "km/h"
            textSize = 11f
            setTextColor(Color.rgb(157, 176, 193))
            gravity = Gravity.CENTER
        }
        speed.addView(speedText, LinearLayout.LayoutParams(dp(88), dp(42)))
        speed.addView(unit, LinearLayout.LayoutParams(dp(88), dp(24)))
        root.addView(speed, FrameLayout.LayoutParams(dp(88), dp(74)).apply {
            gravity = Gravity.START or Gravity.TOP
            setMargins(dp(16), dp(92), 0, 0)
        })

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(16), dp(20), dp(18))
            setBackgroundColor(Color.rgb(8, 17, 27))
            elevation = dp(12).toFloat()
        }
        val brand = TextView(this).apply {
            text = "ROTA BRASIL"
            textSize = 14f
            setTextColor(Color.rgb(45, 140, 255))
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
        val title = TextView(this).apply {
            text = "GPS offline do Brasil"
            textSize = 24f
            setTextColor(Color.WHITE)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
        statusText = TextView(this).apply {
            text = "GPS: aguardando localização"
            textSize = 14f
            setTextColor(Color.rgb(157, 176, 193))
            setPadding(0, dp(8), 0, 0)
        }
        bottom.addView(brand)
        bottom.addView(title)
        bottom.addView(statusText)

        root.addView(bottom, FrameLayout.LayoutParams(-1, dp(130)).apply {
            gravity = Gravity.BOTTOM
        })
        return root
    }

    private fun requestGps() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
                100
            )
            return
        }
        startGps()
    }

    private fun startGps() {
        try {
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 1f, this)
            statusText.text = "GPS ativo • versão de teste"
        } catch (_: SecurityException) {
            statusText.text = "Permita acesso à localização"
        }
    }

    override fun onLocationChanged(location: Location) {
        val speed = if (location.hasSpeed()) (location.speed * 3.6).roundToInt() else 0
        speedText.text = speed.toString()
        statusText.text = "GPS ativo • %.5f, %.5f".format(location.latitude, location.longitude)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100 && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            startGps()
        }
    }

    override fun onDestroy() {
        locationManager.removeUpdates(this)
        super.onDestroy()
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).roundToInt()
}
