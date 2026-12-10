package com.rubel.ruqaiya

import android.content.SharedPreferences

object Memory {
    fun handle(p: SharedPreferences, raw: String, lower: String): String? {
        val e = p.edit()
        // ager kotha jante chaile, save korar AGE uttor
        if (lower.contains("sesh e ki") || lower.contains("ager kotha") ||
            lower.contains("ki bolsilam") || lower.contains("last ki")) {
            val last = p.getString("mem_last", null)
            return if (last != null) "Sesh e bolsila: \"$last\"" else "Ekhono kichu mone nai boss."
        }
        if (lower.contains("amar naam ki") || lower.contains("mera naam kya")) {
            val n = p.getString("mem_name", null)
            return if (n != null) "Tomar naam $n, boss." else "Naam to bolo nai. Bolo: amar naam ..."
        }
        if (lower.contains("ki mone ache") || lower.contains("memory dekhao") ||
            lower.contains("ki mone rekhecho")) {
            val name = p.getString("mem_name", "jana nai")
            val note = p.getString("mem_note", "kichu na")
            val person = p.getString("mem_person", "keu na")
            val app = p.getString("mem_app", "kono app na")
            return "Mone ache boss:\nNaam: $name\nMone rakha kotha: $note\nSesh manush: $person\nSesh app: $app"
        }
        if (lower.contains("vule jao") || lower.contains("memory muche") ||
            lower.contains("sob vule")) {
            listOf("mem_name","mem_note","mem_person","mem_app","mem_last")
                .forEach { e.remove(it) }; e.apply()
            return "Sob memory muche dilam boss."
        }
        // naam shikha
        val nameMatch = Regex("(?:amar naam|my name is|mera naam|naam holo)\\s+(.+)")
            .find(lower)
        if (nameMatch != null) {
            val n = nameMatch.groupValues[1].trim().trim('.', '।')
            e.putString("mem_name", n); e.putString("mem_last", raw); e.apply()
            return "Mone rakhlam boss, tomar naam $n."
        }
        // mone rakho ...
        val noteMatch = Regex("(?:mone rakho|mone rekho|remember|yaad rakho)\\s+(.+)")
            .find(lower)
        if (noteMatch != null) {
            val n = noteMatch.groupValues[1].trim()
            e.putString("mem_note", n); e.putString("mem_last", raw); e.apply()
            return "Mone rakhlam: $n"
        }
        // sesh manush + sesh app chupchap save
        Regex("(\\S+)\\s+ke\\s+(?:message|call|bolo|pathao)").find(lower)
            ?.let { e.putString("mem_person", it.groupValues[1]) }
        listOf("whatsapp","youtube","camera","chrome","telegram","instagram","facebook")
            .firstOrNull { lower.contains(it) }
            ?.let { e.putString("mem_app", it) }
        e.putString("mem_last", raw); e.apply()
        return null
    }
}
