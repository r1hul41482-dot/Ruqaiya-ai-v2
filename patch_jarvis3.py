import pathlib, re
w = pathlib.Path("app/src/main/java/com/rubel/ruqaiya/WakeService.kt"); t = w.read_text()
def rw(o,n):
    global t; assert o in t, "NAI: "+o[:50]; t=t.replace(o,n,1); print("OK",o[:40])
# Choto Jarvis bar
rw("root.setPadding((24*d).toInt(), (20*d).toInt(), (24*d).toInt(), (28*d).toInt())",
   "root.setPadding((16*d).toInt(), (10*d).toInt(), (16*d).toInt(), (12*d).toInt())")
rw('title.textSize = 13f','title.textSize = 11f')
rw('panelText?.textSize = 18f','panelText?.textSize = 16f')
rw("panelText?.setPadding(0, (10*d).toInt(), 0, (16*d).toInt())",
   "panelText?.setPadding(0, (4*d).toInt(), 0, (8*d).toInt())")
rw('panelMic?.textSize = 30f','panelMic?.textSize = 22f')
rw("val ms = (56*d).toInt()","val ms = (44*d).toInt()")
rw("WindowManager.LayoutParams.MATCH_PARENT,",
   "(resources.displayMetrics.widthPixels * 0.88).toInt(),")
rw("lp.gravity = Gravity.BOTTOM",
   "lp.gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL\n            lp.y = (24*d).toInt()")
t = t.replace("12000","7000").replace("10000","7000")
w.write_text(t)

m = pathlib.Path("app/src/main/java/com/rubel/ruqaiya/MainActivity.kt"); s = m.read_text()
def rm(o,n):
    global s; assert o in s, "NAI: "+o[:50]; s=s.replace(o,n,1); print("OK",o[:40])
# Bangla likho
rm('lower.contains("likho") -> {',
   'lower.contains("likho") || lower.contains("লিখো") || lower.contains("লেখো") -> {')
rm('val text = lower.substringAfter("likho").trim()',
   'val text = lower.replace("লিখো","likho").replace("লেখো","likho").substringAfter("likho").trim()')
# Bangla click/chap
rm('''lower.contains("chap de") || lower.contains("click") ||
                lower.contains("tap koro") -> {''',
   '''lower.contains("chap de") || lower.contains("click") ||
                lower.contains("tap koro") || lower.contains("ক্লিক") ||
                lower.contains("চাপ দে") || lower.contains("চাপ দাও") -> {''')
rm('''val target = lower.replace("chap de", "").replace("click koro", "")''',
   '''val target = lower.replace("সার্চ","search").replace("ফলো","follow")
                        .replace("হোম","home").replace("ব্যাক","back").replace("লাইক","like")
                        .replace("ক্লিক করো","").replace("ক্লিক","").replace("চাপ দে","").replace("চাপ দাও","")
                        .replace("chap de", "").replace("click koro", "")''')
m.write_text(s)
print("PATCH DONE")
