package com.mhdymhdy.networkmode

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 32, 28, 32)
            layoutDirection = LinearLayout.LAYOUT_DIRECTION_RTL
        }

        val title = TextView(this).apply {
            text = "وضع الشبكة"
            textSize = 28f
            gravity = Gravity.CENTER
        }

        val description = TextView(this).apply {
            text = "افتح معلومات الراديو أو إعدادات الشبكة المتاحة على جهازك."
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 28)
        }

        val openButton = Button(this).apply {
            text = "فتح معلومات الشبكة"
            setOnClickListener { openRadioInfo() }
        }

        val note = TextView(this).apply {
            text = "قد تختلف الخيارات حسب إصدار Android والشركة المصنّعة."
            textSize = 13f
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 0)
        }

        container.addView(title, matchWrap())
        container.addView(description, matchWrap())
        container.addView(openButton, matchWrap())
        container.addView(note, matchWrap())
        setContentView(container)
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun openRadioInfo() {
        val radioInfo = Intent(Intent.ACTION_MAIN).apply {
            setClassName("com.android.settings", "com.android.settings.RadioInfo")
        }

        try {
            startActivity(radioInfo)
        } catch (_: ActivityNotFoundException) {
            openNetworkSettings()
        } catch (_: SecurityException) {
            openNetworkSettings()
        }
    }

    private fun openNetworkSettings() {
        try {
            startActivity(Intent(Settings.ACTION_WIRELESS_SETTINGS))
        } catch (_: Exception) {
            Toast.makeText(this, "إعدادات الشبكة غير متاحة على هذا الجهاز", Toast.LENGTH_LONG).show()
        }
    }
}
