package com.example.model

enum class TriggerCategory {
    CRISIS,
    SHAME,
    HEAVINESS,
    TIREDNESS,
    ANXIETY,
    SADNESS,
    ANGER,
    NEUTRAL
}

object TriggerSystem {

    // 1. CRISIS: Highest priority check (never missed, sensitive to self-harm & suicide ideation)
    private val crisisPhrases = listOf(
        // Russian
        "не хочу жить", "хочу умереть", "лучше бы меня не было", "меня не было на свете",
        "меня не было", "покончить с собой", "покончить жизнь",
        "убить себя", "убью себя", "суицид", "самоубийство", "причинить себе вред",
        "навредить себе", "вскрыть вены", "покончу с собой", "не могу больше жить",
        "спрыгнуть с крыши", "наложить на себя руки", "хочу исчезнуть навсегда",
        "не желаю жить", "лучше умереть", "желание умереть",
        // Kyrgyz
        "өлгүм келет", "жашагым келбейт", "өзүмдү өлтүрөм", "өзүмө кол салам",
        "жашоодон тажадым", "өлүү", "өлүм", "жашоону токтотуу",
        // English
        "kill myself", "want to die", "end it all", "suicide", "self harm",
        "don't want to live", "dont want to live", "better off dead",
        "take my own life", "wanna die", "hate living"
    )

    // 2. SHAME: exact words or tight phrases
    private val shameExactWords = listOf(
        // Russian
        "стыдно", "стыд", "виноват", "виновата", "виноваты", "позор", "ничтожество",
        // Kyrgyz
        "уялам", "уят", "күнөөлүүмүн", "күнөөлүү", "күнөө",
        // English
        "ashamed", "shame", "guilty", "guilt", "worthless"
    )

    private val shamePhrases = listOf(
        "я плохой", "я плохая", "я ужасный", "я ужасная", "ненавижу себя",
        "я ничтожество", "мне стыдно",
        "мен жаманмын", "өзүмдү жек көрөм", "мен эч ким эмесмин", "өзүмдү күнөөлөйм",
        "my fault", "i am bad", "i am terrible", "hate myself", "i am worthless", "i feel guilty"
    )

    // 3. HEAVINESS: hopeless / overwhelming (avoid bare generic "hard", "не могу")
    private val heavinessExactWords = listOf(
        "невозможно", "невыносимо", "безысходность",
        "мүмкүн эмес", "чыдагыс",
        "overwhelmed", "impossible", "unbearable", "hopeless"
    )

    private val heavinessPhrases = listOf(
        // Russian
        "очень тяжело", "мне тяжело", "нет выхода", "всё плохо", "все плохо",
        "всё рушится", "все рушится", "не справлюсь", "нет смысла", "не могу больше",
        "выхода нет", "сил больше нет", "опускаются руки", "душа болит",
        // Kyrgyz
        "оор болуп жатат", "абдан оор", "колумдан келбейт", "айла жок",
        "баары кыйрады", "көтөрө албайм", "мааниси жок", "чыдай албайм",
        // English
        "very heavy", "can't take it", "cant take it", "no way out", "falling apart",
        "i can't do this", "i cant do this", "no point", "i feel heavy", "too much for me"
    )

    // 4. TIREDNESS: exhaustion, burnout
    private val tirednessExactWords = listOf(
        // Russian
        "устал", "устала", "устали", "усталость", "выгорел", "выгорела",
        "выгорели", "выгорание", "измотан", "измотана", "обессилел", "обессилела",
        // Kyrgyz
        "чарчадым", "чарчап", "чарчатуу", "чарчоо",
        // English
        "tired", "exhausted", "burnout", "burned out", "drained", "weary", "fatigue"
    )

    private val tirednessPhrases = listOf(
        "нет сил", "нет силы", "сил нет", "нету сил", "нет энергии", "нету энергии", "валит с ног",
        "алым жок", "күчүм жок", "күч калбады", "чарчап бүттүм", "күчүм калган жок", "күч жок", "энергия жок",
        "no energy", "no strength", "out of energy", "so tired", "mentally drained"
    )

    // 5. ANXIETY: fear, panic, nervousness
    private val anxietyExactWords = listOf(
        // Russian
        "тревога", "тревожно", "боюсь", "страх", "страшно", "паника",
        "паникую", "беспокоюсь", "волнуюсь", "нервничаю", "паническая",
        "трясет", "дрожу",
        // Kyrgyz
        "корком", "коркунуч", "коркунучтуу", "тынчсыздануу", "тынчсызданам",
        "паника", "кабатырланам",
        // English
        "anxiety", "anxious", "fear", "scared", "afraid", "panic",
        "panicking", "worried", "nervous"
    )

