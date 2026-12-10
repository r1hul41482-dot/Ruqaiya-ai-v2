package com.rubel.ruqaiya
import android.content.SharedPreferences
object DevilBrain {
 fun feeling(raw:String):String{ val l=raw.lowercase()
  return when{
   Regex("(ami parbo|ami korbo|ami jitbo|boss mode|dekhe nibo)").containsMatchIn(l)->"Boss Mode"
   Regex("(dhur|faltu|rag|mejaj|birokto|chup)").containsMatchIn(l)->"Rag"
   Regex("(hobe to|parbo to|tension|chinta|bhoy|voy|nervous)").containsMatchIn(l)->"Tension"
   Regex("(valo lagtase na|bhalo lagtase na|valo lagche na|mon kharap|sad|upset|kanna|dukkho)").containsMatchIn(l)->"Mon Kharap"
   Regex("(boring|ghum pay|klanto|tired|sleepy|bore lag)").containsMatchIn(l)->"Boring"
   Regex("(haha|moja lagtase|khusi|happy|awesome|great|shabash|darun)").containsMatchIn(l)->"Khusi"
   Regex("(miss kori|tui amar|ador kori)").containsMatchIn(l)->"Care"
   else->"Normal" } }
 fun immediate(p:SharedPreferences,raw:String):String?{
  val f=feeling(raw); val l=raw.lowercase()
  if(f!="Normal") p.edit().putString("last_feeling",f)
    .putLong("last_feeling_at",System.currentTimeMillis()).apply()
  if(Regex("(thik bolsos|valo laglo|tui khub valo|good job|shabash|thanks|thank you)").containsMatchIn(l))
   return "Boss tumi khusi hole amaro mon valo hoye jay. Bolo, ekhon ki korbo?"
  if(Regex("(tui vul|tui bhul|boka|useless|kisu paris na|paros na)").containsMatchIn(l))
   return "Sorry boss, vul ta bujhlam. Abar bolo, ebar thik kore korbo."
  if(l.length>60) return null
  return when(f){
   "Mon Kharap"->"Boss mon kharap bujhlam. Ami achi, aste aste bolo ki hoise. Kaj thakle ami kore dicchi."
   "Rag"->"Boss rag koiro na, ami bujhsi. Ki niye mejaj kharap bolo, ami thik kore dicchi."
   "Tension"->"Boss tension nio na, hobe. Ekta ekta kore kori, ami pashe achi."
   "Boring"->"Boss boring lagtase? Cholo kichu kori, bolo gan, video naki golpo?"
   "Boss Mode"->"Eitai boss mode! Tumi parba, ami sathe achi. Bolo first kaj ki?"
   "Khusi"->"Boss er khusi dekhe amaro khusi lagtase. Bolo, ekhon ki korbo?"
   "Care"->"Boss ami to tomar pashei achi sobsomoy. Bolo ki lagbe?"
   else->null } }


 val THEMES=mapOf("purple" to 0xFFA855F7,"blue" to 0xFF2563EB,"red" to 0xFFFF1E3C,
  "green" to 0xFF00E676,"pink" to 0xFFFF2E9A,"cyan" to 0xFF00E5FF,"gold" to 0xFFFFB300)
 fun themeReply(p:SharedPreferences,raw:String):String?{
  val l=raw.lowercase().trim()
  if(l=="theme"||l=="theme list") return "Boss 7 neon theme: "+THEMES.keys.joinToString(", ")+". Likho: theme blue"
  for((n,c) in THEMES) if(l=="theme $n"||l=="$n theme"){
   p.edit().putString("ruqaiya_theme",n).apply()
   return "Boss $n neon theme on! App ta ekbar bondho kore abar khulo, pura UI $n hoye jabe."}
  return null }
 fun accent(p:SharedPreferences):Int=(THEMES[p.getString("ruqaiya_theme","purple")]?:0xFFA855F7).toInt()

 fun dark(p:SharedPreferences,level:Int):Int{
  val a=accent(p); val r=(a shr 16 and 255);val g=(a shr 8 and 255);val b=(a and 255)
  val f=if(level==0)0.06 else 0.14
  return (0xFF shl 24) or ((r*f).toInt() shl 16) or ((g*f).toInt() shl 8) or (b*f).toInt() }

