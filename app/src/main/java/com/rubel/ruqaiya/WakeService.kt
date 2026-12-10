package com.rubel.ruqaiya

import android.app.*
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import org.vosk.Model
import org.vosk.Recognizer
import org.vosk.android.RecognitionListener
import org.vosk.android.SpeechService
import java.io.File
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.TextView
import android.content.BroadcastReceiver
import android.content.Context
import android.content.IntentFilter
import android.widget.LinearLayout
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale
import android.os.Bundle
import android.speech.RecognitionListener as SRListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.media.ToneGenerator
import android.media.AudioManager

class WakeService : Service(), RecognitionListener {
    private var speech: SpeechService? = null
    private var model: Model? = null
    private val handler = Handler(Looper.getMainLooper())
    private var waking = false
    private var sessionOn = false
    private var muted = false
    private var orb: TextView? = null
    private var panel: android.view.View? = null
    private var panelText: TextView? = null
    private var panelMic: TextView? = null
    private var tts2: TextToSpeech? = null
    private val replyReceiver = object : BroadcastReceiver() {
        override fun onReceive(c: Context?, i: Intent?) {
            val reply = i?.getStringExtra("reply") ?: return
            handler.post {
                
                panelText?.textSize = 17f
                panelText?.text = reply
                panelMic?.text = "🎤"
                android.widget.Toast.makeText(this@WakeService, reply, android.widget.Toast.LENGTH_LONG).show()
                if (sessionOn) {
                    val wait = (1800 + reply.length * 75).coerceAtMost(7000).toLong()
                    panelText?.text = reply + "\nShunchi boss..."
                }
            }
        }
    }
    private var wm: WindowManager? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "STOP_WAKE") {
            getSharedPreferences("ruqaiya", MODE_PRIVATE).edit().putBoolean("hey_ruqaiya", false).apply()
            stopSelf(); return START_NOT_STICKY
        }
        if (intent?.action == "MUTE_WAKE") {
            muted = !muted
            panelText?.text = if (muted) "Muted boss 🔇" else "Shunchi boss..."
            panelMic?.text = if (muted) "🔇" else "🎤"
            startForegroundNotif()
            if (!muted && sessionOn) handler.postDelayed({ listenCommand() }, 400)
            return START_STICKY
        }
        startForegroundNotif()
        try {
            val f = IntentFilter("com.rubel.ruqaiya.PANEL_REPLY")
            if (Build.VERSION.SDK_INT >= 33)
                registerReceiver(replyReceiver, f, Context.RECEIVER_NOT_EXPORTED)
            else registerReceiver(replyReceiver, f)
        } catch (_: Exception) {}
        Thread { startListening() }.start()
        return START_STICKY
    }

    private fun startForegroundNotif() {
        val chId = "hey_ruqaiya"
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(NotificationChannel(chId, "Hey Ruqaiya", NotificationManager.IMPORTANCE_LOW))
        }
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val notif = Notification.Builder(this, chId)
            .setContentTitle("Hey Ruqaiya shunchi")
            .setContentText("'Hey Ruqaiya' bollei jege uthbo")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentIntent(open)
            .setOngoing(true)
            .addAction(android.R.drawable.ic_lock_silent_mode, if (muted) "UNMUTE" else "MUTE",
                PendingIntent.getService(this, 8,
                    Intent(this, WakeService::class.java).setAction("MUTE_WAKE"),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT))
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "END",
                PendingIntent.getService(this, 9,
                    Intent(this, WakeService::class.java).setAction("STOP_WAKE"),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT))
            .build()
        try {
            if (Build.VERSION.SDK_INT >= 29)
                startForeground(7, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE)
            else startForeground(7, notif)
        } catch (_: Exception) { try { startForeground(7, notif) } catch (_: Exception) {} }
    }

    private fun showOrb() {
        try {
            if (orb != null) return
            if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) return
            wm = getSystemService(WindowManager::class.java)
            val size = (64 * resources.displayMetrics.density).toInt()
            val v = TextView(this)
            v.text = if (sessionOn) "𝄜" else "R"
            v.textSize = 26f
            v.setTextColor(0xFFFFFFFF.toInt())
            v.gravity = Gravity.CENTER
            val bg = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(0xFF7C4DFF.toInt(), 0xFF00BCD4.toInt()))
            bg.shape = GradientDrawable.OVAL
            v.background = bg
            val type = if (Build.VERSION.SDK_INT >= 26)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE
            val lp = WindowManager.LayoutParams(size, size, type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT)
            lp.gravity = Gravity.BOTTOM or Gravity.END
            lp.x = 40; lp.y = 220
            var downX = 0f; var downY = 0f; var startX = 0; var startY = 0; var moved = false
            v.setOnTouchListener { _, e ->
                when (e.action) {
                    MotionEvent.ACTION_DOWN -> {
                        downX = e.rawX; downY = e.rawY; startX = lp.x; startY = lp.y; moved = false; true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val dx = (downX - e.rawX).toInt(); val dy = (downY - e.rawY).toInt()
                        if (kotlin.math.abs(dx) > 12 || kotlin.math.abs(dy) > 12) moved = true
                        lp.x = startX + dx; lp.y = startY + dy
                        try { wm?.updateViewLayout(v, lp) } catch (_: Exception) {}
                        true
                    }
                    MotionEvent.ACTION_UP -> {
                        if (!moved) {
                            showPanel()
                        }
                        true
                    }
                    else -> false
                }
            }
            wm?.addView(v, lp)
            orb = v
        } catch (_: Exception) {}
    }

    private fun hideOrb() {
        try { orb?.let { wm?.removeView(it) } } catch (_: Exception) {}
        orb = null
    }

    private fun showPanel(speakFirst: Boolean = true) {
        try {
            hidePanel()
            if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) return
            wm = getSystemService(WindowManager::class.java)
            val d = resources.displayMetrics.density
            val root = android.widget.FrameLayout(this)
            val bgGrad = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(0xFF06222E.toInt(), 0xFF020A10.toInt()))
            root.background = bgGrad
            val orbBig = TextView(this)
            orbBig.text = ""
            orbBig.textSize = 64f
            orbBig.setTextColor(0xFFFFFFFF.toInt())
            orbBig.gravity = Gravity.CENTER
            val orbBg = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(0xFF7FE7FF.toInt(), 0xFF00A8E8.toInt(), 0xFF005F8F.toInt()))
            orbBg.shape = GradientDrawable.OVAL
            orbBg.setStroke((2*d).toInt(), 0xFF9BEAFF.toInt())
            orbBig.background = orbBg
            val orbLp = android.widget.FrameLayout.LayoutParams((260*d).toInt(), (260*d).toInt())
            orbLp.gravity = Gravity.CENTER
            orbLp.bottomMargin = (90*d).toInt()
            root.addView(orbBig, orbLp)
            val nameTv = TextView(this)
            nameTv.text = "Ruqaiya"
            nameTv.textSize = 16f
            nameTv.setTextColor(0xFFFFFFFF.toInt())
            nameTv.gravity = Gravity.CENTER
            nameTv.setPadding((22*d).toInt(), (8*d).toInt(), (22*d).toInt(), (8*d).toInt())
            val nameBg = GradientDrawable(); nameBg.setColor(0x66000000)
            nameBg.cornerRadius = 24*d; nameTv.background = nameBg
            val nameLp = android.widget.FrameLayout.LayoutParams(
                android.widget.FrameLayout.LayoutParams.WRAP_CONTENT,
                android.widget.FrameLayout.LayoutParams.WRAP_CONTENT)
            nameLp.gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            nameLp.topMargin = (54*d).toInt()
            root.addView(nameTv, nameLp)
            val box = LinearLayout(this)
            box.orientation = LinearLayout.VERTICAL
            box.gravity = Gravity.CENTER_HORIZONTAL
            panelText = TextView(this)
            panelText?.text = "Listening..."
            panelText?.textSize = 15f
            panelText?.setTextColor(0xFFFFFFFF.toInt())
            panelText?.gravity = Gravity.CENTER
            panelText?.setPadding((16*d).toInt(), (8*d).toInt(), (16*d).toInt(), (8*d).toInt())
            val pill = GradientDrawable()
            pill.setColor(0xD90A0F1E.toInt())
            pill.setStroke((1*d).toInt(), 0xFF00E5FF.toInt())
            pill.cornerRadius = 24*d
            panelText?.background = null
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
            val btnRow = LinearLayout(this)
            btnRow.orientation = LinearLayout.HORIZONTAL
            btnRow.gravity = Gravity.CENTER
            fun mkBtn(label: String, act: () -> Unit): TextView {
                val b = TextView(this)
                b.text = label; b.textSize = 14f
                b.setTextColor(0xFFFFFFFF.toInt()); b.gravity = Gravity.CENTER
                b.setPadding((18*d).toInt(), (12*d).toInt(), (18*d).toInt(), (12*d).toInt())
                val bb = GradientDrawable(); bb.setColor(0xFF12262E.toInt())
                bb.cornerRadius = 28*d; bb.setStroke((1*d).toInt(), 0xFF2A4A55.toInt())
                b.background = bb
                val blp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                blp.leftMargin = (6*d).toInt(); blp.rightMargin = (6*d).toInt()
                b.layoutParams = blp
                b.setOnClickListener { act() }
                return b
            }
            btnRow.addView(mkBtn("🎤") {
                muted = !muted
                panelText?.text = if (muted) "Muted" else "Listening..."
                panelMic?.text = if (muted) "🔇" else "🎤"
                startForegroundNotif()
            })
            btnRow.addView(mkBtn("▾") { hidePanel(); showOrb() })
            btnRow.addView(mkBtn("✕") {
                sessionOn = false; muted = false
                hidePanel(); showOrb()
                Thread { startListening() }.start()
            })
            val rowLp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            rowLp.topMargin = (16*d).toInt()
            box.addView(btnRow, rowLp)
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

    private fun beepMute(on: Boolean) {
        try {
            val am = getSystemService(AudioManager::class.java)
            val dir = if (on) AudioManager.ADJUST_MUTE else AudioManager.ADJUST_UNMUTE
            am.adjustStreamVolume(AudioManager.STREAM_NOTIFICATION, dir, 0)
            am.adjustStreamVolume(AudioManager.STREAM_MUSIC, dir, 0)
        } catch (_: Exception) {}
    }

    private fun listenCommand() {
        return // MIC OFF boss
        waking = true
        try { speech?.stop() } catch (_: Exception) {}
        speech = null
        if (muted) { panelText?.text = "Muted boss 🔇 notification theke unmute koro"; return }
        try {
            val sr = SpeechRecognizer.createSpeechRecognizer(this)
            sr.setRecognitionListener(object : SRListener {
                override fun onReadyForSpeech(p: Bundle?) { handler.postDelayed({ beepMute(false) }, 350); panelText?.text = "Listening..." }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(r: Float) {}
                override fun onBufferReceived(b: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onError(e: Int) {
                    try { sr.destroy() } catch (_: Exception) {}
                    if (sessionOn) {
                        panelText?.text = "Listening..."
                        handler.postDelayed({ if (sessionOn) listenCommand() }, 700)
                    } else {
                        panelText?.text = "Shunlam na boss"
                        handler.postDelayed({ hidePanel() }, 1500)
                    }
                }
                override fun onResults(res: Bundle?) {
                    val said = res?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()?.trim() ?: ""
                    try { sr.destroy() } catch (_: Exception) {}
                    panelText?.text = said + "\n..."
                    android.widget.Toast.makeText(this@WakeService, said, android.widget.Toast.LENGTH_SHORT).show()
                    if (said.contains("mic off") || said.contains("মাইক অফ") ||
                        said.contains("মাইক বন্ধ") || said.contains("mic bondho")) {
                        sessionOn = false
                        panelText?.text = "Mic off korlam boss 😈"
                        tts2?.speak("Mic off korlam boss", TextToSpeech.QUEUE_FLUSH, null, "off1")
                        handler.postDelayed({
                            hidePanel(); waking = false
                            Thread { startListening() }.start()
                        }, 1600)
                        return
                    }
                    if (said.isNotEmpty()) {
                        val i = Intent(this@WakeService, MainActivity::class.java)
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_NO_ANIMATION)
                        i.putExtra("command", said)
                        startActivity(i)
                        // Lia-style: kaj korte korte abar porer command shunbe
                        panelText?.text = "Thinking..."
                        handler.postDelayed({
                            if (sessionOn) listenCommand()
                        }, 2500)
                    } else if (sessionOn) {
                        handler.postDelayed({
                            if (sessionOn) listenCommand()
                        }, 700)
                    }
                }
                override fun onPartialResults(p: Bundle?) {
                    val part = p?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                    if (!part.isNullOrEmpty()) panelText?.text = part
                }
                override fun onEvent(t: Int, p: Bundle?) {}
            })
            val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "bn-BD")
            i.putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false)
            i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            i.putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, packageName)
            i.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 1200L)
            i.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 900L)
            i.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 800L)
            beepMute(true)
            sr.startListening(i)
        } catch (_: Exception) {}
    }

    private fun startListening() {
        return // MIC OFF boss
        if (sessionOn) return
        try {
            val dir = File(filesDir, "vosk-model-small-en-us-0.15")
            if (!dir.exists()) { stopSelf(); return }
            if (model == null) model = Model(dir.absolutePath)
            val rec = if (sessionOn) Recognizer(model, 16000.0f)
            else Recognizer(model, 16000.0f, "[\"hey devil\", \"devil\", \"[unk]\"]")
            speech = SpeechService(rec, 16000.0f)
            speech?.startListening(this)
        } catch (_: Exception) {}
    }

    private fun checkWake(text: String) {
        return // MIC OFF boss
        if (waking) return
        val clean = text.substringAfter("\"text\" : \"", "").substringBefore("\"").trim()
        if (clean == "devil" || clean == "hey devil") {
            waking = true
            try { speech?.stop() } catch (_: Exception) {}
            handler.post { showPanel() }
            waking = false
        }
    }

    override fun onResult(hypothesis: String?) {
        val clean = (hypothesis ?: "").substringAfter("\"text\" : \"", "").substringBefore("\"").trim()
        if (!sessionOn) { checkWake(hypothesis ?: ""); return }
        if (muted || clean.isEmpty()) return
        handler.post {
            panelText?.text = clean
            if (clean.contains("mic off") || clean.contains("stop listening")) {
                sessionOn = false; hidePanel()
                Thread { startListening() }.start()
                return@post
            }
            val i = Intent(this, MainActivity::class.java)
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_NO_ANIMATION)
            i.putExtra("command", clean)
            startActivity(i)
        }
    }
    override fun onPartialResult(hypothesis: String?) {
        if (!sessionOn || muted) return
        val part = (hypothesis ?: "").substringAfter("\"partial\" : \"", "").substringBefore("\"").trim()
        if (part.isNotEmpty()) handler.post { panelText?.text = part }
    }
    override fun onFinalResult(hypothesis: String?) {}
    override fun onError(exception: Exception?) {
        handler.postDelayed({ if (!waking) Thread { startListening() }.start() }, 2000)
    }
    override fun onTimeout() {
        handler.postDelayed({ if (!waking) Thread { startListening() }.start() }, 500)
    }

    override fun onDestroy() {
        hideOrb(); hidePanel()
        try { tts2?.shutdown() } catch (_: Exception) {}
        try { speech?.stop(); speech?.shutdown() } catch (_: Exception) {}
        super.onDestroy()
    }
}
