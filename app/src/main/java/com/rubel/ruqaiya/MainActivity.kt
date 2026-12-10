package com.rubel.ruqaiya

import android.Manifest
import android.animation.ValueAnimator
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.location.LocationManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.ContactsContract
import android.provider.MediaStore
import android.provider.Settings
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    // ---------- palette ----------
    private val BG: Int get() = try{DevilBrain.dark(prefs,0)}catch(_:Exception){0xFF07030F.toInt()}
    private val CARD: Int get() = try{DevilBrain.dark(prefs,1)}catch(_:Exception){0xFF150A24.toInt()}
    private val STROKE: Int get() = try{DevilBrain.accent(prefs)}catch(_:Exception){0xFF7C3AED.toInt()}
    private val PURPLE = CYAN
    private val PINK = CYAN
    private val CYAN: Int get() = try{DevilBrain.accent(prefs)}catch(_:Exception){0xFFA855F7.toInt()}
    private val WHITE = 0xFFFFFFFF.toInt()
    private val SOFT = 0xFFE6EDF7.toInt()
    private val MUTED = 0xFF8A94A6.toInt()
    private val GREEN = 0xFF34D399.toInt()
    private val RED = 0xFFF87171.toInt()

    private val DEFAULT_BASE = "https://generativelanguage.googleapis.com/v1beta/openai/"
    private val DEFAULT_MODEL = "gemini-3.8-flash"
    private val FALLBACK_CHAIN = listOf(
        "gemini-3.8-flash",
        "gemini-3.6-flash",
        "gemini-3.5-flash-lite",
        "gemini-3.1-flash-lite"
    )
    private val SYSTEM_PROMPT =
        "You are Ruqaiya, a friendly, smart AI assistant created by Rubel, your boss. If asked who made you, say Rubel boss made you. Never say Google made you. You run on a Gemini model but you are Rubel's own assistant. Reply in Banglish (Bengali written in English letters) unless the user writes in English. Keep replies natural, warm and helpful, not too long."

    private lateinit var prefs: SharedPreferences
    private lateinit var content: FrameLayout
    private lateinit var navBar: LinearLayout

    private lateinit var homeView: View
    private lateinit var chatView: View
    private lateinit var historyView: View
    private lateinit var settingsView: View

    private lateinit var chatList: LinearLayout
    private lateinit var chatScroll: ScrollView
    private lateinit var inputField: EditText
    private lateinit var typingRow: LinearLayout
    private lateinit var modelSubtitle: TextView

    private lateinit var apiKeyField: EditText
    private lateinit var baseUrlField: EditText
    private lateinit var modelSpinner: Spinner
    private lateinit var testResultView: TextView
    private lateinit var permContainer: LinearLayout

    private val modelList = ArrayList<String>()
    private var modelAdapter: ArrayAdapter<String>? = null

    private val messages = ArrayList<Msg>()
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var ttsLang: Locale = Locale.US
    private var torchOn = false
    private var currentScreen = "home"
    private val ui = Handler(Looper.getMainLooper())

    // live voice
    private var recognizer: SpeechRecognizer? = null
    private var liveVoiceOn = false
    private var panelMode = false
    private var panelOpenedApp = false
    private var listening = false
    private var voiceRetry = 0
    private var speaking = false
    private var permissionDialogOpen = false
    private var pendingLiveAfterPerm = false
    private var utteranceSeq = 0
    private val liveButtons = ArrayList<FrameLayout>()
    private val livePulses = ArrayList<PulseView>()
    private val liveLabels = ArrayList<TextView>()

    private val permRows = ArrayList<Pair<String, TextView>>()

    data class Msg(val role: String, val text: String)
    data class ApiResult(val ok: Boolean, val code: Int, val text: String)
    data class PermItem(val label: String, val perm: String, val runtime: Boolean)

    private val permItems = listOf(
        PermItem("Internet", Manifest.permission.INTERNET, false),
        PermItem("Network State", Manifest.permission.ACCESS_NETWORK_STATE, false),
        PermItem("Microphone", Manifest.permission.RECORD_AUDIO, true),
        PermItem("Camera", Manifest.permission.CAMERA, true),
        PermItem("Flashlight", "android.permission.FLASHLIGHT", false),
        PermItem("Vibrate", Manifest.permission.VIBRATE, false),
        PermItem("Notifications", Manifest.permission.POST_NOTIFICATIONS, true),
        PermItem("Contacts", Manifest.permission.READ_CONTACTS, true),
        PermItem("Phone Call", Manifest.permission.CALL_PHONE, true),
        PermItem("Send SMS", Manifest.permission.SEND_SMS, true),
        PermItem("Location", Manifest.permission.ACCESS_FINE_LOCATION, true),
        PermItem("Media Images", Manifest.permission.READ_MEDIA_IMAGES, true),
        PermItem("Foreground Service", Manifest.permission.FOREGROUND_SERVICE, false),
        PermItem("Wake Lock", Manifest.permission.WAKE_LOCK, false),
        PermItem("Query All Packages", Manifest.permission.QUERY_ALL_PACKAGES, false)
    )

    // ================= lifecycle =================
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            prefs = getSharedPreferences("ruqaiya", Context.MODE_PRIVATE)
            loadHistory()
            initTts()

            val root = LinearLayout(this)
            root.orientation = LinearLayout.VERTICAL
            root.setBackgroundColor(BG)

            root.addView(buildHeader(), LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

            content = FrameLayout(this)
            root.addView(content, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

            homeView = buildHome()
            chatView = buildChat()
            historyView = buildHistory()
            settingsView = buildSettings()
            content.addView(homeView)
            content.addView(chatView)
            content.addView(historyView)
            content.addView(settingsView)

            navBar = buildNav()
            root.addView(navBar, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

            setContentView(root)
            showScreen("home")

            if (!prefs.getBoolean("welcomed", false)) {
                prefs.edit().putBoolean("welcomed", true).apply()
                addAiMessage("Assalamu alaikum! Ami Ruqaiya. Ki korte chao? Settings e giye API key add koro, tarpor kotha bolbo.")
            }
        } catch (e: Exception) {
            val tv = TextView(this)
            tv.text = "Ruqaiya safe mode\n\n" + e.toString() + "\n\n" + e.stackTraceToString().take(1500)
            tv.setTextColor(0xFFFFFFFF.toInt()); tv.textSize = 13f; tv.setPadding(40,60,40,40)
            tv.setBackgroundColor(0xFF07030F.toInt())
            setContentView(ScrollView(this).apply{ addView(tv) })
        }
    }

    override fun onResume() {
        super.onResume()
        try { refreshPermissions() } catch (_: Exception) {}
        if (intent?.getStringExtra("command").isNullOrEmpty()) {
            try {
                val lp0 = window.attributes; lp0.alpha = 1f; window.attributes = lp0
            } catch (_: Exception) {}
        }
        try {
            val cmd = intent?.getStringExtra("command")
            if (!cmd.isNullOrEmpty()) {
                intent.removeExtra("command")
                panelMode = true
                try {
                    val lp = window.attributes
                    lp.alpha = 0f
                    window.attributes = lp
                } catch (_: Exception) {}
                handleLiveInput(cmd)
                ui.postDelayed({
                    try { if (!panelOpenedApp) moveTaskToBack(true) } catch (_: Exception) {}
                    panelOpenedApp = false
                }, 400)
            }
            if (intent?.getBooleanExtra("wake", false) == true) {
                intent.removeExtra("wake")
                showScreen("chat")
                toast("Ji boss, shunchi!")
                try { speak("Ji boss, bolo") } catch (_: Exception) {}
                liveVoiceOn = true
                ui.postDelayed(object : Runnable {
                    override fun run() {
                        if (!liveVoiceOn) return
                        if (speaking || listening) { ui.postDelayed(this, 600); return }
                        try { startListeningInternal() } catch (_: Exception) {}
                        if (!listening) ui.postDelayed(this, 800)
                    }
                }, 1200)
            }
        } catch (_: Exception) {}
    }

    private fun downloadWakeModel() {
        val dir = java.io.File(filesDir, "vosk-model-small-en-us-0.15")
        if (dir.exists()) { toast("Model already ache boss. Toggle ON koro."); return }
        toast("Model download hocche, 40MB, ektu wait koro...")
        Thread {
            try {
                val url = java.net.URL("https://alphacephei.com/vosk/models/vosk-model-small-en-us-0.15.zip")
                val zipFile = java.io.File(filesDir, "model.zip")
                url.openStream().use { input ->
                    java.io.FileOutputStream(zipFile).use { out -> input.copyTo(out) }
                }
                java.util.zip.ZipInputStream(java.io.FileInputStream(zipFile)).use { zis ->
                    var entry = zis.nextEntry
                    while (entry != null) {
                        val outFile = java.io.File(filesDir, entry.name)
                        if (entry.isDirectory) outFile.mkdirs()
                        else {
                            outFile.parentFile?.mkdirs()
                            java.io.FileOutputStream(outFile).use { zis.copyTo(it) }
                        }
                        entry = zis.nextEntry
                    }
                }
                zipFile.delete()
                ui.post { toast("Model ready! Ekhon Hey Ruqaiya toggle ON koro.") }
            } catch (e: Exception) {
                ui.post { toast("Download fail: " + (e.message ?: "net check koro")) }
            }
        }.start()
    }

    override fun onPause() {
        try {
            if (!permissionDialogOpen) stopLiveVoice()
        } catch (_: Exception) {}
        super.onPause()
    }

    override fun onDestroy() {
        try { stopLiveVoice() } catch (_: Exception) {}
        try { recognizer?.destroy() } catch (_: Exception) {}
        recognizer = null
        try { tts?.stop(); tts?.shutdown() } catch (_: Exception) {}
        super.onDestroy()
    }

    // ================= helpers =================
    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, radius: Int, strokeColor: Int = 0, strokeW: Int = 0): GradientDrawable {
        val g = GradientDrawable()
        g.shape = GradientDrawable.RECTANGLE
        g.cornerRadius = dp(radius).toFloat()
        g.setColor(color)
        if (strokeW > 0) g.setStroke(dp(strokeW), strokeColor)
        return g
    }

    private fun gradient(radius: Int): GradientDrawable {
        val g = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(PURPLE, PINK))
        g.cornerRadius = dp(radius).toFloat()
        return g
    }

    private fun toast(msg: String) {
        try {
            val tv = TextView(this)
            tv.text = msg
            tv.setTextColor(0xFFF3E8FF.toInt())
            tv.textSize = 14f
            tv.setPadding(dp(18), dp(12), dp(18), dp(12))
            val bg = GradientDrawable()
            bg.setColor(0xE6051226.toInt())
            bg.cornerRadius = dp(24).toFloat()
            bg.setStroke(dp(2), CYAN)
            tv.background = bg
            val toast = Toast(this)
            toast.view = tv
            toast.duration = Toast.LENGTH_LONG
            toast.setGravity(Gravity.TOP or Gravity.CENTER_HORIZONTAL, 0, dp(48))
            toast.show()
        } catch (_: Exception) {}
    }

    private fun textView(t: String, size: Float, color: Int, bold: Boolean = false): TextView {
        val tv = TextView(this)
        tv.text = t
        tv.textSize = size
        tv.setTextColor(color)
        if (bold) tv.setTypeface(null, Typeface.BOLD)
        return tv
    }

    private fun chip(label: String, onClick: () -> Unit): TextView {
        val tv = textView(label, 13f, SOFT, true)
        tv.gravity = Gravity.CENTER
        tv.setPadding(dp(16), dp(10), dp(16), dp(10))
        tv.background = rounded(CARD, 22, STROKE, 1)
        tv.setOnClickListener { try { onClick() } catch (e: Exception) { toast("Chip error") } }
        val lp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lp.rightMargin = dp(8); lp.bottomMargin = dp(8)
        tv.layoutParams = lp
        return tv
    }

    private fun smallBtn(label: String, onClick: () -> Unit): TextView {
        val tv = textView(label, 11f, CYAN, true)
        tv.setPadding(dp(8), dp(4), dp(8), dp(4))
        tv.setOnClickListener { try { onClick() } catch (_: Exception) {} }
        val lp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lp.rightMargin = dp(6)
        tv.layoutParams = lp
        return tv
    }

    private fun actionButton(label: String, accent: Int, onClick: () -> Unit): TextView {
        val tv = textView(label, 14f, SOFT, true)
        tv.gravity = Gravity.CENTER
        tv.setPadding(dp(16), dp(12), dp(16), dp(12))
        tv.background = rounded(CARD, 18, accent, 1)
        val lp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lp.topMargin = dp(10)
        tv.layoutParams = lp
        tv.setOnClickListener { try { onClick() } catch (_: Exception) {} }
        return tv
    }

    // ================= header =================
    private fun buildHeader(): View {
        val h = LinearLayout(this)
        h.orientation = LinearLayout.HORIZONTAL
        h.gravity = Gravity.CENTER_VERTICAL
        h.setPadding(dp(18), dp(16), dp(18), dp(12))
        h.setBackgroundColor(BG)

        val left = LinearLayout(this)
        left.orientation = LinearLayout.VERTICAL
        left.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)

        val titleRow = LinearLayout(this)
        titleRow.orientation = LinearLayout.HORIZONTAL
        titleRow.gravity = Gravity.CENTER_VERTICAL

        val title = textView("RUQAIYA AI", 20f, WHITE, true)
        titleRow.addView(title)

        val dot = View(this)
        dot.background = rounded(CYAN, 6)
        val dlp = LinearLayout.LayoutParams(dp(8), dp(8))
        dlp.leftMargin = dp(8)
        dot.layoutParams = dlp
        titleRow.addView(dot)

        left.addView(titleRow)

        modelSubtitle = textView(prefs.getString("model", DEFAULT_MODEL) ?: DEFAULT_MODEL, 12f, MUTED)
        modelSubtitle.setPadding(0, dp(2), 0, 0)
        left.addView(modelSubtitle)

        h.addView(left)

        val settingsBtn = textView("Settings", 13f, SOFT, true)
        settingsBtn.setPadding(dp(14), dp(8), dp(14), dp(8))
        settingsBtn.background = rounded(CARD, 18, STROKE, 1)
        settingsBtn.setOnClickListener { showScreen("settings") }
        h.addView(settingsBtn)

        return h
    }

    // ================= live voice button =================
    private fun buildLiveVoiceButton(): FrameLayout {
        val wrap = FrameLayout(this)
        val size = dp(150)
        val lp = LinearLayout.LayoutParams(size, size)
        lp.topMargin = dp(18)
        wrap.layoutParams = lp

        val pulse = PulseView(this)
        wrap.addView(pulse, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))

        val label = textView("🎤", 34f, WHITE, true)
        label.gravity = Gravity.CENTER
        wrap.addView(label, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))

        wrap.setOnClickListener { toggleLiveVoice() }

        liveButtons.add(wrap)
        livePulses.add(pulse)
        liveLabels.add(label)
        return wrap
    }

    private fun updateLiveUi() {
        try {
            for (i in liveButtons.indices) {
                val on = liveVoiceOn
                liveLabels[i].text = if (on) "⏹" else "🎤"
                liveLabels[i].setTextColor(if (on) WHITE else SOFT)
                if (on) livePulses[i].startPulse() else livePulses[i].stopPulse()
            }
        } catch (_: Exception) {}
    }

    // ================= home =================
    private fun buildHome(): View {
        val scroll = ScrollView(this)
        scroll.setBackgroundColor(BG)
        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        col.gravity = Gravity.CENTER_HORIZONTAL
        col.setPadding(dp(20), dp(24), dp(20), dp(24))
        scroll.addView(col)

        val head = textView("◉  Ruqaiya AI        Mood: "+(try{DevilBrain.moodName(prefs)}catch(_:Exception){"normal"}), 15f, CYAN, true)
        head.gravity = Gravity.CENTER; head.setPadding(0,0,0,dp(6))
        head.background = rounded(CARD, 18, STROKE, 1); col.addView(head,
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        val orbWrap = FrameLayout(this)
        val orbSize = dp(230)
        val lp = LinearLayout.LayoutParams(orbSize, orbSize)
        lp.topMargin = dp(10)
        orbWrap.layoutParams = lp

        val glow = GlowView(this, CYAN, 0xFF12041F.toInt())
        orbWrap.addView(glow, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))

        val letter = textView("R", 64f, WHITE, true)
        letter.gravity = Gravity.CENTER
        orbWrap.addView(letter, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))

        try {
            val anim = ValueAnimator.ofFloat(1f, 1.08f, 1f)
            anim.duration = 2200
            anim.repeatCount = ValueAnimator.INFINITE
            anim.addUpdateListener { a ->
                val v = a.animatedValue as Float
                orbWrap.scaleX = v
                orbWrap.scaleY = v
            }
            anim.start()
        } catch (_: Exception) {}

        orbWrap.setOnClickListener { startVoice() }
        col.addView(orbWrap)

        val greet = textView("Hi boss, ami Ruqaiya", 22f, WHITE, true)
        greet.gravity = Gravity.CENTER
        greet.setPadding(0, dp(20), 0, dp(4))
        col.addView(greet)

        val sub = textView("Rag, oviman, moja sob niye achi", 14f, MUTED)
        sub.gravity = Gravity.CENTER
        sub.setPadding(0, 0, 0, dp(10))
        col.addView(sub)
        val status = textView("Tap to Talk", 13f, CYAN, true)
        status.gravity = Gravity.CENTER
        status.setPadding(0, dp(2), 0, dp(14))
        col.addView(status)

        col.addView(buildLiveVoiceButton())

        val liveHint = textView("Tap koro \u2014 kotha bolo, ami sune uttor dibo.", 12f, MUTED)
        liveHint.gravity = Gravity.CENTER
        liveHint.setPadding(0, dp(6), 0, dp(18))
        col.addView(liveHint)

        val askBar = LinearLayout(this)
        askBar.orientation = LinearLayout.HORIZONTAL
        askBar.gravity = Gravity.CENTER_VERTICAL
        askBar.setPadding(dp(6), dp(4), dp(6), dp(4))
        askBar.background = rounded(CARD, 28, STROKE, 1)
        val ask = EditText(this)
        ask.hint = "✦  Ask me anything..."
        ask.setTextColor(WHITE); ask.setHintTextColor(MUTED); ask.textSize = 15f
        ask.background = null
        askBar.addView(ask, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val send = textView("➤", 18f, WHITE, true)
        send.gravity = Gravity.CENTER
        send.setPadding(dp(16), dp(10), dp(16), dp(10))
        send.background = gradient(22)
        send.setOnClickListener {
            val q = ask.text.toString().trim()
            if (q.isNotEmpty()) { ask.setText(""); showScreen("chat"); handleUserInput(q) }
        }
        askBar.addView(send)
        col.addView(askBar, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val cards = LinearLayout(this)
        cards.orientation = LinearLayout.HORIZONTAL
        cards.setPadding(0, dp(14), 0, dp(18))
        for ((icon, name, sub2) in listOf(
            Triple("💬", "WhatsApp", "whatsapp kholo"),
            Triple("🥺", "Mon kharap", "mon kharap"),
            Triple("🎓", "English", "english shikhao"),
            Triple("🎨", "Theme", "theme blue"))) {
            val card = textView("$icon\n$name\n$sub2", 12f, SOFT, true)
            card.gravity = Gravity.CENTER
            card.setPadding(dp(6), dp(16), dp(6), dp(16))
            card.background = rounded(CARD, 20, STROKE, 1)
            card.setOnClickListener { showScreen("chat"); handleUserInput(sub2) }
            val clp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            clp.leftMargin = dp(4); clp.rightMargin = dp(4)
            cards.addView(card, clp)
        }
        col.addView(cards)

        val chipsTitle = textView("Quick Actions", 13f, MUTED, true)
        chipsTitle.setPadding(0, 0, 0, dp(10))
        col.addView(chipsTitle)

        val chips = LinearLayout(this)
        chips.orientation = LinearLayout.HORIZONTAL
        chips.gravity = Gravity.CENTER
        chips.addView(chip("Torch") { toggleTorch() })
        chips.addView(chip("YouTube") { openApp("youtube") })
        chips.addView(chip("WhatsApp") { openApp("whatsapp") })
        col.addView(chips)

        val chips2 = LinearLayout(this)
        chips2.orientation = LinearLayout.HORIZONTAL
        chips2.gravity = Gravity.CENTER
        chips2.setPadding(0, dp(4), 0, 0)
        chips2.addView(chip("Camera") { openApp("camera") })
        chips2.addView(chip("Time") { addAiMessage("Ekhon " + nowTime() + " baje.") })
        chips2.addView(chip("Battery") { addAiMessage("Battery " + batteryPct() + "% ache.") })
        col.addView(chips2)

        val startBtn = textView("Chat Shuru Koro", 15f, WHITE, true)
        startBtn.gravity = Gravity.CENTER
        startBtn.setPadding(dp(24), dp(14), dp(24), dp(14))
        startBtn.background = gradient(26)
        val blp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        blp.topMargin = dp(26)
        startBtn.layoutParams = blp
        startBtn.setOnClickListener { showScreen("chat") }
        col.addView(startBtn)

        return scroll
    }

    // ================= chat =================
    private fun buildChat(): View {
        val wrap = LinearLayout(this)
        wrap.orientation = LinearLayout.VERTICAL
        wrap.setBackgroundColor(BG)

        val chead = textView("◉  Ruqaiya AI\n     ● Online  •  Mood: "+(try{DevilBrain.moodName(prefs)}catch(_:Exception){"normal"}), 16f, WHITE, true)
        chead.setPadding(dp(16),dp(12),dp(16),dp(12))
        chead.background = rounded(CARD, 1, STROKE, 1)
        wrap.addView(chead, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        chatScroll = ScrollView(this)
        chatList = LinearLayout(this)
        chatList.orientation = LinearLayout.VERTICAL
        chatList.setPadding(dp(6), dp(10), dp(6), dp(10))
        chatScroll.addView(chatList)
        wrap.addView(chatScroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        typingRow = LinearLayout(this)
        typingRow.orientation = LinearLayout.HORIZONTAL
        typingRow.gravity = Gravity.CENTER_VERTICAL
        typingRow.setPadding(dp(18), dp(6), dp(18), dp(6))
        typingRow.visibility = View.GONE
        val tLabel = textView("Ruqaiya likhche", 12f, MUTED)
        typingRow.addView(tLabel)
        for (i in 0 until 3) {
            val d = View(this)
            d.background = rounded(CYAN, 4)
            val dlp = LinearLayout.LayoutParams(dp(6), dp(6))
            dlp.leftMargin = dp(4)
            d.layoutParams = dlp
            typingRow.addView(d)
            try {
                val a = ValueAnimator.ofFloat(0.25f, 1f, 0.25f)
                a.duration = 900
                a.startDelay = (i * 180).toLong()
                a.repeatCount = ValueAnimator.INFINITE
                a.addUpdateListener { an -> d.alpha = an.animatedValue as Float }
                a.start()
            } catch (_: Exception) {}
        }
        wrap.addView(typingRow)

        // live voice strip above input
        val liveStrip = LinearLayout(this)
        liveStrip.orientation = LinearLayout.HORIZONTAL
        liveStrip.gravity = Gravity.CENTER_VERTICAL
        liveStrip.setPadding(dp(14), dp(4), dp(14), dp(4))
        val liveBtn = buildLiveVoiceButton()
        val smallLp = LinearLayout.LayoutParams(dp(64), dp(64))
        liveBtn.layoutParams = smallLp
        liveStrip.addView(liveBtn)
        val liveText = textView("Live Voice \u2014 tap koro, kotha bolo", 12f, MUTED)
        liveText.setPadding(dp(12), 0, 0, 0)
        liveStrip.addView(liveText)
        wrap.addView(liveStrip)

        val bar = LinearLayout(this)
        bar.orientation = LinearLayout.HORIZONTAL
        bar.gravity = Gravity.CENTER_VERTICAL
        bar.setPadding(dp(12), dp(8), dp(12), dp(12))
        bar.setBackgroundColor(BG)

        inputField = EditText(this)
        inputField.hint = "Message Ruqaiya..."
        inputField.setTextColor(WHITE)
        inputField.setHintTextColor(MUTED)
        inputField.textSize = 15f
        inputField.setSingleLine(false)
        inputField.maxLines = 4
        inputField.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        inputField.background = rounded(CARD, 24, STROKE, 1)
        inputField.setPadding(dp(16), dp(10), dp(16), dp(10))
        inputField.imeOptions = EditorInfo.IME_ACTION_SEND
        inputField.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) { sendCurrent(); true } else false
        }
        bar.addView(inputField, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))

        val mic = textView("\uD83C\uDFA4", 20f, SOFT)
        mic.gravity = Gravity.CENTER
        mic.setPadding(dp(10), dp(6), dp(10), dp(6))
        mic.setOnClickListener { startVoice() }
        bar.addView(mic)

        val send = textView("\u27A4", 20f, WHITE, true)
        send.gravity = Gravity.CENTER
        send.setPadding(dp(14), dp(8), dp(14), dp(8))
        send.background = gradient(24)
        val slp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        slp.leftMargin = dp(6)
        send.layoutParams = slp
        send.setOnClickListener { sendCurrent() }
        bar.addView(send)

        wrap.addView(bar)

        renderAllMessages()
        return wrap
    }

    private fun sendCurrent() {
        try {
            val t = inputField.text.toString().trim()
            if (t.isEmpty()) return
            inputField.setText("")
            handleUserInput(t)
        } catch (e: Exception) {
            toast("Send error: " + (e.message ?: ""))
        }
    }

    private fun renderAllMessages() {
        try {
            chatList.removeAllViews()
            for (m in messages) addBubble(m.role, m.text)
            scrollChatToBottom()
        } catch (_: Exception) {}
    }

    private fun addBubble(role: String, text: String) {
        val isUser = role == "user"
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        row.setPadding(dp(10), dp(4), dp(10), dp(4))
        row.gravity = if (isUser) Gravity.END else Gravity.START

        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL

        val who = textView(if (isUser) "Boss" else "◉ Ruqaiya", 11f, CYAN, true)
        who.setPadding(dp(6),0,dp(6),dp(2)); col.addView(who)
        val bubble = TextView(this)
        bubble.text = text
        bubble.setTextColor(if (isUser) WHITE else SOFT)
        bubble.textSize = 15f
        bubble.setLineSpacing(dp(2).toFloat(), 1f)
        bubble.setPadding(dp(14), dp(10), dp(14), dp(10))
        bubble.background = if (isUser) gradient(18) else rounded(CARD, 18, CYAN, 1)
        bubble.maxWidth = (resources.displayMetrics.widthPixels * 0.78f).toInt()
        col.addView(bubble)

        if (!isUser) {
            val actions = LinearLayout(this)
            actions.orientation = LinearLayout.HORIZONTAL
            actions.setPadding(dp(4), dp(4), 0, 0)
            actions.addView(smallBtn("Copy") { copyText(text) })
            actions.addView(smallBtn("Regenerate") { regenerate(text) })
            actions.addView(smallBtn("Speak") { speak(text) })
            col.addView(actions)
        }

        row.addView(col)
        chatList.addView(row)
        scrollChatToBottom()
    }

    private fun scrollChatToBottom() {
        ui.post { try { chatScroll.fullScroll(View.FOCUS_DOWN) } catch (_: Exception) {} }
    }

    private fun addUserMessage(t: String) {
        messages.add(Msg("user", t))
        addBubble("user", t)
        saveHistory()
    }

    private fun addAiMessage(t: String) {
        messages.add(Msg("assistant", t))
        addBubble("assistant", t)
        saveHistory()
    }

    private fun showTyping(show: Boolean) {
        ui.post { try { typingRow.visibility = if (show) View.VISIBLE else View.GONE } catch (_: Exception) {} }
    }

    // ================= history =================
    private fun buildHistory(): View {
        val scroll = ScrollView(this)
        scroll.setBackgroundColor(BG)
        scroll.addView(buildHistoryInner())
        return scroll
    }

    private fun buildHistoryInner(): View {
        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        col.setPadding(dp(18), dp(18), dp(18), dp(18))
        col.addView(textView("History", 22f, WHITE, true))
        if (messages.isEmpty()) {
            col.addView(textView("Ekhono kono kotha nai. Chat e giye shuru koro.", 14f, MUTED))
        } else {
            for (m in messages) {
                val who = if (m.role == "user") "Tumi" else "Ruqaiya"
                val card = LinearLayout(this)
                card.orientation = LinearLayout.VERTICAL
                card.setPadding(dp(14), dp(12), dp(14), dp(12))
                card.background = rounded(CARD, 16, STROKE, 1)
                val lp = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                lp.bottomMargin = dp(8)
                card.layoutParams = lp
                card.addView(textView(who, 12f, if (m.role == "user") PINK else CYAN, true))
                val body = textView(m.text, 14f, SOFT)
                body.setPadding(0, dp(4), 0, 0)
                card.addView(body)
                col.addView(card)
            }
        }
        return col
    }

    // ================= settings =================
    private fun buildSettings(): View {
        val scroll = ScrollView(this)
        scroll.setBackgroundColor(BG)
        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        col.setPadding(dp(18), dp(18), dp(18), dp(28))
        scroll.addView(col)

        col.addView(textView("Settings", 22f, WHITE, true))

        col.addView(label("API Key"))
        apiKeyField = field(prefs.getString("api_key", "") ?: "", true)
        col.addView(apiKeyField, matchWidth())

        col.addView(label("Base URL"))
        baseUrlField = field(prefs.getString("base_url", DEFAULT_BASE) ?: DEFAULT_BASE, false)
        col.addView(baseUrlField, matchWidth())

        col.addView(label("Model (auto-detected)"))
        modelSpinner = Spinner(this)
        modelSpinner.background = rounded(CARD, 14, STROKE, 1)
        modelSpinner.setPadding(dp(6), dp(2), dp(6), dp(2))
        val saved = prefs.getString("model", DEFAULT_MODEL) ?: DEFAULT_MODEL
        modelList.clear()
        modelList.add(saved)
        for (m in FALLBACK_CHAIN) if (!modelList.contains(m)) modelList.add(m)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, modelList)
        modelAdapter = adapter
        modelSpinner.adapter = adapter
        modelSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                try {
                    val m = modelList[position]
                    prefs.edit().putString("model", m).apply()
                    modelSubtitle.text = m
                } catch (_: Exception) {}
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        col.addView(modelSpinner, matchWidth())

        val refreshBtn = actionButton("Model List Refresh Koro", CYAN) { fetchModels() }
        col.addView(refreshBtn)

        val testBtn = actionButton("Key Test Koro", PURPLE) { testKey() }
        col.addView(testBtn)

        testResultView = textView("", 12f, MUTED)
        testResultView.setPadding(dp(4), dp(8), dp(4), 0)
        col.addView(testResultView)

        val save = textView("Save", 15f, WHITE, true)
        save.gravity = Gravity.CENTER
        save.setPadding(dp(20), dp(12), dp(20), dp(12))
        save.background = gradient(22)
        val slp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        slp.topMargin = dp(14)
        save.layoutParams = slp
        save.setOnClickListener { saveSettings() }
        col.addView(save)

        col.addView(sectionTitle("Phone Control"))

        col.addView(toggleRow("Phone Control", "phone_control"))
        col.addView(toggleRow("Voice Reply Auto", "voice_auto"))
        col.addView(toggleRow("Torch Shortcut", "torch_shortcut"))

        col.addView(sectionTitle("Hey Ruqaiya (Wake Word)"))
        col.addView(textView("App bondho thakleo 'Hey Ruqaiya' bolle jege uthbe. Age niche 3 ta permission ON koro, tarpor toggle dao. Wake word engine porer update e asche.", 12f, MUTED))
        col.addView(actionButton("Voice Model Download Koro (40MB)", PURPLE) { downloadWakeModel() })
        col.addView(toggleRow("Hey Ruqaiya On", "hey_ruqaiya"))
        col.addView(actionButton("1. Overlay Permission Dao", CYAN) {
            try {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            } catch (e: Exception) { toast("Overlay settings khulte parlam na.") }
        })
        col.addView(actionButton("2. Battery Unrestricted Koro", CYAN) {
            try {
                startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:$packageName")))
            } catch (e: Exception) {
                try { startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }
                catch (_: Exception) { toast("Battery settings khulte parlam na.") }
            }
        })
        col.addView(actionButton("3. Mic Permission Dao", CYAN) {
            requestPerm(Manifest.permission.RECORD_AUDIO)
        })

        col.addView(sectionTitle("System Access"))

        col.addView(actionButton("Accessibility On Koro", CYAN) {
            try {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                toast("Ruqaiya AI Control khuje ON koro.")
            } catch (e: Exception) { toast("Settings khulte parlam na.") }
        })

        col.addView(actionButton("Overlay Permission", CYAN) {
            try {
                val i = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
                startActivity(i)
            } catch (e: Exception) {
                try { startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)) }
                catch (_: Exception) { toast("Overlay settings khulte parlam na.") }
            }
        })

        col.addView(actionButton("Battery Optimization Off Koro", CYAN) {
            try {
                startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            } catch (e: Exception) { toast("Battery settings khulte parlam na.") }
        })

        col.addView(actionButton("Notification Permission", CYAN) {
            requestPerm(Manifest.permission.POST_NOTIFICATIONS)
        })

        col.addView(sectionTitle("Permissions"))

        permContainer = LinearLayout(this)
        permContainer.orientation = LinearLayout.VERTICAL
        col.addView(permContainer, matchWidth())
        buildPermissionRows()
        refreshPermissions()

        val note = textView(
            "Note: Accessibility service nijei enable hoy na \u2014 tumi manually ON koro. " +
            "Eta password, OTP ba banking screen pore na, payment/send button e tap kore na. " +
            "Kono permission app khola matroi chawa hoy na \u2014 jei feature use korbe, tokhon chawa hobe.",
            12f, MUTED)
        note.setPadding(0, dp(14), 0, 0)
        col.addView(note)

        return scroll
    }

    private fun buildPermissionRows() {
        try {
            permContainer.removeAllViews()
            permRows.clear()
            for (item in permItems) {
                val row = LinearLayout(this)
                row.orientation = LinearLayout.HORIZONTAL
                row.gravity = Gravity.CENTER_VERTICAL
                row.setPadding(dp(14), dp(10), dp(14), dp(10))
                row.background = rounded(CARD, 14, STROKE, 1)
                val lp = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                lp.topMargin = dp(6)
                row.layoutParams = lp

                val name = textView(item.label, 13f, SOFT)
                row.addView(name, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))

                val status = textView("", 11f, MUTED, true)
                status.setPadding(0, 0, dp(10), 0)
                row.addView(status)
                permRows.add(item.perm to status)

                val btn = textView("ON", 11f, CYAN, true)
                btn.setPadding(dp(10), dp(4), dp(10), dp(4))
                btn.background = rounded(CARD, 12, CYAN, 1)
                btn.setOnClickListener {
                    try {
                        if (item.runtime) requestPerm(item.perm)
                        else openAppSettings()
                    } catch (_: Exception) {}
                }
                row.addView(btn)

                permContainer.addView(row)
            }
        } catch (_: Exception) {}
    }

    private fun refreshPermissions() {
        try {
            for ((perm, tv) in permRows) {
                val granted = try {
                    checkSelfPermission(perm) == PackageManager.PERMISSION_GRANTED
                } catch (_: Exception) { false }
                tv.text = if (granted) "Granted" else "Not granted"
                tv.setTextColor(if (granted) GREEN else RED)
            }
        } catch (_: Exception) {}
    }

    private fun requestPerm(perm: String) {
        try {
            if (checkSelfPermission(perm) == PackageManager.PERMISSION_GRANTED) {
                toast("Already granted.")
                refreshPermissions()
                return
            }
            permissionDialogOpen = true
            requestPermissions(arrayOf(perm), 3000)
        } catch (e: Exception) {
            permissionDialogOpen = false
            toast("Permission chawa gelo na: " + (e.message ?: ""))
        }
    }


    private fun findContactNumber(person: String): String? {
        if (checkSelfPermission(Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) return null
        val cur = contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            arrayOf(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME, ContactsContract.CommonDataKinds.Phone.NUMBER),
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " LIKE ?",
            arrayOf("%" + person + "%"), null) ?: return null
        var best: String? = null
        cur.use {
            while (it.moveToNext()) {
                val name = it.getString(0) ?: continue
                var num = (it.getString(1) ?: continue).filter { c -> c.isDigit() }
                if (num.startsWith("0")) num = num.drop(1)
                if (num.length == 10) num = "91" + num
                if (name.equals(person, true)) return num
                if (best == null) best = num
            }
        }
        return best
    }

    private fun openAppSettings() {
        try {
            val i = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))
            startActivity(i)
        } catch (_: Exception) { toast("App settings khulte parlam na.") }
    }

    private fun matchWidth(): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

    private fun label(t: String): TextView {
        val tv = textView(t, 12f, MUTED, true)
        tv.setPadding(0, dp(14), 0, dp(6))
        return tv
    }

    private fun sectionTitle(t: String): TextView {
        val tv = textView(t, 15f, WHITE, true)
        tv.setPadding(0, dp(24), 0, dp(8))
        return tv
    }

    private fun field(value: String, password: Boolean): EditText {
        val e = EditText(this)
        e.setText(value)
        e.setTextColor(WHITE)
        e.textSize = 14f
        e.setSingleLine(true)
        e.background = rounded(CARD, 14, STROKE, 1)
        e.setPadding(dp(14), dp(10), dp(14), dp(10))
        if (password) {
            e.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        } else {
            e.inputType = InputType.TYPE_CLASS_TEXT
        }
        return e
    }

    private fun toggleRow(title: String, key: String): View {
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER_VERTICAL
        row.setPadding(dp(14), dp(12), dp(14), dp(12))
        row.background = rounded(CARD, 14, STROKE, 1)
        val lp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lp.topMargin = dp(8)
        row.layoutParams = lp

        val name = textView(title, 14f, SOFT)
        row.addView(name, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))

        val state = textView("", 12f, MUTED, true)
        fun refresh() {
            val on = prefs.getBoolean(key, false)
            state.text = if (on) "ON" else "OFF"
            state.setTextColor(if (on) CYAN else MUTED)
        }
        refresh()
        row.addView(state)

        row.setOnClickListener {
            try {
                val now = !prefs.getBoolean(key, false)
                prefs.edit().putBoolean(key, now).apply()
                refresh()
                if (key == "torch_shortcut" && now) toast("Torch shortcut ON")
                if (key == "hey_ruqaiya") {
                    if (now) {
                        val dir = java.io.File(filesDir, "vosk-model-small-en-us-0.15")
                        if (!dir.exists()) toast("Age Voice Model Download koro boss!")
                        else {
                            try { startForegroundService(Intent(this, WakeService::class.java)) }
                            catch (_: Exception) { startService(Intent(this, WakeService::class.java)) }
                            toast("Hey Ruqaiya ON. Ekhon bolo: Hey Ruqaiya")
                        }
                    } else {
                        stopService(Intent(this, WakeService::class.java))
                        toast("Hey Ruqaiya OFF")
                    }
                }
            } catch (_: Exception) {}
        }
        return row
    }

    private fun saveSettings() {
        try {
            val key = cleanKey(apiKeyField.text.toString())
            val base = baseUrlField.text.toString().trim().ifEmpty { DEFAULT_BASE }
            val model = try {
                modelList[modelSpinner.selectedItemPosition]
            } catch (_: Exception) {
                prefs.getString("model", DEFAULT_MODEL) ?: DEFAULT_MODEL
            }
            prefs.edit()
                .putString("api_key", key)
                .putString("base_url", base)
                .putString("model", model)
                .apply()
            modelSubtitle.text = model
            toast("Saved. Model: $model")
            if (key.isNotEmpty()) fetchModels()
        } catch (e: Exception) {
            toast("Save error: " + (e.message ?: ""))
        }
    }

    private fun cleanKey(raw: String): String {
        var k = raw.trim()
        if (k.length >= 2 && ((k.startsWith("\"") && k.endsWith("\"")) ||
                    (k.startsWith("'") && k.endsWith("'")))) {
            k = k.substring(1, k.length - 1)
        }
        k = k.replace("\n", "").replace("\r", "").replace(" ", "").replace("\t", "")
        return k.trim()
    }

    // ================= model auto-detect =================
    private fun modelsRootUrl(base: String): String {
        var root = base.trim().trimEnd('/')
        if (root.endsWith("/openai")) root = root.substring(0, root.length - 7)
        if (root.isEmpty()) root = "https://generativelanguage.googleapis.com/v1beta"
        return root
    }

    private fun fetchModels() {
        val key = cleanKey(apiKeyField.text.toString())
        if (key.isEmpty()) {
            setTestResult("API key age dao, tarpor refresh koro.", RED)
            return
        }
        val base = baseUrlField.text.toString().trim().ifEmpty { DEFAULT_BASE }
        setTestResult("Model list ana hocche...", MUTED)
        Thread {
            var found = ArrayList<String>()
            var err = ""
            try {
                val url = URL(modelsRootUrl(base) + "/models?key=" + Uri.encode(key))
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "GET"
                conn.connectTimeout = 20000
                conn.readTimeout = 30000
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val text = stream?.bufferedReader()?.use { it.readText() } ?: ""
                if (code in 200..299) {
                    val obj = JSONObject(text)
                    val arr = obj.optJSONArray("models")
                    if (arr != null) {
                        for (i in 0 until arr.length()) {
                            val m = arr.optJSONObject(i) ?: continue
                            val rawName = m.optString("name", "")
                            val name = if (rawName.startsWith("models/")) rawName.substring(7) else rawName
                            if (name.isEmpty()) continue
                            val lower = name.lowercase(Locale.ROOT)
                            if (!lower.contains("gemini") && !lower.contains("gemma")) continue
                            val methods = m.optJSONArray("supportedGenerationMethods")
                            var supports = false
                            if (methods != null) {
                                for (j in 0 until methods.length()) {
                                    if (methods.optString(j) == "generateContent") { supports = true; break }
                                }
                            }
                            if (supports) found.add(name)
                        }
                    }
                } else {
                    err = "HTTP $code: " + text.take(200)
                }
                conn.disconnect()
            } catch (e: Exception) {
                err = "Network error: " + (e.message ?: e.toString())
            }

            val sorted = sortModelsNewestFirst(found)
            ui.post {
                if (sorted.isEmpty()) {
                    setTestResult(
                        if (err.isEmpty()) "Kono model pawa gelo na. Key ta thik ache?" else err,
                        RED)
                } else {
                    applyModelList(sorted)
                    setTestResult(sorted.size.toString() + " ta model pawa gese. Dropdown theke bacho.", GREEN)
                }
            }
        }.start()
    }

    private fun sortModelsNewestFirst(list: ArrayList<String>): ArrayList<String> {
        val out = ArrayList<String>()
        for (m in list) if (!out.contains(m)) out.add(m)
        try {
            out.sortWith(Comparator { a, b ->
                val va = versionScore(a)
                val vb = versionScore(b)
                if (va != vb) vb.compareTo(va) else b.compareTo(a)
            })
        } catch (_: Exception) {}
        return out
    }

    private fun versionScore(name: String): Float {
        return try {
            val sb = StringBuilder()
            var started = false
            for (c in name) {
                if (c.isDigit() || (c == '.' && started)) { sb.append(c); started = true }
                else if (started) break
            }
            if (sb.isEmpty()) 0f else sb.toString().trimEnd('.').toFloatOrNull() ?: 0f
        } catch (_: Exception) { 0f }
    }

    private fun applyModelList(list: ArrayList<String>) {
        try {
            val current = prefs.getString("model", DEFAULT_MODEL) ?: DEFAULT_MODEL
            modelList.clear()
            modelList.addAll(list)
            if (!modelList.contains(current)) modelList.add(0, current)
            modelAdapter?.notifyDataSetChanged()
            val idx = modelList.indexOf(current)
            if (idx >= 0) modelSpinner.setSelection(idx)
        } catch (_: Exception) {}
    }

    private fun setTestResult(msg: String, color: Int) {
        ui.post {
            try {
                testResultView.text = msg
                testResultView.setTextColor(color)
            } catch (_: Exception) {}
        }
    }

    private fun testKey() {
        val key = cleanKey(apiKeyField.text.toString())
        if (key.isEmpty()) {
            setTestResult("API key khali. Age key paste koro.", RED)
            return
        }
        val base = baseUrlField.text.toString().trim().ifEmpty { DEFAULT_BASE }
        val model = try { modelList[modelSpinner.selectedItemPosition] }
        catch (_: Exception) { DEFAULT_MODEL }
        setTestResult("Test hocche ($model)...", MUTED)
        Thread {
            val r = callApi(base, key, model, "hi", false)
            ui.post {
                if (r.ok) {
                    setTestResult("Connected! Model: $model\nReply: " + r.text.take(80), GREEN)
                } else {
                    setTestResult("Fail (HTTP " + r.code + "): " + r.text.take(220), RED)
                }
            }
        }.start()
    }

    // ================= navigation =================
    private fun buildNav(): LinearLayout {
        val nav = LinearLayout(this)
        nav.orientation = LinearLayout.HORIZONTAL
        nav.setBackgroundColor(CARD)
        nav.setPadding(dp(6), dp(8), dp(6), dp(10))

        val items = listOf("home" to "⌂\nHome", "chat" to "💬\nChat", "voice" to "◉", "history" to "✦\nDiscover", "settings" to "⚙\nSettings")
        for ((id, label) in items) {
            val tv = textView(label, if (id == "voice") 34f else 12f, if (id == "voice") CYAN else MUTED, true)
            tv.gravity = Gravity.CENTER
            tv.setPadding(0, dp(8), 0, dp(8))
            tv.tag = id
            tv.setOnClickListener { if (id == "voice") toggleLiveVoice() else showScreen(id) }
            nav.addView(tv, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        }
        return nav
    }

    private fun showScreen(id: String) {
        try {
            currentScreen = id
            homeView.visibility = if (id == "home") View.VISIBLE else View.GONE
            chatView.visibility = if (id == "chat") View.VISIBLE else View.GONE
            historyView.visibility = if (id == "history") View.VISIBLE else View.GONE
            settingsView.visibility = if (id == "settings") View.VISIBLE else View.GONE
            for (i in 0 until navBar.childCount) {
                val v = navBar.getChildAt(i) as TextView
                val active = v.tag == id
                v.setTextColor(if (active) CYAN else MUTED)
                v.background = if (active) rounded(CARD, 14) else null
            }
            if (id == "history") {
                val parent = historyView as ScrollView
                parent.removeAllViews()
                parent.addView(buildHistoryInner())
            }
            if (id == "settings") refreshPermissions()
        } catch (e: Exception) {
            toast("Nav error")
        }
    }

    // ================= input handling =================
    private fun handleUserInput(raw: String) {
        val t = raw.trim()
        if (t.isEmpty()) return
        addUserMessage(t)
        try {
            val local = runLocalCommand(t)
            if (local != null) {
                addAiMessage(local)
                if (prefs.getBoolean("voice_auto", false)) speak(local)
            } else {
                val brain = DevilBrain.themeReply(prefs, t) ?: DevilBrain.moodReply(prefs, t) ?: DevilBrain.emotion(prefs, t) ?: DevilBrain.immediate(prefs, t)
                if (brain != null) addAiMessage(brain)
                else sendToApi(DevilBrain.context(prefs, t))
            }
        } catch (e: Exception) {
            addAiMessage("Kichu ekta problem holo: " + (e.message ?: "unknown"))
        }
    }

    /** Returns the reply text when the input was a local phone command, else null. */
    private fun runLocalCommand(raw: String): String? {
        var lower = raw.lowercase(Locale.ROOT)
        lower = Brain.normalize(lower)
        Memory.handle(prefs, raw, lower)?.let { return it }
        val bnMap = mapOf(
            "ওপেন" to "open", "খোলো" to "kholo", "খুলো" to "kholo", "খোল" to "kholo",
            "চালু" to "open", "ওপেন" to "open", "খোলো" to "kholo", "খুলো" to "kholo", "হোয়াটসঅ্যাপ" to "whatsapp", "হোয়াটস অ্যাপ" to "whatsapp",
            "ইউটিউব" to "youtube", "ক্যামেরা" to "camera", "ক্রোম" to "chrome",
            "সেটিংস" to "settings", "টর্চ" to "torch", "জ্বালাও" to "on", "জালাও" to "on",
            "বন্ধ" to "off", "নিভাও" to "off", "ব্যাটারি" to "battery",
            "কয়টা বাজে" to "koyta baje", "সময়" to "time koto", "কল করো" to "call koro",
            "ব্যাক" to "back", "হোম" to "home", "নিচে" to "niche scroll", "উপরে" to "upore scroll"
        )
        for ((bn, en) in bnMap) lower = lower.replace(bn, en)
        lower = lower.replace("you tube", "youtube").replace("whats app", "whatsapp")
            .replace("khule de", "kholo").replace("khule dao", "kholo")
            .replace("khule", "kholo").replace("khul", "kholo")
            .replace("chalu koro", "open").replace("start koro", "open")
            .replace("chalao", "open").replace("?", "").trim()
        return try {
            when {
                lower == "torch on" || lower == "torch jalo" || lower == "torch on koro" -> {
                    setTorch(true); "Torch on kore dilam."
                }
                lower == "torch off" || lower == "torch nibo" || lower == "torch off koro" -> {
                    setTorch(false); "Torch off kore dilam."
                }
                lower.contains("youtube") && (lower.contains("kholo") || lower.contains("open")) -> {
                    openApp("youtube"); "YouTube kholchi."
                }
                lower.contains("whatsapp") && (lower.contains("kholo") || lower.contains("open")) && !lower.contains("send") && !lower.contains("tap") && !lower.contains("bolo") && !lower.contains("message") && !lower.contains("pathao") -> {
                    openApp("whatsapp"); "WhatsApp kholchi."
                }
                lower.contains("camera") && (lower.contains("kholo") || lower.contains("open")) -> {
                    openApp("camera"); "Camera kholchi."
                }
                lower.contains("chrome") && (lower.contains("kholo") || lower.contains("open")) -> {
                    openApp("chrome"); "Chrome kholchi."
                }
                lower.contains("settings") && (lower.contains("kholo") || lower.contains("open")) -> {
                    openApp("settings"); "Settings kholchi."
                }
                lower.contains("time koto") || lower.contains("koyta baje") -> {
                    "Ekhon " + nowTime() + " baje."
                }
                lower.contains("battery koto") || lower.contains("battery") -> {
                    "Battery " + batteryPct() + "% ache."
                }
                lower.contains("call koro") || lower.contains("phone koro") -> {
                    openDialer(); "Dialer khulche \u2014 number ta tumi chapo."
                }
                lower.contains("sms pathao") || lower.contains("message pathao") -> {
                    openSms(); "SMS app khulche \u2014 pathanor age tumi confirm koro."
                }
                lower.contains("location kothay") || lower.contains("ami kothay") -> {
                    lastLocationText()
                }
                lower.contains("ki korcho") || lower.contains("ki koro") ||
                lower.contains("কি করছ") -> "Boss, ami tomar kotha shunar jonnoi bose achi. Bolo, ki korte hobe?"
                lower.contains("kemon acho") || lower.contains("কেমন আছ") ->
                    "Ami valo achi boss. Tumi kemon acho?"
                lower.contains("tumi ke") || lower.contains("tomar nam ki") ->
                    "Ami Ruqaiya, tomar voice assistant boss."
                lower == "scroll down" || lower == "niche scroll" -> doAccessibility("scroll_down")
                lower == "scroll up" || lower == "upore scroll" -> doAccessibility("scroll_up")
                lower == "back" -> doAccessibility("back")
                lower == "home" -> doAccessibility("home")
                lower == "recent" || lower == "recent apps" -> doAccessibility("recent")
                // C3 CALL: maa ke call koro / call My Mom
                (lower.contains("call") || lower.contains("phone koro") || lower.contains("call koro") || lower.contains("call dao")) && !lower.contains("whatsapp") -> {
                    val pats = listOf(
                        Regex("(.+?)\\s+ke\\s+(?:call|phone)\\s*(?:koro|dao|lagao)?"),
                        Regex("call\\s+(.+)"),
                        Regex("(.+?)\\s+(?:call|phone)\\s+(?:koro|dao|lagao)"))
                    val found = pats.firstNotNullOfOrNull { it.find(lower) }
                    if (found == null) return "Boss kar ke call korbo bujhlam na. Bolo: My Mom ke call koro"
                    val person = found.groupValues[1].trim().removePrefix("please ").trim()
                    val number = findContactNumber(person)
                    if (number == null) "Boss " + person + " ke contact e pelam na, call lagate parlam na."
                    else if (checkSelfPermission(Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
                        startActivity(Intent(Intent.ACTION_CALL, Uri.parse("tel:+" + number)))
                        person + " ke call lagalam boss."
                    } else {
                        startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:+" + number)))
                        "Call permission nai boss, dialer e number bosiye dilam: " + person
                    }
                }
                // PLANNER: whatsapp e maa ke bolo ami aschi
                lower.contains("whatsapp") && (lower.contains("bolo") || lower.contains("send") || lower.contains("message") || lower.contains("pathao")) -> {
                    val pats = listOf(
                        Regex("(?:whatsapp e\\s+)?(.+?)\\s+ke\\s+(?:bolo|message dao|likhe dao|pathao)\\s+(.+)"),
                        Regex("tap\\s+(.+?)\\s+send\\s+(.+?)(?:\\s+message)?\$"),
                        Regex("send\\s+(.+?)\\s+to\\s+(.+)"),
                        Regex("(.+?)\\s+ke\\s+message\\s+(.+)"))
                    val found = pats.firstNotNullOfOrNull { it.find(lower) }
                    if (found == null) return "Boss kar ke ki pathabo bujhlam na. Bolo: whatsapp e maa ke bolo ami aschi"
                    val swap = lower.indexOf("send") in 0 until lower.indexOf(" to ")
                    val m = found
                    val person = (if (swap) m.groupValues[2] else m.groupValues[1]).trim()
                    var msg = (if (swap) m.groupValues[1] else m.groupValues[2]).trim()
                    val doSend = msg.contains("pathiye dao") || msg.contains("send koro") || lower.contains(" tap ")
                    msg = msg.replace("pathiye dao","").replace("send koro","").trim()
                    val svc = ControlService.instance
                    if (svc == null) "Accessibility off ache boss, plan cholbe na."
                    else {
                        Thread {
                            val number = findContactNumber(person)
                            if (number != null) {
                                ui.post {
                                    val i = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/" + number + "?text=" + Uri.encode(msg)))
                                    i.setPackage("com.whatsapp"); startActivity(i)
                                }
                                Thread.sleep(3200)
                                val scr = svc.screenText().lowercase()
                                val first = person.split(" ")[0].lowercase()
                                if (!scr.contains(first) && !scr.contains(number.takeLast(5))) {
                                    ui.post { speak("Chat khulse boss kintu naam milche na, send korlam na.") }; return@Thread
                                }
                                if (doSend) {
                                    val sent = svc.tapText("Send") || svc.tapText("send")
                                    ui.post { speak(if (sent) person + " ke pathiye dilam boss: " + msg else "Likha ache boss, Send button khuje pelam na.") }
                                } else ui.post { speak(person + " er chat e likhe dilam boss: " + msg + ". Send chap dao.") }
                                return@Thread
                            }
                            ui.post { openApp("whatsapp") }
                            Thread.sleep(2800)
                            var ok = svc.tapText(person)
                            if (!ok) { Thread.sleep(1500); ok = svc.tapText(person) }
                            if (!ok) { ui.post { speak(person + " ke contact eo pelam na, WhatsApp eo pelam na boss.") }; return@Thread }
                            Thread.sleep(1600)
                            if (!svc.typeText(msg)) { ui.post { speak("Chat khulse kintu likhte parlam na boss.") }; return@Thread }
                            if (doSend) {
                                Thread.sleep(900)
                                val sent = svc.tapText("Send") || svc.tapText("send")
                                ui.post { speak(if (sent) person + " ke pathiye dilam boss: " + msg else "Likhechi boss, Send button khuje pelam na.") }
                            } else ui.post { speak(person + " ke likhe dilam boss: " + msg + ". Send chap dao.") }
                        }.start()
                        "Plan sajalam boss: WhatsApp khulbo, " + person + " ke tap, likhbo: " + msg
                    }
                }
                lower.contains("screen e ki") || lower.contains("screen poro") -> {
                    val svc = ControlService.instance
                    if (svc == null) "Accessibility off ache boss."
                    else {
                        Thread {
                            Thread.sleep(1300)
                            val txt = svc.screenText().take(300)
                            ui.post { speak("Screen e ache: " + txt) }
                        }.start()
                        "Screen porchhi boss..."
                    }
                }
                lower.contains("likho") || lower.contains("লিখো") || lower.contains("লেখো") -> {
                    val svc = ControlService.instance
                    val text = lower.replace("লিখো","likho").replace("লেখো","likho").substringAfter("likho").trim()
                    if (svc == null) "Accessibility off ache boss."
                    else if (text.isEmpty()) "Ki likhbo bolo boss."
                    else {
                        Thread { Thread.sleep(1300); svc.typeText(text) }.start()
                        "Likhe dicchi: " + text
                    }
                }
                lower.contains("chap de") || lower.contains("click") ||
                lower.contains("tap koro") || lower.contains("ক্লিক") ||
                lower.contains("চাপ দে") || lower.contains("চাপ দাও") -> {
                    val svc = ControlService.instance
                    val target = lower.replace("সার্চ","search").replace("ফলো","follow")
                        .replace("হোম","home").replace("ব্যাক","back").replace("লাইক","like")
                        .replace("ক্লিক করো","").replace("ক্লিক","").replace("চাপ দে","").replace("চাপ দাও","")
                        .replace("chap de", "").replace("click koro", "")
                        .replace("click", "").replace("tap koro", "")
                        .replace(" te", "").replace(" e", "").trim()
                    if (svc == null) "Accessibility off ache boss."
                    else if (target.isEmpty()) "Kothay chap dibo bolo boss."
                    else {
                        Thread {
                            Thread.sleep(1300)
                            val okTap = svc.tapText(target)
                            ui.post { speak(if (okTap) target + " e chap dilam boss."
                                else target + " khuje pelam na boss.") }
                        }.start()
                        target + " e chap dicchi boss..."
                    }
                }
                else -> tryOpenNamedApp(lower)
            }
        } catch (e: Exception) {
            "Command e problem: " + (e.message ?: "unknown")
        }
    }

    private fun doAccessibility(cmd: String): String {
        val svc = ControlService.instance
        if (svc == null) {
            return "Accessibility off ache. Settings e giye 'Accessibility On Koro' chapo, tarpor ON koro."
        }
        val ok = svc.doAction(cmd)
        return if (ok) "Hoye gese." else "Ei action ta ekhon kaj korlo na."
    }

    // ================= API =================
    private fun callApi(base: String, key: String, model: String, userText: String, includeHistory: Boolean): ApiResult {
        return try {
            val root = base.trimEnd('/')
            val url = URL("$root/chat/completions")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.connectTimeout = 30000
            conn.readTimeout = 60000
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            conn.setRequestProperty("Authorization", "Bearer $key")

            val body = JSONObject()
            body.put("model", model)
            val arr = JSONArray()
            arr.put(JSONObject().put("role", "system").put("content", SYSTEM_PROMPT))
            if (includeHistory) {
                for (m in messages) {
                    arr.put(JSONObject().put("role", m.role).put("content", m.text))
                }
            } else {
                arr.put(JSONObject().put("role", "user").put("content", userText))
            }
            body.put("messages", arr)
            body.put("temperature", 0.8)

            val os = conn.outputStream
            os.write(body.toString().toByteArray(Charsets.UTF_8))
            os.flush()
            os.close()

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() } ?: ""
            conn.disconnect()

            if (code in 200..299) {
                val obj = JSONObject(text)
                val choices = obj.optJSONArray("choices")
                if (choices != null && choices.length() > 0) {
                    val msg = choices.getJSONObject(0).optJSONObject("message")
                    val content = msg?.optString("content", "") ?: ""
                    ApiResult(true, code, if (content.isBlank()) "(khali reply elo)" else content)
                } else {
                    ApiResult(false, code, "Reply parse korte parlam na. Response: " + text.take(300))
                }
            } else {
                ApiResult(false, code, "API error $code: " + text.take(400))
            }
        } catch (e: Exception) {
            ApiResult(false, -1, "Network error: " + (e.message ?: e.toString()))
        }
    }

    private fun sendToApi(userText: String, onReply: ((String) -> Unit)? = null) {
        val key = cleanKey(prefs.getString("api_key", "") ?: "")
        if (key.isEmpty()) {
            val msg = "API key nai. Settings e giye tomar Gemini key add koro, tarpor abar pathao."
            addAiMessage(msg)
            onReply?.invoke(msg)
            return
        }
        val base = (prefs.getString("base_url", DEFAULT_BASE) ?: DEFAULT_BASE).trimEnd('/')
        val startModel = prefs.getString("model", DEFAULT_MODEL) ?: DEFAULT_MODEL

        val chain = ArrayList<String>()
        chain.add(startModel)
        for (m in FALLBACK_CHAIN) if (!chain.contains(m)) chain.add(m)

        showTyping(true)
        Thread {
            var result = ""
            var answeredBy = ""
            var lastErr = ""
            for (model in chain) {
                val r = callApi(base, key, model, userText, true)
                if (r.ok) {
                    result = r.text
                    answeredBy = model
                    break
                }
                lastErr = r.text
                if (r.code == 400 || r.code == 401 || r.code == 403) break
            }
            if (answeredBy.isEmpty()) result = lastErr
            if (answeredBy.isNotEmpty() && answeredBy != startModel) {
                result = "(model: $answeredBy)\n" + result
            }
            val finalText = result.trim()
            ui.post {
                showTyping(false)
                addAiMessage(finalText)
                if (onReply != null) {
                    onReply.invoke(finalText)
                } else if (prefs.getBoolean("voice_auto", false) || liveVoiceOn) {
                    speak(finalText)
                }
            }
        }.start()
    }

    private fun regenerate(originalAiText: String) {
        try {
            if (originalAiText.isBlank()) { toast("Regenerate er jonno kichu nai."); return }
            if (messages.isNotEmpty() && messages.last().role == "assistant") {
                messages.removeAt(messages.size - 1)
            }
            val lastUser = messages.lastOrNull { it.role == "user" }?.text
            if (lastUser == null) { toast("Regenerate er jonno kichu nai."); return }
            renderAllMessages()
            sendToApi(lastUser)
        } catch (e: Exception) {
            toast("Regenerate error")
        }
    }

    // ================= TTS =================
    private fun initTts() {
        try {
            tts = TextToSpeech(this) { status ->
                ttsReady = status == TextToSpeech.SUCCESS
                if (ttsReady) {
                    ttsLang = pickTtsLanguage()
                    try { tts?.setLanguage(ttsLang) } catch (_: Exception) {}
                    try {
                        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                            override fun onStart(utteranceId: String?) {}
                            override fun onDone(utteranceId: String?) {
                                speaking = false
                                if (liveVoiceOn) ui.postDelayed({ startListeningInternal() }, 1200)
                            }
                            @Deprecated("Deprecated in Java")
                            override fun onError(utteranceId: String?) {
                                speaking = false
                                if (liveVoiceOn) ui.postDelayed({ startListeningInternal() }, 1500)
                            }
                        })
                    } catch (_: Exception) {}
                }
            }
        } catch (_: Exception) { ttsReady = false }
    }

    private fun pickTtsLanguage(): Locale {
        val order = listOf(Locale("bn", "BD"), Locale("bn", "IN"), Locale("en", "IN"), Locale.US)
        for (loc in order) {
            try {
                val res = tts?.isLanguageAvailable(loc) ?: TextToSpeech.LANG_NOT_SUPPORTED
                if (res == TextToSpeech.LANG_AVAILABLE ||
                    res == TextToSpeech.LANG_COUNTRY_AVAILABLE ||
                    res == TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE) {
                    return loc
                }
            } catch (_: Exception) {}
        }
        return Locale.US
    }

    private fun speak(text: String) {
        if (panelMode) {
            try {
                val b = Intent("com.rubel.ruqaiya.PANEL_REPLY")
                b.setPackage(packageName)
                b.putExtra("reply", text)
                sendBroadcast(b)
                toast(text)
            } catch (_: Exception) {}
        }
        if (!ttsReady) { toast("Ei phone e voice output support kore na."); return }
        try {
            utteranceSeq++
            speaking = true
            val id = "ruqaiya_" + utteranceSeq
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
            // watchdog: if the engine never calls back, never leave live voice stuck
            val expected = utteranceSeq
            ui.postDelayed({
                try {
                    if (speaking && utteranceSeq == expected) {
                        speaking = false
                        if (liveVoiceOn) startListeningInternal()
                    }
                } catch (_: Exception) {}
            }, 20000)
        } catch (e: Exception) {
            speaking = false
            toast("Speak error: " + (e.message ?: ""))
        }
    }

    private fun stopSpeaking() {
        try { tts?.stop() } catch (_: Exception) {}
        speaking = false
    }

    // ================= one-shot voice (RecognizerIntent) =================
    private fun startVoice() {
        try {
            if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                requestPerm(Manifest.permission.RECORD_AUDIO)
                return
            }
            val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
            i.putExtra(RecognizerIntent.EXTRA_PROMPT, "Bolo...")
            if (i.resolveActivity(packageManager) == null) {
                toast("Voice input ei phone e nai.")
                return
            }
            startActivityForResult(i, 1001)
        } catch (e: Exception) {
            toast("Voice error: " + (e.message ?: ""))
        }
    }

    // ================= LIVE VOICE =================
    private fun toggleLiveVoice() {
        try {
            if (!liveVoiceOn) {
                startLiveVoice()
                return
            }
            // barge-in: while AI is speaking, a tap cuts the speech and listens again
            if (speaking) {
                stopSpeaking()
                startListeningInternal()
                return
            }
            stopLiveVoice()
        } catch (_: Exception) {}
    }

    private fun startLiveVoice() {
        try {
            if (!SpeechRecognizer.isRecognitionAvailable(this)) {
                toast("Ei phone e speech recognition nai.")
                return
            }
            if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                pendingLiveAfterPerm = true
                requestPerm(Manifest.permission.RECORD_AUDIO)
                return
            }
            if (recognizer == null) {
                recognizer = SpeechRecognizer.createSpeechRecognizer(this)
                recognizer?.setRecognitionListener(buildListener())
            }
            liveVoiceOn = true
            updateLiveUi()
            toast("Live Voice ON \u2014 bolo.")
            startListeningInternal()
        } catch (e: Exception) {
            liveVoiceOn = false
            updateLiveUi()
            toast("Live Voice start holo na: " + (e.message ?: ""))
        }
    }

    private fun stopLiveVoice() {
        try {
            liveVoiceOn = false
            listening = false
            voiceRetry = 0
            stopSpeaking()
            try { recognizer?.cancel() } catch (_: Exception) {}
            try { recognizer?.stopListening() } catch (_: Exception) {}
            updateLiveUi()
        } catch (_: Exception) {}
    }

    private fun startListeningInternal() {
        if (!liveVoiceOn || listening || speaking) return
        try {
            listening = true
            val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "bn-BD")
            i.putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false)
            i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            i.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 1500L)
            i.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 1800L)
            i.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1200L)
            i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            i.putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, packageName)
            recognizer?.startListening(i)
        } catch (e: Exception) {
            listening = false
            ui.postDelayed({ startListeningInternal() }, 2000)
        }
    }

    private fun buildListener(): RecognitionListener {
        return object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}

            override fun onError(error: Int) {
                listening = false
                if (!liveVoiceOn || speaking) return
                voiceRetry++
                if (voiceRetry >= 3) {
                    toast("Kichu shunlam na boss, Live Voice off korlam. Abar tap koro.")
                    stopLiveVoice()
                    return
                }
                ui.postDelayed({ startListeningInternal() }, 1800L + voiceRetry * 700L)
            }

            override fun onResults(results: Bundle?) {
                listening = false
                if (!liveVoiceOn) return
                val list = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val said = list?.firstOrNull()?.trim() ?: ""
                if (said.isEmpty()) {
                    voiceRetry++
                    if (voiceRetry >= 3) { stopLiveVoice(); return }
                    ui.postDelayed({ startListeningInternal() }, 1800)
                    return
                }
                voiceRetry = 0
                handleLiveInput(said)
            }

            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        }
    }

    private fun handleLiveInput(said: String) {
        try {
            addUserMessage(said)
            val local = runLocalCommand(said)
            if (local != null) {
                addAiMessage(local)
                speak(local)
            } else {
                if (panelMode) speak("Bujhlam boss, ektu darao...")
                sendToApi(said) { reply -> speak(reply) }
            }
        } catch (e: Exception) {
            val msg = "Live voice e problem: " + (e.message ?: "")
            addAiMessage(msg)
            speak(msg)
        }
    }

    // ================= permissions result =================
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        permissionDialogOpen = false
        try {
            if (requestCode == 3000) {
                refreshPermissions()
                val granted = grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED
                if (granted) {
                    toast("Permission granted.")
                    if (pendingLiveAfterPerm) {
                        pendingLiveAfterPerm = false
                        startLiveVoice()
                    }
                } else {
                    pendingLiveAfterPerm = false
                    toast("Permission denied \u2014 ei feature ta kaj korbe na.")
                }
            }
        } catch (_: Exception) {}
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        try {
            if (requestCode == 1001 && resultCode == RESULT_OK) {
                val list = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                val said = list?.firstOrNull()
                if (!said.isNullOrBlank()) {
                    inputField.setText(said)
                    inputField.setSelection(inputField.text.length)
                }
            }
        } catch (_: Exception) {}
    }

    // ================= torch / apps / dialer =================
    private fun toggleTorch() {
        setTorch(!torchOn)
    }

    private fun setTorch(on: Boolean) {
        try {
            val cm = getSystemService(Context.CAMERA_SERVICE) as CameraManager
            var id: String? = null
            for (c in cm.cameraIdList) {
                val ch = cm.getCameraCharacteristics(c)
                if (ch.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true) { id = c; break }
            }
            if (id == null) { toast("Ei phone e torch nai."); return }
            cm.setTorchMode(id, on)
            torchOn = on
        } catch (e: Exception) {
            toast("Torch error: " + (e.message ?: ""))
        }
    }

    private fun tryOpenNamedApp(lower: String): String? {
        if (!lower.contains("open") && !lower.contains("kholo")) return null
        val name = lower.replace("open", "").replace("kholo", "")
            .replace("koro", "").replace(" dao", "").replace(" de", "")
            .replace(" app", "").trim()
        if (name.length < 2) return null
        return try {
            val apps = packageManager.getInstalledApplications(0)
            var best: android.content.pm.ApplicationInfo? = null
            for (a in apps) {
                val label = packageManager.getApplicationLabel(a).toString().lowercase(Locale.ROOT)
                if (label == name) { best = a; break }
                if (label.contains(name) && best == null) best = a
            }
            val target = best ?: return "$name app ta khuje pelam na boss."
            val i = packageManager.getLaunchIntentForPackage(target.packageName)
                ?: return "$name khola jay na boss."
            panelOpenedApp = true
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(i)
            packageManager.getApplicationLabel(target).toString() + " kholchi boss."
        } catch (e: Exception) { "App khulte parlam na: " + (e.message ?: "") }
    }

    private fun openApp(which: String) {
        try {
            when (which) {
                "camera" -> {
                    panelOpenedApp = true
                    startActivity(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA))
                    return
                }
                "settings" -> {
                    startActivity(Intent(Settings.ACTION_SETTINGS))
                    return
                }
            }
            panelOpenedApp = true
            val pkg = when (which) {
                "youtube" -> "com.google.android.youtube"
                "whatsapp" -> "com.whatsapp"
                "chrome" -> "com.android.chrome"
                else -> null
            }
            if (pkg == null) { toast("App chena jay nai."); return }
            val i = packageManager.getLaunchIntentForPackage(pkg)
            if (i != null) startActivity(i) else toast("$which install kora nai.")
        } catch (e: Exception) {
            toast("Open korte parlam na: " + (e.message ?: ""))
        }
    }

    private fun openDialer() {
        try {
            startActivity(Intent(Intent.ACTION_DIAL))
        } catch (e: Exception) {
            toast("Dialer khulte parlam na.")
        }
    }

    private fun openSms() {
        try {
            val i = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:"))
            startActivity(i)
        } catch (e: Exception) {
            toast("SMS app khulte parlam na.")
        }
    }

    private fun lastLocationText(): String {
        return try {
            if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                return "Location permission nai. Settings \u2192 Permissions theke ON koro."
            }
            val lm = getSystemService(Context.LOCATION_SERVICE) as LocationManager
            var loc = try { lm.getLastKnownLocation(LocationManager.GPS_PROVIDER) } catch (_: Exception) { null }
            if (loc == null) {
                loc = try { lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER) } catch (_: Exception) { null }
            }
            if (loc == null) {
                "Ekhono location pawa jay nai. GPS on koro, tarpor abar bolo."
            } else {
                "Tomar last location: " + String.format(Locale.US, "%.5f, %.5f", loc.latitude, loc.longitude)
            }
        } catch (e: Exception) {
            "Location pawa gelo na: " + (e.message ?: "")
        }
    }

    // ================= misc =================
    private fun nowTime(): String {
        return try { SimpleDateFormat("hh:mm a", Locale.US).format(Date()) } catch (_: Exception) { "--:--" }
    }

    private fun batteryPct(): Int {
        return try {
            val bm = getSystemService(Context.BATTERY_SERVICE) as BatteryManager
            bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        } catch (_: Exception) { -1 }
    }

    private fun copyText(t: String) {
        try {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("Ruqaiya", t))
            toast("Copy hoye gese.")
        } catch (_: Exception) { toast("Copy fail") }
    }

    // ================= persistence =================
    private fun saveHistory() {
        try {
            val arr = JSONArray()
            for (m in messages) {
                arr.put(JSONObject().put("role", m.role).put("text", m.text))
            }
            prefs.edit().putString("history", arr.toString()).apply()
        } catch (_: Exception) {}
    }

    private fun loadHistory() {
        try {
            val raw = prefs.getString("history", "") ?: ""
            if (raw.isBlank()) return
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                messages.add(Msg(o.optString("role", "assistant"), o.optString("text", "")))
            }
        } catch (_: Exception) {}
    }

    // ================= glowing orb view =================
    private inner class GlowView(context: Context, private val core: Int, private val glow: Int) : View(context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        override fun onDraw(canvas: Canvas) {
            try {
                val cx = width / 2f
                val cy = height / 2f
                val r = minOf(width, height) / 2f
                paint.shader = RadialGradient(
                    cx, cy, r,
                    intArrayOf(glow, core, Color.TRANSPARENT),
                    floatArrayOf(0.0f, 0.45f, 1.0f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(cx, cy, r, paint)
                paint.shader = null
                paint.color = core
                canvas.drawCircle(cx, cy, r * 0.52f, paint)
            } catch (_: Exception) {}
        }
    }

    // ================= live voice pulsing view =================
    private inner class PulseView(context: Context) : View(context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private var phase = 0f
        private var running = false
        private val anim: ValueAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1600
            repeatCount = ValueAnimator.INFINITE
            addUpdateListener {
                phase = it.animatedValue as Float
                invalidate()
            }
        }

        fun startPulse() {
            if (running) return
            running = true
            try { anim.start() } catch (_: Exception) {}
        }

        fun stopPulse() {
            running = false
            try { anim.cancel() } catch (_: Exception) {}
            phase = 0f
            invalidate()
        }

        override fun onDraw(canvas: Canvas) {
            try {
                val cx = width / 2f
                val cy = height / 2f
                val base = minOf(width, height) / 2f

                // soft core glow
                paint.shader = RadialGradient(
                    cx, cy, base,
                    intArrayOf(PINK, PURPLE, Color.TRANSPARENT),
                    floatArrayOf(0.0f, 0.55f, 1.0f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(cx, cy, base, paint)
                paint.shader = null

                // expanding rings
                for (i in 0 until 3) {
                    val p = (phase + i / 3f) % 1f
                    val radius = base * (0.55f + 0.45f * p)
                    val alpha = ((1f - p) * 150).toInt().coerceIn(0, 255)
                    paint.style = Paint.Style.STROKE
                    paint.strokeWidth = dp(2).toFloat()
                    paint.color = Color.argb(alpha, 236, 72, 153)
                    canvas.drawCircle(cx, cy, radius, paint)
                }
                paint.style = Paint.Style.FILL

                // solid inner disc
                paint.color = if (running) CYAN else 0xFF2E1065.toInt()
                canvas.drawCircle(cx, cy, base * 0.52f, paint)
            } catch (_: Exception) {}
        }
    }
}
