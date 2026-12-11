p="app/src/main/java/com/rubel/ruqaiya/MainActivity.kt"; s=open(p).read()
# subtitle crystal er niche
s=s.replace("sub.setPadding(0,dp(4),0,dp(6)); col.addView(sub)","sub.setPadding(0,dp(2),0,dp(6))")
s=s.replace("orbWrap.setOnClickListener{startVoice()}; col.addView(orbWrap)",
            "orbWrap.setOnClickListener{startVoice()}; col.addView(orbWrap); col.addView(sub)")
# card sonali lekha, kom gol corner
s=s.replace("val card=textView(d.first+10.toChar()+d.second,16f,SOFT,true)",
            "val card=textView(d.first+10.toChar()+d.second,16f,0xFFF5C86B.toInt(),true)")
s=s.replace("card.background=rounded(CARD,22,0xFFF5C86B.toInt(),1)",
            "card.background=rounded(CARD,14,0xFFF5C86B.toInt(),1)")
# nav 5 button
s=s.replace('val items=listOf("home" to "⌂\\nHome","history" to "✦\\nDiscover","voice" to "◈","settings" to "⚙\\nSettings")',
            'val items=listOf("home" to "⌂\\nHome","history" to "✦\\nDiscover","voice" to "◈","chat" to "✦\\nChat","settings" to "⚙\\nSettings")')
# crystal 3D facet: center theke triangle fill
old="""            paint.style=Paint.Style.STROKE; paint.strokeWidth=3f; paint.color=gold; canvas.drawPath(path,paint)"""
new="""            val cen=cx to cy+s2*0.1f
            val rim=listOf(cx-s2*0.42f to cy-s2*0.85f,cx+s2*0.42f to cy-s2*0.85f,cx+s2*0.95f to cy,cx to cy+s2*0.95f,cx-s2*0.95f to cy)
            for(i in rim.indices){val a=rim[i];val b=rim[(i+1)%rim.size]
                val tri=android.graphics.Path(); tri.moveTo(cen.first,cen.second); tri.lineTo(a.first,a.second); tri.lineTo(b.first,b.second); tri.close()
                paint.style=Paint.Style.FILL; paint.alpha=if(i%2==0)70 else 35
                paint.color=if(i%2==0)core else gold; canvas.drawPath(tri,paint)}
            paint.alpha=255
            paint.style=Paint.Style.STROKE; paint.strokeWidth=3f; paint.color=gold; canvas.drawPath(path,paint)"""
print("facet",s.count(old)); s=s.replace(old,new)
open(p,"w").write(s); print("PIC2_DONE")
