p="app/src/main/java/com/rubel/ruqaiya/DevilBrain.kt"; s=open(p).read()
s=s.replace('fun accent(p:SharedPreferences):Int=(THEMES[p.getString("ruqaiya_theme","purple")]?:0xFFA855F7).toInt()',
            'fun accent(p:SharedPreferences):Int=0xFFA855F7.toInt()')
open(p,"w").write(s)
p="app/src/main/java/com/rubel/ruqaiya/MainActivity.kt"; s=open(p).read()
s=s.replace("LinearLayout.LayoutParams(dp(72),dp(56))","LinearLayout.LayoutParams(dp(56),dp(56))")
s=s.replace("intArrayOf(glow,core,Color.TRANSPARENT),floatArrayOf(0f,0.30f,1f)",
            "intArrayOf(glow,0x55A855F7,Color.TRANSPARENT),floatArrayOf(0f,0.35f,0.75f)")
open(p,"w").write(s)
print("FINAL_DONE")
