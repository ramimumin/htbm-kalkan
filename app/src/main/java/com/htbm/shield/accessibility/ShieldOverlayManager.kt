package com.htbm.shield.accessibility

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import com.htbm.shield.data.ShieldPreferences

/**
 * Displays a calm, light Accessibility overlay banner when HTBM intercepts Reels/Shorts/+18 content.
 * Uses TYPE_ACCESSIBILITY_OVERLAY so no extra SYSTEM_ALERT_WINDOW permission prompt is required.
 */
class ShieldOverlayManager(private val context: Context) {

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val mainHandler = Handler(Looper.getMainLooper())
    private var activeView: View? = null
    private var dismissRunnable: Runnable? = null

    fun showBlockedBanner(target: ShortFormTarget) {
        val strings = ShieldPreferences(context).resolvedStrings()
        showBlockedBanner(
            titleText = strings.overlayFocusTitle,
            bodyText = strings.overlayFocusBodyFmt.format(strings.shortFormLabel(target))
        )
    }

    fun showBlockedBanner(titleText: String, bodyText: String) {
        mainHandler.post {
            removeCurrentView()

            val container = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(48, 36, 48, 36)
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#F7FFFFFF"))
                    cornerRadius = 40f
                    setStroke(3, Color.parseColor("#0EA5E9"))
                }
                elevation = 16f
            }

            val title = TextView(context).apply {
                text = titleText
                setTextColor(Color.parseColor("#0284C7"))
                textSize = 16f
                typeface = Typeface.DEFAULT_BOLD
            }

            val message = TextView(context).apply {
                text = bodyText
                setTextColor(Color.parseColor("#0F172A"))
                textSize = 14f
                setPadding(0, 8, 0, 0)
            }

            container.addView(title)
            container.addView(message)

            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                y = 140
            }

            val added = runCatching {
                windowManager.addView(container, params)
                activeView = container
                true
            }.getOrDefault(false)

            if (added) {
                val runnable = Runnable { removeCurrentView() }
                dismissRunnable = runnable
                mainHandler.postDelayed(runnable, BANNER_DURATION_MS)
            }
        }
    }

    fun dismiss() {
        mainHandler.post { removeCurrentView() }
    }

    private fun removeCurrentView() {
        dismissRunnable?.let { mainHandler.removeCallbacks(it) }
        dismissRunnable = null
        activeView?.let { view ->
            runCatching { windowManager.removeView(view) }
        }
        activeView = null
    }

    companion object {
        private const val BANNER_DURATION_MS = 2_200L
    }
}
