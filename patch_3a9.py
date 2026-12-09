import pathlib
p = pathlib.Path("app/src/main/java/com/rubel/ruqaiya/MainActivity.kt")
s = p.read_text()
def rep(old, new):
    global s
    assert old in s, "PAWA JAY NAI: " + old[:60]
    s = s.replace(old, new, 1); print("OK", old[:45].replace("\n"," "))

rep("""            val cmd = intent?.getStringExtra("command")
            if (!cmd.isNullOrEmpty()) {
                intent.removeExtra("command")
                showScreen("chat")
                handleLiveInput(cmd)
                ui.postDelayed({ try { moveTaskToBack(true) } catch (_: Exception) {} }, 1200)
            }""",
    """            val cmd = intent?.getStringExtra("command")
            if (!cmd.isNullOrEmpty()) {
                intent.removeExtra("command")
                try {
                    val lp = window.attributes
                    lp.alpha = 0f
                    window.attributes = lp
                } catch (_: Exception) {}
                handleLiveInput(cmd)
                ui.postDelayed({
                    try { moveTaskToBack(true) } catch (_: Exception) {}
                    ui.postDelayed({
                        try {
                            val lp2 = window.attributes
                            lp2.alpha = 1f
                            window.attributes = lp2
                        } catch (_: Exception) {}
                    }, 800)
                }, 150)
            }""")
p.write_text(s)

w = pathlib.Path("app/src/main/java/com/rubel/ruqaiya/WakeService.kt")
t = w.read_text()
t = t.replace("i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)\n                        i.putExtra(\"command\", said)",
              "i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_NO_ANIMATION)\n                        i.putExtra(\"command\", said)", 1)
t = t.replace("handler.postDelayed({ hidePanel() }, 900)",
              "handler.postDelayed({ hidePanel() }, 1400)", 1)
w.write_text(t)
print("PATCH DONE")