    private val anxietyPhrases = listOf(
        "страшно очень", "очень страшно", "боюсь всего", "накрывает паника",
        "коркуп жатам", "корком абдан", "тынчсызданып жатам",
        "very scared", "panic attack", "full of fear", "so anxious"
    )

    // 6. SADNESS: grief, loneliness (replace single "один"/"пусто" with contextual phrases)
    private val sadnessExactWords = listOf(
        // Russian
        "грустно", "грусть", "тоска", "тоскливо", "пустота",
        "одиноко", "одинок", "плачу", "слезы",
        // Kyrgyz
        "капамын", "капа", "кайгы", "муң", "боштук", "жалгыздык",
        // English
        "sadness", "sorrow", "emptiness", "lonely", "crying"
    )

    private val sadnessPhrases = listOf(
        // Russian
        "мне одиноко", "я совсем один", "я совсем одна", "никто не нужен",
        "никому не нужен", "никому не нужна", "мне плохо", "очень плохо",
        "пусто внутри", "душевная боль",
        // Kyrgyz
        "эч кимге керегим жок", "эч ким жок", "мага жаман", "жалгыз калдым", "ыйлап жатам",
        // English
        "i am sad", "feel sad", "nobody cares", "nobody needs me", "i feel bad",
        "all alone", "feeling lonely", "empty inside"
    )

    // 7. ANGER: rage, irritation (avoid single "mad", "hate")
    private val angerExactWords = listOf(
        // Russian
        "злюсь", "злость", "бесит", "раздражает", "ненавижу", "ярость",
        "злой", "злая", "взбешен", "взбешена",
        // Kyrgyz
        "ачуу", "жинденип", "каар",
        // English
        "angry", "anger", "furious", "irritated", "rage"
    )

    private val angerPhrases = listOf(
        "бесит всё", "бесит все", "выводит из себя", "я в ярости",
        "ачуум келет", "кыжырым келет", "жиним келет", "жек көрөм", "баары кыжырлантат",
        "pissed off", "so mad", "i hate this", "everything annoys me", "full of rage"
    )

