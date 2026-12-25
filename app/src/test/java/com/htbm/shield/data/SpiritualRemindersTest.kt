package com.htbm.shield.data

import org.junit.Assert.assertTrue
import org.junit.Test

class SpiritualRemindersTest {

    @Test
    fun `adult reminders include Nur 30-31, repentance hope, and hereafter motivation`() {
        assertTrue(SpiritualReminders.NUR_GAZE_VERSE.arabicText.contains("قُل لِّلْمُؤْمِنِينَ"))
        assertTrue(SpiritualReminders.NUR_GAZE_VERSE.arabicText.contains("وَقُل لِّلْمُؤْمِنَاتِ"))
        assertTrue(SpiritualReminders.ADULT_REMINDERS.any { it.arabicText.contains("إِنَّ الْحَسَنَاتِ يُذْهِبْنَ السَّيِّئَاتِ") })
        assertTrue(SpiritualReminders.ADULT_REMINDERS.size >= 7)

        SpiritualReminders.ADULT_REMINDERS.forEach { item ->
            assertTrue(item.arabicText.isNotBlank())
            assertTrue(item.turkishMeal.isNotBlank())
            assertTrue(item.source.isNotBlank())
            assertTrue(item.hopeMessageTr.isNotBlank())
            listOf("tr", "en", "ar").forEach { lang ->
                val loc = item.localize(lang)
                assertTrue(loc.title.isNotBlank())
                assertTrue(loc.meaning.isNotBlank())
                assertTrue(loc.source.isNotBlank())
                assertTrue(loc.hopeMessage.isNotBlank())
            }
        }
    }

    @Test
    fun `short-form time reminders include Quranic and Hadith reminders with valid fields`() {
        assertTrue(SpiritualReminders.TIME_REMINDERS.size >= 5)
        SpiritualReminders.TIME_REMINDERS.forEach { item ->
            assertTrue(item.arabicText.isNotBlank())
            assertTrue(item.turkishMeal.isNotBlank())
            assertTrue(item.source.isNotBlank())
            assertTrue(item.hopeMessageTr.isNotBlank())
            listOf("tr", "en", "ar").forEach { lang ->
                val loc = item.localize(lang)
                assertTrue(loc.title.isNotBlank())
                assertTrue(loc.meaning.isNotBlank())
                assertTrue(loc.source.isNotBlank())
                assertTrue(loc.hopeMessage.isNotBlank())
            }
        }
    }
}
