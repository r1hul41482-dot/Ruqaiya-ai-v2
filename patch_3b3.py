import pathlib
w = pathlib.Path("app/src/main/java/com/rubel/ruqaiya/WakeService.kt")
t = w.read_text()
def repw(old, new):
    global t
    assert old in t, "WAKE PAWA JAY NAI: " + old[:60]
    t = t.replace(old, new, 1); print("OK", old[:45].replace("\n"," "))

# 1. Sudhu devil, pura kotha shune jagbe
repw('''"[\\"hey devil\\", \\"devil\\", \\"hey rookie\\", \\"okay rookie\\", \\"rookie\\", \\"[unk]\\"]"''',
     '''"[\\"hey devil\\", \\"devil\\", \\"[unk]\\"]"''')
repw('''        if (text.contains("devil") || text.contains("rookie") || text.contains("ruqaiya")) {''',
     '''        val clean = text.substringAfter("\\"text\\" : \\"", "").substringBefore("\\"").trim()
        if (clean == "devil" || clean == "hey devil") {''')
repw("    override fun onPartialResult(hypothesis: String?) { checkWake(hypothesis ?: \"\") }",
     "    override fun onPartialResult(hypothesis: String?) {}")

# 2. Uttor panel abar mic on korbe na
repw("    private fun showPanel() {", "    private fun showPanel(speakFirst: Boolean = true) {")
repw("            speakThenListen()\n        } catch (_: Exception) {}",
     "            if (speakFirst) speakThenListen()\n        } catch (_: Exception) {}")
repw("                if (panel == null) showPanel()",
     "                if (panel == null) showPanel(false)")
w.write_text(t)

p = pathlib.Path("app/src/main/java/com/rubel/ruqaiya/MainActivity.kt")
s = p.read_text()
def rep(old, new):
    global s
    assert old in s, "MAIN PAWA JAY NAI: " + old[:60]
    s = s.replace(old, new, 1); print("OK", old[:45].replace("\n"," "))

# 3. App adrishyo thakbe, samne ashle thik hobe
rep("        try { refreshPermissions() } catch (_: Exception) {}",
    """        try { refreshPermissions() } catch (_: Exception) {}
        if (intent?.getStringExtra("command").isNullOrEmpty()) {
            try {
                val lp0 = window.attributes; lp0.alpha = 1f; window.attributes = lp0
            } catch (_: Exception) {}
        }""")
rep("""                    panelOpenedApp = false
                    ui.postDelayed({
                        try {
                            val lp2 = window.attributes
                            lp2.alpha = 1f
                            window.attributes = lp2
                        } catch (_: Exception) {}
                    }, 800)
                }, 150)""",
    """                    panelOpenedApp = false
                }, 400)""")

# 4. Jekono app naam dhore khola
rep("                else -> null\n            }",
    "                else -> tryOpenNamedApp(lower)\n            }")
rep("    private fun openApp(which: String) {",
    '''    private fun tryOpenNamedApp(lower: String): String? {
        if (!lower.contains("open") && !lower.contains("kholo")) return null
        val name = lower.replace("open", "").replace("kholo", "")
            .replace("koro", "").replace(" dao", "").replace(" de", "")
            .replace(" app", "").trim()
        if (name.length < 2) return null
        return try {
            val apps = packageManager.getInstalledApplications(0)
            var best: android.content.pm.ApplicationInfo? = null
            for (a in apps) {
                val label = packageManager.getApplicationLabel(a).toString().lowercase(Locale.ROOT)
                if (label == name) { best = a; break }
                if (label.contains(name) && best == null) best = a
            }
            val target = best ?: return "$name app ta khuje pelam na boss."
            val i = packageManager.getLaunchIntentForPackage(target.packageName)
                ?: return "$name khola jay na boss."
            panelOpenedApp = true
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(i)
            packageManager.getApplicationLabel(target).toString() + " kholchi boss."
        } catch (e: Exception) { "App khulte parlam na: " + (e.message ?: "") }
    }

    private fun openApp(which: String) {''')
p.write_text(s)

# 5. Sob app dekhar permission
m = pathlib.Path("app/src/main/AndroidManifest.xml")
ms = m.read_text()
if "QUERY_ALL_PACKAGES" not in ms:
    ms = ms.replace("</manifest>",
        '    <uses-permission android:name="android.permission.QUERY_ALL_PACKAGES" />\n</manifest>', 1)
    m.write_text(ms)
print("PATCH DONE")
