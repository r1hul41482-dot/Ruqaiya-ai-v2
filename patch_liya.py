import pathlib, re
w=pathlib.Path("app/src/main/java/com/rubel/ruqaiya/WakeService.kt"); t=w.read_text()
new_panel = '''    private fun showPanel(speakFirst: Boolean = true) {
        try {
            hidePanel()
            if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) return
            wm = getSystemService(WindowManager::class.java)
            val d = resources.displayMetrics.density
            val root = android.widget.FrameLayout(this)
            val border = GradientDrawable()
            border.setColor(0x00000000)
            border.setStroke((5*d).toInt(), 0xCC7C4DFF.toInt())
            border.cornerRadius = 36*d
            root.background = border
            val box = LinearLayout(this)
            box.orientation = LinearLayout.VERTICAL
            box.gravity = Gravity.CENTER_HORIZONTAL
            panelText = TextView(this)
            panelText?.text = "Ji boss, bolo..."
            panelText?.textSize = 15f
            panelText?.setTextColor(0xFFFFFFFF.toInt())
            panelText?.gravity = Gravity.CENTER
            panelText?.setPadding((16*d).toInt(), (8*d).toInt(), (16*d).toInt(), (8*d).toInt())
            val pill = GradientDrawable()
            pill.setColor(0xD90A0F1E.toInt())
            pill.setStroke((1*d).toInt(), 0xFF00E5FF.toInt())
            pill.cornerRadius = 24*d
            panelText?.background = pill
            panelText?.maxWidth = (resources.displayMetrics.widthPixels * 0.85).toInt()
            panelMic = TextView(this)
            panelMic?.text = "🎤"
            panelMic?.textSize = 26f
            panelMic?.gravity = Gravity.CENTER
            val micBg = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(0xFF3A0A14.toInt(), 0xFF7C1020.toInt()))
            micBg.shape = GradientDrawable.OVAL
            micBg.setStroke((2*d).toInt(), 0xFFFF3B5C.toInt())
            panelMic?.background = micBg
            val ms = (64*d).toInt()
            val micLp = LinearLayout.LayoutParams(ms, ms)
            micLp.topMargin = (12*d).toInt()
            panelMic?.layoutParams = micLp
            box.addView(panelText)
            box.addView(panelMic)
            val boxLp = android.widget.FrameLayout.LayoutParams(
                android.widget.FrameLayout.LayoutParams.WRAP_CONTENT,
                android.widget.FrameLayout.LayoutParams.WRAP_CONTENT)
            boxLp.gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            boxLp.bottomMargin = (84*d).toInt()
            root.addView(box, boxLp)
            val type = if (Build.VERSION.SDK_INT >= 26)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE
            val lp = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT, type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT)
            wm?.addView(root, lp)
            panel = root
            val pulse = android.animation.ObjectAnimator.ofFloat(panelMic, "scaleX", 1f, 1.18f)
            pulse.duration = 550
            pulse.repeatMode = android.animation.ValueAnimator.REVERSE
            pulse.repeatCount = android.animation.ValueAnimator.INFINITE
            pulse.start()
            val pulseY = android.animation.ObjectAnimator.ofFloat(panelMic, "scaleY", 1f, 1.18f)
            pulseY.duration = 550
            pulseY.repeatMode = android.animation.ValueAnimator.REVERSE
            pulseY.repeatCount = android.animation.ValueAnimator.INFINITE
            pulseY.start()
            if (speakFirst) { sessionOn = true; speakThenListen() }
        } catch (_: Exception) {}
    }

'''
t2, n = re.subn(r'    private fun showPanel\(speakFirst: Boolean = true\) \{.*?\n    private fun hidePanel',
                new_panel + '    private fun hidePanel', t, flags=re.S)
assert n == 1, "showPanel pelam na"
w.write_text(t2); print("LIYA PANEL OK")

m=pathlib.Path("app/src/main/java/com/rubel/ruqaiya/MainActivity.kt"); s=m.read_text()
old='"হোয়াটসঅ্যাপ" to "whatsapp"'
assert old in s
s=s.replace(old, '"ওপেন" to "open", "খোলো" to "kholo", "খুলো" to "kholo", "হোয়াটসঅ্যাপ" to "whatsapp"', 1)
m.write_text(s); print("BANGLA OPEN OK")
print("PATCH DONE")
