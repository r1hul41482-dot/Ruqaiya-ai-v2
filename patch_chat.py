p="app/src/main/java/com/rubel/ruqaiya/MainActivity.kt"; s=open(p).read()
s=s.replace('val who = textView(if (isUser) "Boss" else "◉ Ruqaiya", 11f, CYAN, true)',
            'val who = textView(if (isUser) "◆ BOSS" else "◉ RUQAIYA", 10f, Color.parseColor("#E8C476"), true)')
s=s.replace('bubble.background = if (isUser) gradient(18) else rounded(CARD, 18, CYAN, 1)',
            'bubble.background = if (isUser) rounded(Color.argb(70,124,58,237), 6, Color.parseColor("#9D6BFF"), 1) else rounded(Color.argb(45,232,196,118), 6, Color.parseColor("#8A6D2F"), 1)')
open(p,"w").write(s); print("CHAT_DONE")
