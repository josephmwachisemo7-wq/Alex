package com.example.data.seed

import com.example.data.local.QuoteEntity

object PreloadedQuotesPart2 {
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
            "deep", "Deep Emotional", listOf(
                "Sometimes the strongest thing a man can say is, 'That actually meant a lot to me.'" to "Alex",
                "Everyone carries quiet battles you only notice when you slow down to listen." to "Alex",
                "Vulnerability is not weakness; it is the doorway to genuine closeness." to "Alex",
                "You heal faster when you stop pretending nothing hurt." to "Alex",
                "Silence between two people who trust each other feels like home." to "Alex",
                "The deepest connections happen when both masks come off." to "Alex",
                "Words forgotten quickly by the speaker can echo for years in the listener." to "Alex",
                "Some people feel like peace after a long, loud season." to "Alex",
                "Gentle hearts are not naive; they are brave enough to stay soft." to "Alex",
                "Honesty without kindness is harsh; kindness without honesty is hollow." to "Alex",
                "It takes courage to remain open after being misunderstood." to "Alex",
                "The soul recognizes sincerity instantly, even across a crowded room." to "Alex",
                "Do not hide your warmth just because the world sometimes feels cold." to "Alex",
                "People rarely remember every word you said, only how safe they felt with you." to "Alex",
                "Emotional maturity is pausing before reacting when feelings run high." to "Alex",
                "Even healing hurts when you are growing out of old habits." to "Alex",
                "You cannot truly know someone without hearing their fears without judgment." to "Alex",
                "Tenderness toward yourself makes tenderness toward others effortless." to "Alex",
                "Real strength knows when to speak and when to simply hold space." to "Alex",
                "Missing someone is proof that your heart remembers beauty." to "Alex",
                "The heaviest unspoken words are the ones waiting for honest courage." to "Alex",
                "Sometimes closure is simply accepting what someone showed you." to "Alex",
                "Depth attracts depth; shallow charm only lasts an evening." to "Alex",
                "Trust is rebuilt in drops after it is lost in buckets." to "Alex",
                "A sincere apology with changed behavior heals more than ten excuses." to "Alex",
                "Be gentle with people who are quietly figuring life out—just like you." to "Alex",
                "Listening without interrupting is the rarest emotional gift." to "Alex",
                "Not everyone deserves your deepest story, and that is healthy discernment." to "Alex",
                "The heart softens fastest where consistency lives." to "Alex",
                "True peace arrives when your actions match your values." to "Alex",
                "Depth is quiet, steady, and unforgettable." to "Alex"
            )
        )

        addCategory(
            "frie", "Friendship", listOf(
                "A loyal friend tells you the truth gently when everyone else applauds." to "Alex",
                "Real friendship needs zero performance and survives long silences." to "Alex",
                "Surround yourself with friends who mention your name in rooms of opportunity." to "Alex",
                "The best friendships start with shared laughter and stay strong through hard seasons." to "Alex",
                "Be the friend who checks in even when you do not need a favor." to "Alex",
                "Every strong romantic bond carries the backbone of real friendship." to "Alex",
                "Quality of friendship beats quantity every single time." to "Alex",
                "Celebrate your friends' wins like they are your own." to "Alex",
                "A good friend walks in when the rest of the world walks out." to "Walter Winchell",
                "Keep friends who challenge you to grow taller in character." to "Alex",
                "True friends remember the small details you forgot you mentioned." to "Alex",
                "Friendship is built through shared effort, honest jokes, and reliable presence." to "Alex",
                "Never mock someone's passion; curiosity creates lifelong bonds." to "Alex",
                "Loyalty shows itself when gossip enters the room." to "Alex",
                "Make time for the people who leave you feeling lighter after talking." to "Alex",
                "Good friendships turn ordinary nights into stories you retell for years." to "Alex",
                "Respecting a friend's boundaries makes the bond unbreakable." to "Alex",
                "Honest feedback from a caring friend is priceless." to "Alex",
                "You learn a lot about someone by how they talk about their friends." to "Alex",
                "Shared silence without awkwardness is the badge of real friendship." to "Alex",
                "Support your friends' dreams loudly and help quietly." to "Alex",
                "Keep promises to friends as seriously as promises to strangers." to "Alex",
                "Friendship grows stronger when forgiveness stays quicker than pride." to "Alex",
                "A true friend remembers your birthday without needing reminders every year." to "Alex",
                "Always bring warmth into the group before asking for attention." to "Alex",
                "Friends who listen well help you think clearly." to "Alex",
                "Never trade long-term trust for a cheap laugh at someone's expense." to "Alex",
                "Be dependable; reliability is rare and deeply respected." to "Alex",
                "Real friends grow together instead of competing quietly." to "Alex",
                "Laughter shared with good company heals faster than solitude." to "Alex",
                "Invest in friendships that make you wiser and kinder." to "Alex"
            )
        )

        addCategory(
            "rela", "Relationship", listOf(
                "Healthy relationships feel like teamwork, not a scoreboard." to "Alex",
                "It is you and her versus the problem, never you versus her." to "Alex",
                "Consistency builds safety; safety unlocks romance." to "Alex",
                "Communicate what you appreciate twice as often as what frustrates you." to "Alex",
                "Date your partner long after the relationship becomes official." to "Alex",
                "Listen to understand her perspective, not just to plan your reply." to "Alex",
                "Repairing small misunderstandings quickly prevents big resentments." to "Alex",
                "Respect her individuality; two whole people make the strongest pair." to "Alex",
                "Never expect someone to read your mind—express needs calmly and clearly." to "Alex",
                "The strongest couples protect their peace before defending their ego." to "Alex",
                "Keep flirting even after months together; playfulness keeps hearts young." to "Alex",
                "Reliability is one of the most romantic qualities a man can possess." to "Alex",
                "Give compliments that notice her mind, effort, and soul—not only her look." to "Alex",
                "Apologize for your tone even when you believe your point is fair." to "Alex",
                "Trust is earned in tiny everyday moments of honesty." to "Alex",
                "Give each other space to breathe so coming back feels joyful." to "Alex",
                "A healthy relationship adds calm to your life, not constant anxiety." to "Alex",
                "Learn each other's love languages and practice them intentionally." to "Alex",
                "Never joke about insecurities someone trusted you enough to share." to "Alex",
                "Keep private disagreements private; protect each other's dignity." to "Alex",
                "Shared goals give a relationship direction; shared laughs give it life." to "Alex",
                "Notice when she is tired and step up without waiting to be asked." to "Alex",
                "Gratitude keeps long-term relationships feeling fresh and alive." to "Alex",
                "Kindness during conflict defines a couple's future." to "Alex",
                "Make time for phone-free conversations every single week." to "Alex",
                "Emotional safety makes attraction deeper and steadier." to "Alex",
                "Say thank you for the little things—never let effort feel invisible." to "Alex",
                "Growth together requires cheering for each other's evolution." to "Alex",
                "Patience turns rough patches into turning points." to "Alex",
                "Choose honesty gently, every single time." to "Alex",
                "Real partnership turns two dreams into a stronger shared horizon." to "Alex"
            )
        )

        addCategory(
            "self", "Self-Respect", listOf(
                "Never beg for a seat at a table where you are not valued." to "Alex",
                "Self-respect begins with keeping your own word to yourself." to "Alex",
                "Walk away calmly from mixed signals; clarity is what you deserve." to "Alex",
                "Treat yourself with the same patience you offer people you care about." to "Alex",
                "Boundaries are not walls; they are doors with healthy hinges." to "Alex",
                "Reciprocity is the minimum requirement for your time and heart." to "Alex",
                "Silence in response to disrespect often speaks loudest." to "Alex",
                "Do not shrink your values just to keep someone's temporary attention." to "Alex",
                "How you accept being treated teaches people how to treat you." to "Alex",
                "Never trade dignity for approval." to "Alex",
                "Walk away kindly when someone repeatedly ignores your boundaries." to "Alex",
                "Choose peace over chasing someone who refuses to meet you halfway." to "Alex",
                "Know the difference between being patient and being disrespected." to "Alex",
                "Keep your standards firm and your tone respectful." to "Alex",
                "Your time is precious—spend it where effort is mutual." to "Alex",
                "Never lose yourself trying to convince one person of your worth." to "Alex",
                "Self-respect looks like walking away without throwing insults." to "Alex",
                "Forgive others to free yourself, not to reopen broken boundaries." to "Alex",
                "You owe nobody a harsh word, and you owe yourself honest standards." to "Alex",
                "Confidence without self-respect is brittle; together they are unshakeable." to "Alex",
                "Never apologize for wanting genuine, consistent respect." to "Alex",
                "Check in with yourself: do you feel energized or drained after this?" to "Alex",
                "Integrity means acting with honor even when nobody finds out." to "Alex",
                "Respecting yourself makes it effortless to respect others." to "Alex",
                "Stop entertaining breadcrumbing; real interest makes clear effort." to "Alex",
                "Protect your mental peace like it is your most valuable asset." to "Alex",
                "Leave situations that ask you to betray your character." to "Alex",
                "Speak kindly about yourself; your mind listens carefully." to "Alex",
                "Do not rush to prove yourself to people committed to misunderstanding you." to "Alex",
                "Graceful detachment is a superpower." to "Alex",
                "Love yourself enough to walk away politely when it is time." to "Alex"
            )
        )

        addCategory(
            "wisd", "Wisdom", listOf(
                "Knowing when not to speak is half of wisdom." to "Alex",
                "Watch actions quietly; patterns always tell the truth." to "Alex",
                "The wise man asks curious questions instead of rushing to preach." to "Alex",
                "You have two ears and one mouth so you can listen twice as much." to "Epictetus",
                "Patience saves more relationships than clever arguments." to "Alex",
                "Humility lets you learn from every room you enter." to "Alex",
                "Speak clearly, listen patiently, judge slowly." to "Alex",
                "Calmness is power wrapped in self-control." to "Alex",
                "Never make a permanent decision on a temporary emotion." to "Alex",
                "Wisdom is turning painful lessons into gentler strength." to "Alex",
                "Read people's energy as carefully as their words." to "Alex",
                "Time reveals everything you need to know if you stop rushing it." to "Alex",
                "Respect everyone you meet; you never know the story they carry." to "Alex",
                "Clarity beats complexity in every conversation." to "Alex",
                "The smartest move in an argument is often lowering your voice." to "Alex",
                "True maturity enjoys seeing other people succeed." to "Alex",
                "Curiosity keeps you wise long after school ends." to "Alex",
                "Measure twice with patience before reacting once in pride." to "Alex",
                "Good manners open doors that talent alone cannot reach." to "Alex",
                "You cannot control others' moods, only the steadiness of your own." to "Alex",
                "Wisdom chooses understanding over winning." to "Alex",
                "Small courtesies tell a huge story about character." to "Alex",
                "Learn to be happy for others without feeling smaller yourself." to "Alex",
                "Peace grows when you stop trying to control every outcome." to "Alex",
                "A graceful exit leaves your dignity spotless." to "Alex",
                "True charisma is making the other person feel interesting." to "Alex",
                "Keep your mind sharp, your tone warm, and your ego small." to "Alex",
                "Always leave people slightly better than you found them." to "Alex",
                "Real wealth is good health, calm nights, and honest company." to "Alex",
                "Reflect daily; unexamined habits quietly steer your fate." to "Alex",
                "Be slow to anger, quick to listen, and steady in kindness." to "Alex"
            )
        )
    }
}