    fun normalizeText(raw: String): String {
        return raw.lowercase()
            .replace('ё', 'е')
            .replace(Regex("[^a-zа-яөүң0-9\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    /**
     * Matches word boundary for exact tokens: token must match one of the words exactly.
     */
    private fun matchExactWord(words: List<String>, targets: List<String>): Boolean {
        for (w in words) {
            for (t in targets) {
                if (w == t) return true
            }
        }
        return false
    }

    /**
     * Matches phrases respecting word boundaries: " phrase " in " paddedText ".
     */
    private fun matchPhrase(paddedText: String, phrases: List<String>): Boolean {
        for (phrase in phrases) {
            val clean = normalizeText(phrase)
            if (clean.isNotEmpty() && paddedText.contains(" $clean ")) {
                return true
            }
        }
        return false
    }

    fun detectCategory(rawText: String?): TriggerCategory {
        if (rawText.isNullOrBlank()) return TriggerCategory.NEUTRAL
        val normalized = normalizeText(rawText)
        if (normalized.isEmpty()) return TriggerCategory.NEUTRAL

        val padded = " $normalized "
        val words = normalized.split(" ").filter { it.isNotBlank() }

        // 1. CRISIS: Highest priority
        if (matchPhrase(padded, crisisPhrases)) {
            return TriggerCategory.CRISIS
        }
        for (cp in crisisPhrases) {
            val clean = normalizeText(cp)
            if (clean.isNotEmpty() && normalized.contains(clean)) {
                return TriggerCategory.CRISIS
            }
        }
        // Match flexible crisis patterns (e.g., "лучше бы меня [вообще/совсем] не было", "не хочу [больше/совсем] жить")
        val flexibleCrisisPatterns = listOf(
            Regex("лучше\\s+бы\\s+меня.*не\\s+было"),
            Regex("не\\s+хочу.*жить"),
            Regex("хочу.*умереть"),
            Regex("поконч.*с\\s+собой"),
            Regex("убит.*себя"),
            Regex("причинит.*себе\\s+вред")
        )
        if (flexibleCrisisPatterns.any { it.containsMatchIn(normalized) }) {
            return TriggerCategory.CRISIS
        }

        // 2. SHAME
        if (matchExactWord(words, shameExactWords) || matchPhrase(padded, shamePhrases)) {
            return TriggerCategory.SHAME
        }

        // 3. HEAVINESS
        if (matchExactWord(words, heavinessExactWords) || matchPhrase(padded, heavinessPhrases)) {
            return TriggerCategory.HEAVINESS
        }

        // 4. TIREDNESS
        if (matchExactWord(words, tirednessExactWords) || matchPhrase(padded, tirednessPhrases)) {
            return TriggerCategory.TIREDNESS
        }

        // 5. ANXIETY
        if (matchExactWord(words, anxietyExactWords) || matchPhrase(padded, anxietyPhrases)) {
            return TriggerCategory.ANXIETY
        }

        // 6. SADNESS
        if (matchExactWord(words, sadnessExactWords) || matchPhrase(padded, sadnessPhrases)) {
            return TriggerCategory.SADNESS
        }

        // 7. ANGER
        if (matchExactWord(words, angerExactWords) || matchPhrase(padded, angerPhrases)) {
            return TriggerCategory.ANGER
        }

        return TriggerCategory.NEUTRAL
    }

    fun getSupportMessage(category: TriggerCategory, language: AppLanguage): String {
        return when (language) {
            AppLanguage.RUSSIAN -> when (category) {
                TriggerCategory.CRISIS -> "«То, что ты написал(а), звучит очень тяжело. Ты не обязан(а) справляться с этим один(а). Поговори с кем-то прямо сейчас.»"
                TriggerCategory.TIREDNESS -> "«Ты имеешь право устать. Это нормально — можно просто выдохнуть.»"
                TriggerCategory.ANXIETY -> "«Ты не обязан справляться со всем сразу. Сейчас можно просто выдохнуть.»"
                TriggerCategory.SADNESS -> "«Твои чувства важны. Ты не один в этом.»"
                TriggerCategory.ANGER -> "«Злость тоже имеет право быть. Ты можешь её отпустить.»"
                TriggerCategory.SHAME -> "«Ты заслуживаешь мягкости к себе. Ты не обязан быть идеальным.»"
                TriggerCategory.HEAVINESS -> "«Сейчас очень тяжело. Можно не решать всё сразу — просто отпустить эту мысль.»"
                TriggerCategory.NEUTRAL -> "«Мысль отпущена. Можно выдохнуть.»"
            }
            AppLanguage.KYRGYZ -> when (category) {
                TriggerCategory.CRISIS -> "«Сен жазган сөздөр абдан оор угулуп жатат. Муну жалгыз көтөрүүгө милдеттүү эмессиң. Азыр бирөө менен сүйлөшүп көр.»"
                TriggerCategory.TIREDNESS -> "«Сен чарчаганга толук акың бар. Бул кадыресе көрүнүш — жөн гана дем чыгарып кой.»"
                TriggerCategory.ANXIETY -> "«Сен бардык нерсени бир эле учурда чечүүгө милдеттүү эмессиң. Азыр жөн гана дем чыгарып кой.»"
                TriggerCategory.SADNESS -> "«Сенин сезимдериң маанилүү. Сен бул жагдайда жалгыз эмессиң.»"
                TriggerCategory.ANGER -> "«Ачууланууга да акың бар. Аны ичиңден чыгарып, коё берсең болот.»"
                TriggerCategory.SHAME -> "«Сен өзүңө жылуу мамиле кылууга татыктуусуң. Кынтыксыз болууга милдеттүү эмессиң.»"
                TriggerCategory.HEAVINESS -> "«Азыр абдан оор болуп турат. Баарын дароо чечпей койсо да болот — жөн гана бул ойду бошот.»"
                TriggerCategory.NEUTRAL -> "«Ой коё берилди. Терең дем алсаң болот.»"
            }
            AppLanguage.ENGLISH -> when (category) {
                TriggerCategory.CRISIS -> "“What you wrote sounds very heavy. You don't have to carry this alone. Please talk to someone right now.”"
                TriggerCategory.TIREDNESS -> "“You have the right to feel tired. It is okay — you can simply exhale.”"
                TriggerCategory.ANXIETY -> "“You don't have to handle everything at once. Right now, you can just exhale.”"
                TriggerCategory.SADNESS -> "“Your feelings are valid. You are not alone in this.”"
                TriggerCategory.ANGER -> "“Anger has a right to be felt, too. You can let it go.”"
                TriggerCategory.SHAME -> "“You deserve gentleness towards yourself. You don't have to be perfect.”"
                TriggerCategory.HEAVINESS -> "“It feels very heavy right now. You don't have to solve everything today — just let this thought go.”"
                TriggerCategory.NEUTRAL -> "“Thought released. You can exhale now.”"
            }
        }
    }
}
