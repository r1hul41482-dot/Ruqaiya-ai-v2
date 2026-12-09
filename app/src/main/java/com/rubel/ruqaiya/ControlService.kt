package com.rubel.ruqaiya

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent

/**
 * Ruqaiya AI — safe accessibility helper.
 *
 * SAFETY RULES enforced here:
 *  - Never reads window content (canRetrieveWindowContent=false in the config),
 *    so passwords, OTP and banking screens can never be read.
 *  - Never taps anything on screen. Only global actions + a plain vertical swipe.
 *  - Never auto-enables: the user must turn it on in system Accessibility settings.
 *  - Every call is wrapped in try-catch; if the service is off nothing happens.
 */
class ControlService : AccessibilityService() {

    companion object {
        @Volatile
        var instance: ControlService? = null
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Intentionally empty: this service never inspects screen content.
    }

    override fun onInterrupt() {
        // nothing to interrupt
    }

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }

    /** Returns true when the action was dispatched. */
    fun doAction(cmd: String): Boolean {
        return try {
            when (cmd) {
                "back" -> performGlobalAction(GLOBAL_ACTION_BACK)
                "home" -> performGlobalAction(GLOBAL_ACTION_HOME)
                "recent" -> performGlobalAction(GLOBAL_ACTION_RECENTS)
                "scroll_down" -> swipe(up = true)
                "scroll_up" -> swipe(up = false)
                else -> false
            }
        } catch (e: Exception) {
            false
        }
    }

    private fun swipe(up: Boolean): Boolean {
        return try {
            val dm = resources.displayMetrics
            val w = dm.widthPixels.toFloat()
            val h = dm.heightPixels.toFloat()
            val x = w / 2f
            val startY = if (up) h * 0.75f else h * 0.30f
            val endY = if (up) h * 0.30f else h * 0.75f

            val path = Path()
            path.moveTo(x, startY)
            path.lineTo(x, endY)

            val stroke = GestureDescription.StrokeDescription(path, 0, 320)
            val gesture = GestureDescription.Builder().addStroke(stroke).build()
            dispatchGesture(gesture, null, null)
        } catch (e: Exception) {
            false
        }
    }
}