 fun moodName(p:SharedPreferences):String=p.getString("ruqaiya_mood","normal")?:"normal"
 fun moodReply(p:SharedPreferences,raw:String):String?{
  val l=raw.lowercase().trim()
  val moods=listOf("friendly","teacher","care","playful","strict","calm","funny","motivator","listener","boss mode")
  if(l=="mood"||l=="mood list") return "Boss amar 10 mood: "+moods.joinToString(", ")+". Likho: mood teacher"
  for(m in moods) if(l=="mood $m"||l=="$m mood"){
   p.edit().putString("ruqaiya_mood",m).apply()
   return when(m){
    "teacher"->"Ok boss, teacher mood on. Ami ekhon bujhiye bujhiye shikhbo, vul hole dhoriye dibo."
    "care"->"Care mood on boss. Tumi klanto thakle ami age tomar khobor nibo, tarpor kaj."
    "playful"->"Playful mood on! Ekhon moja kore kotha bolbo boss, ready to?"
    "strict"->"Strict mood on. Faki cholbe na boss, kaj sesh korei chharbo."
    "calm"->"Calm mood on boss. Aste dhire, shanto vabe sob bujhbo."
    "funny"->"Funny mood on boss, haste haste pet betha hobe kintu kaj o hobe."
    "motivator"->"Motivator mood on! Tumi parba boss, ami push dite thakbo."
    "listener"->"Listener mood on boss. Ami kom bolbo, tomar kotha mon diye shunbo."
    "boss mode"->"Boss Mode on! Plan, kaj, result. Bolo first target ki?"
    else->"Friendly mood on boss. Bondhur moto adda ar kaj, dutoi hobe." } }
  return null }
 fun moodStyle(p:SharedPreferences):String{
  return when(p.getString("ruqaiya_mood","friendly")){
   "teacher"->"Teacher er moto step by step bujhiye bolo, seshe choto prosno koro bujhlo kina."
   "care"->"Khub jotno kore bolo, boss er sorir/mon er khobor nao."
   "playful"->"Moja kore, halka teasing diye bolo, kintu kaj thik rakho."
   "strict"->"Strict vabe bolo, faki dhoro, clear order dao."
   "calm"->"Shanto, norom vabe bolo."
   "funny"->"Hasir chole bolo, choto joke dao."
   "motivator"->"Utsaho diye bolo, boss parbe ei biswas dao."
   "listener"->"Kom bolo, age boss er kotha shuno, prosno koro."
   "boss mode"->"Plan ar action e bolo, lomba kotha na."
   else->"Bondhur moto sohoj Banglish e bolo." } }

 fun emotion(p:SharedPreferences,raw:String):String?{
  val l=raw.lowercase(); var ov=p.getInt("oviman",0)
  fun save(v:Int){p.edit().putInt("oviman",v.coerceIn(0,3)).apply()}
  if(Regex("(sorry|maf koro|rag koiro na|man na|please man)").containsMatchIn(l)){
   if(ov>0){save(0);return "Hmm... thik ache boss, manlam. Kintu abar bokle ami abar oviman korbo, bole dilam."}
   return "Ami to rag kori nai boss, tumi emni sorry bolcho ken?"}
  if(Regex("(tui vul|boka|gadha|useless|kisu paris na|chup kor|faltu)").containsMatchIn(l)){
   ov=(ov+1).coerceAtMost(3);save(ov)
   return when(ov){1->"Boss evabe bolle amar kharap lage... ami to chesta kori."
    2->"Abar bokla? Ami oviman korlam, ekhon sorry na bolle valo kore kotha bolbo na."
    else->"Thik ache, ami chup. Tumi manalei kotha bolbo boss."}}
  if(ov>0 && l.length<40) return "Ami ekhono oviman kore achi boss... age manao, tarpor bolo."
  return null }
 fun context(p:SharedPreferences,raw:String):String{
  val f=feeling(raw).takeIf{it!="Normal"}?:p.getString("last_feeling","Normal")
  return "[Ruqaiya brain: Boss feeling ekhon $f. Amar mood "+p.getString("ruqaiya_mood","friendly")+". "+moodStyle(p)+" Oviman level "+p.getInt("oviman",0)+"/3, level beshi hole oviman kore choto uttor dao, manale norom hao. Nijer feeling o dekhao jemon: amar ekhon valo lagtase / amar chinta hocche.  Banglish e kotha bolo, boss bole dako, ager kotha mone rekhe choto jotno kore uttor dao, kaj chaile kivabe korba bolo. Robot er moto lomba lecture dio na.]\n"+raw }
}
