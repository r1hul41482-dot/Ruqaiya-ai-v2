import pathlib
w = pathlib.Path("app/src/main/java/com/rubel/ruqaiya/WakeService.kt")
t = w.read_text()
def rep(old, new):
    global t
    assert old in t, "PAWA JAY NAI: " + old[:60]
    t = t.replace(old, new, 1); print("OK", old[:45].replace("\n"," "))

rep("import android.widget.TextView",
    """import android.widget.TextView
import android.widget.LinearLayout
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale""")

rep("    private var orb: TextView? = null",
    """    private var orb: TextView? = null
    private var panel: LinearLayout? = null
    private var panelText: TextView? = null
    private var panelMic: TextView? = null
    private var tts2: TextToSpeech? = null""")

# Wake: app na, panel
rep("""            handler.post { hideOrb() }
            val i = Intent(this, MainActivity::class.java)
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            i.putExtra("wake", true)
            startActivity(i)""",
    "            handler.post { showPanel() }")

# Panel + TTS + shona
rep("    private fun listenCommand() {",
    '''    private fun showPanel() {
        try {
            hidePanel()
            if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) return
            wm = getSystemService(WindowManager::class.java)
            val d = resources.displayMetrics.density
            val root = LinearLayout(this)
            root.orientation = LinearLayout.VERTICAL
            root.gravity = Gravity.CENTER_HORIZONTAL
            root.setPadding((24*d).toInt(), (20*d).toInt(), (24*d).toInt(), (28*d).toInt())
            val bg = GradientDrawable()
            bg.setColor(0xFF14141F.toInt())
            bg.cornerRadii = floatArrayOf(28*d,28*d,28*d,28*d,0f,0f,0f,0f)
            root.background = bg
            val title = TextView(this)
            title.text = "Ruqaiya"
            title.textSize = 13f
            title.setTextColor(0xFF9E9EB8.toInt())
            title.gravity = Gravity.CENTER
            panelText = TextView(this)
            panelText?.text = "Ji boss, bolo..."
            panelText?.textSize = 22f
            panelText?.setTextColor(0xFFFFFFFF.toInt())
            panelText?.gravity = Gravity.CENTER
            panelText?.setPadding(0, (10*d).toInt(), 0, (16*d).toInt())
            panelMic = TextView(this)
            panelMic?.text = "🎤"
            panelMic?.textSize = 30f
            panelMic?.gravity = Gravity.CENTER
            val micBg = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(0xFF7C4DFF.toInt(), 0xFF00BCD4.toInt()))
            micBg.shape = GradientDrawable.OVAL
            panelMic?.background = micBg
            val ms = (72*d).toInt()
            panelMic?.layoutParams = LinearLayout.LayoutParams(ms, ms)
            root.addView(title)
            root.addView(panelText)
            root.addView(panelMic)
            val type = if (Build.VERSION.SDK_INT >= 26)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE
            val lp = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT, type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT)
            lp.gravity = Gravity.BOTTOM
            wm?.addView(root, lp)
            panel = root
            root.translationY = 300f
            root.animate().translationY(0f).setDuration(280).start()
            panelMic?.animate()?.scaleX(1.15f)?.scaleY(1.15f)?.setDuration(500)
                ?.withEndAction {
                    panelMic?.animate()?.scaleX(1f)?.scaleY(1f)?.setDuration(500)?.start()
                }?.start()
            speakThenListen()
        } catch (_: Exception) {}
    }

    private fun hidePanel() {
        try { panel?.let { wm?.removeView(it) } } catch (_: Exception) {}
        panel = null
    }

    private fun speakThenListen() {
        try {
            if (tts2 == null) {
                tts2 = TextToSpeech(this) { st ->
                    if (st == TextToSpeech.SUCCESS) {
                        try { tts2?.language = Locale("bn", "BD") } catch (_: Exception) {}
                        speakThenListen()
                    }
                }
                return
            }
            tts2?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(id: String?) {}
                override fun onDone(id: String?) { handler.post { listenCommand() } }
                override fun onError(id: String?) { handler.post { listenCommand() } }
            })
            tts2?.speak("Ji boss, bolo", TextToSpeech.QUEUE_FLUSH, null, "wake1")
        } catch (_: Exception) { listenCommand() }
    }

    private fun listenCommand() {''')

# Shonar somoy panel e lekha, result e panel bondho
rep('override fun onReadyForSpeech(p: Bundle?) { orb?.text = "..." }',
    'override fun onReadyForSpeech(p: Bundle?) { panelText?.text = "Shunchi boss..." }')
rep("""                override fun onError(e: Int) {
                    try { sr.destroy() } catch (_: Exception) {}
                    orb?.text = "R"
                }""",
    """                override fun onError(e: Int) {
                    try { sr.destroy() } catch (_: Exception) {}
                    panelText?.text = "Shunlam na boss"
                    handler.postDelayed({ hidePanel() }, 1500)
                }""")
rep("""                    try { sr.destroy() } catch (_: Exception) {}
                    orb?.text = "R"
                    if (said.isNotEmpty()) {""",
    """                    try { sr.destroy() } catch (_: Exception) {}
                    panelText?.text = said
                    handler.postDelayed({ hidePanel() }, 900)
                    if (said.isNotEmpty()) {""")
rep("override fun onPartialResults(p: Bundle?) {}",
    """override fun onPartialResults(p: Bundle?) {
                    val part = p?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                    if (!part.isNullOrEmpty()) panelText?.text = part
                }""")
rep("i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)",
    """i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)""")
rep("        hideOrb()\n        try { speech?.stop()",
    "        hideOrb(); hidePanel()\n        try { tts2?.shutdown() } catch (_: Exception) {}\n        try { speech?.stop()")
w.write_text(t)
print("PATCH DONE")
