import re
p="app/src/main/java/com/rubel/ruqaiya/MainActivity.kt"
s=open(p).read()

header=r'''
    private fun buildHeader(): View {
        val h=LinearLayout(this); h.orientation=LinearLayout.HORIZONTAL
        h.gravity=Gravity.CENTER_VERTICAL; h.setPadding(dp(18),dp(14),dp(18),dp(6)); h.setBackgroundColor(BG)
        val pill=textView("◈  Ruqaiya  •  AI Assistant",13f,SOFT,true)
        pill.gravity=Gravity.CENTER; pill.setPadding(dp(16),dp(8),dp(16),dp(8))
        pill.background=rounded(CARD,24,STROKE,1)
        h.addView(pill,LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f))
        modelSubtitle=textView(prefs.getString("model",DEFAULT_MODEL)?:DEFAULT_MODEL,1f,BG)
        val gear=textView("⚙",20f,0xFFF5C86B.toInt(),true)
        gear.gravity=Gravity.CENTER; gear.setPadding(dp(14),dp(6),dp(4),dp(6))
        gear.setOnClickListener{showScreen("settings")}; h.addView(gear)
        return h
    }

'''
s,n1=re.subn(r'\n    private fun buildHeader\(\).*?(?=\n    // ================= live voice button)',"\n"+header,s,flags=re.S)

home=r'''
    private fun buildHome(): View {
        val scroll=ScrollView(this); scroll.setBackgroundColor(BG)
        val col=LinearLayout(this); col.orientation=LinearLayout.VERTICAL
        col.gravity=Gravity.CENTER_HORIZONTAL; col.setPadding(dp(20),dp(10),dp(20),dp(24))
        scroll.addView(col)
        val mood=textView("Mood: "+(try{DevilBrain.moodName(prefs)}catch(_:Exception){"normal"}),11f,MUTED,true)
        mood.gravity=Gravity.CENTER; col.addView(mood)
        val orbWrap=FrameLayout(this); val lp=LinearLayout.LayoutParams(dp(310),dp(310)); lp.topMargin=dp(4); orbWrap.layoutParams=lp
        orbWrap.addView(GlowView(this,CYAN,0xFF12041F.toInt()),FrameLayout.LayoutParams(-1,-1))
        try{val a=ValueAnimator.ofFloat(1f,1.05f,1f);a.duration=2400;a.repeatCount=ValueAnimator.INFINITE
        a.addUpdateListener{val v=it.animatedValue as Float;orbWrap.scaleX=v;orbWrap.scaleY=v};a.start()}catch(_:Exception){}
        orbWrap.setOnClickListener{startVoice()}; col.addView(orbWrap)
        val greet=textView("Assalamu alaikum, Boss",24f,WHITE,true); greet.gravity=Gravity.CENTER; greet.setPadding(0,dp(8),0,dp(4)); col.addView(greet)
        val sub=textView("Boss asche, darbar boslo",14f,0xFFF5C86B.toInt(),true); sub.gravity=Gravity.CENTER; sub.setPadding(0,0,0,dp(16)); col.addView(sub)
        val askBar=LinearLayout(this); askBar.orientation=LinearLayout.HORIZONTAL; askBar.gravity=Gravity.CENTER_VERTICAL
        askBar.setPadding(dp(16),dp(4),dp(6),dp(4)); askBar.background=rounded(CARD,30,STROKE,1)
        val ask=EditText(this); ask.hint="✦  Hukum dao, Boss..."; ask.setTextColor(WHITE); ask.setHintTextColor(MUTED); ask.textSize=15f; ask.background=null
        askBar.addView(ask,LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f))
        val send=textView("➤",18f,WHITE,true); send.gravity=Gravity.CENTER; send.setPadding(dp(16),dp(10),dp(16),dp(10)); send.background=gradient(24)
        send.setOnClickListener{val q=ask.text.toString().trim(); if(q.isNotEmpty()){ask.setText("");showScreen("chat");handleUserInput(q)}}
        askBar.addView(send); col.addView(askBar,LinearLayout.LayoutParams(-1,ViewGroup.LayoutParams.WRAP_CONTENT))
        val data=listOf(
            Triple("📜","Hukum Dao","hukum dao"),Triple("📞","Phone Chalao","whatsapp kholo"),
            Triple("</>","Code Likho","code likho"),Triple("🛡","Guard On","guard on koro"))
        for(row in 0..1){
            val r=LinearLayout(this); r.orientation=LinearLayout.HORIZONTAL; r.setPadding(0,dp(12),0,0)
            for(c in 0..1){val d=data[row*2+c]
                val card=textView(d.first+"\n"+d.second,16f,SOFT,true); card.gravity=Gravity.CENTER
                card.setPadding(dp(8),dp(26),dp(8),dp(26)); card.background=rounded(CARD,22,STROKE,1)
                card.setOnClickListener{showScreen("chat");handleUserInput(d.third)}
                val clp=LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f)
                clp.leftMargin=dp(5); clp.rightMargin=dp(5); r.addView(card,clp)}
            col.addView(r,LinearLayout.LayoutParams(-1,ViewGroup.LayoutParams.WRAP_CONTENT))
        }
        val hint=textView("Crystal e tap = voice  •  theme blue bollei rong bodlabe",11f,MUTED)
        hint.gravity=Gravity.CENTER; hint.setPadding(0,dp(18),0,0); col.addView(hint)
        return scroll
    }

'''
s,n2=re.subn(r'\n    private fun buildHome\(\).*?(?=\n    // ================= chat)',"\n"+home,s,flags=re.S)

