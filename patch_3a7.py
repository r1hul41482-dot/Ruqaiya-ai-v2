import pathlib
w = pathlib.Path("app/src/main/java/com/rubel/ruqaiya/WakeService.kt")
t = w.read_text()
old = """            handler.post {
                showOrb()
                orb?.text = "Ji"
                try { ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80)
                    .startTone(ToneGenerator.TONE_PROP_BEEP, 200) } catch (_: Exception) {}
                handler.postDelayed({ listenCommand() }, 700)
            }"""
assert old in t, "wake block nai"
t = t.replace(old, """            handler.post { hideOrb() }
            val i = Intent(this, MainActivity::class.java)
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            i.putExtra("wake", true)
            startActivity(i)""", 1)
w.write_text(t)
print("OK service")

p = pathlib.Path("app/src/main/java/com/rubel/ruqaiya/MainActivity.kt")
s = p.read_text()
# Ji boss bolo + mic retry jotokhon na on hoy
s = s.replace('try { speak("Ji boss, shunchi") } catch (_: Exception) {}',
              'try { speak("Ji boss, bolo") } catch (_: Exception) {}', 1)
old2 = "ui.postDelayed({ try { startListeningInternal() } catch (_: Exception) {} }, 1800)"
assert old2 in s, "mic delay line nai"
s = s.replace(old2, """ui.postDelayed(object : Runnable {
                    override fun run() {
                        if (!liveVoiceOn) return
                        if (speaking || listening) { ui.postDelayed(this, 600); return }
                        try { startListeningInternal() } catch (_: Exception) {}
                        if (!listening) ui.postDelayed(this, 800)
                    }
                }, 1200)""", 1)
p.write_text(s)
print("PATCH DONE")
