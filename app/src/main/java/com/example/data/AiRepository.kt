package com.example.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

interface AiRepository {
    val isLiveAiEnabled: Boolean
    fun streamAnswer(
        question: String,
        dialect: BihariDialect,
        scriptStyle: ScriptStyle,
        history: List<ChatMessage>
    ): Flow<String>
}

class PlaceholderBihariBabuRepository : AiRepository {
    override val isLiveAiEnabled: Boolean = false

    override fun streamAnswer(
        question: String,
        dialect: BihariDialect,
        scriptStyle: ScriptStyle,
        history: List<ChatMessage>
    ): Flow<String> = flow {
        val fullResponse = buildSampleResponse(
            question = question.trim(),
            dialect = dialect,
            scriptStyle = scriptStyle
        )
        val tokens = fullResponse.split(" ")
        val accumulated = StringBuilder()
        for (index in tokens.indices) {
            if (index > 0) accumulated.append(' ')
            accumulated.append(tokens[index])
            emit(accumulated.toString())
            delay(28L)
        }
    }

    private fun buildSampleResponse(
        question: String,
        dialect: BihariDialect,
        scriptStyle: ScriptStyle
    ): String {
        val q = question.lowercase()
        val isDevanagari = scriptStyle == ScriptStyle.DEVANAGARI

        val opening = when (dialect) {
            BihariDialect.BHOJPURI ->
                if (isDevanagari) "अरे वाह बाबू, बड़ी बढ़िया सवाल पूछनी ह!"
                else "Arre wah babu, badi badhiya sawal puchhni ha!"
            BihariDialect.MAGAHI ->
                if (isDevanagari) "बहुत बढ़िया भाई, एकदम काम के बात पूछला ह!"
                else "Bahut badhiya bhai, ekdam kaam ke baat puchhla ha!"
            BihariDialect.MAITHILI ->
                if (isDevanagari) "बहुत सुन्दर प्रश्न पूछलहुँ अहाँ!"
                else "Bahut sundar prashn puchhlahun aahan!"
        }

        val body = when {
            "nalanda" in q || "university" in q || "bihar" in q || "patna" in q -> {
                if (isDevanagari) {
                    "नालंदा विश्वविद्यालय पाँचवीं सदी से बारहवीं सदी तक दुनिया के सबसे बड़का ज्ञान केंद्र रहे। इहाँ देश-विदेश से हजारों विद्यार्थी आ आचार्य आके दर्शन, विज्ञान, आयुर्वेद आ खगोलशास्त्र पढ़त रहलन। आजो बिहार के ई धरती ज्ञान आ मेहनत खातिर जानल जाले!"
                } else {
                    "Nalanda Vishwavidyalaya paanchvi sadi se barahvi sadi tak duniya ke sabse badka gyaan kendra rahe. Ihan desh-videsh se hazaron vidyarthi aa acharya aake darshan, vigyaan, ayurved aa khagolshastra padhat rahlan. Aajo Bihar ke ee dharti gyaan aa mehnat khatir jaanal jaale!"
                }
            }
            "litti" in q || "chokha" in q || "khana" in q || "food" in q || "recipe" in q -> {
                if (isDevanagari) {
                    "असली बिहारी लिट्टी बनावे खातिर गेहूँ के आटा में अजवाइन आ घी डाल के कड़ा सान लीं। भरावन खातिर चना के सत्तू में लहसुन, अदरक, हरियर मिरचाई, नींबू, अजवाइन, कलौंजी आ सरसों के तेल मिलाईं। कोयला चाहे उपला पर सेंक के बैंगन-टमाटर के चोखा आ देसी घी के साथ खाईं — स्वाद लाजवाब हो जाई!"
                } else {
                    "Asli Bihari Litti banawe khatir gehun ke aata mein ajwain aa ghee daal ke kada saan leen. Bharawan khatir chana ke sattu mein lahsun, adrak, hariyar mirchai, nimbu, ajwain, kalonji aa sarson ke tel milaayin. Koyla chahe upla par senk ke baingan-tamatar ke chokha aa desi ghee ke saath khayin — swaad lajawab ho jaayi!"
                }
            }
            "black hole" in q || "space" in q || "universe" in q || "science" in q -> {
                if (isDevanagari) {
                    "ब्लैक होल अंतरिक्ष के ऊ अद्भुत जगह ह जहाँ गुरुत्वाकर्षण एतना तेज होला कि प्रकाश (रोशनी) भी बाहर ना निकल सकेला। जब कौनो बहुत भारी तारा अपन जीवन पूरा कर के भीतर की ओर सिकुड़ जाला, तब ब्लैक होल बनेला। एकरा किनारा के 'इवेंट होराइजन' कहल जाला!"
                } else {
                    "Black hole antariksh ke oo adbhut jagah ha jahan gurutvakarshan (gravity) etna tej hola ki prakash bhi baahar na nikal sakela. Jab kauno bahut bhaari tara apan jeevan pura kar ke bhitar ki or sikud jaala, tab black hole banela. Ekra kinara ke 'Event Horizon' kahal jaala!"
                }
            }
            "chhath" in q || "puja" in q || "festival" in q -> {
                if (isDevanagari) {
                    "छठ महापर्व बिहार, झारखंड आ पूर्वांचल के सबसे पवित्र पर्व ह। ई चार दिन के अनुष्ठान ह — नहाय-खाय, खरना, संझिया अर्घ्य आ बिहनिया अर्घ्य। एह में डूबत आ उगत सूरज देव के बिना कौनो भेदभाव के पूजा होला, आ ठेकुआ परसाद के त कहे के का!"
                } else {
                    "Chhath Mahaparv Bihar, Jharkhand aa Purvanchal ke sabse pavitra parv ha. Ee chaar din ke anushthaan ha — Nahay-Khay, Kharna, Sanjhiya Arghya aa Bihaniya Arghya. Eh mein doobat aa ugat Suraj Dev ke bina kauno bhedbhav ke puja hola, aa thekua prasad ke ta kahe ke ka!"
                }
            }
            "kotlin" in q || "android" in q || "code" in q || "app" in q || "programming" in q -> {
                if (isDevanagari) {
                    "एंड्रॉइड ऐप बनावे खातिर कोटलिन (Kotlin) आ जेटपैक कंपोज (Jetpack Compose) सबसे बढ़िया जोड़ी बा! पहिले वैरिएबल, फंक्शन आ कोरूटीन समझ लीं, फेर स्टेट मैनेजमेंट आ मटेरियल 3 डिजाइन से सुंदर स्क्रीन बनाईं। रोज थोड़ा-थोड़ा प्रैक्टिस करब त बढ़िया डेवलपर बन जाईब!"
                } else {
                    "Android app banawe khatir Kotlin aa Jetpack Compose sabse badhiya jodi ba! Pahile variables, functions aa coroutines samajh leen, fer state management aa Material 3 design se sundar screen banayin. Roj thoda-thoda practice karab ta badhiya developer ban jaayib!"
                }
            }
            "aryabhata" in q || "zero" in q || "shunya" in q || "math" in q -> {
                if (isDevanagari) {
                    "महान गणितज्ञ आर्यभट्ट के कर्मभूमि कुसुमपुर (आज के पटना) रहे! ऊ पांचवीं सदी में ही बतवले रहन कि धरती अपने धुरी पर घूमेले आ स्थानीय मान प्रणाली से शून्य (0) आ पाई के सटीक मान दुनिया के सिखवलन।"
                } else {
                    "Mahaan ganitgya Aryabhata ke karmabhoomi Kusumpura (aaj ke Patna) rahe! Oo paanchvi sadi mein hi batawle rahan ki dharti apne dhuri par ghoomele aa sthaniya maan pranali se shunya (0) aa Pi ke sateek maan duniya ke sikhawlan."
                }
            }
            "madhubani" in q || "painting" in q || "art" in q -> {
                if (isDevanagari) {
                    "मधुबनी पेंटिंग मिथिलांचल के सदियों पुरान लोक-कला ह। पहिले माटी के दीवार आ आँगन में प्राकृतिक रंग — हल्दी, नील, पलाश आ काजल से बनावल जात रहे। एह में मछली, मोर, कमल आ प्रकृति के ज्यामितीय रूप बड़ी सुंदरता से उकेरल जाला।"
                } else {
                    "Madhubani painting Mithilanchal ke sadiyon puran lok-kala ha. Pahile maati ke deewar aa aangan mein prakritik rang — haldi, neel, palash aa kajal se banawal jaat rahe. Eh mein machhli, mor, kamal aa prakriti ke jyamitiya roop badi sundarta se ukerel jaala."
                }
            }
            "kahawat" in q || "proverb" in q || "advice" in q || "focus" in q || "exam" in q || "study" in q -> {
                if (isDevanagari) {
                    "हमेशा याद रखीं — 'धीरे-धीरे रे मना, धीरे सब कुछ होय!' पढ़ाई होखे चाहे काम, रोज नियम से छोट-छोट लक्ष्य पूरा करीं, मोबाइल के भटकाव से बचीं आ पूरा भरोसा से मेहनत करीं — सफलता जरूर मिली!"
                } else {
                    "Hamesha yaad rakhin — 'Dheere-dheere re mana, dheere sab kuchh hoye!' Padhai hokhe chahe kaam, roj niyam se chhot-chhot lakshya pura karin, mobile ke bhatkaav se bachin aa pura bharosa se mehnat karin — safalta jaroor mili!"
                }
            }
            "ai" in q || "artificial intelligence" in q -> {
                if (isDevanagari) {
                    "आर्टिफिशियल इंटेलिजेंस (AI) मतलब अइसन कंप्यूटर दिमाग जे डेटा से सीख के इंसान जइसन सवाल के जवाब दे सकेला, भाषा समझ सकेला आ समस्या सुलझावे में मदद कर सकेला।"
                } else {
                    "Artificial Intelligence (AI) matlab aisan computer dimaag je data se seekh ke insaan jaisan sawal ke jawab de sakela, bhasha samajh sakela aa samasya suljhawe mein madad kar sakela."
                }
            }
            else -> {
                if (isDevanagari) {
                    "अहाँ के सवाल \"$question\" के बारे में सोचल बहुत बढ़िया बा! ई अभी डेमो मोड के सैंपल जवाब ह — जब लाइव जेमिनी एआई (Firebase) जुड़ जाई, तब हर विषय पर अउरी गहिरा आ तुरंत ताज़ा जानकारी मिल पाई।"
                } else {
                    "Raura sawal \"$question\" ke baare mein sochal bahut badhiya ba! Abhi ee Demo Mode ke sample jawab ha — jab live Gemini AI (Firebase) jud jaayi, tab har vishay par auri gahira aa turant taaza jaankari mil paayi."
                }
            }
        }

        val closing = when (dialect) {
            BihariDialect.BHOJPURI ->
                if (isDevanagari) "\n\n(सैंपल जवाब • लाइव AI खातिर Firebase ऑन करीं)"
                else "\n\n(Sample response • Enable Firebase for live Gemini answers)"
            BihariDialect.MAGAHI ->
                if (isDevanagari) "\n\n(सैंपल जवाब • लाइव AI खातिर Firebase चालू करीं)"
                else "\n\n(Sample response • Enable Firebase for live Gemini answers)"
            BihariDialect.MAITHILI ->
                if (isDevanagari) "\n\n(सैंपल उत्तर • लाइव AI लेल Firebase चालू करू)"
                else "\n\n(Sample response • Enable Firebase for live Gemini answers)"
        }

        return "$opening\n\n$body$closing"
    }
}
