package com.royalmatch.ai

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/** User-controlled accessibility overlay. No autonomous moves are generated. */
class GameAccessibilityService : AccessibilityService() {
    private lateinit var windowManager: WindowManager
    private var panel: LinearLayout? = null
    private var status: TextView? = null
    private var running = false

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        showControls()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) { /* observe only */ }
    override fun onInterrupt() { stopControl() }

    private fun showControls() {
        if (panel != null) return
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 12, 14, 12)
            setBackgroundColor(0xEE172554.toInt())
        }
        status = TextView(this).apply {
            text = "Royal Match AI: متوقف"
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 13f
        }
        val toggle = Button(this).apply {
            text = "تشغيل / إيقاف"
            setOnClickListener {
                running = !running
                getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(KEY_RUNNING, running).apply()
                updateStatus()
            }
        }
        val stop = Button(this).apply {
            text = "إيقاف فوري"
            setOnClickListener { stopControl() }
        }
        layout.addView(status)
        layout.addView(toggle)
        layout.addView(stop)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.END; x = 12; y = 120 }
        windowManager.addView(layout, params)
        panel = layout
    }

    private fun updateStatus() {
        status?.text = if (running) "الحالة: مفعّل (لا توجد حركات آلية بعد)" else "الحالة: متوقف"
    }

    private fun stopControl() {
        running = false
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(KEY_RUNNING, false).apply()
        updateStatus()
    }

    /** Reserved for a future verified planner; call only after user enables control. */
    fun performPlannedSwipe(x1: Float, y1: Float, x2: Float, y2: Float, durationMs: Long = 180L): Boolean {
        if (!running || Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return false
        val path = Path().apply { moveTo(x1, y1); lineTo(x2, y2) }
        val stroke = GestureDescription.StrokeDescription(path, 0, durationMs)
        return dispatchGesture(GestureDescription.Builder().addStroke(stroke).build(), null, null)
    }

    override fun onDestroy() {
        stopControl()
        panel?.let { windowManager.removeView(it) }
        panel = null
        super.onDestroy()
    }

    companion object {
        const val PREFS = "royal_match_ai"
        const val KEY_RUNNING = "user_enabled"
    }
}
