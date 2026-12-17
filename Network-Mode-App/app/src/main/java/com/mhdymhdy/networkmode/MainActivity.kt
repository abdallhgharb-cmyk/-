package com.mhdymhdy.networkmode

import android.app.Activity
import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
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
            text = "معلومات الراديو"
            textSize = 28f
            gravity = Gravity.CENTER
        }

        val description = TextView(this).apply {
            text = "اضغط لفتح قائمة معلومات الهاتف والشبكة (RadioInfo)."
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 28)
        }

        val openButton = Button(this).apply {
            text = "فتح قائمة RadioInfo"
            setOnClickListener { openRadioInfo() }
        }

        val dialButton = Button(this).apply {
            text = "فتح لوحة الاتصال لإدخال الرمز"
            setOnClickListener { openSecretCodeDialer() }
        }

        val note = TextView(this).apply {
            text = "إذا منع نظام الهاتف قائمة RadioInfo، جرّب الرمز *#*#4636#*#* في تطبيق الاتصال. توفر القائمة يعتمد على الشركة وإصدار Android."
            textSize = 13f
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 0)
        }

        container.addView(title, matchWrap())
        container.addView(description, matchWrap())
        container.addView(openButton, matchWrap())
        container.addView(dialButton, matchWrap())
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
            showBlockedMessage()
        } catch (_: SecurityException) {
            showBlockedMessage()
        } catch (_: Exception) {
            showBlockedMessage()
        }
    }

    private fun showBlockedMessage() {
        AlertDialog.Builder(this)
            .setTitle("قائمة RadioInfo غير متاحة")
            .setMessage(
                "نظام الهاتف لا يسمح لهذا التطبيق بفتح قائمة RadioInfo مباشرة. " +
                "هذا قيد من الشركة المصنّعة أو إصدار Android، وليس عطلاً في التطبيق. " +
                "يمكنك تجربة إدخال الرمز *#*#4636#*#* يدوياً في لوحة الاتصال إذا كان جهازك يدعمه."
            )
            .setPositiveButton("فتح لوحة الاتصال") { _, _ -> openSecretCodeDialer() }
            .setNegativeButton("إغلاق", null)
            .show()
    }

    private fun openSecretCodeDialer() {
        try {
            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", "*#*#4636#*#*", null))
            startActivity(dialIntent)
        } catch (_: Exception) {
            Toast.makeText(this, "تعذر فتح تطبيق الاتصال", Toast.LENGTH_LONG).show()
        }
    }
}
