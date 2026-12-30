package com.example.ai

import com.example.data.seed.PracticeScenario
import kotlin.random.Random

object ResponseStyles {
    val all: List<String> = listOf(
        "Romantic", "Funny", "Flirty", "Sweet",
        "Confident", "Mature", "Playful", "Respectful"
    )
}

object ReplyStyles {
    val all: List<String> = listOf(
        "Romantic", "Funny", "Flirty", "Respectful",
        "Confident", "Sweet", "Serious"
    )
}

data class ReplyOption(
    val style: String,
    val text: String
)

data class ReplyAnalysisResult(
    val analysis: String,
    val replies: List<ReplyOption>,
    val fromOnlineAi: Boolean = false
)

data class PracticeTurnFeedback(
    val partnerReply: String,
    val score: Int,
    val coachFeedback: String,
    val betterAlternative: String,
    val fromOnlineAi: Boolean = false
)

data class StarterOpenerResult(
    val setting: String,
    val openers: List<String>,
    val timingTip: String,
    val followUpLine: String,
    val fromOnlineAi: Boolean = false
)

object ConversationSettings {
    val all: List<String> = listOf(
        "Coffee Shop", "School / Class", "Instagram DM", "WhatsApp / Text",
        "Party / Event", "Dating App", "Street / Park", "Mutual Friends"
    )
}

object OfflineAlexEngine {

