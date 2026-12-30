package com.example.data.seed

import com.example.data.local.ConversationTipEntity

data class PracticeScenario(
    val id: String,
    val title: String,
    val partnerName: String,
    val difficulty: String,
    val contextSummary: String,
    val openingMessage: String,
    val goal: String,
    val samplePrompts: List<String>
)

object PreloadedCoachingData {
    val tips: List<ConversationTipEntity> = listOf(
        ConversationTipEntity(
            id = "tip_approach",
            title = "How to Approach a Girl",
            description = "Keep your posture relaxed, smile before speaking, and lead with a warm observational opener instead of a rehearsed pickup line. Respect her space and stay unattached to the outcome.",
            category = "Approaching",
            examplesJoined = listOf(
                "Hey, I noticed your book—are you actually enjoying it or just powering through?",
                "Excuse me, quick honest question: is the iced latte here actually worth it?",
                "I really liked your jacket vibe and just wanted to say hi for a second. I'm Alex."
            ).joinToString("|||")
        ),
        ConversationTipEntity(
            id = "tip_start",
            title = "Starting Engaging Conversations",
            description = "Skip repetitive 'Hey, what's up?' loops. Anchor your opener on curiosity, shared surroundings, light humor, or something specific about her profile or story.",
            category = "Openers",
            examplesJoined = listOf(
                "Okay, serious debate: sunrise walks or late-night drives?",
                "You look like someone who has a really underrated music playlist—what are you listening to lately?",
                "Your weekend looked way better than mine. What was the highlight?"
            ).joinToString("|||")
        ),
        ConversationTipEntity(
            id = "tip_maintain",
            title = "Maintaining Interesting Conversations",
            description = "Use the 'Notice → Reflect → Ask' rhythm. Pick one emotional word she mentions, share a quick 1-sentence relate, and ask an open-ended follow-up that invites a story.",
            category = "Flow",
            examplesJoined = listOf(
                "That sounds like it took serious patience—what made you stick with it?",
                "No way, I tried that once and completely failed. How did you pull it off?",
                "You sound genuinely excited about that. What part hooked you first?"
            ).joinToString("|||")
        ),
        ConversationTipEntity(
            id = "tip_flirt",
            title = "How to Flirt Naturally",
            description = "Flirting is simply playful warmth plus subtle confidence. Light teasing, sincere callbacks, and noticing small details feel effortless when you keep the vibe relaxed and respectful.",
            category = "Flirting",
            examplesJoined = listOf(
                "Careful, if you keep having good music taste I might actually be impressed.",
                "Not sure if you're always this charming or if I just caught you on a good day.",
                "I feel like coffee with you would turn into a three-hour debate somehow."
            ).joinToString("|||")
        ),
        ConversationTipEntity(
            id = "tip_smile",
            title = "How to Make a Girl Smile",
            description = "Remember tiny details she mentioned earlier, appreciate her effort, and send light unexpected encouragement without needing anything back.",
            category = "Warmth",
            examplesJoined = listOf(
                "Just saw something that instantly reminded me of that story you told me yesterday.",
                "Random reminder: you handle busy weeks with way more grace than you give yourself credit for.",
                "Hope your presentation went smoothly—you definitely prepared enough to crush it."
            ).joinToString("|||")
        ),
        ConversationTipEntity(
            id = "tip_dry_texts",
            title = "Handling Dry Texts",
            description = "Never send a paragraph to rescue a one-word reply. Either pivot playfully to a spark topic, mirror her pace briefly, or give her space without sounding salty.",
            category = "Texting",
            examplesJoined = listOf(
                "Looks like you're deep in thought—blink twice if you survived today.",
                "I'll take that as a hint we need a much better topic. Cats, dogs, or chaos?",
                "Sounds like a quiet evening—go recharge, we'll catch up properly tomorrow."
            ).joinToString("|||")
        ),
        ConversationTipEntity(
            id = "tip_short_replies",
            title = "Replying to 'Hey', 'Fine u?', 'Okay' & 'Hmm'",
            description = "Turn low-energy pings into warm momentum by adding light personality and one easy hook—while keeping your reply brief and effortless.",
            category = "Texting",
            examplesJoined = listOf(
                "To 'Hey': Hey there! Good timing—just took a break. How's your day treating you?",
                "To 'Fine u?': Doing great, even better now that you popped up. Anything fun on your radar today?",
                "To 'Okay'/'Hmm': Wait, is that a thoughtful hmm or an 'I'm secretly plotting something' hmm?"
            ).joinToString("|||")
        ),
        ConversationTipEntity(
            id = "tip_feelings",
            title = "Expressing Romantic Feelings",
            description = "Be clear, calm, and honest without dumping pressure onto her. State how you enjoy spending time with her and invite her to share how she feels.",
            category = "Romance",
            examplesJoined = listOf(
                "I really enjoy talking to you and spending time together—I've realized I like you as more than just a friend.",
                "No pressure at all, I just wanted to be honest because you've become one of my favorite people to talk to.",
                "Would you like to go on a proper date with me this weekend?"
            ).joinToString("|||")
        ),
        ConversationTipEntity(
            id = "tip_compliments",
            title = "Complimenting Beauty & Personality",
            description = "Specific compliments land ten times deeper than generic ones. Notice her choices, vibe, laugh, and mind alongside her natural beauty.",
            category = "Compliments",
            examplesJoined = listOf(
                "You have a way of making everyone around you feel calm—it's really magnetic.",
                "That color genuinely suits you, and your confidence wears it even better.",
                "I love how thoughtfully you look at things; conversations with you stay with me."
            ).joinToString("|||")
        ),
        ConversationTipEntity(
            id = "tip_awkward",
            title = "Avoiding Awkward Conversations",
            description = "Silence only feels awkward when you panic. Smile, breathe, make a light playful observation about the moment, or ask an easy either/or question.",
            category = "Flow",
            examplesJoined = listOf(
                "Wait—we both just paused at the exact same second. I'll pick the next topic: best meal you had this week?",
                "Okay, resetting my brain—tell me something fun you're looking forward to.",
                "Haha, I completely lost my train of thought for a second. Where were we?"
            ).joinToString("|||")
        ),
        ConversationTipEntity(
            id = "tip_confidence",
            title = "Communicating with Confidence",
            description = "Slow your cadence by 15%, drop nervous filler words, make warm eye contact, and state preferences cleanly instead of saying 'whatever you want.'",
            category = "Confidence",
            examplesJoined = listOf(
                "Let's grab coffee at that spot downtown Saturday at 3—does that work for you?",
                "I actually disagree a little, and I'd love to hear why you see it that way.",
                "I appreciate you being upfront with me."
            ).joinToString("|||")
        ),
        ConversationTipEntity(
            id = "tip_rejection",
            title = "Handling Rejection Respectfully",
            description = "Your character shines brightest when the answer is 'no.' Smile, thank her for her honesty, wish her well, and move forward with dignity intact.",
            category = "Respect",
            examplesJoined = listOf(
                "Totally respect that—thanks for being honest with me. Hope you have a great rest of your week!",
                "No worries at all. I enjoyed getting to know you, take care.",
                "Fair enough! I appreciate your clarity."
            ).joinToString("|||")
        ),
        ConversationTipEntity(
            id = "tip_relationships",
            title = "Building Meaningful Relationships",
            description = "Consistency, emotional safety, active listening, and shared laughter turn early chemistry into a bond that lasts. Show up gently and keep your word. Exercise: Ask one thoughtful check-in question this week and listen without interrupting.",
            category = "Relationships",
            examplesJoined = listOf(
                "Tell me honestly—what's one small thing that would make you feel more supported this week?",
                "I love our quiet days just as much as the big plans.",
                "Thanks for being so patient with me earlier; I really value how we talk things through."
            ).joinToString("|||")
        ),
        ConversationTipEntity(
            id = "tip_humor",
            title = "How to Make Girls Laugh Naturally",
            description = "Skip memorized jokes and focus on playful exaggeration, observational humor about the moment, and light callbacks to something she said earlier. Exercise: Turn one everyday complaint into a gentle two-sentence movie trailer.",
            category = "Humor",
            examplesJoined = listOf(
                "Official verdict: this line is moving slower than Monday mornings.",
                "Okay, plot twist—that story definitely deserves a dramatic documentary narrator.",
                "I'll accept that opinion, though my lawyer may be reaching out later 😂"
            ).joinToString("|||")
        ),
        ConversationTipEntity(
            id = "tip_not_interested",
            title = "Identifying When Someone Is Not Interested",
            description = "Watch patterns, not just one busy day. Consistent one-word answers, never asking questions back, canceling without rescheduling, or closed body language signal low interest. Stepping back early protects both your dignity and her comfort. Exercise: Notice if you've initiated three times in a row without reciprocity—if so, pause warmly.",
            category = "Respect",
            examplesJoined = listOf(
                "Hey, sounds like you've got a lot on your plate lately—no pressure, hope everything goes smoothly!",
                "Totally get it if you're not feeling a vibe. Appreciate you being honest, take care!",
                "No worries about rescheduling—just let me know whenever you're actually free."
            ).joinToString("|||")
        ),
        ConversationTipEntity(
            id = "tip_boundaries",
            title = "Respecting Boundaries with Confidence",
            description = "Real confidence never pressures, guilt-trips, or pushes past a 'no' or hesitation. Honor her pace, privacy, and comfort—emotional safety is the strongest foundation for trust and attraction. Exercise: Practice answering a small 'no' with a relaxed smile and zero defensiveness.",
            category = "Respect",
            examplesJoined = listOf(
                "Completely understand—we can take things at whatever pace feels comfortable for you.",
                "No need to explain yourself, I totally respect your boundary.",
                "Thanks for telling me honestly. Your comfort always matters more than my plans."
            ).joinToString("|||")
        )
    )

