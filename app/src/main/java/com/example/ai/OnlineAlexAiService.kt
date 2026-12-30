package com.example.ai

import android.util.Log
import com.example.data.seed.PracticeScenario
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "OnlineAlexAiService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

private const val COACH_SYSTEM_INSTRUCTION =
    "You are Alex, a respectful, emotionally intelligent, confident dating & communication coach for young men. " +
        "You specialize in helping users start natural, engaging conversations with girls both in person and online (texts, DMs, dating apps, school, cafés, events). " +
        "Give practical, natural, authentic advice — never manipulative, never disrespectful, never pushy. " +
        "Keep replies concise, structured, warm, and immediately usable with exact example phrasing."

class OnlineAlexAiService {

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content { text(COACH_SYSTEM_INSTRUCTION) }
        )

    private val primaryChatModel by lazy {
        createChatModel(PRIMARY_MODEL, ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    private val repliesSchema = Schema.obj(
        properties = mapOf(
            "analysis" to Schema.string(description = "One-sentence read of the message she sent."),
            "sweet" to Schema.string(description = "Sweet natural reply"),
            "flirty" to Schema.string(description = "Light flirty playful reply"),
            "funny" to Schema.string(description = "Witty funny reply"),
            "mature" to Schema.string(description = "Calm mature reply"),
            "romantic" to Schema.string(description = "Warm romantic reply")
        )
    )

    private fun createRepliesModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = repliesSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content { text(COACH_SYSTEM_INSTRUCTION) }
        )

    private val primaryRepliesModel by lazy {
        createRepliesModel(PRIMARY_MODEL, ThinkingLevel.LOW)
    }

    private val fallbackRepliesModel by lazy {
        createRepliesModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    private val practiceSchema = Schema.obj(
        properties = mapOf(
            "partnerReply" to Schema.string(description = "Realistic in-character reply from the girl."),
            "score" to Schema.integer(description = "Score from 1 to 100 evaluating tone, warmth, confidence, and curiosity."),
            "coachFeedback" to Schema.string(description = "Short constructive coaching tip explaining what worked or what to improve."),
            "betterAlternative" to Schema.string(description = "One stronger example reply.")
        )
    )

    private fun createPracticeModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = practiceSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content { text(COACH_SYSTEM_INSTRUCTION) }
        )

    private val primaryPracticeModel by lazy {
        createPracticeModel(PRIMARY_MODEL, ThinkingLevel.LOW)
    }

    private val fallbackPracticeModel by lazy {
        createPracticeModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    private val starterOpenerSchema = Schema.obj(
        properties = mapOf(
            "openers" to Schema.array(
                items = Schema.string(),
                description = "Exactly 3 natural, respectful, copy-ready opening lines tailored to the setting."
            ),
            "timingTip" to Schema.string(description = "Short actionable tip on tone, body language, or timing."),
            "followUpLine" to Schema.string(description = "One smooth follow-up line or question to keep the conversation going after she replies.")
        )
    )

    private fun createStarterOpenerModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = starterOpenerSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content { text(COACH_SYSTEM_INSTRUCTION) }
        )

    private val primaryOpenerModel by lazy {
        createStarterOpenerModel(PRIMARY_MODEL, ThinkingLevel.LOW)
    }

    private val fallbackOpenerModel by lazy {
        createStarterOpenerModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    private val styledRepliesSchema = Schema.obj(
        properties = mapOf(
            "analysis" to Schema.string(description = "One concise sentence reading the tone of the message she sent."),
            "replies" to Schema.array(
                items = Schema.string(),
                description = "Exactly 3 distinct, natural, respectful reply options matching the requested style."
            )
        )
    )

    private fun createStyledRepliesModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = styledRepliesSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content { text(COACH_SYSTEM_INSTRUCTION) }
        )

    private val primaryStyledRepliesModel by lazy {
        createStyledRepliesModel(PRIMARY_MODEL, ThinkingLevel.LOW)
    }

    private val fallbackStyledRepliesModel by lazy {
        createStyledRepliesModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamCoachReply(
        situation: String,
        style: String,
        onPartialText: (String) -> Unit
    ): Result<String> {
        return try {
            val prompt = """
                User situation: "$situation"
                Preferred tone/style: $style

                Respond as Alex with:
                1. A brief calm read of the situation (1-2 sentences).
                2. One practical $style response in quotes they can copy and send immediately.
                3. One quick follow-up tip.
            """.trimIndent()

            val fullText = runWithFallback(primaryChatModel, fallbackChatModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                        onPartialText(buffer.toString())
                    }
                }
                buffer.toString()
            }
            if (fullText.isBlank()) {
                Result.failure(IllegalStateException("Alex returned an empty response."))
            } else {
                Result.success(fullText)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Coach streaming timed out", e)
            Result.failure(Exception("Online AI timed out. Please try again or switch to Offline Alex."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Coach streaming failed", e)
            Result.failure(e)
        }
    }

    suspend fun analyzeMessageAndSuggestReplies(messageReceived: String): Result<ReplyAnalysisResult> {
        return try {
            val prompt = """
                A girl sent this message: "$messageReceived"
                Analyze it briefly and provide 5 distinct natural, respectful replies matching the schema keys: sweet, flirty, funny, mature, romantic.
            """.trimIndent()

            val jsonText = runWithFallback(primaryRepliesModel, fallbackRepliesModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }

            if (jsonText.isBlank()) {
                return Result.failure(IllegalStateException("Online AI returned empty JSON."))
            }

            val json = JSONObject(jsonText)
            val result = ReplyAnalysisResult(
                analysis = json.getString("analysis"),
                replies = listOf(
                    ReplyOption("Sweet", json.getString("sweet")),
                    ReplyOption("Flirty", json.getString("flirty")),
                    ReplyOption("Funny", json.getString("funny")),
                    ReplyOption("Mature", json.getString("mature")),
                    ReplyOption("Romantic", json.getString("romantic"))
                ),
                fromOnlineAi = true
            )
            Result.success(result)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Reply analysis timed out", e)
            Result.failure(Exception("Online AI timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Reply analysis failed", e)
            Result.failure(e)
        }
    }

    suspend fun evaluatePracticeTurn(
        scenario: PracticeScenario,
        userReply: String,
        lastPartnerMessage: String
    ): Result<PracticeTurnFeedback> {
        return try {
            val prompt = """
                Roleplay practice scenario: ${scenario.title}
                Partner persona: ${scenario.partnerName}
                Context: ${scenario.contextSummary}
                Partner's last message: "$lastPartnerMessage"
                User replied: "$userReply"

                Respond with partner's realistic next message, an honest score (1-100), concise constructive coachFeedback, and a stronger betterAlternative reply.
            """.trimIndent()

            val jsonText = runWithFallback(primaryPracticeModel, fallbackPracticeModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }

            if (jsonText.isBlank()) {
                return Result.failure(IllegalStateException("Online AI returned empty feedback."))
            }

            val json = JSONObject(jsonText)
            Result.success(
                PracticeTurnFeedback(
                    partnerReply = json.getString("partnerReply"),
                    score = json.optInt("score", 70).coerceIn(1, 100),
                    coachFeedback = json.getString("coachFeedback"),
                    betterAlternative = json.getString("betterAlternative"),
                    fromOnlineAi = true
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Practice evaluation timed out", e)
            Result.failure(Exception("Online AI timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Practice evaluation failed", e)
            Result.failure(e)
        }
    }

    suspend fun streamStarterQuestionAnswer(
        question: String,
        setting: String,
        style: String,
        onPartialText: (String) -> Unit
    ): Result<String> {
        return try {
            val prompt = """
                The user is asking for live coaching on HOW TO START a conversation with a girl.
                Setting/context: $setting
                Preferred vibe/style: $style
                User's question: "$question"

                Answer clearly and practically as Alex:
                1. A quick direct answer & mindset tip (1-2 sentences).
                2. 2-3 exact, respectful example opening lines in quotes they can say or text right away.
                3. One quick "what to say next" follow-up tip.
            """.trimIndent()

            val fullText = runWithFallback(primaryChatModel, fallbackChatModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                        onPartialText(buffer.toString())
                    }
                }
                buffer.toString()
            }
            if (fullText.isBlank()) {
                Result.failure(IllegalStateException("Alex returned an empty answer."))
            } else {
                Result.success(fullText)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Starter Q&A timed out", e)
            Result.failure(Exception("Online AI timed out. Please try again or use Offline Openers."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Starter Q&A failed", e)
            Result.failure(e)
        }
    }

    suspend fun generateOnlineOpeners(
        setting: String,
        detail: String,
        style: String
    ): Result<StarterOpenerResult> {
        return try {
            val contextDetail = if (detail.isBlank()) "No extra detail provided." else "Extra detail: \"$detail\""
            val prompt = """
                Generate 3 natural, confident, respectful conversation openers to start talking to a girl.
                Setting: $setting
                Style/tone: $style
                $contextDetail

                Return JSON matching the schema with exactly 3 openers, a brief timingTip, and one followUpLine.
            """.trimIndent()

            val jsonText = runWithFallback(primaryOpenerModel, fallbackOpenerModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }

            if (jsonText.isBlank()) {
                return Result.failure(IllegalStateException("Online AI returned empty openers."))
            }

            val json = JSONObject(jsonText)
            val openersArray = json.getJSONArray("openers")
            val openers = (0 until openersArray.length())
                .map { openersArray.getString(it) }
                .filter { it.isNotBlank() }

            if (openers.isEmpty()) {
                return Result.failure(IllegalStateException("Online AI returned no openers."))
            }

            Result.success(
                StarterOpenerResult(
                    setting = setting,
                    openers = openers,
                    timingTip = json.getString("timingTip"),
                    followUpLine = json.getString("followUpLine"),
                    fromOnlineAi = true
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Online opener generation timed out", e)
            Result.failure(Exception("Online AI timed out. Please try again or use Offline Openers."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Online opener generation failed", e)
            Result.failure(e)
        }
    }

    suspend fun generateThreeStyledReplies(
        messageReceived: String,
        style: String
    ): Result<ReplyAnalysisResult> {
        return try {
            val prompt = """
                A girl sent this message: "$messageReceived"
                Requested response style: $style

                Analyze her message in 1 short sentence and return JSON with exactly 3 distinct, natural, respectful reply options in the $style style.
            """.trimIndent()

            val jsonText = runWithFallback(primaryStyledRepliesModel, fallbackStyledRepliesModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }

            if (jsonText.isBlank()) {
                return Result.failure(IllegalStateException("Online AI returned empty replies."))
            }

            val json = JSONObject(jsonText)
            val arr = json.getJSONArray("replies")
            val options = (0 until arr.length())
                .map { arr.getString(it) }
                .filter { it.isNotBlank() }
                .take(3)

            if (options.isEmpty()) {
                return Result.failure(IllegalStateException("Online AI returned no reply options."))
            }

            Result.success(
                ReplyAnalysisResult(
                    analysis = json.getString("analysis"),
                    replies = options.mapIndexed { idx, line -> ReplyOption("$style #${idx + 1}", line) },
                    fromOnlineAi = true
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Styled reply generation timed out", e)
            Result.failure(Exception("Online AI timed out. Please try again or run offline."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Styled reply generation failed", e)
            Result.failure(e)
        }
    }
}
