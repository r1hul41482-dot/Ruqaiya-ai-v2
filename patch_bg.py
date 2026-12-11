import re
p="app/src/main/java/com/rubel/ruqaiya/MainActivity.kt"; s=open(p).read()
home=r'''
    private fun buildHome(): View {
        val root=FrameLayout(this); root.setBackgroundColor(Color.BLACK)
        val img=ImageView(this); img.scaleType=ImageView.ScaleType.FIT_XY
        try{val bmp=android.graphics.BitmapFactory.decodeResource(resources,R.drawable.home_bg)
            img.setImageBitmap(android.graphics.Bitmap.createBitmap(bmp,0,0,bmp.width,(bmp.height*0.88f).toInt()))}catch(_:Exception){}
        root.addView(img,FrameLayout.LayoutParams(-1,-1))
        val col=LinearLayout(this); col.orientation=LinearLayout.VERTICAL
        fun zone(w:Float,act:()->Unit):View{val v=View(this);v.setOnClickListener{act()}
            v.layoutParams=LinearLayout.LayoutParams(-1,0,w);return v}
        col.addView(zone(0.30f){})
        col.addView(zone(0.34f){startVoice()})
        val cmds=listOf("hukum dao","whatsapp kholo","code likho","guard on koro")
        for(row in 0..1){val r=LinearLayout(this);r.orientation=LinearLayout.HORIZONTAL
            r.layoutParams=LinearLayout.LayoutParams(-1,0,0.11f)
            for(c in 0..1){val cmd=cmds[row*2+c];val v=View(this)
                v.setOnClickListener{showScreen("chat");handleUserInput(cmd)}
                v.layoutParams=LinearLayout.LayoutParams(0,-1,1f);r.addView(v)}
            col.addView(r)}
        col.addView(zone(0.14f){})
        root.addView(col,FrameLayout.LayoutParams(-1,-1))
        return root
    }

'''
s,n=re.subn(r'\n    private fun buildHome\(\).*?(?=\n    // ================= chat)',"\n"+home,s,flags=re.S)
print("home",n)
if n==1: open(p,"w").write(s); print("BG_DONE")
