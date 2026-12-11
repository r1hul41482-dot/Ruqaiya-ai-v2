p="app/src/main/java/com/rubel/ruqaiya/MainActivity.kt"
s=open(p).read(); nl=chr(10); bs=chr(92)
s=s.replace('d.first+"'+nl+'"+d.second','d.first+"'+bs+'n"+d.second')
for a,b in [("⌂","Home"),("✦","Discover"),("⚙","Settings")]:
    s=s.replace('"'+a+nl+b+'"','"'+a+bs+'n'+b+'"')
open(p,"w").write(s)
print("FIX_DONE")