    fun generateCoachResponse(userInput: String, style: String): String {
        val lower = userInput.trim().lowercase()
        val chosenStyle = if (style in ResponseStyles.all) style else "Confident"

        val dryReply = detectDryTextCoaching(lower, chosenStyle)
        if (dryReply != null) return dryReply

        val topicAdvice = when {
            containsAny(lower, "approach", "walk up", "talk to her in person", "first time", "introduce") ->
                CoachBlock(
                    headline = "Approaching with Calm Presence",
                    insight = "Open with a warm half-smile, relaxed shoulders, and an observation about the shared moment. Keep it under 20 seconds so it feels effortless and zero-pressure.",
                    scripts = mapOf(
                        "Romantic" to "Excuse me, I don't usually stop strangers, yet your energy caught my attention instantly. I'm Alex—how's your day treating you?",
                        "Funny" to "Quick urgent survey: are we both pretending to look busy here, or is it just me? I'm Alex.",
                        "Flirty" to "Fair warning, I just used up all my courage walking over here—so hopefully your smile is as kind as it looks.",
                        "Sweet" to "Hey, I really like your style and just wanted to say hi before I regretted not doing it. I'm Alex.",
                        "Confident" to "Hey, I saw you from across the room and wanted to introduce myself properly. I'm Alex—what's your name?",
                        "Mature" to "Hello, I hope I'm not interrupting your moment. You seemed really approachable, so I wanted to say hi. I'm Alex.",
                        "Playful" to "Okay, I'm giving myself ten seconds to make a decent first impression—hey, I'm Alex. How am I doing so far?",
                        "Respectful" to "Excuse me, I hope you're having a lovely day. I just wanted to say hello—and if you're busy, no worries at all!"
                    )
                )

            containsAny(lower, "flirt", "tease", "chemistry", "spark", "tension") ->
                CoachBlock(
                    headline = "Natural Flirting Without Trying Too Hard",
                    insight = "Great flirting blends warm appreciation with light playful challenge. Never put yourself down, and keep teasing affectionate rather than sharp.",
                    scripts = mapOf(
                        "Romantic" to "Careful—talking to you like this makes it dangerously easy to look forward to your texts.",
                        "Funny" to "I'd tell you a smooth line, except you already stole all my focus.",
                        "Flirty" to "You're making it really hard to act cool right now, just so you know.",
                        "Sweet" to "I don't know if you realize it, but you make ordinary conversations feel pretty special.",
                        "Confident" to "You've got great energy. I think we should grab coffee this week and see if you're this fun in person.",
                        "Mature" to "I really enjoy our chemistry—conversations with you feel natural and genuinely exciting.",
                        "Playful" to "Are you always this charming, or do I just bring out your best material?",
                        "Respectful" to "I genuinely enjoy talking with you—you have such a warm, captivating vibe."
                    )
                )

            containsAny(lower, "smile", "happy", "cheer", "sad", "bad day", "stressed", "tired") ->
                CoachBlock(
                    headline = "Making Her Feel Warm & Seen",
                    insight = "When she's having a heavy day, validate her feelings first before joking or fixing anything. Warm presence beats clever advice every time.",
                    scripts = mapOf(
                        "Romantic" to "Wish I could steal you away from all that stress for an hour and just make you smile properly.",
                        "Funny" to "Official decree: today owes you an apology, snacks, and zero extra drama.",
                        "Flirty" to "Sounds like you need a really good distraction—lucky for you, I happen to be free.",
                        "Sweet" to "I'm sorry today felt so heavy. Take a breath—you handled a lot, and I'm always here if you want to vent.",
                        "Confident" to "Rough days happen, and you're more than tough enough to shake it off. Tell me what part drained you most.",
                        "Mature" to "That sounds genuinely exhausting. Do you want someone to listen, or would a light distraction help more right now?",
                        "Playful" to "Emergency smile mission activated: tell me one tiny win from today, even if it's just surviving lunch.",
                        "Respectful" to "You don't have to carry today perfectly. Rest up tonight—no pressure to reply right away."
                    )
                )

            containsAny(lower, "reject", "said no", "not interested", "turned down", "ghost", "ignored", "seen", "left on read") ->
                CoachBlock(
                    headline = "Handling Silence or Rejection with Dignity",
                    insight = "Your composure when things don't go your way builds real self-respect. Never double-text angrily or beg for clarity—walk forward cleanly.",
                    scripts = mapOf(
                        "Romantic" to "I genuinely appreciate your honesty. Wishing you nothing but warmth and good days ahead.",
                        "Funny" to "Fair enough! My ego survived worse in high school—take care and have an awesome week.",
                        "Flirty" to "Respect the honesty! Guess I'll have to let someone else steal your coffee time.",
                        "Sweet" to "Thanks for being upfront with me—I really value that. Wishing you all the best!",
                        "Confident" to "Totally understand and respect that. Good meeting you—take care.",
                        "Mature" to "Thank you for communicating that clearly. I respect your space and wish you well.",
                        "Playful" to "All good—no awkwardness on my end! Hope this week treats you kindly.",
                        "Respectful" to "I completely respect your feelings and boundaries. Thanks for your time, take care!"
                    )
                )

            containsAny(lower, "awkward", "silence", "nothing to say", "boring", "dry", "weird", "stuck") ->
                CoachBlock(
                    headline = "Resetting Any Awkward Moment",
                    insight = "Awkwardness vanishes the instant you relax and name it lightly—or ask an easy story-based question.",
                    scripts = mapOf(
                        "Romantic" to "Quiet moments with you don't even feel awkward to me—they actually feel calm.",
                        "Funny" to "Okay, let's pretend that pause was dramatic movie tension. Your turn—best snack ever invented?",
                        "Flirty" to "I'm blaming you for that pause, your smile clearly scrambled my thoughts.",
                        "Sweet" to "Haha lost my words for a second—tell me something fun you've been looking forward to this week.",
                        "Confident" to "Let's switch gears—what's a place you've been dying to visit lately?",
                        "Mature" to "No rush to fill every pause. What's been keeping your mind busy lately?",
                        "Playful" to "Plot twist: rapid-fire round! Beach trip, mountain cabin, or city food tour?",
                        "Respectful" to "Sorry if I put you on the spot—what kind of topics do you usually love talking about?"
                    )
                )

            containsAny(lower, "feelings", "like her", "confess", "crush", "love her", "date", "ask out", "ask her out") ->
                CoachBlock(
                    headline = "Expressing Feelings Clearly & Calmly",
                    insight = "Clarity beats hinting for months. Keep it warm, direct, and free of pressure so she feels respected whether she needs time or says yes right away.",
                    scripts = mapOf(
                        "Romantic" to "The more time I spend with you, the more I realize I genuinely like you as more than a friend. Would you go on a real date with me?",
                        "Funny" to "So I'm officially terrible at hiding this—I really like you. Want to grab coffee so we can confirm I'm slightly cooler in person?",
                        "Flirty" to "Not to ruin the mystery, but you're my favorite person to talk to. Let's make it an actual date this Friday?",
                        "Sweet" to "I just wanted to be honest—talking to you genuinely brightens my days, and I'd love to take you out sometime.",
                        "Confident" to "I really enjoy our vibe. Let's grab coffee Saturday afternoon—my treat.",
                        "Mature" to "I value our connection and want to be transparent: I have real feelings for you, and no pressure at all—I'd just love to know how you feel.",
                        "Playful" to "Official invitation: me, you, good coffee, and zero boring small talk this weekend. Interested?",
                        "Respectful" to "I really like getting to know you and would love to take you on a date if you're open to it. No rush to answer!"
                    )
                )

            containsAny(lower, "compliment", "pretty", "beautiful", "cute", "eyes", "hair", "outfit", "smile") ->
                CoachBlock(
                    headline = "Giving Compliments That Actually Land",
                    insight = "Compliment her choices, laugh, kindness, or mind—specificity proves you genuinely noticed her rather than copying a line.",
                    scripts = mapOf(
                        "Romantic" to "You have a quiet elegance that stays on my mind long after we stop talking.",
                        "Funny" to "Stop looking that good on a regular weekday, you're making the rest of us look underprepared.",
                        "Flirty" to "That smile of yours is seriously dangerous—I forgot half of what I was going to say.",
                        "Sweet" to "You carry such warm, genuine energy. It really stands out.",
                        "Confident" to "That color looks incredible on you—you pulled the whole look together effortlessly.",
                        "Mature" to "I really admire how thoughtfully you think and how kindly you treat people.",
                        "Playful" to "Okay, did you plan to look that radiant today or was it just an accident?",
                        "Respectful" to "I just wanted to tell you that you have a genuinely lovely presence and smile."
                    )
                )

            containsAny(lower, "start", "opener", "conversation", "message", "text", "dm") ->
                CoachBlock(
                    headline = "Opening Texts That Invite a Real Reply",
                    insight = "Give her an easy mental hook—either a light either/or choice, a genuine observation, or a tiny curious question.",
                    scripts = mapOf(
                        "Romantic" to "Random thought, yet talking to you would honestly be the highlight of my evening. How was your day?",
                        "Funny" to "Quick tiebreaker: does pineapple deserve rights on pizza? My faith in humanity depends on your answer.",
                        "Flirty" to "Okay, you popped into my head today—so now you owe me an update on your week.",
                        "Sweet" to "Hey! Saw something earlier that made me smile and think of you. Hope today was gentle on you.",
                        "Confident" to "Hey, your weekend energy looked fun—what was the best part?",
                        "Mature" to "Hi! Hope your week is off to a steady start. Anything exciting coming up for you?",
                        "Playful" to "Important life question: morning sunlight walks or late-night music drives?",
                        "Respectful" to "Hey, hope you're doing well today! Whenever you're free, I'd love to catch up."
                    )
                )

            containsAny(lower, "relationship", "girlfriend", "trust", "fight", "argument", "jealous", "long term") ->
                CoachBlock(
                    headline = "Building Strong, Calm Relationships",
                    insight = "Protect warmth and honesty during disagreement. Listen first to understand her heart, keep your voice steady, and speak as teammates.",
                    scripts = mapOf(
                        "Romantic" to "I love us too much to let ego win this moment—let's pause, hold hands, and figure it out together.",
                        "Funny" to "Call a quick truce? Whoever laughs first buys the other dessert, and we actually talk it out cleanly.",
                        "Flirty" to "Even when we disagree, I'm still completely on your team. Let's hear your side calmly.",
                        "Sweet" to "You mean a lot to me, and I never want you feeling unheard. Tell me how this felt from your side.",
                        "Confident" to "Let's slow down and solve this like partners—no blame, just clarity.",
                        "Mature" to "I hear why that frustrated you, and I appreciate you telling me honestly. Here's how I see it too.",
                        "Playful" to "Quick reset hug? Okay, now tell me what I missed so I can do better.",
                        "Respectful" to "I respect your perspective deeply. Can we take a calm minute so I truly understand what you need?"
                    )
                )

            containsAny(lower, "joke", "make her laugh", "funny line", "humor") ->
                CoachBlock(
                    headline = "Warm, Clean Jokes That Spark a Smile",
                    insight = "Timing beats punchlines—keep humor light, self-aware, and kind so she laughs with you immediately.",
                    scripts = mapOf(
                        "Romantic" to "I'd tell you a cheesy joke about chemistry, yet honestly you already proved the real thing exists.",
                        "Funny" to "Why did the coffee file a police report? It got mugged—okay, promise my next line is better 😂",
                        "Flirty" to "Are you a magician? Because every time you smile, my focus disappears.",
                        "Sweet" to "What do you call a cute bear with no teeth? A gummy bear—hopefully that earned a tiny smile.",
                        "Confident" to "Quick joke: I told my phone to find someone interesting to talk to, and somehow here I am.",
                        "Mature" to "Sometimes the best laugh is admitting we're both just improvising our way through Tuesday.",
                        "Playful" to "Two fish are in a tank. One turns to the other and says, 'Do you know how to drive this thing?'",
                        "Respectful" to "Here's a classic smile-starter: why don't scientists trust atoms? Because they make up everything."
                    )
                )

            containsAny(lower, "boundar", "not interested", "disinterest", "space", "consent") ->
                CoachBlock(
                    headline = "Reading Signals & Respecting Boundaries",
                    insight = "Emotional maturity is noticing effort and comfort early. Consistent low effort or hesitation deserves calm respect, never chasing or pressure.",
                    scripts = mapOf(
                        "Romantic" to "Your comfort always matters to me—we can take every step at the pace that feels right for you.",
                        "Funny" to "No pressure at all—I'm allergic to awkwardness, so let's keep things relaxed and honest.",
                        "Flirty" to "I definitely like talking to you, and zero rush whenever you're ready to hang out.",
                        "Sweet" to "Thank you for telling me how you feel. I really value honesty and respect your space.",
                        "Confident" to "Sounds like you're busy lately—no worries, let me know when you're actually free.",
                        "Mature" to "I completely respect your boundary and appreciate your clarity. Take care.",
                        "Playful" to "All good! No hard feelings—hope your week turns out awesome.",
                        "Respectful" to "I hear you and completely respect where you're coming from. Wishing you nothing but good days."
                    )
                )

            else ->
                CoachBlock(
                    headline = "Actionable Confidence & Communication Coaching",
                    insight = "Keep your message short, genuine, and curious. Share one tiny real detail about your day or vibe, then ask a light open question so the chat breathes naturally.",
                    scripts = mapOf(
                        "Romantic" to "Honestly, talking with you always feels like the calmest, best part of my day. Tell me what's on your mind tonight.",
                        "Funny" to "My brain just ran out of smooth lines, so I'm switching to honesty: talking to you is genuinely fun.",
                        "Flirty" to "I like how easy it is talking to you—might have to steal a coffee date soon.",
                        "Sweet" to "Hope your day has treated you gently so far. I'd love to hear how things are going with you.",
                        "Confident" to "Sounds like an interesting moment. Tell me the real story behind it—I'm curious.",
                        "Mature" to "I really appreciate how genuine you are. How are you feeling about everything lately?",
                        "Playful" to "Alright, give me the unfiltered version of your day—best moment and funniest moment?",
                        "Respectful" to "I value our conversations and never want to rush you. Take your time—I'm happy to listen."
                    )
                )
        }

        val chosenLine = topicAdvice.scripts[chosenStyle] ?: topicAdvice.scripts["Confident"].orEmpty()
        val altStyle = ResponseStyles.all.firstOrNull { it != chosenStyle } ?: "Sweet"
        val altLine = topicAdvice.scripts[altStyle].orEmpty()

        return buildString {
            append("${topicAdvice.headline}\n\n")
            append("Strategy: ${topicAdvice.insight}\n\n")
            append("$chosenStyle line to try:\n\"$chosenLine\"\n\n")
            append("Alternate ($altStyle):\n\"$altLine\"")
        }
    }

