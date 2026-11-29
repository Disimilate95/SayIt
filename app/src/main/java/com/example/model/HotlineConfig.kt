package com.example.model

/**
 * Verified hotline configurations for supported regions.
 *
 * ВНИМАНИЕ: Проверить актуальность номеров перед релизом.
 */
data class HotlineItem(
    val number: String,
    val title: String,
    val subtitle: String,
    val isWebUrl: Boolean = false
)

object HotlineConfig {
    const val GLOBAL_SUPPORT_URL = "https://iasp.info/resources/Crisis_Centres"

    // Verified hotlines for Kyrgyzstan
    // 112: Единая служба экстренных вызовов
    // 111: Бесплатная анонимная линия психологической помощи (Центр «Телефон доверия»)
    // 102: Милиция
    val kyrgyzstanHotlinesRu = listOf(
        HotlineItem("112", "112 — Единая служба спасения", "Экстренная помощь: спасатели, скорая, полиция"),
        HotlineItem("111", "111 — Линия доверия и психологической помощи", "Бесплатно, круглосуточно и анонимно"),
        HotlineItem("102", "102 — Милиция", "Правоохранительные органы и экстренная безопасность"),
        HotlineItem("iasp.info", "Международная помощь (IASP)", "База доверенных кризисных линий по всему миру", isWebUrl = true)
    )

    val kyrgyzstanHotlinesKy = listOf(
        HotlineItem("112", "112 — Бирдиктүү куткаруу кызматы", "Өзгөчө кырдаал: куткаруучулар, тез жардам, милиция"),
        HotlineItem("111", "111 — Ишеним телефону (психологиялык жардам)", "Акысыз, күнү-түнү жана анонимдүү"),
        HotlineItem("102", "102 — Милиция", "Коопсуздук жана укук коргоо кызматы"),
        HotlineItem("iasp.info", "Эл аралык жардам (IASP)", "Дүйнө жүзү боюнча кризистик борборлордун тизмеси", isWebUrl = true)
    )

    val kyrgyzstanHotlinesEn = listOf(
        HotlineItem("112", "112 — Emergency Services", "General emergency: rescue, medical, police"),
        HotlineItem("111", "111 — Psychological Helpline", "Free, confidential, and 24/7 mental support"),
        HotlineItem("102", "102 — Police", "Law enforcement and emergency safety"),
        HotlineItem("iasp.info", "International Support (IASP)", "Global directory of verified crisis centers", isWebUrl = true)
    )

    fun getHotlines(language: AppLanguage): List<HotlineItem> = when (language) {
        AppLanguage.KYRGYZ -> kyrgyzstanHotlinesKy
        AppLanguage.RUSSIAN -> kyrgyzstanHotlinesRu
        AppLanguage.ENGLISH -> kyrgyzstanHotlinesEn
    }
}
