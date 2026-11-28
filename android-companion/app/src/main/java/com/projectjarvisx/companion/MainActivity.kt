package com.projectjarvisx.companion

import android.app.Activity
import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val navy = 0xFF07111F.toInt()
    private val panel = 0xFF102238.toInt()
    private val cyan = 0xFF16B8E8.toInt()
    private val white = 0xFFF3F8FC.toInt()
    private val muted = 0xFF9CB1C5.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = navy
        window.navigationBarColor = navy
        render()
    }

    private fun render() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(28), dp(20), dp(24))
            setBackgroundColor(navy)
        }
        page.addView(TextView(this).apply {
            text = "JARVIS X"; textSize = 28f; setTextColor(cyan); letterSpacing = 0.12f
        })
        page.addView(TextView(this).apply {
            text = "ANDROID COMPANION  •  v0.2.0"; textSize = 11f
            setTextColor(muted); setPadding(0, dp(4), 0, dp(18))
        })
        page.addView(TextView(this).apply {
            text = "Local controls"; textSize = 19f; setTextColor(white)
            setPadding(0, dp(4), 0, dp(10))
        })
        addAction(page, "Open YouTube", "Launch YouTube if installed") {
            launchApp("com.google.android.youtube", "YouTube")
        }
        addAction(page, "Open VN", "Launch VN if installed; package may vary") {
            launchApp("com.frontrow.vlog", "VN")
        }
        page.addView(TextView(this).apply {
            text = "System settings"; textSize = 19f; setTextColor(white)
            setPadding(0, dp(22), 0, dp(10))
        })
        addAction(page, "Wi-Fi settings", "Opens Android Settings") { openSettings(Settings.ACTION_WIFI_SETTINGS) }
        addAction(page, "Bluetooth settings", "Opens Android Settings") { openSettings(Settings.ACTION_BLUETOOTH_SETTINGS) }
        addAction(page, "Display settings", "Opens Android Settings") { openSettings(Settings.ACTION_DISPLAY_SETTINGS) }
        addAction(page, "Sound settings", "Opens Android Settings") { openSettings(Settings.ACTION_SOUND_SETTINGS) }
        page.addView(TextView(this).apply {
            text = "Safety and status"; textSize = 19f; setTextColor(white)
            setPadding(0, dp(22), 0, dp(10))
        })
        page.addView(TextView(this).apply {
            text = "These controls run only after you tap them. No background monitoring, microphone access, notification access, accessibility service, or remote phone control is enabled in this build."
            textSize = 13f; setTextColor(muted); setPadding(dp(14), dp(14), dp(14), dp(14))
            setBackgroundColor(panel)
        })
        page.addView(TextView(this).apply {
            text = "NEXT: secure pairing + approval-gated commands"; textSize = 11f
            setTextColor(cyan); setPadding(0, dp(18), 0, 0)
        })
        setContentView(ScrollView(this).apply { addView(page) })
    }

    private fun addAction(parent: LinearLayout, label: String, detail: String, action: () -> Unit) {
        val button = Button(this).apply {
            text = "$label\n$detail"; textSize = 13f; isAllCaps = false
            setTextColor(white); setBackgroundColor(panel); gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(10), dp(14), dp(10)); setOnClickListener { action() }
        }
        parent.addView(button, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(64)
        ).apply { bottomMargin = dp(8) })
    }

    private fun launchApp(packageName: String, label: String) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.getLaunchIntentSenderForPackage(packageName)
                    .sendIntent(this, 0, null, null, null)
            } else {
                val intent = packageManager.getLaunchIntentForPackage(packageName)
                if (intent == null) { showMissing(label); return }
                startActivity(intent)
            }
        } catch (_: ActivityNotFoundException) { showMissing(label) }
        catch (_: Exception) { showMissing(label) }
    }

    private fun showMissing(label: String) {
        AlertDialog.Builder(this).setTitle("$label not available")
            .setMessage("The app may not be installed, or its launch activity is unavailable on this device.")
            .setPositiveButton("OK", null).show()
    }

    private fun openSettings(action: String) {
        try { startActivity(Intent(action)) }
        catch (_: Exception) {
            Toast.makeText(this, "This settings screen is unavailable on this device.", Toast.LENGTH_SHORT).show()
        }
    }
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
