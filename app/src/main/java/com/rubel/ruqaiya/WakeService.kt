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

class WakeService : Service(), RecognitionListener {
    private var speech: SpeechService? = null
    private var model: Model? = null
    private val handler = Handler(Looper.getMainLooper())
    private var waking = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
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
            .build()
        try {
            if (Build.VERSION.SDK_INT >= 29)
                startForeground(7, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE)
            else startForeground(7, notif)
        } catch (_: Exception) { try { startForeground(7, notif) } catch (_: Exception) {} }
    }

    private fun startListening() {
        try {
            val dir = File(filesDir, "vosk-model-small-en-us-0.15")
            if (!dir.exists()) { stopSelf(); return }
            if (model == null) model = Model(dir.absolutePath)
            val rec = Recognizer(model, 16000.0f, "[\"hey ruqaiya\", \"okay ruqaiya\", \"hello ruqaiya\", \"ruqaiya\", \"[unk]\"]")
            speech = SpeechService(rec, 16000.0f)
            speech?.startListening(this)
        } catch (_: Exception) {}
    }

    private fun checkWake(text: String) {
        if (waking) return
        if (text.contains("ruqaiya") || text.contains("rukaiya") || text.contains("ruqaya")) {
            waking = true
            try { speech?.stop() } catch (_: Exception) {}
            val i = Intent(this, MainActivity::class.java)
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            i.putExtra("wake", true)
            startActivity(i)
            handler.postDelayed({ waking = false; Thread { startListening() }.start() }, 25000)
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
        try { speech?.stop(); speech?.shutdown() } catch (_: Exception) {}
        super.onDestroy()
    }
}
