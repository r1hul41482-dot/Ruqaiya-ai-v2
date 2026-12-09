import pathlib

# ---- MainActivity: fallback + Bangla command ----
p = pathlib.Path("app/src/main/java/com/rubel/ruqaiya/MainActivity.kt")
s = p.read_text()
def rep(old, new):
    global s
    assert old in s, "PAWA JAY NAI: " + old[:60]
    s = s.replace(old, new, 1); print("OK", old[:45].replace("\n"," "))

# 503 / timeout hoileo next model try korbe, sudhu key vul hoile thambe
rep("if (r.code != 404 && r.code != 429) break",
    "if (r.code == 400 || r.code == 401 || r.code == 403) break")

# Bangla word -> English, jate local command bujhe
rep("        val lower = raw.lowercase(Locale.ROOT)",
    """        var lower = raw.lowercase(Locale.ROOT)
        val bnMap = mapOf(
            "ওপেন" to "open", "খোলো" to "kholo", "খুলো" to "kholo", "খোল" to "kholo",
            "চালু" to "open", "হোয়াটসঅ্যাপ" to "whatsapp", "হোয়াটস অ্যাপ" to "whatsapp",
            "ইউটিউব" to "youtube", "ক্যামেরা" to "camera", "ক্রোম" to "chrome",
            "সেটিংস" to "settings", "টর্চ" to "torch", "জ্বালাও" to "on", "জালাও" to "on",
            "বন্ধ" to "off", "নিভাও" to "off", "ব্যাটারি" to "battery",
            "কয়টা বাজে" to "koyta baje", "সময়" to "time koto", "কল করো" to "call koro",
            "ব্যাক" to "back", "হোম" to "home", "নিচে" to "niche scroll", "উপরে" to "upore scroll"
        )
        for ((bn, en) in bnMap) lower = lower.replace(bn, en)""")
p.write_text(s)

# ---- build.gradle: permanent chabi + auto version ----
g = pathlib.Path("app/build.gradle")
t = g.read_text()
def grep_(old, new):
    global t
    assert old in t, "GRADLE PAWA JAY NAI: " + old[:60]
    t = t.replace(old, new, 1); print("OK gradle", old[:45].replace("\n"," "))

grep_("        versionCode 1",
      '        versionCode (System.getenv("GITHUB_RUN_NUMBER")?.toInteger() ?: 1) + 100')
grep_("    buildTypes {",
      """    signingConfigs {
        ruqaiya {
            storeFile file("../ruqaiya.keystore")
            storePassword "ruqaiya123"
            keyAlias "ruqaiya"
            keyPassword "ruqaiya123"
        }
    }

    buildTypes {""")
grep_("""        debug {
            // debug signing only""",
      """        debug {
            signingConfig signingConfigs.ruqaiya
            // debug signing only""")
g.write_text(t)
print("PATCH DONE")