    private fun detectDryTextCoaching(lower: String, style: String): String? {
        val trimmed = lower.trim('.', '!', '?', ' ')
        val isShortTrigger = when {
            trimmed in listOf("hey", "hi", "heyy", "hii", "yo", "sup") -> "hey"
            trimmed.contains("fine u") || trimmed.contains("fine you") || trimmed.contains("good u") -> "fine u"
            trimmed in listOf("ok", "okay", "k", "kk") -> "okay"
            trimmed in listOf("hmm", "hm", "hmmm", "mhm") -> "hmm"
            else -> null
        } ?: return null

        val result = analyzeAndGenerateReplies(isShortTrigger)
        val primary = result.replies.firstOrNull { it.style.equals(style, ignoreCase = true) }
            ?: result.replies.first()
        val others = result.replies.filter { it.style != primary.style }.take(2)
        return buildString {
            append("Dry Text Coach: \"$trimmed\"\n\n")
            append("${result.analysis}\n\n")
            append("$style reply:\n\"${primary.text}\"\n\n")
            others.forEach {
                append("${it.style}: \"${it.text}\"\n")
            }
        }.trim()
    }

    fun analyzeAndGenerateReplies(messageReceived: String): ReplyAnalysisResult {
        val raw = messageReceived.trim()
        val lower = raw.lowercase().trim('.', '!', '?', ' ')

        return when {
            lower.contains("fine u") || lower.contains("fine you") || lower.contains("good u") || lower.contains("good you") || lower.contains("im good") ->
                ReplyAnalysisResult(
                    analysis = "Polite short check-in. Match her pace with warmth, add a spark of personality, and give her one easy conversational hook.",
                    replies = listOf(
                        ReplyOption("Sweet", "I'm good, even better now that I'm talking to you."),
                        ReplyOption("Flirty", "I was fine, but I think you just made my day better."),
                        ReplyOption("Funny", "Surviving, but I could use a little more excitement 😂"),
                        ReplyOption("Mature", "I'm doing well, thanks for asking. How's your day going?"),
                        ReplyOption("Romantic", "I'm good, beautiful. Hope your day is treating you nicely.")
                    )
                )

            lower in listOf("hey", "hi", "heyy", "hii", "hello", "hola", "yo") ->
                ReplyAnalysisResult(
                    analysis = "Simple opener testing your energy. Reply warmly without rushing, and invite a fun topic instead of just mirroring 'hey'.",
                    replies = listOf(
                        ReplyOption("Sweet", "Hey! Good timing—just took a breather. How's your day treating you?"),
                        ReplyOption("Flirty", "Well hello there—I was hoping your name would pop up today."),
                        ReplyOption("Funny", "Hey! Blink twice if you're bored and need elite entertainment."),
                        ReplyOption("Mature", "Hey there! Hope your day's going smoothly. Anything fun planned?"),
                        ReplyOption("Romantic", "Hey, always nice hearing from you. Hope today brought you lots of smiles.")
                    )
                )

            lower in listOf("ok", "okay", "k", "kk", "alright", "aight") ->
                ReplyAnalysisResult(
                    analysis = "Low-energy acknowledgment. Don't send a long paragraph—pivot lightly or mirror calmly to leave space.",
                    replies = listOf(
                        ReplyOption("Sweet", "Sounds good! Catch you in a bit—hope the rest of your day is calm."),
                        ReplyOption("Flirty", "Careful, one more 'okay' and I'm charging you a coffee to hear the real story."),
                        ReplyOption("Funny", "Short and mysterious—I respect the efficiency 😂"),
                        ReplyOption("Mature", "Sounds like a plan. Let me know when you're free to talk properly."),
                        ReplyOption("Romantic", "All good—just remember I'm always happy to hear what's really on your mind.")
                    )
                )

            lower in listOf("hmm", "hm", "hmmm", "mhm", "idk", "maybe") ->
                ReplyAnalysisResult(
                    analysis = "Hesitant or thoughtful cue. Stay playful and curious—never sound annoyed or needy.",
                    replies = listOf(
                        ReplyOption("Sweet", "Take your time thinking—no rush at all."),
                        ReplyOption("Flirty", "Wait, is that a thoughtful 'hmm' or a mischievous 'hmm'?"),
                        ReplyOption("Funny", "Uh oh, I can practically hear the gears turning from here 😂"),
                        ReplyOption("Mature", "Totally fair—what part are you unsure about?"),
                        ReplyOption("Romantic", "I'd love to know what's quietly running through your mind right now.")
                    )
                )

            lower.contains("bored") || lower.contains("nothing much") || lower.contains("nm") || lower.contains("wyd") ->
                ReplyAnalysisResult(
                    analysis = "Great opening for momentum! She's free to chat—introduce a light game, memory, or playful choice.",
                    replies = listOf(
                        ReplyOption("Sweet", "Same vibe here—tell me one fun thing you're looking forward to this week."),
                        ReplyOption("Flirty", "Sounds like the universe is hinting we should plan a coffee run soon."),
                        ReplyOption("Funny", "Emergency rescue mission accepted. Quick: dream vacation spot or unlimited snacks?"),
                        ReplyOption("Mature", "Quiet days are nice sometimes. Winding down or looking for something new to do?"),
                        ReplyOption("Romantic", "If I were nearby I'd steal you away for an evening walk and a good playlist.")
                    )
                )

            lower.contains("miss") || lower.contains("thinking of you") || lower.contains("cute") || lower.contains("sweet") ->
                ReplyAnalysisResult(
                    analysis = "Warm affectionate signal! Reciprocate sincerely with calm confidence instead of deflecting.",
                    replies = listOf(
                        ReplyOption("Sweet", "That honestly just made me smile—I've been thinking about you too."),
                        ReplyOption("Flirty", "Careful, keep talking like that and I might ask to see you tonight."),
                        ReplyOption("Funny", "Wait, keep going—my ego needs this screenshot 😂"),
                        ReplyOption("Mature", "Thank you for saying that—it genuinely means a lot to me."),
                        ReplyOption("Romantic", "You've been on my mind all day too. Can't wait to see you properly.")
                    )
                )

            lower.contains("busy") || lower.contains("sorry") || lower.contains("late") || lower.contains("work") || lower.contains("tired") ->
                ReplyAnalysisResult(
                    analysis = "She's occupied or apologizing. Show understanding and low-pressure warmth—it stands out instantly.",
                    replies = listOf(
                        ReplyOption("Sweet", "No need to apologize at all—go take care of your day and catch up when you can."),
                        ReplyOption("Flirty", "You're forgiven—just owe me one solid story once you survive today."),
                        ReplyOption("Funny", "All good! Life gets loud sometimes—I won't send the search party just yet 😂"),
                        ReplyOption("Mature", "Completely understand. Focus on what you need to finish and we'll talk later."),
                        ReplyOption("Romantic", "No rush at all. Wishing you calm energy until we get a quiet moment together.")
                    )
                )

            else ->
                ReplyAnalysisResult(
                    analysis = "Respond with relaxed warmth, reflect one detail from \"$raw\", and invite an easy follow-up.",
                    replies = listOf(
                        ReplyOption("Sweet", "I really like how you put that. Tell me a bit more about it!"),
                        ReplyOption("Flirty", "Okay, you definitely know how to keep my attention—what happened next?"),
                        ReplyOption("Funny", "Wait a second, I need the director's cut version of that story 😂"),
                        ReplyOption("Mature", "That makes a lot of sense. How are you feeling about it overall?"),
                        ReplyOption("Romantic", "Honestly, I love hearing your perspective—talking with you always feels effortless.")
                    )
                )
        }
    }

