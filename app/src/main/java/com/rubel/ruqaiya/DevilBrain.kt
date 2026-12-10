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
 fun context(p:SharedPreferences,raw:String):String{
  val f=feeling(raw).takeIf{it!="Normal"}?:p.getString("last_feeling","Normal")
  return "[Ruqaiya brain: Boss feeling ekhon $f. Banglish e kotha bolo, boss bole dako, ager kotha mone rekhe choto jotno kore uttor dao, kaj chaile kivabe korba bolo. Robot er moto lomba lecture dio na.]\n"+raw }
}
