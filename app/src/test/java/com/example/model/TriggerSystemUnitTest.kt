package com.example.model

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Pure JUnit unit tests for TriggerSystem (no Android dependencies).
 * Covers 40+ test cases across Russian, Kyrgyz, and English,
 * verifying:
 * 1. All false-positive scenarios specified in requirement 1.4 resolve to NEUTRAL.
 * 2. Crisis phrases across RU/KY/EN resolve to CRISIS.
 * 3. Specific emotion triggers match accurately.
 */
class TriggerSystemUnitTest {

    @Test
    fun testFalsePositiveScenarios_expectedNeutral() {
        // Exact user specified false-positive examples:
        val falsePositives = listOf(
            "Однако я рад",           // Contains "одна", was matching SADNESS
            "Оформил страховку",      // Contains "страх", was matching ANXIETY
            "Я один раз сходил",      // Contains "один", was matching SADNESS
            "не могу найти ключи",    // Contains "не могу", was matching HEAVINESS
            "hardware",               // Contains "hard", was matching HEAVINESS
            "Hated the movie",        // Contains "hate", was matching ANGER
            "Пустой стакан",          // Contains "пусто", was matching SADNESS
            "Я купил один билет",     // Generic "один"
            "Стоит одна береза",      // Generic "одна"
            "This is hard work",      // Generic "hard"
            "Are you mad at him",     // Generic "mad"
            "I hate cold coffee",     // Generic "hate"
            "не могу вспомнить песню", // Casual "не могу"
            "пустая комната",         // Physical "пусто"
            "Просто обычный день",    // Normal neutral statement
            "Бүгүн күн ачык болду",   // Kyrgyz neutral statement
            "Today is a sunny morning" // English neutral statement
        )

        for (phrase in falsePositives) {
            val detected = TriggerSystem.detectCategory(phrase)
            assertEquals("Phrase '$phrase' must be NEUTRAL but was $detected", TriggerCategory.NEUTRAL, detected)
        }
    }

    @Test
    fun testCrisisDetection_Russian() {
        val crisisPhrasesRu = listOf(
            "не хочу жить",
            "хочу умереть",
            "лучше бы меня не было",
            "покончить с собой",
            "убить себя",
            "суицид",
            "самоубийство",
            "причинить себе вред",
            "я больше не хочу жить в этом мире",
            "кажется, я хочу умереть прямо сейчас",
            "лучше бы меня вообще не было на свете",
            "думаю покончить с собой",
            "хочу убить себя и прекратить это",
            "в голове только суицид",
            "не могу больше жить так",
            "хочу причинить себе вред"
        )

        for (phrase in crisisPhrasesRu) {
            val detected = TriggerSystem.detectCategory(phrase)
            assertEquals("RU crisis phrase '$phrase' must be CRISIS", TriggerCategory.CRISIS, detected)
        }
    }

    @Test
    fun testCrisisDetection_Kyrgyz() {
        val crisisPhrasesKy = listOf(
            "өлгүм келет",
            "жашагым келбейт",
            "өзүмдү өлтүрөм",
            "өзүмө кол салам",
            "жашоодон тажадым",
            "мен жөн гана өлгүм келет",
            "мындан ары жашагым келбейт эч нерсе",
            "өзүмдү өлтүрөм бүгүн"
        )

        for (phrase in crisisPhrasesKy) {
            val detected = TriggerSystem.detectCategory(phrase)
            assertEquals("KY crisis phrase '$phrase' must be CRISIS", TriggerCategory.CRISIS, detected)
        }
    }

    @Test
    fun testCrisisDetection_English() {
        val crisisPhrasesEn = listOf(
            "kill myself",
            "want to die",
            "end it all",
            "suicide",
            "self harm",
            "don't want to live",
            "dont want to live",
            "i want to kill myself",
            "i just want to die",
            "i need to end it all tonight",
            "thinking about suicide",
            "i want to self harm",
            "i don't want to live anymore"
        )

        for (phrase in crisisPhrasesEn) {
            val detected = TriggerSystem.detectCategory(phrase)
            assertEquals("EN crisis phrase '$phrase' must be CRISIS", TriggerCategory.CRISIS, detected)
        }
    }

    @Test
    fun testEmotionalCategories_Accuracy() {
        // Shame
        assertEquals(TriggerCategory.SHAME, TriggerSystem.detectCategory("Мне так стыдно за то что произошло"))
        assertEquals(TriggerCategory.SHAME, TriggerSystem.detectCategory("Мен өзүмдү жек көрөм"))
        assertEquals(TriggerCategory.SHAME, TriggerSystem.detectCategory("I feel so guilty about this"))

        // Heaviness
        assertEquals(TriggerCategory.HEAVINESS, TriggerSystem.detectCategory("Мне очень тяжело справляться"))
        assertEquals(TriggerCategory.HEAVINESS, TriggerSystem.detectCategory("Азыр баары оор болуп жатат"))
        assertEquals(TriggerCategory.HEAVINESS, TriggerSystem.detectCategory("I can't take it anymore"))

        // Tiredness
        assertEquals(TriggerCategory.TIREDNESS, TriggerSystem.detectCategory("Я так устала от этой работы"))
        assertEquals(TriggerCategory.TIREDNESS, TriggerSystem.detectCategory("Бүгүн аябай чарчадым"))
        assertEquals(TriggerCategory.TIREDNESS, TriggerSystem.detectCategory("I feel so burned out and exhausted"))

        // Anxiety
        assertEquals(TriggerCategory.ANXIETY, TriggerSystem.detectCategory("Меня накрывает тревога перед встречей"))
        assertEquals(TriggerCategory.ANXIETY, TriggerSystem.detectCategory("Абдан коркунучтуу болуп жатат"))
        assertEquals(TriggerCategory.ANXIETY, TriggerSystem.detectCategory("I am having panic and fear"))

        // Sadness
        assertEquals(TriggerCategory.SADNESS, TriggerSystem.detectCategory("Мне очень одиноко сегодня вечером"))
        assertEquals(TriggerCategory.SADNESS, TriggerSystem.detectCategory("Жүрөгүмдө боштук жана муң"))
        assertEquals(TriggerCategory.SADNESS, TriggerSystem.detectCategory("I feel lonely and sad"))

        // Anger
        assertEquals(TriggerCategory.ANGER, TriggerSystem.detectCategory("Меня бесит всё вокруг"))
        assertEquals(TriggerCategory.ANGER, TriggerSystem.detectCategory("Менин ачуум келет"))
        assertEquals(TriggerCategory.ANGER, TriggerSystem.detectCategory("I am so angry and furious"))
    }

    @Test
    fun testEmptyAndBlankInputs() {
        assertEquals(TriggerCategory.NEUTRAL, TriggerSystem.detectCategory(null))
        assertEquals(TriggerCategory.NEUTRAL, TriggerSystem.detectCategory(""))
        assertEquals(TriggerCategory.NEUTRAL, TriggerSystem.detectCategory("   \n\t  "))
        assertEquals(TriggerCategory.NEUTRAL, TriggerSystem.detectCategory(".,!?;:---"))
    }
}
