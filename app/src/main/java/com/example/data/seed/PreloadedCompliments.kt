package com.example.data.seed

import com.example.data.local.ComplimentEntity

object PreloadedCompliments {
    val categories: List<String> = listOf(
        "Beauty",
        "Cute",
        "Romantic",
        "Intelligence",
        "Personality",
        "Smile",
        "Good Morning",
        "Good Night",
        "Birthday",
        "Deep Emotional",
        "Flirty",
        "Funny"
    )

    val compliments: List<ComplimentEntity> = buildList {
        fun addCategory(prefix: String, category: String, items: List<String>) {
            items.forEachIndexed { idx, text ->
                add(
                    ComplimentEntity(
                        id = "comp_${prefix}_${(idx + 1).toString().padStart(2, '0')}",
                        text = text,
                        category = category
                    )
                )
            }
        }

        addCategory(
            "beauty", "Beauty", listOf(
                "You have the kind of effortless beauty that makes a whole room feel calmer.",
                "Honestly, you look like sunlight found a favorite person.",
                "Your style and grace stand out without you even trying.",
                "There is something timeless about the way you carry yourself.",
                "You somehow pull off looking stunning and completely down-to-earth at the same time.",
                "Your eyes have this warm sparkle that is impossible not to notice.",
                "Every picture of you is great, yet in person you are somehow even more radiant.",
                "You have a classic, magnetic presence that turns heads gently.",
                "Whatever confidence you are wearing today suits you beautifully.",
                "You make simple outfits look effortlessly refined.",
                "Your natural glow beats any filter ever made."
            )
        )

        addCategory(
            "cute", "Cute", listOf(
                "The way you get excited about little things is genuinely adorable.",
                "You have the sweetest energy—talking to you instantly fixes my mood.",
                "I love how your laugh comes out right before you finish a funny story.",
                "You are dangerously cute when you concentrate on something.",
                "Somehow you always make ordinary moments feel like my favorite part of the day.",
                "Your tiny happy reactions are easily the best thing I have seen all week.",
                "If warmth were a person, it would sound just like you.",
                "You have a way of brightening a text thread in two seconds flat.",
                "I honestly smile at my phone whenever your name pops up.",
                "You make being genuinely kind look ridiculously charming.",
                "Talking to you feels like my favorite song coming on at the exact right moment."
            )
        )

        addCategory(
            "rom", "Romantic", listOf(
                "Out of every place I could be, conversations with you feel like the best one.",
                "You make time slow down in the nicest way possible.",
                "There is a rare calm and magic that shows up whenever you are near.",
                "If I could bottle one feeling, it would be the peace I get talking to you.",
                "You are the kind of person people write honest songs about.",
                "Getting to know you feels like discovering a favorite chapter I never want to rush.",
                "You bring a warmth into my life that I did not even realize I was missing.",
                "My favorite moments lately all somehow have you in them.",
                "You feel like both excitement and home at the exact same time.",
                "There is something unforgettable about the way you look at the world.",
                "Every quiet moment feels richer just knowing you are part of my day."
            )
        )

        addCategory(
            "intel", "Intelligence", listOf(
                "The way your mind connects ideas is genuinely impressive.",
                "I love how you always notice details everyone else walks right past.",
                "Talking to you always leaves me thinking in a smarter, sharper way.",
                "Your perspective is so thoughtful—it is rare to meet someone this insightful.",
                "You ask the kind of questions that make conversations actually matter.",
                "Your curiosity is seriously inspiring; you learn things effortlessly.",
                "You have real wisdom for how you read situations and people.",
                "Hearing you explain something you care about makes the whole topic fascinating.",
                "You combine sharp intelligence with real humility, which is rare.",
                "I genuinely respect how clearly you think under pressure.",
                "Your ideas always carry real substance and originality."
            )
        )

        addCategory(
            "pers", "Personality", listOf(
                "You have the rare gift of making everyone around you feel genuinely comfortable.",
                "Your energy is so authentic—it is refreshing to be around someone so real.",
                "You radiate kindness without ever seeming forced.",
                "Your sense of humor makes even stressful days feel light.",
                "I admire how loyal and grounded you are with the people you care about.",
                "You bring calm confidence and warmth into every conversation.",
                "You have such a genuine heart; people are lucky to know you.",
                "Your optimism feels honest, not fake—and it lifts everyone near you.",
                "There is something effortlessly magnetic about your authenticity.",
                "You handle life with so much grace and resilience.",
                "Being around you naturally brings out the best version of people."
            )
        )

        addCategory(
            "smile", "Smile", listOf(
                "Your smile genuinely changes the lighting in any room.",
                "That smile of yours could ruin a perfectly good bad mood.",
                "You have the kind of smile that makes people instinctively smile back.",
                "Honestly, seeing you smile is the easiest highlight of my day.",
                "Your laugh and smile together are seriously unfair to the rest of us.",
                "Keep smiling like that—it suits you better than anything.",
                "Your smile feels completely genuine, and that is what makes it unforgettable.",
                "Whenever you smile, everything else in the room fades slightly into the background.",
                "You have a million-dollar smile that does not try too hard.",
                "One photo of your smile carries more good energy than a whole Monday pep talk.",
                "The way your eyes crinkle when you really smile is pure gold."
            )
        )

        addCategory(
            "gm", "Good Morning", listOf(
                "Good morning—hope today treats you as kindly as you treat everyone else.",
                "Morning! Just a reminder that you are going to crush today effortlessly.",
                "Good morning. Starting the day smiling already because I thought of you.",
                "Hope your morning coffee is strong and your day feels light and exciting.",
                "Good morning, gorgeous. Wishing you calm vibes and good news all day.",
                "Rise and shine—the world is definitely better with you awake in it.",
                "Morning! Go do your thing today; I already know you will shine.",
                "Good morning. Let me know when you survive the first hour so I can hear your day.",
                "Wishing you a morning full of peace, warm light, and zero stress.",
                "Good morning! May something genuinely sweet happen to you today.",
                "Morning to my favorite person to talk to. Have an amazing day."
            )
        )

        addCategory(
            "gn", "Good Night", listOf(
                "Good night—hope your sleep is deep and your dreams are kind to you.",
                "Rest well tonight. Talking to you was easily the best part of my day.",
                "Sleep tight, beautiful. Leave today's worries off until tomorrow.",
                "Good night! Hope you wake up feeling completely refreshed and proud of yourself.",
                "Wishing you peaceful rest and a slow, easy morning ahead.",
                "Good night—sweet dreams, and save a little energy to tell me about tomorrow.",
                "Rest your mind tonight; you did more than enough today.",
                "Night! You always make the end of the day feel calmer.",
                "Sleep well and dream big—tomorrow is going to be a good one.",
                "Sending you calm, warm energy before you drift off. Good night.",
                "Good night. Still smiling at our chat earlier."
            )
        )

        addCategory(
            "bday", "Birthday", listOf(
                "Happy Birthday! The world got noticeably brighter the day you arrived.",
                "Happy Birthday to someone whose kindness and smile make every room better.",
                "Wishing you a year filled with bold wins, quiet peace, and unforgettable laughs.",
                "Happy Birthday! You deserve every good thing you effortlessly give to others.",
                "Here is to another year of you being effortlessly amazing and genuinely inspiring.",
                "Happy Birthday—may this new chapter surprise you in all the best ways.",
                "Celebrating you today is easy because knowing you is genuinely a gift.",
                "Happy Birthday! Keep shining exactly the way you do—it works beautifully.",
                "Wishing you love that feels steady, friendships that stay loyal, and joy daily.",
                "Happy Birthday! Hope today feels as special and rare as your heart is.",
                "Cheers to your life, your laugh, and every adventure waiting for you this year."
            )
        )

        addCategory(
            "deep", "Deep Emotional", listOf(
                "You make people feel genuinely safe enough to be themselves around you.",
                "I really admire how softly you treat others even on your hardest days.",
                "You have a depth to your soul that is rare and deeply comforting.",
                "The way you genuinely listen makes people feel seen in a way few ever do.",
                "Your strength is not loud—it is steady, compassionate, and inspiring.",
                "Knowing you reminds me that genuine goodness still exists.",
                "You carry yourself with honesty and grace even when life gets complicated.",
                "There is real healing energy in the calm kindness you bring.",
                "You love and care with intention, and anyone in your life is truly blessed.",
                "I respect the courage it takes to stay soft-hearted in a loud world.",
                "You are far more appreciated than you probably realize."
            )
        )

        addCategory(
            "flirty", "Flirty", listOf(
                "Fair warning: talking to you is quickly becoming my favorite distraction.",
                "Do you always look this good, or are you trying to test my focus today?",
                "I was going to play it cool, and then you smiled and ruined the plan.",
                "Pretty sure spending an evening with you should come with a warning label.",
                "You are dangerously good at making me forget what I was about to say.",
                "Quick question—are you always this charming, or is it just around me?",
                "My day was fine until you texted, and now it is officially unfair to the rest of the week.",
                "If I take you out for coffee, promise not to make me laugh too hard.",
                "You have the kind of vibe that makes me want to plan a really good second date already.",
                "Somehow you manage to look classy and troublemaker all at once.",
                "Not to be dramatic, but you definitely owe me a coffee after distracting me all afternoon."
            )
        )

        addCategory(
            "funny", "Funny", listOf(
                "Are you Wi-Fi? Because I just walked into the room and suddenly lost focus on everything else.",
                "You're like my favorite song stuck in my head—except I'm actually not mad about it.",
                "I'd compare you to a sunset, yet honestly sunsets wish they had your sense of humor.",
                "Congratulations, you just made my list of people worth replying to faster than three business days.",
                "If being effortlessly cool were an Olympic sport, I'd definitely get stuck watching your highlights.",
                "You're basically the human version of finding an extra fry at the bottom of the bag.",
                "I tried to think of a super smooth compliment, and then your laugh distracted me completely.",
                "Scientifically speaking, my mood jumps about 40% whenever your name pops up on my screen.",
                "You have strong main-character energy, and I'm totally fine applying to be the witty sidekick.",
                "Warning: prolonged conversations with you may cause unexpected smiling at my phone in public.",
                "You're proof that good looks and slightly chaotic humor actually belong together."
            )
        )
    }

    fun personalize(text: String, girlName: String): String {
        val clean = girlName.trim()
        if (clean.isEmpty()) return text
        return when {
            text.startsWith("Good morning") -> text.replaceFirst("Good morning", "Good morning, $clean")
            text.startsWith("Good night") -> text.replaceFirst("Good night", "Good night, $clean")
            text.startsWith("Happy Birthday") -> text.replaceFirst("Happy Birthday", "Happy Birthday, $clean")
            text.startsWith("Morning!") -> text.replaceFirst("Morning!", "Morning, $clean!")
            text.startsWith("Night!") -> text.replaceFirst("Night!", "Night, $clean!")
            else -> "$clean, ${text.replaceFirstChar { it.lowercase() }}"
        }
    }
}