    fun evaluatePracticeReply(
        scenario: PracticeScenario,
        userReply: String,
        turnCount: Int
    ): PracticeTurnFeedback {
        val clean = userReply.trim()
        val lower = clean.lowercase()
        var score = 62
        val notes = mutableListOf<String>()

        if (clean.length in 18..140) {
            score += 12
            notes.add("Great pacing and length.")
        } else if (clean.length < 10) {
            score -= 14
            notes.add("A little short—add one warm detail or hook.")
        } else if (clean.length > 180) {
            score -= 6
            notes.add("Slightly long—trim it down so it feels light and effortless.")
        }

        if (clean.contains("?")) {
            score += 10
            notes.add("Asking a question keeps momentum flowing.")
        } else {
            notes.add("Adding an open question helps invite her next story.")
        }

        val warmWords = listOf("smile", "glad", "love", "enjoy", "hope", "appreciate", "sounds", "sorry", "honest", "respect", "coffee", "walk", "laugh", "fun", "good", "nice")
        if (warmWords.any { lower.contains(it) }) {
            score += 10
            notes.add("Your warmth and sincerity come across naturally.")
        }

        val needyWords = listOf("please", "beg", "why won't", "sorry for bothering", "i'm ugly", "hate me", "never mind")
        if (needyWords.any { lower.contains(it) }) {
            score -= 18
            notes.add("Avoid self-putting-down or apologetic filler—hold calm self-respect.")
        }

        val harshWords = listOf("whatever", "boring", "annoying", "dumb", "shut up")
        if (harshWords.any { lower.contains(it) }) {
            score -= 22
            notes.add("Keep your tone respectful and kind even when teasing.")
        }

        val finalScore = score.coerceIn(25, 98)

        val partnerReply = when (scenario.id) {
            "first_meet" -> when (turnCount) {
                0 -> if (finalScore >= 75) "Haha I love that energy! I'm Maya—yep, definitely my favorite drink here. Do you come here often?" else "Haha yeah, it's a pretty good drink. What brings you here today?"
                else -> "That's actually really cool. I'm glad you said hi—most people just stare at their phones!"
            }
            "text_crush" -> when (turnCount) {
                0 -> if (finalScore >= 75) "Okay okay, I'll admit you're pretty smooth 😂 Just finishing some music and chilling. What kind of vibe are you on tonight?" else "Pretty quiet over here, just scrolling a bit."
                else -> "Honestly we should hang out soon instead of just sending memes back and forth."
            }
            "talk_gf" -> when (turnCount) {
                0 -> if (finalScore >= 75) "Thank you for actually listening… that instantly made my shoulders drop a little. Can we just watch something cozy tonight?" else "Yeah, I'm just tired. Hopefully tomorrow's better."
                else -> "I really appreciate how calm and supportive you are with me."
            }
            "recover_awkward" -> when (turnCount) {
                0 -> if (finalScore >= 75) "Okay fair, that comeback actually made me laugh 😂 My week's been busy but good—how about yours?" else "Haha okay, well my week's been alright."
                else -> "See, much better recovery! Glad we didn't leave it weird."
            }
            "ask_date" -> when (turnCount) {
                0 -> if (finalScore >= 75) "I'd really love that actually! That sounds super relaxed and fun. What time were you thinking?" else "Maybe, depends how busy the weekend gets—what did you have in mind?"
                else -> "It's a plan then! I'm genuinely looking forward to it."
            }
            else -> when (turnCount) {
                0 -> if (finalScore >= 75) "I'm really glad you felt safe being honest with me… I've honestly been feeling a spark between us too." else "Oh wow, I didn't expect that tonight. Thanks for telling me calmly."
                else -> "That means a lot to me. I'm excited to see where this goes naturally."
            }
        }

        val alternative = scenario.samplePrompts.getOrElse(turnCount % scenario.samplePrompts.size) {
            "I really enjoy talking with you—tell me more about how your day has been!"
        }

        return PracticeTurnFeedback(
            partnerReply = partnerReply,
            score = finalScore,
            coachFeedback = notes.joinToString(" "),
            betterAlternative = alternative,
            fromOnlineAi = false
        )
    }

