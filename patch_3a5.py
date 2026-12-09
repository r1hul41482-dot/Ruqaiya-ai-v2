import pathlib, re
w = pathlib.Path("app/src/main/java/com/rubel/ruqaiya/WakeService.kt")
t = w.read_text()

t, n = re.subn(r'val rec = Recognizer\(model, 16000\.0f, ".*?"\)',
    r'val rec = Recognizer(model, 16000.0f, "[\"hey devil\", \"devil\", \"hey rookie\", \"okay rookie\", \"rookie\", \"[unk]\"]")', t)
print("grammar", n)

t, n = re.subn(r'if \(text\.contains\("ruqaiya"\).*?\) \{',
    'if (text.contains("devil") || text.contains("rookie") || text.contains("ruqaiya")) {', t)
print("check", n)

t = t.replace("        handler.post { showOrb() }\n", "", 1)
print("orb always off")

if "handler.post { showOrb() }" not in t.split("waking = true")[1][:200]:
    t = t.replace("""            waking = true
            try { speech?.stop() } catch (_: Exception) {}""",
        """            waking = true
            try { speech?.stop() } catch (_: Exception) {}
            handler.post { showOrb() }""", 1)
    print("orb on wake")

t = t.replace("handler.postDelayed({ waking = false; Thread { startListening() }.start() }, 25000)",
              "handler.postDelayed({ waking = false; hideOrb(); Thread { startListening() }.start() }, 25000)")
w.write_text(t)
print("PATCH DONE")
