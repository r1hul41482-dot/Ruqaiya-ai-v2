import pathlib
w = pathlib.Path("app/src/main/java/com/rubel/ruqaiya/WakeService.kt")
t = w.read_text()
def rep(old, new):
    global t
    assert old in t, "PAWA JAY NAI: " + old[:60]
    t = t.replace(old, new, 1); print("OK", old[:45].replace("\n"," "))

rep("import java.io.File",
    """import java.io.File
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.TextView""")

rep("    private var waking = false",
    """    private var waking = false
    private var orb: TextView? = null
    private var wm: WindowManager? = null""")

# Notification e STOP button + orb start
rep("""    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForegroundNotif()""",
    """    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "STOP_WAKE") {
            getSharedPreferences("ruqaiya", MODE_PRIVATE).edit().putBoolean("hey_ruqaiya", false).apply()
            stopSelf(); return START_NOT_STICKY
        }
        startForegroundNotif()
        handler.post { showOrb() }""")

rep('            .setOngoing(true)',
    '''            .setOngoing(true)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "STOP",
                PendingIntent.getService(this, 9,
                    Intent(this, WakeService::class.java).setAction("STOP_WAKE"),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT))''')

# Orb function
rep("    private fun startListening() {",
    '''    private fun showOrb() {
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

    private fun startListening() {''')

rep("""    override fun onDestroy() {
        try { speech?.stop(); speech?.shutdown() } catch (_: Exception) {}""",
    """    override fun onDestroy() {
        hideOrb()
        try { speech?.stop(); speech?.shutdown() } catch (_: Exception) {}""")

w.write_text(t)
print("PATCH DONE")