    fun generateUniqueCompliment(category: String, girlName: String): String {
        val namePrefix = girlName.trim().takeIf { it.isNotEmpty() }?.let { "$it, " } ?: ""
        val openers = listOf(
            "just so you know,",
            "honestly,",
            "I hope you realize that",
            "random reminder—",
            "it's genuinely rare how"
        )
        val bodies = when (category) {
            "Beauty" -> listOf(
                "you carry a timeless grace that turns ordinary rooms warm.",
                "your effortless beauty always looks completely natural.",
                "your eyes light up everything you pay attention to."
            )
            "Cute" -> listOf(
                "your happy little reactions are my favorite highlight of the day.",
                "you somehow make texting feel way too easy to smile at.",
                "you have the sweetest charm without even trying."
            )
            "Romantic" -> listOf(
                "time feels noticeably gentler whenever I'm talking to you.",
                "every ordinary moment feels worth remembering when you're in it.",
                "you bring both calm peace and real spark into my life."
            )
            "Intelligence" -> listOf(
                "your mind notices subtle truths everyone else misses.",
                "hearing your take on things always makes me think deeper.",
                "you blend sharp wisdom with real warmth effortlessly."
            )
            "Personality" -> listOf(
                "you make everyone around you feel safe to be completely real.",
                "your grounded kindness stands out in the best possible way.",
                "your authentic energy lifts a room immediately."
            )
            "Smile" -> listOf(
                "that smile could fix the roughest Monday in three seconds.",
                "seeing you smile genuinely changes my whole mood.",
                "your smile is completely unforgettable because it's so real."
            )
            "Good Morning" -> listOf(
                "good morning! May today bring you calm light and great news.",
                "morning! Hoping your day treats you as kindly as you treat others.",
                "good morning—go shine today, you've definitely got this."
            )
            "Good Night" -> listOf(
                "good night—rest deeply and leave today's stress behind you.",
                "sleep well tonight; talking to you was the best part of my day.",
                "sweet dreams! Looking forward to hearing how tomorrow goes."
            )
            "Birthday" -> listOf(
                "happy birthday! May this chapter reward your kindness tenfold.",
                "happy birthday to someone whose presence genuinely brightens lives.",
                "cheers to your life, your laugh, and every bold win ahead!"
            )
            "Deep Emotional" -> listOf(
                "you listen with a rare depth that makes people truly feel seen.",
                "your quiet strength and gentle heart inspire more than you know.",
                "knowing you reminds me how meaningful sincere kindness is."
            )
            "Flirty" -> listOf(
                "talking to you is quickly becoming my favorite distraction.",
                "you are dangerously good at making me forget to play it cool.",
                "spending time with you definitely deserves a proper coffee date soon."
            )
            "Funny" -> listOf(
                "my mood scientifically improves by 40% whenever you text back.",
                "you're basically the human equivalent of finding an extra fry in the bag.",
                "I tried to write something super smooth, and then your laugh ruined my focus."
            )
            else -> listOf(
                "your presence brings real warmth and confidence into every chat."
            )
        }
        val body = bodies[Random.nextInt(bodies.size)]
        val isGreeting = category in listOf("Good Morning", "Good Night", "Birthday")
        return if (isGreeting) {
            if (namePrefix.isEmpty()) body.replaceFirstChar { it.uppercase() }
            else "${namePrefix.dropLast(2)}, $body"
        } else {
            val opener = openers[Random.nextInt(openers.size)]
            val line = "$opener $body"
            if (namePrefix.isEmpty()) line.replaceFirstChar { it.uppercase() }
            else "$namePrefix$line"
        }
    }

