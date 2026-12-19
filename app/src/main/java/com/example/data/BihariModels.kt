package com.example.data

enum class BihariDialect(
    val displayName: String,
    val nativeLabel: String,
    val greetingHinglish: String,
    val greetingDevanagari: String,
    val description: String
) {
    BHOJPURI(
        displayName = "Bhojpuri",
        nativeLabel = "भोजपुरी",
        greetingHinglish = "Pranam babu! Ka haal ba? Hum Bihari Babu bani — science se leke litti-chokha tak sab jaankari raura khatir taiyaar ba!",
        greetingDevanagari = "प्रणाम बाबू! का हाल बा? हम बिहारी बाबू बानी — साइंस से लेके लिट्टी-चोखा तक सब जानकारी रउरा खातिर तैयार बा!",
        description = "Warm, spirited Western Bihar & Purvanchal boli"
    ),
    MAGAHI(
        displayName = "Magahi",
        nativeLabel = "मगही",
        greetingHinglish = "Pranam bhai! Sab theek-thaak ha na? Hum Bihari Babu hi — kuchhu puchha, turant badhiya jawab milto!",
        greetingDevanagari = "प्रणाम भाई! सब ठीक-ठाक ह ना? हम बिहारी बाबू ही — कुछू पूछा, तुरंत बढ़िया जवाब मिलतो!",
        description = "Earthy, witty Central Bihar & Magadha boli"
    ),
    MAITHILI(
        displayName = "Maithili",
        nativeLabel = "मैथिली",
        greetingHinglish = "Pranam! Aahan ke swagat chhai! Hum Bihari Babu chhi — gyaan-vigyaan se leke Mithila sanskriti tak sab bataib!",
        greetingDevanagari = "प्रणाम! अहाँ के स्वागत छै! हम बिहारी बाबू छी — ज्ञान-विज्ञान से लेके मिथिला संस्कृति तक सब बतायब!",
        description = "Sweet, scholarly Mithila region boli"
    )
}

enum class ScriptStyle(
    val displayName: String,
    val example: String
) {
    HINGLISH("Hinglish (Roman)", "Ka haal ba babu?"),
    DEVANAGARI("Devanagari (देवनागरी)", "का हाल बा बाबू?")
}

enum class KnowledgeCategory(
    val title: String,
    val bihariLabel: String
) {
    ALL("Sab Kuchh", "सब ज्ञान"),
    SCIENCE_TECH("Science & Tech", "विज्ञान आ टेक"),
    HISTORY_BIHAR("Bihar & History", "इतिहास आ बिहार"),
    CODING_STUDY("Coding & Study", "पढ़ाई आ कोड"),
    FOOD_CULTURE("Food & Culture", "खान-पान आ संस्कृति"),
    DAILY_WISDOM("Life & Proverbs", "कहावत आ सलाह")
}

data class KnowledgeTopic(
    val id: String,
    val category: KnowledgeCategory,
    val title: String,
    val subtitle: String,
    val promptQuestion: String
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val dialect: BihariDialect,
    val isSampleNotice: Boolean = false,
    val timestampLabel: String
)

enum class AppDestination {
    CHAT,
    EXPLORE,
    SETTINGS
}

object BihariKnowledgeCatalog {
    val topics: List<KnowledgeTopic> = listOf(
        KnowledgeTopic(
            id = "nalanda",
            category = KnowledgeCategory.HISTORY_BIHAR,
            title = "Nalanda University",
            subtitle = "Duniya ke sabse puran vishwavidyalaya ke kahani",
            promptQuestion = "Nalanda University ke baare mein Bihari mein batao"
        ),
        KnowledgeTopic(
            id = "litti_chokha",
            category = KnowledgeCategory.FOOD_CULTURE,
            title = "Litti Chokha Recipe",
            subtitle = "Asli sattu bharal litti aur baingan chokha kaise bane",
            promptQuestion = "Asli Bihari Litti Chokha kaise banai?"
        ),
        KnowledgeTopic(
            id = "black_hole",
            category = KnowledgeCategory.SCIENCE_TECH,
            title = "Black Hole & Space",
            subtitle = "Antariksh ke gahra raaz aasan bhasha mein",
            promptQuestion = "Black hole ka hola aur kaise kaam karela?"
        ),
        KnowledgeTopic(
            id = "chhath_puja",
            category = KnowledgeCategory.FOOD_CULTURE,
            title = "Chhath Mahaparv",
            subtitle = "Surya dev ke aaradhna aur Chhath ke mahima",
            promptQuestion = "Chhath Puja ke mahatva aur niyam bataiye"
        ),
        KnowledgeTopic(
            id = "kotlin_android",
            category = KnowledgeCategory.CODING_STUDY,
            title = "Android & Kotlin",
            subtitle = "Naya app banawe ke saral rasta aur coding tips",
            promptQuestion = "Android app banawe khatir Kotlin kaise seekhi?"
        ),
        KnowledgeTopic(
            id = "bihari_proverbs",
            category = KnowledgeCategory.DAILY_WISDOM,
            title = "Bihari Kahawat (Proverbs)",
            subtitle = "Jeevan ke sachai samjhawe wala desi kahawat",
            promptQuestion = "Kuchh mashhoor Bihari kahawat aur okar matlab batao"
        ),
        KnowledgeTopic(
            id = "aryabhata",
            category = KnowledgeCategory.SCIENCE_TECH,
            title = "Aryabhata & Zero",
            subtitle = "Kusumpura (Patna) se duniya ke milal Shunya ke gyaan",
            promptQuestion = "Aryabhata aur shunya ke khoj ke baare mein batao"
        ),
        KnowledgeTopic(
            id = "madhubani",
            category = KnowledgeCategory.HISTORY_BIHAR,
            title = "Madhubani Painting",
            subtitle = "Mithila ke rangin lok-kala aur parampara",
            promptQuestion = "Madhubani painting ke itihas aur khasiyat batao"
        ),
        KnowledgeTopic(
            id = "exam_focus",
            category = KnowledgeCategory.CODING_STUDY,
            title = "UPSC / Exam Strategy",
            subtitle = "Man laga ke padhai aur time management ke mantra",
            promptQuestion = "Padhai mein focus aur exam ke taiyari kaise kari?"
        ),
        KnowledgeTopic(
            id = "ai_explained",
            category = KnowledgeCategory.SCIENCE_TECH,
            title = "Artificial Intelligence",
            subtitle = "AI aur machine learning ka howela, desi udaaharan se",
            promptQuestion = "Artificial Intelligence ka hola aur kaise seekhi?"
        )
    )
}
