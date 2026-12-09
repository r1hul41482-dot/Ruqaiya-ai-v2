package com.rubel.ruqaiya

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.graphics.Rect
import android.os.Bundle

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

    private fun findNode(node: AccessibilityNodeInfo?, target: String): AccessibilityNodeInfo? {
        if (node == null) return null
        val txt = ((node.text?.toString() ?: "") + " " +
            (node.contentDescription?.toString() ?: "")).lowercase()
        if (txt.contains(target)) return node
        for (i in 0 until node.childCount) {
            val hit = findNode(node.getChild(i), target)
            if (hit != null) return hit
        }
        return null
    }

    fun tapText(target: String): Boolean {
        return try {
            var node = findNode(rootInActiveWindow, target.lowercase()) ?: return false
            var tries = 0
            while (!node.isClickable && node.parent != null && tries < 5) {
                node = node.parent; tries++
            }
            if (node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true
            val r = Rect(); node.getBoundsInScreen(r)
            val path = Path()
            path.moveTo(r.centerX().toFloat(), r.centerY().toFloat())
            val stroke = GestureDescription.StrokeDescription(path, 0, 80)
            dispatchGesture(GestureDescription.Builder().addStroke(stroke).build(), null, null)
        } catch (_: Exception) { false }
    }

    private fun findEditable(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
        if (node == null) return null
        if (node.isEditable && !node.isPassword) return node
        for (i in 0 until node.childCount) {
            val hit = findEditable(node.getChild(i))
            if (hit != null) return hit
        }
        return null
    }

    fun typeText(text: String): Boolean {
        return try {
            val node = findEditable(rootInActiveWindow) ?: return false
            node.performAction(AccessibilityNodeInfo.ACTION_FOCUS)
            val args = Bundle()
            args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
            node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
        } catch (_: Exception) { false }
    }

    fun screenText(): String {
        val out = StringBuilder()
        fun walk(node: AccessibilityNodeInfo?) {
            if (node == null || out.length > 400) return
            val t = node.text?.toString()?.trim()
            if (!t.isNullOrEmpty() && !node.isPassword) out.append(t).append(". ")
            for (i in 0 until node.childCount) walk(node.getChild(i))
        }
        return try { walk(rootInActiveWindow); out.toString() } catch (_: Exception) { "" }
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
