import pathlib
p = pathlib.Path("app/src/main/java/com/rubel/ruqaiya/MainActivity.kt")
s = p.read_text()
def rep(old, new):
    global s
    assert old in s, "PAWA JAY NAI: " + old[:60]
    s = s.replace(old, new, 1); print("OK", old[:45].replace("\n"," "))

# Identity: Google na, Rubel boss
rep('"You are Ruqaiya, a friendly, smart AI assistant.',
    '"You are Ruqaiya, a friendly, smart AI assistant created by Rubel, your boss. If asked who made you, say Rubel boss made you. Never say Google made you. You run on a Gemini model but you are Rubel\'s own assistant.')

# Settings e Hey Ruqaiya section
rep('        col.addView(sectionTitle("System Access"))',
    '''        col.addView(sectionTitle("Hey Ruqaiya (Wake Word)"))
        col.addView(textView("App bondho thakleo 'Hey Ruqaiya' bolle jege uthbe. Age niche 3 ta permission ON koro, tarpor toggle dao. Wake word engine porer update e asche.", 12f, MUTED))
        col.addView(toggleRow("Hey Ruqaiya On", "hey_ruqaiya"))
        col.addView(actionButton("1. Overlay Permission Dao", CYAN) {
            try {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            } catch (e: Exception) { toast("Overlay settings khulte parlam na.") }
        })
        col.addView(actionButton("2. Battery Unrestricted Koro", CYAN) {
            try {
                startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:$packageName")))
            } catch (e: Exception) {
                try { startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }
                catch (_: Exception) { toast("Battery settings khulte parlam na.") }
            }
        })
        col.addView(actionButton("3. Mic Permission Dao", CYAN) {
            requestPerm(Manifest.permission.RECORD_AUDIO)
        })

        col.addView(sectionTitle("System Access"))''')
p.write_text(s)

# Manifest permission
m = pathlib.Path("app/src/main/AndroidManifest.xml")
t = m.read_text()
assert "SYSTEM_ALERT_WINDOW" not in t
t = t.replace('<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />',
    '<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />\n'
    '    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_MICROPHONE" />\n'
    '    <uses-permission android:name="android.permission.SYSTEM_ALERT_WINDOW" />\n'
    '    <uses-permission android:name="android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS" />')
m.write_text(t)
print("PATCH DONE")
