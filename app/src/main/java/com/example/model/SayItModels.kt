package com.example.model

enum class AppLanguage(val code: String, val displayName: String, val badge: String) {
    KYRGYZ("ky", "Кыргызча", "KY"),
    RUSSIAN("ru", "Русский", "RU"),
    ENGLISH("en", "English", "EN")
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

enum class InfoDialogType {
    DISCLAIMER,
    HOW_TO_USE,
    ABOUT,
    SUPPORT
}

data class HotlineInfo(
    val number: String,
    val title: String,
    val subtitle: String
)

// TODO: У приложения пока нет собственного домена почты; при появлении рабочего ящика переключить SHOW_CONTACT_BUTTON = true
const val SUPPORT_EMAIL = "support@sayit.app"
const val SHOW_CONTACT_BUTTON = false

data class SayItStrings(
    val appTitle: String,
    val recipientLabel: String,
    val voidBadge: String,
    val quietTitle: String,
    val quietSubtitle: String,
    val placeholder: String,
    val hintText: String,
    val releaseButton: String,
    val thoughtReleased: String,
    val recording: String,
    val recordVoice: String,
    val stopRecording: String,
    val play: String,
    val pause: String,
    val rerecord: String,
    val deleteRecording: String,
    val emptyWarning: String,
    val disclaimerTitle: String,
    val disclaimerBody: String,
    val disclaimerButton: String,
    val menuTitle: String,
    val languageLabel: String,
    val themeLabel: String,
    val themeSystem: String,
    val themeLight: String,
    val themeDark: String,
    val howToUse: String,
    val howToUseBody: String,
    val aboutApp: String,
    val aboutAppBody: String,
    val support: String,
    val supportIntro: String,
    val supportQuote: String,
    val supportWriteTeam: String,
    val closeButton: String,
    val shareApp: String,
    val shareContent: String,
    val micPermissionRequired: String,
    val maxDurationReached: String,
    val volumeLabel: String,
    val poweredByText: String,
    val changeRecipient: String,
    val clearText: String,
    val close: String,
    val undoRelease: String,
    val micAccessError: String,
    val recipientPrefix: String,
    val voiceBubbleLabel: String,
    val dissolveIn2Sec: String,
    val breathingExercises: String,
    val hotlines: List<HotlineInfo>
)

object TranslationProvider {
    fun get(lang: AppLanguage): SayItStrings = when (lang) {
        AppLanguage.KYRGYZ -> SayItStrings(
            appTitle = "SayIt",
            recipientLabel = "кимге — өзүңүз жазыңыз", // текшерүү носителем
            voidBadge = "ААЛАМГА",
            quietTitle = "Бул жерде азырынча тынч",
            quietSubtitle = "Ичиңиздеги ойду же сезимди жазыңыз же үн менен айтыңыз, анан коё бериңиз. Билдирүү өзү жок болот.",
            placeholder = "Ичиңдегини үн чыгарып айт...\nбир эле сөз болсо да, кыйкырык болсо да.",
            hintText = "Бул жерде баары убактылуу. Каалаганыңызды жазып, анан бошотуңуз.",
            releaseButton = "Коё берүү", // текшерүү носителем
            thoughtReleased = "Ой коё берилди ✨", // текшерүү носителем
            recording = "жаздыруу",
            recordVoice = "Үн жаздыруу",
            stopRecording = "Токтотуу",
            play = "Угуу",
            pause = "Тыным",
            rerecord = "Кайра жаздыруу",
            deleteRecording = "Өчүрүү",
            emptyWarning = "Адегенде бир нерсе жазыңыз же үн жаздырыңыз",
            disclaimerTitle = "Эскертүү",
            disclaimerBody = "SayIt медициналык, психологиялык же психотерапиялык жардам болуп саналбайт.\n\nСиз жазган же жаздырган нерселердин бардыгы ушул түзмөктө гана сакталат жана «Коё берүү» баскычын баскандан кийин толугу менен жок болот.\n\nБиз сиздин ойлоруңузду эч жакка сактабайбыз. Мында аккаунттар жана тарых жок.",
            disclaimerButton = "Түшүнүктүү, баштайбыз",
            menuTitle = "Меню",
            languageLabel = "Тил",
            themeLabel = "Тема",
            themeSystem = "Системалык",
            themeLight = "Жарык",
            themeDark = "Күңүрт",
            howToUse = "Кантип колдонуу керек",
            howToUseBody = "1. Ичиңиздеги ойду же сезимди жазыңыз же үн менен жаздырыңыз.\n\n2. «Коё берүү» баскычын басыңыз же облачкону өйдө карай сүрүңүз.\n\n3. Сиздин оюңуз ааламга сиңип, эс тутумдан толугу менен өчөт.",
            aboutApp = "SayIt — жалгыз максат", // текшерүү носителем
            aboutAppBody = "Ичиңиздеги айта албаган сөздөрдү — элестүү дарекке — жазып же үн менен айтып, коё берүү. Билдирүү бир нече секундда жок болот.\n\nЭч нерсе сакталбайт, тарых, аккаунттар жана аналитика жок.\n\nЖаз — жана коё бер.", // текшерүү носителем
            support = "Психологиялык колдоо",
            supportIntro = "Эгер ичиңизде оор болуп жатса жана кетпей жатса — уга алган адам менен сүйлөшүңүз.",
            supportQuote = "Кээде «коё берүү» — бул жардам суроо жөнүндө дагы. Сиз буга толук укуктуусуз.",
            supportWriteTeam = "Командага жазуу", // текшерүү носителем
            closeButton = "Жабуу", // текшерүү носителем
            shareApp = "Колдонмо менен бөлүшүү",
            shareContent = "SayIt — ичиңдеги ойду коё берүүчү тынч мейкиндик.",
            micPermissionRequired = "Үн жаздыруу үчүн микрофонго уруксат керек",
            maxDurationReached = "Максималдуу убакыт бүттү (2 мүнөт)",
            volumeLabel = "Үн деңгээли",
            poweredByText = "SayIt Ephemeral Space",
            changeRecipient = "Даректи өзгөртүү",
            clearText = "Тазалоо",
            close = "Жабуу",
            undoRelease = "Артка кайтаруу",
            micAccessError = "Микрофонго жетүү мүмкүн болгон жок",
            recipientPrefix = "Кимге:",
            voiceBubbleLabel = "• Үн билдирүү",
            dissolveIn2Sec = "✦ 2 секундда биротоло жок болот",
            breathingExercises = "Дем алуу көнүгүүлөрү",
            // ВНИМАНИЕ: Проверить актуальность номеров перед релизом.
            hotlines = listOf(
                HotlineInfo("112", "112 — Бирдиктүү куткаруу кызматы", "Өзгөчө кырдаал: куткаруучулар, тез жардам, милиция"),
                HotlineInfo("111", "111 — Ишеним телефону (психологиялык жардам)", "Акысыз, күнү-түнү жана анонимдүү"),
                HotlineInfo("102", "102 — Милиция", "Коопсуздук жана укук коргоо кызматы"),
                HotlineInfo("iasp.info", "Эл аралык жардам (IASP)", "Дүйнө жүзү боюнча кризистик борборлордун тизмеси")
            )
        )
        AppLanguage.RUSSIAN -> SayItStrings(
            appTitle = "SayIt",
            recipientLabel = "кому — напиши сам(а)",
            voidBadge = "В ПУСТОТУ",
            quietTitle = "Здесь пока тихо",
            quietSubtitle = "Напиши или запиши то, что держишь в себе, — и отпусти. Сообщение растворится само.",
            placeholder = "Скажи вслух то, что держишь в себе...\nхоть одно слово, хоть крик.",
            hintText = "Здесь всё временно. Выскажитесь, а затем отпустите.",
            releaseButton = "Отпустить",
            thoughtReleased = "Мысль отпущена ✨",
            recording = "запись",
            recordVoice = "Записать голос",
            stopRecording = "Остановить",
            play = "Воспроизвести",
            pause = "Пауза",
            rerecord = "Перезаписать",
            deleteRecording = "Удалить",
            emptyWarning = "Напишите или надиктуйте что-нибудь...",
            disclaimerTitle = "Дисклеймер",
            disclaimerBody = "SayIt не является медицинской, психологической или психотерапевтической помощью.\n\nВсё, что ты пишешь или записываешь, существует только на этом устройстве и полностью исчезает после нажатия «Отпустить».\n\nМы никуда не сохраняем твои мысли. Здесь нет аккаунтов и истории.",
            disclaimerButton = "Понятно, начинаем",
            menuTitle = "Меню",
            languageLabel = "Язык",
            themeLabel = "Тема",
            themeSystem = "Системная",
            themeLight = "Светлая",
            themeDark = "Тёмная",
            howToUse = "Как пользоваться",
            howToUseBody = "1. Изложите свои мысли, переживания или обиды текстом или надиктуйте в микрофон.\n\n2. Нажмите кнопку «Отпустить» или смахните облачко вверх.\n\n3. Контент плавно растворится, унося напряжение. Никаких следов не останется.",
            aboutApp = "SayIt — одна задача",
            aboutAppBody = "Написать или проговорить то, что не можешь сказать вслух — воображаемому адресату — и отпустить это. Сообщение растворяется через пару секунд.\n\nНикакого сохранения, истории, аккаунтов, аналитики.\n\nНапиши — и отпусти.\n\nДля людей 18–40 с высокой тревожностью и склонностью к руминации — тем, кто часто «проглатывает» слова. И тем, кто бросал дневники, потому что «потом стыдно перечитывать».",
            support = "Поддержка",
            supportIntro = "Если внутри тяжело долго и не отпускает — поговори с кем-то, кто умеет слушать.",
            supportQuote = "Иногда «отпустить» — это тоже про то, чтобы попросить о помощи вслух. Ты имеешь на это право.",
            supportWriteTeam = "Написать команде",
            closeButton = "Закрыть",
            shareApp = "Поделиться приложением",
            shareContent = "SayIt — тихое и спокойное место, чтобы высказаться и отпустить мысли.",
            micPermissionRequired = "Для записи голоса требуется доступ к микрофону",
            maxDurationReached = "Достигнут лимит записи (2 минуты)",
            volumeLabel = "Громкость",
            poweredByText = "SayIt Ephemeral Space",
            changeRecipient = "Изменить адресата",
            clearText = "Очистить текст",
            close = "Закрыть",
            undoRelease = "Отменить",
            micAccessError = "Не удалось получить доступ к микрофону",
            recipientPrefix = "Кому:",
            voiceBubbleLabel = "• Голосовое",
            dissolveIn2Sec = "✦ Растворится навсегда через 2 сек",
            breathingExercises = "Дыхательные упражнения",
            // ВНИМАНИЕ: Проверить актуальность номеров перед релизом.
            hotlines = listOf(
                HotlineInfo("112", "112 — Единая служба спасения", "Экстренная помощь: спасатели, скорая, полиция"),
                HotlineInfo("111", "111 — Линия доверия и психологической помощи", "Бесплатно, круглосуточно и анонимно"),
                HotlineInfo("102", "102 — Милиция", "Правоохранительные органы и экстренная безопасность"),
                HotlineInfo("iasp.info", "Международная помощь (IASP)", "База доверенных кризисных линий по всему миру")
            )
        )
        AppLanguage.ENGLISH -> SayItStrings(
            appTitle = "SayIt",
            recipientLabel = "to — write yourself",
            voidBadge = "INTO THE VOID",
            quietTitle = "It's quiet here",
            quietSubtitle = "Write or record what you keep inside, then let it go. The message will dissolve on its own.",
            placeholder = "Speak out what you keep inside...\neven a single word, even a scream.",
            hintText = "Everything here is ephemeral. Express yourself and let it go.",
            releaseButton = "Release",
            thoughtReleased = "Thought released ✨",
            recording = "recording",
            recordVoice = "Record voice",
            stopRecording = "Stop",
            play = "Play",
            pause = "Pause",
            rerecord = "Re-record",
            deleteRecording = "Delete",
            emptyWarning = "Write or record something first...",
            disclaimerTitle = "Disclaimer",
            disclaimerBody = "SayIt is not medical, psychological, or psychotherapeutic assistance.\n\nEverything you write or record exists only on this device and vanishes completely after pressing \"Release\".\n\nWe never store your thoughts anywhere. There are no accounts and no history.",
            disclaimerButton = "Understood, let's start",
            menuTitle = "Menu",
            languageLabel = "Language",
            themeLabel = "Theme",
            themeSystem = "System",
            themeLight = "Light",
            themeDark = "Dark",
            howToUse = "How to use",
            howToUseBody = "1. Type or speak whatever thoughts, worries, or burdens you carry.\n\n2. Tap \"Release\" or swipe up on the cloud bubble.\n\n3. Watch it dissipate into peace. Everything is permanently erased.",
            aboutApp = "SayIt — Single Purpose",
            aboutAppBody = "Write or speak what you couldn't say aloud — to an imaginary recipient — and let it go. The message dissolves in moments.\n\nNo saving, no history, no accounts, no trackers.\n\nWrite — and release.\n\nFor anyone holding words inside or struggling with rumination.",
            support = "Support",
            supportIntro = "If heaviness lingers within — speak to someone who knows how to listen.",
            supportQuote = "Sometimes \"releasing\" also means daring to ask for help out loud. You deserve to be heard.",
            supportWriteTeam = "Contact team",
            closeButton = "Close",
            shareApp = "Share SayIt",
            shareContent = "SayIt — a serene, safe space to speak your mind and release it.",
            micPermissionRequired = "Microphone permission is required to record audio",
            maxDurationReached = "Maximum recording duration reached (2 minutes)",
            volumeLabel = "Volume",
            poweredByText = "SayIt Ephemeral Space",
            changeRecipient = "Change recipient",
            clearText = "Clear text",
            close = "Close",
            undoRelease = "Undo",
            micAccessError = "Could not access microphone",
            recipientPrefix = "To:",
            voiceBubbleLabel = "• Voice",
            dissolveIn2Sec = "✦ Dissolves forever in 2 sec",
            breathingExercises = "Breathing exercises",
            // ВНИМАНИЕ: Проверить актуальность номеров перед релизом.
            hotlines = listOf(
                HotlineInfo("112", "112 — Emergency Services", "General emergency: rescue, medical, police"),
                HotlineInfo("111", "111 — Psychological Helpline", "Free, confidential, and 24/7 mental support"),
                HotlineInfo("102", "102 — Police", "Law enforcement and emergency safety"),
                HotlineInfo("iasp.info", "International Support (IASP)", "Global directory of verified crisis centers")
            )
        )
    }
}