    val dailyConfidenceTips: List<String> = listOf(
        "Slow your speaking pace slightly today—calm pacing instantly signals composure.",
        "Offer one sincere, specific compliment without expecting anything in return.",
        "Make warm eye contact for two seconds when greeting someone new.",
        "Ask one follow-up question that starts with 'How did that feel?' instead of 'What happened?'",
        "Stand tall with relaxed shoulders when walking into any room today.",
        "Send a short check-in text to a friend you appreciate—social warmth builds natural confidence.",
        "If a silence appears in a chat, smile and breathe instead of rushing to fill it."
    )

    val dailyChallenges: List<String> = listOf(
        "Start one friendly 30-second conversation with someone new today (barista, classmate, or coworker).",
        "Give one genuine compliment about someone's style, energy, or effort—and smile warmly.",
        "Put your phone away during an entire meal or hangout and listen deeply.",
        "Send a light, non-generic message to your crush or a close friend instead of just 'Hey.'",
        "Hold relaxed posture and warm eye contact during every greeting you make today.",
        "Share one honest opinion politely instead of defaulting to 'I don't mind.'",
        "Laugh off one small awkward moment today with calm humor."
    )

    val conversationStarters: List<String> = listOf(
        "What's a small thing that instantly improves a rough day for you?",
        "Serious question: cozy movie night in or spontaneous late-night drive?",
        "What's a song you never skip no matter how many times you've heard it?",
        "If you could wake up in any city tomorrow for coffee, where are we going?",
        "What's something you're secretly proud of that most people don't notice?",
        "What's the most overrated food that everyone else pretends to love?",
        "What kind of vibe are you hoping this week brings you?",
        "What hobby or topic could you happily talk about for 20 minutes straight?",
        "Morning person who loves sunlight, or night owl with great playlists?",
        "Tell me one fun highlight from your last week."
    )

