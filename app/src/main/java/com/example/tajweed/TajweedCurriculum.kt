package com.example.tajweed

import com.example.data.AppLanguage

data class TajweedExample(
    val phrase: String,
    val note: String,
    val englishNote: String
) {
    fun localizedNote(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) englishNote else note
}

data class TajweedRule(
    val id: String,
    val title: String,
    val englishTitle: String,
    val letters: List<String>,
    val englishLetters: List<String> = letters,
    val explanation: String,
    val englishExplanation: String,
    val examples: List<TajweedExample>
) {
    fun localizedTitle(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) englishTitle else title

    fun localizedLetters(language: AppLanguage): List<String> =
        if (language == AppLanguage.ENGLISH) englishLetters else letters

    fun localizedExplanation(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) englishExplanation else explanation
}

data class TajweedCategory(
    val id: String,
    val title: String,
    val englishTitle: String,
    val subtitle: String,
    val englishSubtitle: String,
    val rules: List<TajweedRule>
) {
    fun localizedTitle(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) englishTitle else title

    fun localizedSubtitle(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) englishSubtitle else subtitle
}

data class TajweedQuizQuestion(
    val question: String,
    val englishQuestion: String,
    val highlightedPhrase: String,
    val englishHighlightedPhrase: String = highlightedPhrase,
    val options: List<String>,
    val englishOptions: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val englishExplanation: String
) {
    fun localizedQuestion(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) englishQuestion else question

    fun localizedHighlightedPhrase(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) englishHighlightedPhrase else highlightedPhrase

    fun localizedOptions(language: AppLanguage): List<String> =
        if (language == AppLanguage.ENGLISH) englishOptions else options

    fun localizedExplanation(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) englishExplanation else explanation
}

object TajweedCurriculum {

