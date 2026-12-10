package com.rubel.ruqaiya

object Brain {
    private val words = mapOf(
        // apps - sob script e
        "व्हाट्सएप" to "whatsapp", "व्हाट्स एप" to "whatsapp", "वॉट्सऐप" to "whatsapp",
        "واٹس ایپ" to "whatsapp", "வாட்ஸ்அப்" to "whatsapp", "వాట్సాప్" to "whatsapp",
        "વોટ્સએપ" to "whatsapp", "ವಾಟ್ಸಾಪ್" to "whatsapp", "വാട്സ്ആപ്പ്" to "whatsapp",
        "ਵਟਸਐਪ" to "whatsapp", "व्हॉट्सअॅप" to "whatsapp",
        "यूट्यूब" to "youtube", "یوٹیوب" to "youtube", "யூடியூப்" to "youtube",
        "యూట్యూబ్" to "youtube", "યુટ્યુબ" to "youtube", "ಯೂಟ್ಯೂಬ್" to "youtube",
        "യൂട്യൂബ്" to "youtube", "ਯੂਟਿਊਬ" to "youtube",
        "कैमरा" to "camera", "کیمرہ" to "camera", "கேமரா" to "camera", "కెమెరా" to "camera",
        "કેમેરા" to "camera", "ಕ್ಯಾಮೆರಾ" to "camera", "ക്യാമറ" to "camera", "ਕੈਮਰਾ" to "camera",
        "क्रोम" to "chrome", "سیٹنگز" to "settings", "सेटिंग" to "settings", "सेटिंग्स" to "settings",
        "टेलीग्राम" to "telegram", "इंस्टाग्राम" to "instagram", "फेसबुक" to "facebook",
        "गैलरी" to "gallery", "गॅलरी" to "gallery", "फोन" to "phone", "फ़ोन" to "phone",
        // open / close verbs - 10 language
        "खोलो" to "kholo", "खोल" to "kholo", "खोलिए" to "kholo", "चालू करो" to "open",
        "उघडा" to "kholo", "उघड" to "kholo", "کھولو" to "kholo", "کھول" to "kholo",
        "திற" to "kholo", "திறக்க" to "kholo", "తెరవండి" to "kholo", "తెరవ" to "kholo",
        "ખોલો" to "kholo", "ખોલ" to "kholo", "ತೆರೆ" to "kholo", "ತೆರೆಯಿರಿ" to "kholo",
        "തുറക്കുക" to "kholo", "തുറക്ക്" to "kholo", "ਖੋਲ੍ਹੋ" to "kholo", "ਖੋਲ੍ਹ" to "kholo",
        "बंद करो" to "off", "बंद" to "off", "बंद करा" to "off", "بند کرو" to "off", "بند" to "off",
        "மூடு" to "off", "మూసివేయి" to "off", "બંધ કરો" to "off", "ಮುಚ್ಚಿ" to "off",
        "അടയ്ക്കുക" to "off", "ਬੰਦ ਕਰੋ" to "off",
        // call / message / send
        "कॉल करो" to "call koro", "कॉल" to "call", "फोन करो" to "call koro",
        "कॉल करा" to "call koro", "کال کرو" to "call koro", "کال" to "call",
        "அழை" to "call koro", "కాల్ చేయి" to "call koro", "કૉલ કરો" to "call koro",
        "ಕರೆ ಮಾಡಿ" to "call koro", "വിളിക്കുക" to "call koro", "ਕਾਲ ਕਰੋ" to "call koro",
        "मैसेज" to "message", "संदेश" to "message", "پیغام" to "message",
        "भेजो" to "pathao", "भेज" to "pathao", "पाठवा" to "pathao", "بھیجو" to "pathao",
        "அனுப்பு" to "pathao", "పంపండి" to "pathao", "મોકલો" to "pathao",
        "ಕಳುಹಿಸಿ" to "pathao", "അയയ്ക്കുക" to "pathao", "ਭੇਜੋ" to "pathao",
        "लिखो" to "lekho", "लिहा" to "lekho", "لکھو" to "lekho", "எழுது" to "lekho",
        // time / battery / torch
        "कितने बजे" to "koyta baje", "समय" to "time koto", "वेळ" to "time koto",
        "وقت" to "time koto", "நேரம்" to "time koto", "సమయం" to "time koto",
        "બેટરી" to "battery", "बैटरी" to "battery", "بیٹری" to "battery",
        "टॉर्च" to "torch", "टॉर्च जलाओ" to "torch on", "ٹارچ" to "torch",
        "जलाओ" to "on", "बुझाओ" to "off",
        // scroll / back / home / tap / search / play
        "नीचे" to "niche scroll", "ऊपर" to "upore scroll", "खाली" to "niche scroll",
        "ور" to "upore scroll", "नीचे करो" to "niche scroll",
        "पीछे" to "back", "वापस" to "back", "मागे" to "back", "پیچھے" to "back",
        "होम" to "home", "घर" to "home",
        "दबाओ" to "tap koro", "टैप" to "tap", "क्लिक" to "tap",
        "खोजो" to "search", "ढूंढो" to "search", "शोधा" to "search", "تلاش" to "search",
        "चलाओ" to "open", "बजाओ" to "play", "रुको" to "stop", "थांबा" to "stop",
        // roman vul spelling
        "watsap" to "whatsapp", "whatsap" to "whatsapp", "hwhatsapp" to "whatsapp",
        "whatapp" to "whatsapp", "utube" to "youtube", "youtub" to "youtube",
        "khol do" to "kholo", "kholde" to "kholo", "kholdo" to "kholo",
        "khul do" to "kholo", "open karo" to "open", "open kar" to "open",
        "band karo" to "off", "band kar" to "off", "call karo" to "call koro",
        "bhejo" to "pathao", "likho" to "lekho", "kitne baje" to "koyta baje",
        "samay" to "time koto", "neeche" to "niche scroll", "upar" to "upore scroll",
        "peeche" to "back", "dabao" to "tap koro", "khojo" to "search"
    )
    private val apps = listOf("whatsapp","youtube","camera","chrome","settings",
        "telegram","instagram","facebook","gallery","torch")

    fun normalize(raw: String): String {
        var s = raw.lowercase()
        for ((k, v) in words.entries.sortedByDescending { it.key.length })
            s = s.replace(k, v)
        // vul shuna app naam miliye ney
        s = s.split(" ").joinToString(" ") { tok ->
            if (tok.length >= 5 && tok !in apps) {
                apps.minByOrNull { dist(tok, it) }
                    ?.takeIf { dist(tok, it) <= 2 } ?: tok
            } else tok
        }
        return s.replace(Regex("\\s+"), " ").trim()
    }

    private fun dist(a: String, b: String): Int {
        val dp = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 0..a.length) dp[i][0] = i
        for (j in 0..b.length) dp[0][j] = j
        for (i in 1..a.length) for (j in 1..b.length)
            dp[i][j] = minOf(dp[i-1][j] + 1, dp[i][j-1] + 1,
                dp[i-1][j-1] + if (a[i-1] == b[j-1]) 0 else 1)
        return dp[a.length][b.length]
    }
}