    val practiceScenarios: List<PracticeScenario> = listOf(
        PracticeScenario(
            id = "first_meet",
            title = "Meeting for the First Time",
            partnerName = "Maya",
            difficulty = "Beginner",
            contextSummary = "You're standing near the coffee bar and Maya just ordered the same drink as you.",
            openingMessage = "Oh nice, looks like you stole my coffee order!",
            goal = "Match her playful energy, introduce yourself warmly, and spark an easy follow-up.",
            samplePrompts = listOf(
                "Great minds think alike! I'm Jordan—do you swear by it too?",
                "Guilty! If it turns out bad, I'm blaming you. What's your name?"
            )
        ),
        PracticeScenario(
            id = "text_crush",
            title = "Texting Your Crush",
            partnerName = "Chloe",
            difficulty = "Intermediate",
            contextSummary = "You sent a meme earlier and Chloe finally replies later in the evening.",
            openingMessage = "Haha okay fine that was actually pretty funny. How's your night?",
            goal = "Keep momentum relaxed, tease lightly, and transition into an open question.",
            samplePrompts = listOf(
                "I knew my humor would win you over eventually! Winding down—what are you up to?",
                "Glad I earned a laugh today. Quiet night here, anything fun happening on your end?"
            )
        ),
        PracticeScenario(
            id = "talk_gf",
            title = "Talking to Your Girlfriend",
            partnerName = "Elena",
            difficulty = "Intermediate",
            contextSummary = "Elena had a draining workday and sounds tired over text.",
            openingMessage = "Today was honestly exhausting. I just want to disappear under a blanket.",
            goal = "Offer empathy first before problem-solving, and make her feel supported and appreciated.",
            samplePrompts = listOf(
                "That sounds really draining, I'm sorry. Want to vent about it or just watch something cozy together?",
                "You worked so hard today. Take a breath—I can grab dinner so you don't have to lift a finger."
            )
        ),
        PracticeScenario(
            id = "recover_awkward",
            title = "Recovering from Awkwardness",
            partnerName = "Sofia",
            difficulty = "Intermediate",
            contextSummary = "A joke didn't land quite right and the chat went slightly quiet.",
            openingMessage = "Hmm... okay lol.",
            goal = "Own the moment playfully without getting defensive or over-apologizing, then smoothly pivot.",
            samplePrompts = listOf(
                "Haha alright, I'll officially retire that joke! Tell me something way better—how's your week looking?",
                "Fair reaction, tough crowd tonight 😂 Resetting: what's been the highlight of your day?"
            )
        ),
        PracticeScenario(
            id = "ask_date",
            title = "Asking Someone on a Date",
            partnerName = "Aria",
            difficulty = "Advanced",
            contextSummary = "You've had great conversations all week and want to invite Aria out clearly.",
            openingMessage = "I seriously love how easy it is talking to you.",
            goal = "Be direct, warm, and suggest a specific low-pressure plan without sounding unsure.",
            samplePrompts = listOf(
                "Same here—actually, let's stop just texting about it. Coffee and a walk Saturday around 3?",
                "Me too. Would you want to grab dinner together this Friday evening?"
            )
        ),
        PracticeScenario(
            id = "express_feelings",
            title = "Expressing Your Feelings",
            partnerName = "Nadia",
            difficulty = "Advanced",
            contextSummary = "You've been close friends for a while and want to be honest about liking her.",
            openingMessage = "You seem a little thoughtful tonight—everything okay?",
            goal = "Share your feelings calmly and honestly while respecting her freedom to respond.",
            samplePrompts = listOf(
                "Everything's good, I just wanted to be honest—spending time with you has made me realize I really like you as more than a friend.",
                "I'm okay! Honestly I just value you a lot and didn't want to hide that I have feelings for you. No pressure at all."
            )
        )
    )
}
