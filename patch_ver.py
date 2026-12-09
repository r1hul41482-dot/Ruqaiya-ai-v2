import pathlib
g = pathlib.Path("app/build.gradle")
t = g.read_text()
old = '        versionCode (System.getenv("GITHUB_RUN_NUMBER")?.toInteger() ?: 1) + 100'
assert old in t, "line pai nai"
t = t.replace(old, '        versionCode 100 + (System.getenv("GITHUB_RUN_NUMBER") ?: "1").toInteger()')
g.write_text(t)
print("FIX DONE")
