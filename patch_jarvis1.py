import pathlib, glob
# Screen porar permission on
for f in glob.glob("app/src/main/res/xml/*.xml"):
    t = pathlib.Path(f).read_text()
    if "canRetrieveWindowContent" in t:
        pathlib.Path(f).write_text(t.replace(
            'android:canRetrieveWindowContent="false"',
            'android:canRetrieveWindowContent="true"'))
        print("OK config", f)

c = pathlib.Path("app/src/main/java/com/rubel/ruqaiya/ControlService.kt")
s = c.read_text()
def rep(old, new):
    global s
    assert old in s, "PAWA JAY NAI: " + old[:60]
    s = s.replace(old, new, 1); print("OK", old[:45].replace("\n"," "))

rep("import android.view.accessibility.AccessibilityEvent",
    """import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.graphics.Rect
import android.os.Bundle""")

rep("    private fun swipe(up: Boolean): Boolean {",
    '''    private fun findNode(node: AccessibilityNodeInfo?, target: String): AccessibilityNodeInfo? {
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

    private fun swipe(up: Boolean): Boolean {''')
c.write_text(s)

p = pathlib.Path("app/src/main/java/com/rubel/ruqaiya/MainActivity.kt")
m = p.read_text()
def repm(old, new):
    global m
    assert old in m, "MAIN PAWA JAY NAI: " + old[:60]
    m = m.replace(old, new, 1); print("OK", old[:45].replace("\n"," "))

repm("                else -> tryOpenNamedApp(lower)",
    '''                lower.contains("screen e ki") || lower.contains("screen poro") -> {
                    val svc = ControlService.instance
                    if (svc == null) "Accessibility off ache boss."
                    else "Screen e ache: " + svc.screenText().take(300)
                }
                lower.contains("likho") -> {
                    val svc = ControlService.instance
                    val text = lower.substringAfter("likho").trim()
                    if (svc == null) "Accessibility off ache boss."
                    else if (text.isEmpty()) "Ki likhbo bolo boss."
                    else if (svc.typeText(text)) "Likhe dilam: " + text
                    else "Likhar jayga pelam na, age search box e chap deo."
                }
                lower.contains("chap de") || lower.contains("click") ||
                lower.contains("tap koro") -> {
                    val svc = ControlService.instance
                    val target = lower.replace("chap de", "").replace("click koro", "")
                        .replace("click", "").replace("tap koro", "")
                        .replace(" te", "").replace(" e", "").trim()
                    if (svc == null) "Accessibility off ache boss."
                    else if (target.isEmpty()) "Kothay chap dibo bolo boss."
                    else if (svc.tapText(target)) target + " e chap dilam boss."
                    else target + " screen e khuje pelam na boss."
                }
                else -> tryOpenNamedApp(lower)''')
p.write_text(m)
print("PATCH DONE")
