import pathlib
w = pathlib.Path("app/src/main/java/com/rubel/ruqaiya/WakeService.kt")
t = w.read_text()
def rep(old, new):
    global t
    assert old in t, "WAKE PAWA JAY NAI: " + old[:60]
    t = t.replace(old, new, 1); print("OK", old[:45].replace("\n"," "))

rep("    private var waking = false",
    "    private var waking = false\n    private var sessionOn = false")

# Uttor ashle toast + abar shona, panel bondho hobe na
rep('''                panelMic?.text = "✕"
                panelMic?.setOnClickListener { hidePanel() }
                handler.postDelayed({ hidePanel() }, 10000)''',
    '''                panelMic?.text = "🎤"
                android.widget.Toast.makeText(this@WakeService, reply, android.widget.Toast.LENGTH_LONG).show()
                if (sessionOn) {
                    val wait = (1800 + reply.length * 75).coerceAtMost(12000).toLong()
                    handler.postDelayed({ if (sessionOn && panel != null) listenCommand() }, wait)
                }''')

# Jarvis panel: gol bar, cyan border
rep("            bg.setColor(0xFF14141F.toInt())",
    "            bg.setColor(0xF20A0F1E.toInt())\n            bg.setStroke((2*d).toInt(), 0xFF00E5FF.toInt())")
rep("            bg.cornerRadii = floatArrayOf(28*d,28*d,28*d,28*d,0f,0f,0f,0f)",
    "            bg.cornerRadius = 36*d")
rep('            title.text = "Ruqaiya"', '            title.text = "◉ DEVIL • SHUNCHI"')
rep("            panelText?.textSize = 22f", "            panelText?.textSize = 18f")
rep("            val ms = (72*d).toInt()", "            val ms = (56*d).toInt()")
rep("            if (speakFirst) speakThenListen()\n        } catch (_: Exception) {}",
    "            if (speakFirst) { sessionOn = true; speakThenListen() }\n        } catch (_: Exception) {}")

# Mic error hole abar shona, bondho na
rep('''                    panelText?.text = "Shunlam na boss"
                    handler.postDelayed({ hidePanel() }, 1500)''',
    '''                    if (sessionOn) {
                        panelText?.text = "Shunchi boss, bolo..."
                        handler.postDelayed({ if (sessionOn && panel != null) listenCommand() }, 700)
                    } else {
                        panelText?.text = "Shunlam na boss"
                        handler.postDelayed({ hidePanel() }, 1500)
                    }''')

# Mic off hukum + toast, panel theke jabe
rep('''                    panelText?.text = said
                    panelText?.text = said + "\\n..."; handler.postDelayed({ if (panelMic?.text != "✕") hidePanel() }, 12000)''',
    '''                    panelText?.text = said + "\\n..."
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
                    }''')

# Session cholakalin Vosk abar on hobe na
rep("            handler.postDelayed({ waking = false; hideOrb(); Thread { startListening() }.start() }, 25000)",
    "            handler.postDelayed({ waking = false; hideOrb(); if (!sessionOn) Thread { startListening() }.start() }, 25000)")
w.write_text(t)

p = pathlib.Path("app/src/main/java/com/rubel/ruqaiya/MainActivity.kt")
s = p.read_text()
def repm(old, new):
    global s
    assert old in s, "MAIN PAWA JAY NAI: " + old[:60]
    s = s.replace(old, new, 1); print("OK", old[:45].replace("\n"," "))

# Sob uttore toast
repm('''                b.putExtra("reply", text)
                sendBroadcast(b)''',
    '''                b.putExtra("reply", text)
                sendBroadcast(b)
                toast(text)''')

# Age lukabe, tarpor tap/type/screen
repm('''                    if (svc == null) "Accessibility off ache boss."
                    else "Screen e ache: " + svc.screenText().take(300)''',
    '''                    if (svc == null) "Accessibility off ache boss."
                    else {
                        Thread {
                            Thread.sleep(1300)
                            val txt = svc.screenText().take(300)
                            ui.post { speak("Screen e ache: " + txt) }
                        }.start()
                        "Screen porchhi boss..."
                    }''')
repm('''                    else if (svc.typeText(text)) "Likhe dilam: " + text
                    else "Likhar jayga pelam na, age search box e chap deo."''',
    '''                    else {
                        Thread { Thread.sleep(1300); svc.typeText(text) }.start()
                        "Likhe dicchi: " + text
                    }''')
repm('''                    else if (svc.tapText(target)) target + " e chap dilam boss."
                    else target + " screen e khuje pelam na boss."''',
    '''                    else {
                        Thread {
                            Thread.sleep(1300)
                            val okTap = svc.tapText(target)
                            ui.post { speak(if (okTap) target + " e chap dilam boss."
                                else target + " khuje pelam na boss.") }
                        }.start()
                        target + " e chap dicchi boss..."
                    }''')
p.write_text(s)
print("PATCH DONE")
