import re
p="app/src/main/java/com/rubel/ruqaiya/MainActivity.kt"
s=open(p).read()
home=r'''
    private fun buildHome(): View {
        val scroll=ScrollView(this); scroll.setBackgroundColor(BG)
        val col=LinearLayout(this); col.orientation=LinearLayout.VERTICAL
        col.gravity=Gravity.CENTER_HORIZONTAL; col.setPadding(dp(20),dp(16),dp(20),dp(24))
        scroll.addView(col)
        val greet=textView("Assalamu alaikum, Boss",26f,WHITE,true); greet.gravity=Gravity.CENTER; col.addView(greet)
        val sub=textView("Boss asche, darbar boslo",14f,0xFFF5C86B.toInt(),true); sub.gravity=Gravity.CENTER; sub.setPadding(0,dp(4),0,dp(6)); col.addView(sub)
        val orbWrap=FrameLayout(this); val lp=LinearLayout.LayoutParams(dp(320),dp(320)); orbWrap.layoutParams=lp
        orbWrap.addView(GlowView(this,CYAN,0xFF12041F.toInt()),FrameLayout.LayoutParams(-1,-1))
        try{val a=ValueAnimator.ofFloat(1f,1.05f,1f);a.duration=2400;a.repeatCount=ValueAnimator.INFINITE
        a.addUpdateListener{val v=it.animatedValue as Float;orbWrap.scaleX=v;orbWrap.scaleY=v};a.start()}catch(_:Exception){}
        orbWrap.setOnClickListener{startVoice()}; col.addView(orbWrap)
        val data=listOf(
            Triple("📜","Hukum Dao","hukum dao"),Triple("📞","Phone Chalao","whatsapp kholo"),
            Triple("</>","Code Likho","code likho"),Triple("🛡","Guard On","guard on koro"))
        for(row in 0..1){
            val r=LinearLayout(this); r.orientation=LinearLayout.HORIZONTAL; r.setPadding(0,dp(12),0,0)
            for(c in 0..1){val d=data[row*2+c]
                val card=textView(d.first+10.toChar()+d.second,16f,SOFT,true); card.gravity=Gravity.CENTER
                card.setPadding(dp(8),dp(26),dp(8),dp(26)); card.background=rounded(CARD,22,0xFFF5C86B.toInt(),1)
                card.setOnClickListener{showScreen("chat");handleUserInput(d.third)}
                val clp=LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f)
                clp.leftMargin=dp(5); clp.rightMargin=dp(5); r.addView(card,clp)}
            col.addView(r,LinearLayout.LayoutParams(-1,ViewGroup.LayoutParams.WRAP_CONTENT))
        }
        val hint=textView("Crystal e tap = voice  •  theme purple bollei beguni hobe",11f,MUTED)
        hint.gravity=Gravity.CENTER; hint.setPadding(0,dp(18),0,0); col.addView(hint)
        return scroll
    }

'''
s,n=re.subn(r'\n    private fun buildHome\(\).*?(?=\n    // ================= chat)',"\n"+home,s,flags=re.S)
print("home",n)
if n==1:
    open(p,"w").write(s); print("LAYOUT_DONE")
else:
    print("LAYOUT_FAIL")
