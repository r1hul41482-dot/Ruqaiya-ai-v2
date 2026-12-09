import pathlib
w = pathlib.Path("app/src/main/java/com/rubel/ruqaiya/WakeService.kt")
t = w.read_text()
old = 'val rec = Recognizer(model, 16000.0f, "[\\"hey ruqaiya\\", \\"ruqaiya\\", \\"[unk]\\"]")'
assert old in t, "grammar line nai"
t = t.replace(old, 'val rec = Recognizer(model, 16000.0f, "[\\"hey ruqaiya\\", \\"okay ruqaiya\\", \\"hello ruqaiya\\", \\"ruqaiya\\", \\"[unk]\\"]")')
t = t.replace('if (text.contains("ruqaiya"))',
              'if (text.contains("ruqaiya") || text.contains("rukaiya") || text.contains("ruqaya"))')
w.write_text(t)
print("OK wake grammar")

p = pathlib.Path("app/src/main/java/com/rubel/ruqaiya/MainActivity.kt")
s = p.read_text()
old2 = '''                toast("Ji boss, shunchi!")
                liveVoiceOn = true
                ui.postDelayed({ try { startListeningInternal() } catch (_: Exception) {} }, 900)'''
assert old2 in s, "wake block nai"
s = s.replace(old2, '''                toast("Ji boss, shunchi!")
                try { speak("Ji boss, shunchi") } catch (_: Exception) {}
                liveVoiceOn = true
                ui.postDelayed({ try { startListeningInternal() } catch (_: Exception) {} }, 1800)''')
p.write_text(s)
print("PATCH DONE")
