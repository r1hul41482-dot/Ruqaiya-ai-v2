import pathlib
w = pathlib.Path("app/src/main/java/com/rubel/ruqaiya/WakeService.kt")
t = w.read_text()
old = 'val rec = Recognizer(model, 16000.0f, "[\\"hey rookie\\", \\"okay rookie\\", \\"hello rookie\\", \\"rookie\\", \\"hey rock\\", \\"[unk]\\"]")'
assert old in t
t = t.replace(old, 'val rec = Recognizer(model, 16000.0f, "[\\"hey devil\\", \\"devil\\", \\"hey rookie\\", \\"okay rookie\\", \\"rookie\\", \\"[unk]\\"]")')
t = t.replace('if (text.contains("rookie") || text.contains("ruqaiya"))',
              'if (text.contains("devil") || text.contains("rookie") || text.contains("ruqaiya"))')
t = t.replace('.setContentText("\'Hey Ruqaiya\' bollei jege uthbo")',
              '.setContentText("\'Hey Devil\' ba \'Hey Ruqaiya\' bollei jege uthbo")')
w.write_text(t)
print("PATCH DONE")