    fun generateOfflineOpeners(setting: String, detail: String, style: String): StarterOpenerResult {
        val cleanDetail = detail.trim()
        val detailNote = if (cleanDetail.isNotEmpty()) " about $cleanDetail" else ""
        val openers = when (setting) {
            "Coffee Shop" -> listOf(
                "Hey, quick honest question$detailNote — is that drink actually worth trying?",
                "I almost ordered the exact same thing. Do you swear by it, or is it just hype?",
                "You've got great calm energy for a busy morning. I'm Alex—what are you reading or working on?"
            )
            "School / Class" -> listOf(
                "Hey, quick lifesaver question — did you catch what we're supposed to focus on for the next assignment$detailNote?",
                "This lecture is moving fast today. How are you finding this class so far?",
                "I always see you around here and realized I never actually said hi. I'm Alex!"
            )
            "Instagram DM" -> listOf(
                "Okay, serious question$detailNote — where is that spot? It looks amazing.",
                "That story just made me smile—you genuinely have great taste.",
                "Not to be random, yet your post caught my eye. How's your week going?"
            )
            "WhatsApp / Text" -> listOf(
                "Hey! Just had a random thought that reminded me of you$detailNote. How's your day treating you?",
                "Quick tiebreaker: cozy evening in or spontaneous night walk?",
                "Hey stranger, how's life treating you this week?"
            )
            "Party / Event" -> listOf(
                "Hey! How do you know the host? I'm Alex—trying to meet the coolest people in the room first.",
                "Serious rating: out of 10, how good is the music here tonight$detailNote?",
                "Looks like we both needed a breather from the loud corner. Having a good time?"
            )
            "Dating App" -> listOf(
                "Alright, real talk$detailNote — I noticed your profile and had to ask: what's your go-to weekend plan?",
                "You have a really warm smile. Tell me one thing on your bucket list this year.",
                "Skip the boring 'hey' — two truths and a lie, or rapid-fire favorites?"
            )
            "Street / Park" -> listOf(
                "Excuse me, I hope you're having a lovely day$detailNote — I really liked your vibe and just wanted to say hi.",
                "Quick local tip? You look like someone who knows the best quiet spot around here.",
                "Hi! I know this is spontaneous, yet I'd regret walking past without saying hello. I'm Alex."
            )
            else -> listOf(
                "Hey, I don't think we've officially met yet$detailNote — I'm Alex. How do you know everyone?",
                "You've been fun to listen to in the group! Tell me what you're most excited about lately.",
                "I always hear great things from our mutual friends—finally nice to say hi properly."
            )
        }
        val tip = when (setting) {
            "Instagram DM", "WhatsApp / Text", "Dating App" ->
                "Style ($style): Keep your opener short (1–2 sentences) and anchor it on something specific so she can reply effortlessly."
            else ->
                "Style ($style): Smile before you speak, hold relaxed eye contact for 2 seconds, and slow your voice slightly so it feels calm and warm."
        }
        val followUp = "After she replies, mirror one detail she mentioned and ask: \"What got you into that?\""
        return StarterOpenerResult(
            setting = setting,
            openers = openers,
            timingTip = tip,
            followUpLine = followUp,
            fromOnlineAi = false
        )
    }

