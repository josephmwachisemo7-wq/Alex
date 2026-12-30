package com.example.data.seed

import com.example.data.local.QuoteEntity

object PreloadedQuotesPart1 {
    val quotes: List<QuoteEntity> = buildList {
        fun addCategory(prefix: String, category: String, items: List<Pair<String, String>>) {
            items.forEachIndexed { idx, (text, author) ->
                add(
                    QuoteEntity(
                        id = "${prefix}_${(idx + 1).toString().padStart(2, '0')}",
                        text = text,
                        category = category,
                        author = author
                    )
                )
            }
        }

        addCategory(
            "love", "Love", listOf(
                "Real love is quiet consistency when the novelty fades." to "Alex",
                "Love is not about possessing someone; it is about giving them space to shine beside you." to "Alex",
                "The best love stories start with two people who genuinely enjoy talking to each other." to "Alex",
                "To love well, listen as if the person in front of you is the only voice in the room." to "Alex",
                "Affection fades without respect; respect deepens affection every single year." to "Alex",
                "Love shows up in the small texts that say, 'I thought of you today.'" to "Alex",
                "Where there is love, there is life." to "Mahatma Gandhi",
                "Being deeply loved gives you strength, while loving deeply gives you courage." to "Lao Tzu",
                "We accept the love we think we deserve, so raise the standard for how you treat yourself first." to "Alex",
                "Patience is the quietest and most unmistakable language of love." to "Alex",
                "Love grows where honesty feels safe." to "Alex",
                "You do not fall in love by accident; you choose to show up with care." to "Alex",
                "A warm smile sent with intention can change someone's entire evening." to "Alex",
                "Love is remembering how she takes her coffee and why it matters to her." to "Alex",
                "The heart recognizes kindness long before the mind finishes analyzing charm." to "Alex",
                "Loving someone means cheering for their peace even on days you disagree." to "Alex",
                "Distance tests little loves and deepens true ones." to "Alex",
                "True romance is making someone feel seen, not just admired." to "Alex",
                "Let your love be an anchor, never a cage." to "Alex",
                "Love begins the moment you stop performing and start being real." to "Alex",
                "A single sincere sentence carries more weight than a hundred scripted lines." to "Alex",
                "When someone feels understood, affection follows naturally." to "Alex",
                "Never rush a connection that has the potential to last." to "Alex",
                "Kind eyes and a calm presence speak louder than loud gestures." to "Alex",
                "Love is keeping your promise even when nobody is keeping score." to "Alex",
                "The right person makes peace feel exciting." to "Alex",
                "Love is built on curiosity that never stops asking, 'How was your day really?'" to "Alex",
                "Tenderness is a form of strength most people underestimate." to "Alex",
                "Love honors boundaries without treating them as rejection." to "Alex",
                "Cherish someone for who they are on an ordinary Tuesday." to "Alex",
                "Every great love begins with the courage to say hello." to "Alex"
            )
        )

        addCategory(
            "life", "Life", listOf(
                "How you spend your ordinary days is how you shape your entire life." to "Annie Dillard",
                "Life expands in direct proportion to your willingness to have uncomfortable conversations." to "Alex",
                "Do not shrink your energy just to make small rooms feel comfortable." to "Alex",
                "Your habits quietly cast votes for the man you are becoming." to "Alex",
                "Peace is not the absence of stress; it is the mastery of your response." to "Alex",
                "Time rewards those who stay patient and keep moving forward." to "Alex",
                "Life is ten percent what happens to you and ninety percent how you carry yourself through it." to "Charles R. Swindoll",
                "Choose experiences that stretch your perspective over routines that keep you hidden." to "Alex",
                "You can start over at any morning with clearer standards and calmer focus." to "Alex",
                "Joy hides in moments you used to rush past." to "Alex",
                "Not every door that closes was meant to be pushed open twice." to "Alex",
                "Energy is contagious; walk into rooms carrying calm warmth." to "Alex",
                "You will never regret being polite, prepared, and authentic." to "Alex",
                "Growth often feels awkward right before it becomes natural." to "Alex",
                "Focus less on impressing everyone and more on building a life you respect." to "Alex",
                "Simplicity is the highest form of sophistication." to "Leonardo da Vinci",
                "Keep your circle small, honest, and allergic to unnecessary drama." to "Alex",
                "Every season teaches a lesson you will need in the next one." to "Alex",
                "Action cures hesitation faster than overthinking ever will." to "Alex",
                "A calm mind sees options that an anxious mind misses." to "Alex",
                "Protect your morning hour; it sets the rhythm for everything after." to "Alex",
                "The quality of your life mirrors the quality of your conversations." to "Alex",
                "Say no quickly to what drains you so you can say yes fully to what matters." to "Alex",
                "Gratitude turns enough into abundance." to "Alex",
                "Life rewards sincerity far longer than it rewards cleverness." to "Alex",
                "You do not need all the answers today to take the next honest step." to "Alex",
                "Stay curious; boredom dies the moment genuine interest begins." to "Alex",
                "Be someone you would be proud to introduce to your younger self." to "Alex",
                "Small steps taken daily outperform rare bursts of motivation." to "Alex",
                "Travel light by forgiving quickly and learning thoroughly." to "Alex",
                "Live deliberately, speak gently, and keep your word." to "Alex"
            )
        )

        addCategory(
            "conf", "Confidence", listOf(
                "Confidence is quiet; insecurity always needs to announce itself." to "Alex",
                "Real confidence is thinking, 'I will be okay whether she says yes or no.'" to "Alex",
                "Stand tall, breathe slowly, and let your words arrive without rushing." to "Alex",
                "You do not need to be the loudest man in the room to have the strongest presence." to "Alex",
                "Confidence grows every time you keep a promise you made to yourself." to "Alex",
                "Self-doubt shrinks the second you take the first small step." to "Alex",
                "Hold eye contact with warmth, not intensity." to "Alex",
                "The most attractive confidence is being comfortable laughing at yourself." to "Alex",
                "Stop rehearsing rejection in your head and give reality a fair chance." to "Alex",
                "Posture changes how you feel before it changes how others see you." to "Alex",
                "Speak slightly slower; calm pacing signals self-assurance." to "Alex",
                "Confidence is earned through preparation and honest self-respect." to "Alex",
                "Walk in assuming you belong, because you do." to "Alex",
                "You become fearless when you stop measuring your worth by one reply." to "Alex",
                "A steady voice and kind intention beat memorized pickup lines every time." to "Alex",
                "Own your awkward moments with a smile and they turn into charm." to "Alex",
                "Do not chase validation; cultivate competence and character." to "Alex",
                "Confidence means enjoying the silence instead of panicking to fill it." to "Alex",
                "Every bold conversation builds a muscle that makes the next one easier." to "Alex",
                "Dress well for yourself first; the mirror remembers how you treat you." to "Alex",
                "Be direct with respect—clarity is deeply attractive." to "Alex",
                "Never apologize for having genuine feelings or healthy standards." to "Alex",
                "Real composure shows up when plans change unexpectedly." to "Alex",
                "Confidence is knowing your flaws and still liking who you are." to "Alex",
                "You do not need permission to introduce yourself warmly." to "Alex",
                "Let your curiosity lead when nerves try to take the wheel." to "Alex",
                "The goal is not to avoid nerves; it is to act kindly right alongside them." to "Alex",
                "Your opinion of yourself should be louder than a stranger's mood." to "Alex",
                "Rejections are just redirections toward better alignment." to "Alex",
                "Calm energy commands attention without asking for it." to "Alex",
                "Believe you have something good to offer—because a sincere heart is rare." to "Alex"
            )
        )

        addCategory(
            "succ", "Success", listOf(
                "Discipline beats motivation on every rainy Tuesday." to "Alex",
                "Success is the quiet compound interest of showing up every day." to "Alex",
                "Work on your character as intensely as you work on your goals." to "Alex",
                "Master the fundamentals until excellence becomes your baseline." to "Alex",
                "A clear plan beats ten vague wishes." to "Alex",
                "Success loves speed of learning and patience of execution." to "Alex",
                "Build skills nobody can take from you." to "Alex",
                "Celebrate progress quietly and stay hungry for growth." to "Alex",
                "Your future is hidden inside the routine you repeat today." to "Alex",
                "Stay consistent long after everyone else gets distracted." to "Alex",
                "Focus is saying no to ten good ideas to finish one great one." to "Alex",
                "Winners study feedback instead of defending their ego." to "Alex",
                "Preparation turns intimidating moments into routine wins." to "Alex",
                "Do not wait for ideal conditions; start with what is in your hands." to "Alex",
                "Success begins the day you take full responsibility for your results." to "Alex",
                "Great things are built one disciplined hour at a time." to "Alex",
                "Track your effort honestly and trust the outcome to follow." to "Alex",
                "Every expert once felt completely lost on day one." to "Alex",
                "Rest with purpose so you can return sharp." to "Alex",
                "Integrity makes success sustainable." to "Alex",
                "Momentum is built by finishing what you started yesterday." to "Alex",
                "Learn from losses faster than you brag about wins." to "Alex",
                "Read widely, listen deeply, execute cleanly." to "Alex",
                "Ambition with kindness builds bridges that last a lifetime." to "Alex",
                "Surround yourself with people who raise your standard." to "Alex",
                "Hard work beats talent when talent gets comfortable." to "Alex",
                "Keep your goals visible and your excuses silent." to "Alex",
                "Measure success by who you become while chasing the dream." to "Alex",
                "Small improvements each week transform a year." to "Alex",
                "Consistency turns ordinary men into extraordinary forces." to "Alex",
                "Aim high, start small, keep going." to "Alex"
            )
        )

        addCategory(
            "moti", "Motivational", listOf(
                "One courageous moment can change the entire direction of your year." to "Alex",
                "You are far more capable than your anxious thoughts claim." to "Alex",
                "Show up even when your voice shakes—that is real bravery." to "Alex",
                "Stop waiting to feel ready; readiness arrives after you begin." to "Alex",
                "Every setback is collecting data for your comeback." to "Alex",
                "You do not need to climb the whole staircase; just take the next step." to "Martin Luther King Jr.",
                "Be stronger than the temptation to stay inside your comfort zone." to "Alex",
                "Your potential grows every time you refuse to quit early." to "Alex",
                "Today is a brand new page with zero ink from yesterday's mistake." to "Alex",
                "Keep moving forward; progress always looks messy in the middle." to "Alex",
                "Do something today that makes next-month you genuinely grateful." to "Alex",
                "Even slow steps beat standing still waiting for perfection." to "Alex",
                "Fuel your drive with curiosity, not bitterness." to "Alex",
                "Greatness asks for consistency before it grants applause." to "Alex",
                "Turn nervousness into energy and step toward the conversation." to "Alex",
                "Never underestimate what you can become in six focused months." to "Alex",
                "Fall seven times, stand up eight with a clearer smile." to "Japanese Proverb",
                "Your story is still being written—make the next chapter bold." to "Alex",
                "Fear loses half its power the moment you name it out loud." to "Alex",
                "Choose courage for ten seconds; the rest usually flows." to "Alex",
                "Keep your standards high and your heart open." to "Alex",
                "Every master was once a beginner who kept trying." to "Alex",
                "Energy flows where your focus goes—aim it at what builds you." to "Alex",
                "Prove your doubts wrong through calm, steady action." to "Alex",
                "Better days are built, not waited for." to "Alex",
                "Refuse to let one bad text or awkward pause define your week." to "Alex",
                "Wake up with intention, not just an alarm." to "Alex",
                "You already survived every hard day you thought would break you." to "Alex",
                "Let your effort speak so loudly your doubts go quiet." to "Alex",
                "Stay patient with your pace and fierce with your effort." to "Alex",
                "Start right now, right where you are, with what you have." to "Alex"
            )
        )
    }
}