    val categories: List<TajweedCategory> = listOf(
        TajweedCategory(
            id = "noon_sakinah",
            title = "أحكام النون الساكنة والتنوين",
            englishTitle = "Noon Sakinah & Tanween Rules",
            subtitle = "القاعدة الأساسية في ضبط النطق عند التقاء النون الساكنة أو التنوين بحروف الهجاء",
            englishSubtitle = "Core pronunciation rules when a vowelless Noon or Tanween meets Arabic letters",
            rules = listOf(
                TajweedRule(
                    id = "izhar",
                    title = "الإظهار الحلقي",
                    englishTitle = "Throat Clarity (Al-Izhar Al-Halqi)",
                    letters = listOf("ء", "هـ", "ع", "ح", "غ", "خ"),
                    explanation = "إخراج النون الساكنة أو التنوين من مخرجها بوضوح تام من غير غنة زائدة إذا أتى بعدها أحد حروف الحلق الستة.",
                    englishExplanation = "Pronounce Noon Sakinah or Tanween clearly from its articulation point without extra nasalization when followed by any of the six throat letters.",
                    examples = listOf(
                        TajweedExample("مِنْ خَوْفٍ", "نون ساكنة بعدها خاء", "Noon Sakinah followed by Kha"),
                        TajweedExample("عَلِيمٌ حَكِيمٌ", "تنوين ضم بعده حاء", "Dammah Tanween followed by Ha"),
                        TajweedExample("يَنْهَوْنَ", "نون ساكنة بعدها هاء في كلمة واحدة", "Noon Sakinah followed by Ha inside one word")
                    )
                ),
                TajweedRule(
                    id = "idgham_ghunnah",
                    title = "الإدغام بغنة",
                    englishTitle = "Merging with Ghunnah (Idgham)",
                    letters = listOf("ي", "ن", "م", "و"),
                    explanation = "إدخال النون الساكنة أو التنوين في الحرف الذي بعدها (مجموعة في كلمة ينمو) بحيث يصيران حرفاً واحداً مشدداً مع غنة بمقدار حركتين.",
                    englishExplanation = "Merge Noon Sakinah or Tanween into the following letter (Ya, Noon, Meem, Waw) as one doubled letter held with a 2-count nasal Ghunnah.",
                    examples = listOf(
                        TajweedExample("مَن يَقُولُ", "نون ساكنة بعدها ياء", "Noon Sakinah followed by Ya"),
                        TajweedExample("مِن مَّالٍ", "نون ساكنة بعدها ميم", "Noon Sakinah followed by Meem"),
                        TajweedExample("وُجُوهٌ يَوْمَئِذٍ", "تنوين ضم بعده ياء", "Tanween followed by Ya")
                    )
                ),
                TajweedRule(
                    id = "idgham_no_ghunnah",
                    title = "الإدغام بغير غنة",
                    englishTitle = "Merging without Ghunnah",
                    letters = listOf("ل", "ر"),
                    explanation = "إدخال النون الساكنة أو التنوين في اللام أو الراء إدغاماً كاملاً بلا غنة.",
                    englishExplanation = "Completely merge Noon Sakinah or Tanween into Lam or Ra without any nasal sound.",
                    examples = listOf(
                        TajweedExample("مِن رَّبِّهِمْ", "نون ساكنة بعدها راء", "Noon Sakinah followed by Ra"),
                        TajweedExample("هُدًى لِّلْمُتَّقِينَ", "تنوين فتح بعده لام", "Fathah Tanween followed by Lam")
                    )
                ),
                TajweedRule(
                    id = "iqlab",
                    title = "الإقلاب",
                    englishTitle = "Conversion (Al-Iqlab)",
                    letters = listOf("ب"),
                    explanation = "قلب النون الساكنة أو التنوين ميماً مخفاة مع غنة بمقدار حركتين عند ملاقاة حرف الباء.",
                    englishExplanation = "Convert Noon Sakinah or Tanween into a hidden Meem with a 2-count Ghunnah before the letter Ba.",
                    examples = listOf(
                        TajweedExample("مِن بَعْدِ", "تُقلب النون ميماً مخفاة قبل الباء", "Noon turns into a light hidden Meem before Ba"),
                        TajweedExample("سَمِيعٌ بَصِيرٌ", "يُقلب التنوين ميماً بغنة", "Tanween turns into Meem with Ghunnah")
                    )
                ),
                TajweedRule(
                    id = "ikhfa",
                    title = "الإخفاء الحقيقي",
                    englishTitle = "Real Concealment (Al-Ikhfa)",
                    letters = listOf("ص", "ذ", "ث", "ك", "ج", "ش", "ق", "س", "د", "ط", "ز", "ف", "ت", "ض", "ظ"),
                    explanation = "النطق بالنون الساكنة أو التنوين بصفة بين الإظهار والإدغام عارية عن التشديد مع بقاء الغنة حركتين.",
                    englishExplanation = "Pronounce Noon Sakinah or Tanween softly between clarity and merging, without doubling, while keeping a 2-count Ghunnah.",
                    examples = listOf(
                        TajweedExample("مِن شَرِّ", "نون ساكنة بعدها شين", "Noon Sakinah followed by Sheen"),
                        TajweedExample("قَوْلاً سَدِيداً", "تنوين بعده سين", "Tanween followed by Seen")
                    )
                )
            )
        ),
        TajweedCategory(
            id = "meem_sakinah",
            title = "أحكام الميم الساكنة",
            englishTitle = "Meem Sakinah Rules",
            subtitle = "ثلاثة أحكام تتعلق بالميم الخالية من الحركة",
            englishSubtitle = "Three rules governing a vowelless Meem",
            rules = listOf(
                TajweedRule(
                    id = "ikhfa_shafawi",
                    title = "الإخفاء الشفوي",
                    englishTitle = "Labial Concealment (Ikhfa Shafawi)",
                    letters = listOf("ب"),
                    explanation = "إخفاء الميم الساكنة بغنة حركتين إذا جاء بعدها حرف الباء، مع تلامس لطيف للشفتين دون كزّ.",
                    englishExplanation = "Conceal Meem Sakinah with a 2-count Ghunnah when followed by Ba, gently closing the lips without pressure.",
                    examples = listOf(
                        TajweedExample("تَرْمِيهِم بِحِجَارَةٍ", "ميم ساكنة بعدها باء", "Meem Sakinah followed by Ba"),
                        TajweedExample("وَمَا هُم بِمُؤْمِنِينَ", "إخفاء شفوي مع غنة", "Labial concealment with Ghunnah")
                    )
                ),
                TajweedRule(
                    id = "idgham_shafawi",
                    title = "الإدغام الشفوي (المثلين الصغير)",
                    englishTitle = "Labial Merging (Idgham Shafawi)",
                    letters = listOf("م"),
                    explanation = "إدغام الميم الساكنة في ميم متحركة بعدها بحيث تصيران ميماً واحدة مشددة بغنة حركتين.",
                    englishExplanation = "Merge Meem Sakinah into a voweled Meem after it into one doubled Meem with a 2-count Ghunnah.",
                    examples = listOf(
                        TajweedExample("لَهُم مَّغْفِرَةٌ", "ميم ساكنة مدغمة في ميم", "Meem Sakinah merged into Meem"),
                        TajweedExample("أَطْعَمَهُم مِّن جُوعٍ", "غنة كاملة بمقدار حركتين", "Full 2-count nasal Ghunnah")
                    )
                ),
                TajweedRule(
                    id = "izhar_shafawi",
                    title = "الإظهار الشفوي",
                    englishTitle = "Labial Clarity (Izhar Shafawi)",
                    letters = listOf("باقي الحروف ما عدا الباء والميم"),
                    englishLetters = listOf("All letters except Ba and Meem"),
                    explanation = "إظهار الميم الساكنة بوضوح من غير غنة زائدة، ويُراعى الحذر عند الواو والفاء لقرب المخرج.",
                    englishExplanation = "Pronounce Meem Sakinah clearly without extra Ghunnah, taking care before Waw and Fa due to close articulation.",
                    examples = listOf(
                        TajweedExample("أَنْعَمْتَ عَلَيْهِمْ", "ميم ساكنة بعدها تاء", "Meem Sakinah followed by Ta"),
                        TajweedExample("هُمْ فِيهَا", "إظهار تام للميم قبل الفاء", "Full clarity of Meem before Fa")
                    )
                )
            )
        ),
        TajweedCategory(
            id = "mudood",
            title = "أحكام المدود",
            englishTitle = "Elongation Rules (Al-Mudood)",
            subtitle = "إطالة الصوت بأحد حروف المد الثلاثة: الألف والواو والياء",
            englishSubtitle = "Lengthening the vowel sound on Alif, Waw, or Ya",
            rules = listOf(
                TajweedRule(
                    id = "madd_tabeei",
                    title = "المد الطبيعي (الأصلي)",
                    englishTitle = "Natural Elongation (Madd Tabee'i)",
                    letters = listOf("ا", "و", "ي"),
                    explanation = "المد الذي لا تقوم ذات الحرف إلا به ولا يتوقف على سبب همز أو سكون، ومقداره حركتان فقط.",
                    englishExplanation = "Essential vowel lengthening requiring neither Hamzah nor Sukoon, held for exactly 2 counts.",
                    examples = listOf(
                        TajweedExample("قَالَ — يَقُولُ — قِيلَ", "حركتان بمقدار قبض الإصبع أو بسطه", "2 counts — natural steady rhythm")
                    )
                ),
                TajweedRule(
                    id = "madd_muttasil",
                    title = "المد الواجب المتصل",
                    englishTitle = "Connected Obligatory Madd",
                    letters = listOf("حرف مد + همزة في كلمة واحدة"),
                    englishLetters = listOf("Madd letter + Hamzah in one word"),
                    explanation = "أن يأتي حرف المد وبعده همزة في الكلمة نفسها، ويُمد 4 أو 5 حركات وجوباً.",
                    englishExplanation = "Occurs when a Madd letter is followed by Hamzah within the same word; held for 4 or 5 counts.",
                    examples = listOf(
                        TajweedExample("السَّمَاءِ — جَاءَ — سِيئَتْ", "يمد 4 إلى 5 حركات", "Elongated 4 to 5 counts")
                    )
                ),
                TajweedRule(
                    id = "madd_munfasil",
                    title = "المد الجائز المنفصل",
                    englishTitle = "Separated Permissible Madd",
                    letters = listOf("حرف مد في آخر الكلمة + همزة في أول الكلمة التالية"),
                    englishLetters = listOf("Madd at word end + Hamzah at next word start"),
                    explanation = "أن يقع حرف المد آخر الكلمة الأولى والهمزة أول الكلمة الثانية، ويجوز مده 4 أو 5 حركات (أو حركتين من طريق الطيبة).",
                    englishExplanation = "Occurs when a Madd letter ends one word and Hamzah starts the next; held 4 or 5 counts (or 2 in certain chains).",
                    examples = listOf(
                        TajweedExample("إِنَّا أَعْطَيْنَاكَ", "مد 4 أو 5 حركات", "Elongated 4 or 5 counts")
                    )
                ),
                TajweedRule(
                    id = "madd_lazim",
                    title = "المد اللازم",
                    englishTitle = "Compulsory Elongation (Madd Lazim)",
                    letters = listOf("حرف مد + سكون أصلي لازم"),
                    englishLetters = listOf("Madd letter + permanent Sukoon"),
                    explanation = "أن يأتي بعد حرف المد حرف ساكن سكوناً أصلياً وصلاً ووقفاً، ويمد 6 حركات لزوماً.",
                    englishExplanation = "Occurs when a Madd letter is followed by a permanent Sukoon (whether continuing or stopping); always held 6 counts.",
                    examples = listOf(
                        TajweedExample("الضَّالِّينَ — الحَاقَّةُ — الم", "يمد 6 حركات كاملة", "Held for a full 6 counts")
                    )
                )
            )
        ),
        TajweedCategory(
            id = "qalqalah_tafkheem",
            title = "القلقلة والتفخيم والترقيق",
            englishTitle = "Qalqalah & Heavy Letters",
            subtitle = "صفات الحروف المؤثرة في جمالية التلاوة وفصاحتها",
            englishSubtitle = "Articulation qualities that give Quranic recitation clarity and resonance",
            rules = listOf(
                TajweedRule(
                    id = "qalqalah",
                    title = "القلقلة (قُطْبُ جَدٍّ)",
                    englishTitle = "Echo Bounce (Qalqalah)",
                    letters = listOf("ق", "ط", "ب", "ج", "د"),
                    explanation = "اضطراب المخرج بالحرف الساكن حتى يُسمع له نبرة قوية، وتكون صغرى وسط الكلمة وكبرى عند الوقف.",
                    englishExplanation = "A crisp echoing vibration on Qaf, Ta, Ba, Jeem, or Dal when vowelless — minor mid-word and major when stopping.",
                    examples = listOf(
                        TajweedExample("يَدْخُلُونَ", "قلقلة صغرى وسط الكلمة", "Minor Qalqalah mid-word"),
                        TajweedExample("قُلْ هُوَ اللَّهُ أَحَدْ", "قلقلة كبرى عند الوقف على الدال", "Major Qalqalah when stopping on Dal")
                    )
                ),
                TajweedRule(
                    id = "tafkheem",
                    title = "حروف الاستعلاء (التفخيم)",
                    englishTitle = "Heavy Elevation (Tafkheem)",
                    letters = listOf("خ", "ص", "ض", "غ", "ط", "ق", "ظ"),
                    explanation = "تسمين الحرف وامتلاء الفم بصداه عند النطق بحروف (خص ضغط قظ) وتعلو مرتبته مع الفتح والألف.",
                    englishExplanation = "Giving full-mouthed resonance when pronouncing the seven elevated letters (Kha, Sad, Dad, Ghayn, Ta, Qaf, Dha).",
                    examples = listOf(
                        TajweedExample("الصِّرَاطَ — خَالِدِينَ — الظَّالِمِينَ", "تفخيم واضح للحروف المستعلية", "Clear heavy resonance on elevated letters")
                    )
                )
            )
        )
    )

