import pathlib
p = pathlib.Path("app/src/main/java/com/rubel/ruqaiya/MainActivity.kt")
s = p.read_text()

def rep(old, new):
    global s
    assert old in s, "PAWA JAY NAI: " + old[:60]
    s = s.replace(old, new, 1)
    print("OK:", old[:50].replace("\n"," "))

rep("    private var liveVoiceOn = false",
    "    private var liveVoiceOn = false\n    private var listening = false\n    private var voiceRetry = 0")

rep("""            liveVoiceOn = false
            stopSpeaking()""",
    """            liveVoiceOn = false
            listening = false
            voiceRetry = 0
            stopSpeaking()""")

rep("""    private fun startListeningInternal() {
        if (!liveVoiceOn) return
        try {
            if (speaking) return""",
    """    private fun startListeningInternal() {
        if (!liveVoiceOn || listening || speaking) return
        try {
            listening = true""")

rep('i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)',
    'i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)\n            i.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 1500L)\n            i.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 1800L)\n            i.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1200L)')

rep("""        } catch (e: Exception) {
            ui.postDelayed({ startListeningInternal() }, 1000)
        }""",
    """        } catch (e: Exception) {
            listening = false
            ui.postDelayed({ startListeningInternal() }, 2000)
        }""")

rep("""            override fun onError(error: Int) {
                if (!liveVoiceOn) return
                // NO_MATCH / SPEECH_TIMEOUT / NETWORK / BUSY -> just restart
                ui.postDelayed({ startListeningInternal() }, 1000)
            }""",
    """            override fun onError(error: Int) {
                listening = false
                if (!liveVoiceOn || speaking) return
                voiceRetry++
                if (voiceRetry >= 3) {
                    toast("Kichu shunlam na boss, Live Voice off korlam. Abar tap koro.")
                    stopLiveVoice()
                    return
                }
                ui.postDelayed({ startListeningInternal() }, 1800L + voiceRetry * 700L)
            }""")

rep("""            override fun onResults(results: Bundle?) {
                if (!liveVoiceOn) return""",
    """            override fun onResults(results: Bundle?) {
                listening = false
                if (!liveVoiceOn) return""")

rep("""                if (said.isEmpty()) {
                    ui.postDelayed({ startListeningInternal() }, 800)
                    return
                }
                handleLiveInput(said)""",
    """                if (said.isEmpty()) {
                    voiceRetry++
                    if (voiceRetry >= 3) { stopLiveVoice(); return }
                    ui.postDelayed({ startListeningInternal() }, 1800)
                    return
                }
                voiceRetry = 0
                handleLiveInput(said)""")

s = s.replace("ui.postDelayed({ startListeningInternal() }, 250)",
              "ui.postDelayed({ startListeningInternal() }, 1200)")
s = s.replace("ui.postDelayed({ startListeningInternal() }, 400)",
              "ui.postDelayed({ startListeningInternal() }, 1500)")

p.write_text(s)
print("PATCH DONE")