nav=r'''
    private fun buildNav(): LinearLayout {
        val nav=LinearLayout(this); nav.orientation=LinearLayout.HORIZONTAL
        nav.setBackgroundColor(CARD); nav.setPadding(dp(10),dp(8),dp(10),dp(10)); nav.gravity=Gravity.CENTER_VERTICAL
        val items=listOf("home" to "⌂\nHome","history" to "✦\nDiscover","voice" to "◈","settings" to "⚙\nSettings")
        for((id,label) in items){
            val tv=textView(label,if(id=="voice")30f else 12f,if(id=="voice")0xFFF5C86B.toInt() else MUTED,true)
            tv.gravity=Gravity.CENTER; tv.tag=id
            tv.setPadding(0,if(id=="voice")dp(10) else dp(8),0,if(id=="voice")dp(10) else dp(8))
            if(id=="voice") tv.background=gradient(30)
            tv.setOnClickListener{if(id=="voice")toggleLiveVoice() else showScreen(id)}
            val lp=LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f)
            if(id=="voice"){lp.leftMargin=dp(14);lp.rightMargin=dp(14)}
            nav.addView(tv,lp)
        }
        return nav
    }

'''
s,n3=re.subn(r'\n    private fun buildNav\(\).*?(?=\n    private fun showScreen)',"\n"+nav,s,flags=re.S)

