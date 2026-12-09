import pathlib
p = pathlib.Path("app/src/main/java/com/rubel/ruqaiya/MainActivity.kt")
s = p.read_text()
def rep(old, new):
    global s
    assert old in s, "PAWA JAY NAI: " + old[:60]
    s = s.replace(old, new, 1); print("OK", old[:45].replace("\n"," "))

# Model download button
rep('        col.addView(toggleRow("Hey Ruqaiya On", "hey_ruqaiya"))',
    '''        col.addView(actionButton("Voice Model Download Koro (40MB)", PURPLE) { downloadWakeModel() })
        col.addView(toggleRow("Hey Ruqaiya On", "hey_ruqaiya"))''')

# Toggle diye service on/off
rep('                if (key == "torch_shortcut" && now) toast("Torch shortcut ON")',
    '''                if (key == "torch_shortcut" && now) toast("Torch shortcut ON")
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
                }''')

# Wake hoile mic auto on
rep('''    override fun onResume() {
        super.onResume()
        try { refreshPermissions() } catch (_: Exception) {}
    }''',
    '''    override fun onResume() {
        super.onResume()
        try { refreshPermissions() } catch (_: Exception) {}
        try {
            if (intent?.getBooleanExtra("wake", false) == true) {
                intent.removeExtra("wake")
                showScreen("chat")
                toast("Ji boss, shunchi!")
                liveVoiceOn = true
                ui.postDelayed({ try { startListeningInternal() } catch (_: Exception) {} }, 900)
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
    }''')
p.write_text(s)

# Manifest e service
m = pathlib.Path("app/src/main/AndroidManifest.xml")
t = m.read_text()
assert "WakeService" not in t
t = t.replace("</application>",
    '''        <service
            android:name=".WakeService"
            android:exported="false"
            android:foregroundServiceType="microphone" />
    </application>''')
m.write_text(t)

# Vosk library
g = pathlib.Path("app/build.gradle")
gt = g.read_text()
assert "vosk" not in gt
gt = gt.replace("dependencies {",
    "dependencies {\n    implementation 'com.alphacephei:vosk-android:0.3.47'\n    implementation 'net.java.dev.jna:jna:5.13.0@aar'", 1)
g.write_text(gt)
print("PATCH DONE")
