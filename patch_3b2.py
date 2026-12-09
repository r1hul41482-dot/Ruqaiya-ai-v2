import pathlib
p = pathlib.Path("app/src/main/java/com/rubel/ruqaiya/MainActivity.kt")
s = p.read_text()
def rep(old, new):
    global s
    assert old in s, "PAWA JAY NAI: " + old[:60]
    s = s.replace(old, new, 1); print("OK", old[:45].replace("\n"," "))

rep("    private var panelMode = false",
    "    private var panelMode = false\n    private var panelOpenedApp = false")

# App khulle pichone pathano bondho
rep("                    try { moveTaskToBack(true) } catch (_: Exception) {}",
    "                    try { if (!panelOpenedApp) moveTaskToBack(true) } catch (_: Exception) {}\n                    panelOpenedApp = false")

# Sob rokom bola bujhbe
rep('        for ((bn, en) in bnMap) lower = lower.replace(bn, en)',
    '''        for ((bn, en) in bnMap) lower = lower.replace(bn, en)
        lower = lower.replace("you tube", "youtube").replace("whats app", "whatsapp")
            .replace("khule de", "kholo").replace("khule dao", "kholo")
            .replace("khule", "kholo").replace("khul", "kholo")
            .replace("chalu koro", "open").replace("start koro", "open")
            .replace("chalao", "open").replace("?", "").trim()''')

# Instant chat uttor, API lagbe na
rep('                lower == "scroll down"',
    '''                lower.contains("ki korcho") || lower.contains("ki koro") ||
                lower.contains("কি করছ") -> "Boss, ami tomar kotha shunar jonnoi bose achi. Bolo, ki korte hobe?"
                lower.contains("kemon acho") || lower.contains("কেমন আছ") ->
                    "Ami valo achi boss. Tumi kemon acho?"
                lower.contains("tumi ke") || lower.contains("tomar nam ki") ->
                    "Ami Ruqaiya, tomar voice assistant boss."
                lower == "scroll down"''')

# App khula mark kora
rep('            val pkg = when (which) {',
    '            panelOpenedApp = true\n            val pkg = when (which) {')
rep('''                "camera" -> {
                    startActivity''',
    '''                "camera" -> {
                    panelOpenedApp = true
                    startActivity''')

# API proshne age janabe shuneche
rep("                sendToApi(said) { reply -> speak(reply) }",
    '''                if (panelMode) speak("Bujhlam boss, ektu darao...")
                sendToApi(said) { reply -> speak(reply) }''')

p.write_text(s)
print("PATCH DONE")