glow=r'''
    private inner class GlowView(context: Context, private val core: Int, private val glow: Int) : View(context) {
        private val paint=Paint(Paint.ANTI_ALIAS_FLAG); private var angle=0f
        init{try{val a=ValueAnimator.ofFloat(0f,360f);a.duration=14000;a.repeatCount=ValueAnimator.INFINITE
        a.interpolator=android.view.animation.LinearInterpolator()
        a.addUpdateListener{angle=it.animatedValue as Float;invalidate()};a.start()}catch(_:Exception){}}
        override fun onDraw(canvas: Canvas){try{
            val cx=width/2f; val cy=height/2f; val r=minOf(width,height)/2f; val gold=0xFFF5C86B.toInt()
            paint.style=Paint.Style.FILL
            paint.shader=RadialGradient(cx,cy,r,intArrayOf(glow,core,Color.TRANSPARENT),floatArrayOf(0f,0.45f,1f),Shader.TileMode.CLAMP)
            canvas.drawCircle(cx,cy,r,paint); paint.shader=null
            paint.style=Paint.Style.STROKE
            val rings=listOf(Triple(0.96f,2f,1f),Triple(0.86f,5f,-1.6f),Triple(0.74f,1.5f,2.2f))
            for((idx,ring) in rings.withIndex()){
                paint.color=if(idx==1)core else gold; paint.alpha=200; paint.strokeWidth=ring.second
                val rr=r*ring.first; val rect=android.graphics.RectF(cx-rr,cy-rr,cx+rr,cy+rr)
                for(i in 0 until 6) canvas.drawArc(rect,angle*ring.third+i*60f,38f,false,paint)
            }
            paint.color=gold; paint.alpha=160; paint.strokeWidth=2f
            for(i in 0 until 48){val a=Math.toRadians(i*7.5+angle*0.5); val r1=r*0.90f; val r2=r*if(i%4==0)0.96f else 0.93f
                canvas.drawLine(cx+(r1*Math.cos(a)).toFloat(),cy+(r1*Math.sin(a)).toFloat(),cx+(r2*Math.cos(a)).toFloat(),cy+(r2*Math.sin(a)).toFloat(),paint)}
            paint.alpha=255; val s2=r*0.62f; val path=android.graphics.Path()
            path.moveTo(cx,cy+s2*0.95f)
            path.cubicTo(cx-s2*1.25f,cy+s2*0.15f,cx-s2*0.95f,cy-s2*0.85f,cx-s2*0.42f,cy-s2*0.85f)
            path.cubicTo(cx-s2*0.12f,cy-s2*0.85f,cx,cy-s2*0.55f,cx,cy-s2*0.35f)
            path.cubicTo(cx,cy-s2*0.55f,cx+s2*0.12f,cy-s2*0.85f,cx+s2*0.42f,cy-s2*0.85f)
            path.cubicTo(cx+s2*0.95f,cy-s2*0.85f,cx+s2*1.25f,cy+s2*0.15f,cx,cy+s2*0.95f); path.close()
            paint.style=Paint.Style.FILL; paint.alpha=95
            paint.shader=android.graphics.LinearGradient(cx-s2,cy-s2,cx+s2,cy+s2,intArrayOf(core,Color.TRANSPARENT,gold),floatArrayOf(0f,0.55f,1f),Shader.TileMode.CLAMP)
            canvas.drawPath(path,paint); paint.shader=null; paint.alpha=255
            paint.style=Paint.Style.STROKE; paint.strokeWidth=3f; paint.color=gold; canvas.drawPath(path,paint)
            paint.strokeWidth=1.5f; paint.color=core
            val pts=listOf(cx to cy-s2*0.35f,cx-s2*0.42f to cy-s2*0.85f,cx+s2*0.42f to cy-s2*0.85f,cx-s2*0.95f to cy,cx+s2*0.95f to cy,cx to cy+s2*0.95f,cx to cy+s2*0.1f)
            for(i in pts.indices) for(j in i+1 until pts.size) canvas.drawLine(pts[i].first,pts[i].second,pts[j].first,pts[j].second,paint)
            paint.style=Paint.Style.FILL; paint.color=Color.WHITE
            for(pt in pts) canvas.drawCircle(pt.first,pt.second,4f,paint)
            canvas.drawCircle(cx,cy+s2*0.1f,7f,paint)
        }catch(_:Exception){}}
    }
'''
s,n4=re.subn(r'\n    private inner class GlowView.*?\n    \}\n',"\n"+glow+"\n",s,count=1,flags=re.S)
print("header",n1,"home",n2,"nav",n3,"glow",n4)
if n1==n2==n3==n4==1:
    open(p,"w").write(s); print("PATCH_DONE")
else:
    print("PATCH_FAIL file lekha hoy nai")
