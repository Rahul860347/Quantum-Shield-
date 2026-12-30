package com.quantumshield.app

import android.accessibilityservice.AccessibilityService
import android.content.pm.PackageManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

class QuantumGuardService : AccessibilityService() {

    private val bankingPackages = setOf(
        "com.phonepe.app",
        "com.google.android.apps.nbu.paisa.user",
        "net.one97.paytm",
        "com.sbi.lotusintouch",
        "com.csam.icici.bank.imobile",
        "com.snapwork.hdfc"
    )

    private val remoteControlPackages = listOf(
        "com.anydesk.anydeskandroid",
        "com.teamviewer.teamviewer.market.mobile",
        "com.carriez.flutter_hbb"
    )

    private var lastAlertTime = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val activePkg = event.packageName?.toString() ?: return

        if (activePkg in bankingPackages) {
            val foundRemote = remoteControlPackages.filter { isPackageInstalled(it) }
            val now = System.currentTimeMillis()
            if (foundRemote.isNotEmpty() && now - lastAlertTime > 10_000) {
                lastAlertTime = now
                Toast.makeText(
                    this,
                    "QUANTUM ALERT: Remote app detected! UPI PIN dalne se pehle disconnect karein.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun isPackageInstalled(pkgName: String): Boolean {
        return try {
            packageManager.getPackageInfo(pkgName, 0)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    override fun onInterrupt() {}
}
