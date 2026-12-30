package com.example

import com.example.ai.ConversationSettings
import com.example.ai.OfflineAlexEngine
import com.example.ai.ReplyStyles
import com.example.ai.ResponseStyles
import com.example.data.seed.PreloadedCoachingData
import com.example.data.seed.PreloadedCompliments
import com.example.data.seed.PreloadedQuotesPart1
import com.example.data.seed.PreloadedQuotesPart2
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun quotesLibraryHasAtLeast300UniqueOfflineQuotes() {
        val allQuotes = PreloadedQuotesPart1.quotes + PreloadedQuotesPart2.quotes
        assertTrue("Expected >= 300 quotes, got ${allQuotes.size}", allQuotes.size >= 300)
        assertEquals("Quote IDs must be unique", allQuotes.size, allQuotes.map { it.id }.toSet().size)
        val categories = allQuotes.map { it.category }.toSet()
        assertEquals(10, categories.size)
    }

    @Test
    fun complimentsLibraryCoversAll12CategoriesAndPersonalizes() {
        val all = PreloadedCompliments.compliments
        assertEquals(12, PreloadedCompliments.categories.size)
        assertTrue(PreloadedCompliments.categories.contains("Funny"))
        assertTrue(all.size >= 130)
        assertEquals(all.size, all.map { it.id }.toSet().size)

        val personalized = PreloadedCompliments.personalize("Your smile lights up the room.", "Maya")
        assertTrue(personalized.startsWith("Maya,"))

        val morningPersonalized = PreloadedCompliments.personalize("Good morning — shine today!", "Elena")
        assertTrue(morningPersonalized.startsWith("Good morning, Elena"))
    }

    @Test
    fun coachingDataContainsAllGuidesAndScenarios() {
        assertTrue(PreloadedCoachingData.tips.size >= 16)
        assertEquals(6, PreloadedCoachingData.practiceScenarios.size)
        assertTrue(PreloadedCoachingData.conversationStarters.size >= 8)
    }

    @Test
    fun replyAssistantGeneratesFiveStyledRepliesForDryTexts() {
        listOf("Fine u?", "Hey", "Okay", "Hmm").forEach { prompt ->
            val result = OfflineAlexEngine.analyzeAndGenerateReplies(prompt)
            assertEquals("Expected 5 replies for '$prompt'", 5, result.replies.size)
            assertEquals(
                listOf("Sweet", "Flirty", "Funny", "Mature", "Romantic"),
                result.replies.map { it.style }
            )
            assertTrue(result.replies.all { it.text.isNotBlank() })
        }
    }

    @Test
    fun offlineCoachSupportsAllEightResponseStyles() {
        assertEquals(8, ResponseStyles.all.size)
        ResponseStyles.all.forEach { style ->
            val response = OfflineAlexEngine.generateCoachResponse("How do I flirt naturally?", style)
            assertTrue("Empty response for $style", response.isNotBlank())
            assertTrue("Missing style label for $style", response.contains(style))
        }
    }

    @Test
    fun practiceEvaluatorRewardsWarmQuestionsOverHarshReplies() {
        val scenario = PreloadedCoachingData.practiceScenarios.first()
        val warm = OfflineAlexEngine.evaluatePracticeReply(
            scenario,
            "Great minds think alike! I'm Jordan—do you genuinely love that drink too?",
            0
        )
        val harsh = OfflineAlexEngine.evaluatePracticeReply(scenario, "whatever boring", 0)
        assertTrue("Warm score (${warm.score}) should beat harsh score (${harsh.score})", warm.score > harsh.score)
        assertTrue(warm.coachFeedback.isNotBlank())
    }

    @Test
    fun offlineOpenersCoversAllSettingsWithThreeOpenersAndTips() {
        assertEquals(8, ConversationSettings.all.size)
        ConversationSettings.all.forEach { setting ->
            val result = OfflineAlexEngine.generateOfflineOpeners(setting, "iced matcha", "Confident")
            assertEquals("Expected 3 openers for $setting", 3, result.openers.size)
            assertTrue("Openers must be non-blank for $setting", result.openers.all { it.isNotBlank() })
            assertTrue("Timing tip missing for $setting", result.timingTip.isNotBlank())
            assertTrue("Follow-up line missing for $setting", result.followUpLine.isNotBlank())
            assertEquals(false, result.fromOnlineAi)
        }
    }

    @Test
    fun styledReplyAssistantGeneratesThreeRepliesForAllSevenStyles() {
        assertEquals(7, ReplyStyles.all.size)
        ReplyStyles.all.forEach { style ->
            val result = OfflineAlexEngine.generateStyledReplies("Fine u?", style)
            assertEquals("Expected 3 replies for $style", 3, result.replies.size)
            assertTrue("Replies must be non-blank for $style", result.replies.all { it.text.isNotBlank() })
            assertTrue(result.analysis.isNotBlank())
            assertEquals(false, result.fromOnlineAi)
        }
    }
}