    fun generateStyledReplies(messageReceived: String, style: String): ReplyAnalysisResult {
        val raw = messageReceived.trim()
        val chosenStyle = if (style in ReplyStyles.all) style else "Confident"
        val base = analyzeAndGenerateReplies(raw)
        val lower = raw.lowercase().trim('.', '!', '?', ' ')
        val ref = if (raw.length in 1..28) "\"$raw\"" else "that"

        val threeLines: List<String> = when (chosenStyle) {
            "Romantic" -> when {
                lower.contains("fine") || lower in listOf("hey", "hi", "heyy") -> listOf(
                    "I'm good, even better now that your name popped up on my screen.",
                    "Always makes my day a little warmer hearing from you. How are you really doing?",
                    "Honestly, talking to you is easily my favorite pause in the day."
                )
                lower in listOf("ok", "okay", "k", "hmm", "hm") -> listOf(
                    "All good—just remember I'm always happy to hear what's really on your mind.",
                    "Quiet vibes tonight? Wish I could steal you away for a calm evening walk.",
                    "No rush to say much—still genuinely glad we're talking."
                )
                else -> listOf(
                    "I love how easy it is to feel close to you even over text.",
                    "Honestly, hearing from you on $ref just made me smile for real.",
                    "Hope today is treating you gently—you deserve the softest kind of evening."
                )
            }
            "Funny" -> when {
                lower.contains("fine") || lower in listOf("hey", "hi", "heyy") -> listOf(
                    "Surviving, thriving, and only mildly powered by snacks 😂 How about you?",
                    "Hey! Blink twice if you're bored and need elite entertainment.",
                    "Doing great—just filed a formal complaint that my week needed more interesting texts."
                )
                lower in listOf("ok", "okay", "k", "hmm", "hm") -> listOf(
                    "Short and mysterious—I respect the efficiency 😂",
                    "Uh oh, I can practically hear the movie-villain gears turning from here.",
                    "Plot twist: let's upgrade this topic. Worst snack you actually defend?"
                )
                else -> listOf(
                    "Wait a second, I need the director's cut version of that story 😂",
                    "Noted—my imaginary podcast host is already taking notes on $ref.",
                    "Okay, that definitely deserves at least two dramatic sound effects."
                )
            }
            "Flirty" -> when {
                lower.contains("fine") || lower in listOf("hey", "hi", "heyy") -> listOf(
                    "I was just fine—pretty sure you just upgraded my day though.",
                    "Well hello there, I was secretly hoping you'd text today.",
                    "Careful, popping up like that makes me want to plan a coffee date."
                )
                lower in listOf("ok", "okay", "k", "hmm", "hm") -> listOf(
                    "Wait—is that a thoughtful 'hmm' or a 'try harder to impress me' hmm?",
                    "One more short reply like that and you officially owe me a coffee story.",
                    "Keeping me guessing, huh? Bold move—I respect it."
                )
                else -> listOf(
                    "Okay, you definitely know how to keep my attention—what happens next?",
                    "Not sure if you're always this charming or if I just caught you at a good time.",
                    "Sounds like a great excuse for us to continue this conversation in person soon."
                )
            }
            "Respectful" -> listOf(
                "Thanks for letting me know—no pressure at all, take your time.",
                "I appreciate you sharing that honestly. Hope the rest of your day goes smoothly.",
                "Completely understand where you're coming from. Wishing you a calm, good day."
            )
            "Confident" -> listOf(
                "Sounds good to me—tell me the real story behind $ref.",
                "I like your honesty. Let's catch up properly sometime this week when you're free.",
                "Easy enough. What's been the best part of your day so far?"
            )
            "Sweet" -> listOf(
                "That honestly made me smile—hope today has been kind to you!",
                "Take a breather whenever you need it. Always glad to hear from you.",
                "I really like chatting with you—tell me one tiny good thing from today."
            )
            else -> listOf( // Serious
                "I hear you clearly. What feels like the most important part of $ref to you right now?",
                "Thanks for being straight with me—I'd really rather understand how you actually feel.",
                "Let's slow down and talk through it properly when you have a quiet moment."
            )
        }

        return ReplyAnalysisResult(
            analysis = "${base.analysis} Showing 3 $chosenStyle replies ready to copy.",
            replies = threeLines.mapIndexed { idx, line ->
                ReplyOption("$chosenStyle #${idx + 1}", line)
            },
            fromOnlineAi = false
        )
    }

    private data class CoachBlock(
        val headline: String,
        val insight: String,
        val scripts: Map<String, String>
    )

    private fun containsAny(text: String, vararg keys: String): Boolean =
        keys.any { text.contains(it) }
}
