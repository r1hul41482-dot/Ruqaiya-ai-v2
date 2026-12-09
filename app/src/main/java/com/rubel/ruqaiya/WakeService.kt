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
    private var orb: TextView? = null
    private var wm: WindowManager? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "STOP_WAKE") {
            getSharedPreferences("ruqaiya", MODE_PRIVATE).edit().putBoolean("hey_ruqaiya", false).apply()
            stopSelf(); return START_NOT_STICKY
        }
        startForegroundNotif()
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
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "STOP",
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
            v.text = "R"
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
                            val i = Intent(this, MainActivity::class.java)
                            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                            i.putExtra("wake", true)
                            startActivity(i)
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

    private fun listenCommand() {
        try {
            val sr = SpeechRecognizer.createSpeechRecognizer(this)
            sr.setRecognitionListener(object : SRListener {
                override fun onReadyForSpeech(p: Bundle?) { orb?.text = "..." }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(r: Float) {}
                override fun onBufferReceived(b: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onError(e: Int) {
                    try { sr.destroy() } catch (_: Exception) {}
                    orb?.text = "R"
                }
                override fun onResults(res: Bundle?) {
                    val said = res?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()?.trim() ?: ""
                    try { sr.destroy() } catch (_: Exception) {}
                    orb?.text = "R"
                    if (said.isNotEmpty()) {
                        val i = Intent(this@WakeService, MainActivity::class.java)
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        i.putExtra("command", said)
                        startActivity(i)
                    }
                }
                override fun onPartialResults(p: Bundle?) {}
                override fun onEvent(t: Int, p: Bundle?) {}
            })
            val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "bn-BD")
            i.putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false)
            i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            i.putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, packageName)
            sr.startListening(i)
        } catch (_: Exception) {}
    }

    private fun startListening() {
        try {
            val dir = File(filesDir, "vosk-model-small-en-us-0.15")
            if (!dir.exists()) { stopSelf(); return }
            if (model == null) model = Model(dir.absolutePath)
            val rec = Recognizer(model, 16000.0f, "[\"hey devil\", \"devil\", \"hey rookie\", \"okay rookie\", \"rookie\", \"[unk]\"]")
            speech = SpeechService(rec, 16000.0f)
            speech?.startListening(this)
        } catch (_: Exception) {}
    }

    private fun checkWake(text: String) {
        if (waking) return
        if (text.contains("devil") || text.contains("rookie") || text.contains("ruqaiya")) {
            waking = true
            try { speech?.stop() } catch (_: Exception) {}
            handler.post {
                showOrb()
                orb?.text = "Ji"
                try { ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80)
                    .startTone(ToneGenerator.TONE_PROP_BEEP, 200) } catch (_: Exception) {}
                handler.postDelayed({ listenCommand() }, 700)
            }
            handler.postDelayed({ waking = false; hideOrb(); Thread { startListening() }.start() }, 25000)
        }
    }

    override fun onResult(hypothesis: String?) { checkWake(hypothesis ?: "") }
    override fun onPartialResult(hypothesis: String?) { checkWake(hypothesis ?: "") }
    override fun onFinalResult(hypothesis: String?) {}
    override fun onError(exception: Exception?) {
        handler.postDelayed({ if (!waking) Thread { startListening() }.start() }, 2000)
    }
    override fun onTimeout() {
        handler.postDelayed({ if (!waking) Thread { startListening() }.start() }, 500)
    }

    override fun onDestroy() {
        hideOrb()
        try { speech?.stop(); speech?.shutdown() } catch (_: Exception) {}
        super.onDestroy()
    }
}
