package com.quantumshield.app

import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val riskyApps = listOf("anydesk", "teamviewer", "rustdesk", "quicksupport", "airdroid")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#0A0E17"))
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 80, 48, 64)
        }

        val title = TextView(this).apply {
            text = "QUANTUM SHIELD"
            textSize = 24f
            setTextColor(Color.parseColor("#F5D061"))
            setPadding(0, 0, 0, 24)
        }

        val statusText = TextView(this).apply {
            textSize = 15f
            setTextColor(Color.parseColor("#E2E8F0"))
            text = runAutonomousAppAudit()
            setPadding(0, 0, 0, 48)
        }

        val enableGuardBtn = Button(this).apply {
            text = "1. Enable Autonomous Guard (Accessibility)"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        val resetForwardBtn = Button(this).apply {
            text = "2. Reset Call Forwarding (##002#)"
            setOnClickListener {
                val ussd = Uri.parse("tel:" + Uri.encode("##002#"))
                startActivity(Intent(Intent.ACTION_DIAL, ussd))
            }
        }

        val emergency1930Btn = Button(this).apply {
            text = "EMERGENCY: Call 1930 Helpline"
            setBackgroundColor(Color.parseColor("#DC2626"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:1930")))
            }
        }

        root.addView(title)
        root.addView(statusText)
        root.addView(enableGuardBtn)
        root.addView(resetForwardBtn)
        root.addView(emergency1930Btn)
        scroll.addView(root)
        setContentView(scroll)
    }

    private fun runAutonomousAppAudit(): String {
        val packages = packageManager.getInstalledPackages(PackageManager.GET_PERMISSIONS)
        val flagged = packages
            .map { it.packageName }
            .filter { name -> riskyApps.any { name.lowercase().contains(it) } }

        return if (flagged.isEmpty()) {
            "STATUS: SECURE\nApps Scanned: ${packages.size}\nKoi Remote-Control app nahi mila."
        } else {
            "THREAT DETECTED!\nApps Scanned: ${packages.size}\nRisky Apps:\n${flagged.joinToString("\n")}"
        }
    }
}