    val quizQuestions: List<TajweedQuizQuestion> = listOf(
        TajweedQuizQuestion(
            question = "ما حكم النون الساكنة في قوله تعالى:",
            englishQuestion = "What is the Noon Sakinah rule in this verse?",
            highlightedPhrase = "مِنْ خَوْفٍ",
            options = listOf("الإظهار الحلقي", "الإدغام بغنة", "الإقلاب", "الإخفاء الشفوي"),
            englishOptions = listOf("Throat Clarity (Izhar)", "Merging with Ghunnah", "Conversion (Iqlab)", "Labial Concealment"),
            correctIndex = 0,
            explanation = "الخاء من حروف الحلق الستة (ء هـ ع ح غ خ)، لذا تُظهر النون الساكنة بوضوح.",
            englishExplanation = "Kha is one of the six throat letters, so Noon Sakinah is pronounced clearly (Izhar)."
        ),
        TajweedQuizQuestion(
            question = "ما حكم النون الساكنة في قوله تعالى:",
            englishQuestion = "What is the Noon Sakinah rule in this verse?",
            highlightedPhrase = "مِن بَعْدِ",
            options = listOf("الإظهار الحلقي", "الإقلاب", "الإدغام بغير غنة", "القلقلة"),
            englishOptions = listOf("Throat Clarity (Izhar)", "Conversion (Iqlab)", "Merging without Ghunnah", "Qalqalah"),
            correctIndex = 1,
            explanation = "عند التقاء النون الساكنة بالباء تُقلب النون ميماً مخفاة بغنة حركتين.",
            englishExplanation = "When Noon Sakinah meets Ba, it converts into a light hidden Meem with a 2-count Ghunnah (Iqlab)."
        ),
        TajweedQuizQuestion(
            question = "أيّ المجموعات التالية تمثل حروف القلقلة؟",
            englishQuestion = "Which group represents the five Qalqalah letters?",
            highlightedPhrase = "حروف القلقلة",
            englishHighlightedPhrase = "Qalqalah Letters",
            options = listOf("يرملون", "خص ضغط قظ", "قطب جد", "أخي هاك علما"),
            englishOptions = listOf("Yarmaloon (ي ر م ل و ن)", "Khussa Daghtin Qidh", "Qutb Jad (ق ط ب ج د)", "Akhi Haka Ilman"),
            correctIndex = 2,
            explanation = "حروف القلقلة خمسة مجموعة في عبارة (قُطْبُ جَدٍّ).",
            englishExplanation = "The five Qalqalah letters are grouped in Qutb Jad (ق ط ب ج د)."
        ),
        TajweedQuizQuestion(
            question = "ما نوع المد في كلمة:",
            englishQuestion = "What type of Madd elongation occurs in:",
            highlightedPhrase = "السَّمَاءِ",
            options = listOf("مد طبيعي", "مد واجب متصل", "مد جائز منفصل", "مد عوض"),
            englishOptions = listOf("Natural Madd (2 counts)", "Connected Obligatory Madd", "Separated Madd", "Substitute Madd"),
            correctIndex = 1,
            explanation = "اجتمع حرف المد (الألف) والهمزة في كلمة واحدة فهو مد واجب متصل (4-5 حركات).",
            englishExplanation = "The Alif Madd and Hamzah appear inside the same word, making it Connected Obligatory Madd (4-5 counts)."
        ),
        TajweedQuizQuestion(
            question = "ما حكم الميم الساكنة في قوله تعالى:",
            englishQuestion = "What is the Meem Sakinah rule in this phrase?",
            highlightedPhrase = "لَهُم مَّغْفِرَةٌ",
            options = listOf("الإظهار الشفوي", "الإخفاء الشفوي", "الإدغام الشفوي", "الإقلاب"),
            englishOptions = listOf("Labial Clarity", "Labial Concealment", "Labial Merging (Idgham Shafawi)", "Conversion (Iqlab)"),
            correctIndex = 2,
            explanation = "التقت ميم ساكنة بميم متحركة بعدها فأُدغمتا إدغام مثلين صغير بغنة حركتين.",
            englishExplanation = "A vowelless Meem meets a voweled Meem, merging into one doubled Meem with a 2-count Ghunnah."
        ),
        TajweedQuizQuestion(
            question = "كم مقدار المد اللازم في قوله تعالى:",
            englishQuestion = "How many counts is the Compulsory Madd held in:",
            highlightedPhrase = "الضَّالِّينَ",
            options = listOf("حركتان", "3 حركات", "4 حركات", "6 حركات"),
            englishOptions = listOf("2 counts", "3 counts", "4 counts", "6 counts"),
            correctIndex = 3,
            explanation = "المد اللازم الكلمي المثقل يُمد 6 حركات كاملة باتفاق القراء.",
            englishExplanation = "Compulsory Madd (Madd Lazim) is uniformly held for a full 6 counts."
        )
    )
}
