import pathlib
w = pathlib.Path("app/src/main/java/com/rubel/ruqaiya/WakeService.kt")
t = w.read_text()
def rep(old, new):
    global t
    assert old in t, "PAWA JAY NAI: " + old[:60]
    t = t.replace(old, new, 1); print("OK", old[:45].replace("\n"," "))

rep("import android.widget.TextView",
    """import android.widget.TextView
import android.os.Bundle
import android.speech.RecognitionListener as SRListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.media.ToneGenerator
import android.media.AudioManager""")

# Wake hoile app na, orb + command shona
rep("""            handler.post { showOrb() }
            val i = Intent(this, MainActivity::class.java)
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            i.putExtra("wake", true)
            startActivity(i)""",
    """            handler.post {
                showOrb()
                orb?.text = "Ji"
                try { ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80)
                    .startTone(ToneGenerator.TONE_PROP_BEEP, 200) } catch (_: Exception) {}
                handler.postDelayed({ listenCommand() }, 700)
            }""")

# Command shonar function
rep("    private fun startListening() {",
    '''    private fun listenCommand() {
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

    private fun startListening() {''')
w.write_text(t)

# MainActivity: command pele kaj kore pichone chole jabe
p = pathlib.Path("app/src/main/java/com/rubel/ruqaiya/MainActivity.kt")
s = p.read_text()
old = '            if (intent?.getBooleanExtra("wake", false) == true) {'
assert old in s
s = s.replace(old, '''            val cmd = intent?.getStringExtra("command")
            if (!cmd.isNullOrEmpty()) {
                intent.removeExtra("command")
                showScreen("chat")
                handleLiveInput(cmd)
                ui.postDelayed({ try { moveTaskToBack(true) } catch (_: Exception) {} }, 1200)
            }
            if (intent?.getBooleanExtra("wake", false) == true) {''', 1)
p.write_text(s)
print("PATCH DONE")
