package com.example.data

object StaticData {

    val memoryVerses = listOf(
        MemoryVerse(
            id = "v1",
            reference = "Psalm 23:1",
            text = "The Lord is my shepherd; I shall not want.",
            explanation = "🌿 A powerful reminder of God's perfect provision. Like a good shepherd, He guides you to green pastures, protects you from valleys of shadow, and guarantees that you lack no truly good thing.",
            themeEmoji = "🐑",
            tags = listOf("Comfort", "Provision", "Peace")
        ),
        MemoryVerse(
            id = "v2",
            reference = "John 15:5",
            text = "I am the vine, you are the branches. He who abides in Me, and I in him, bears much fruit; for without Me you can do nothing.",
            explanation = "🍇 True spiritual vitality comes from connection, not strain. Abiding means resting in constant friendship, prayer, and trust to naturally let His love grow in and through your life.",
            themeEmoji = "🍇",
            tags = listOf("Faith", "Growth", "Grace")
        ),
        MemoryVerse(
            id = "v3",
            reference = "Romans 8:28",
            text = "And we know that all things work together for good to those who love God, to those who are the called according to His purpose.",
            explanation = "🧩 God is the ultimate master weaver. Even the painful, chaotic, and broken threads of your life are carefully interwoven into a beautiful tapestry of spiritual growth and divine destiny.",
            themeEmoji = "🧩",
            tags = listOf("Trust", "Hope", "Sovereignty")
        ),
        MemoryVerse(
            id = "v4",
            reference = "Proverbs 3:5-6",
            text = "Trust in the Lord with all your heart, and lean not on your own understanding; in all your ways acknowledge Him, and He shall direct your paths.",
            explanation = "🧭 Life's map is often blurry to us, but crystal clear to our Creator. When we trade our limited, anxious theories for His perfect panoramic view, He straightens out our crooked roads.",
            themeEmoji = "🧭",
            tags = listOf("Wisdom", "Trust", "Guidance")
        ),
        MemoryVerse(
            id = "v5",
            reference = "Ephesians 2:8-9",
            text = "For by grace you have been saved through faith, and that not of yourselves; it is the gift of God, not of works, lest anyone should boast.",
            explanation = "🎁 Salvation is entirely a free divine gift, not a trophy of human moral climbing. It removes our guilt and fills us with love so we can walk in good deeds out of sheer gratitude.",
            themeEmoji = "🎁",
            tags = listOf("Grace", "Salvation", "Gift")
        )
    )

    val characters = listOf(
        BibleCharacter(
            id = "c1",
            name = "Abraham",
            role = "Father of Faith",
            era = "Patriarchal Era",
            emoji = "🌾",
            storyShort = "Abraham was called by God to pack up his life and trek to an unknown land with only a promise: 'I will make you a great nation.' Despite being childless into old age, he chose to believe God. After decades of waiting, testing, and learning to trust, his son Isaac was born, making Abraham the foundational pillar of active trust in God.",
            keyLesson = "🌱 Faith is not knowing the exact destination, but trusting the One who is leading the way. True trust takes physical steps even when the future is invisible.",
            keyScripture = "Genesis 12:1-4, Hebrews 11:8-10"
        ),
        BibleCharacter(
            id = "c2",
            name = "Sarah",
            role = "Mother of Nations",
            era = "Patriarchal Era",
            emoji = "💫",
            storyShort = "Sarah spent decades in childless barrenness, an ancient source of intense grief. When told she would give birth at age 90, she famously laughed in disbelief. Yet, God transformed her laughter of doubt into the laughter of pure joy. Through her, God proved that He is absolutely sovereign over time and nature.",
            keyLesson = "⏳ God's promises are completely independent of our human biological clocks or perceived physical limitations. He loves setting up scenarios that display His ultimate power.",
            keyScripture = "Genesis 17:15-21, Hebrews 11:11"
        ),
        BibleCharacter(
            id = "c3",
            name = "Moses",
            role = "The Great Deliverer",
            era = "Exodus & Wilderness",
            emoji = "🌊",
            storyShort = "An insecure stutterer who once fled justice, Moses was called by God from a burning bush to confront the most powerful empire on Earth. Through miracles like the parting of the Red Sea, he led Israel out of brutal Egyptian slavery. In the desert, he received the Ten Commandments, modeling standard servant leadership.",
            keyLesson = "🔥 God does not call the qualified; He qualifies the called. Your past failures and speak insecurity are raw materials in His hands.",
            keyScripture = "Exodus 3-14, Deuteronomy 34"
        ),
        BibleCharacter(
            id = "c4",
            name = "Ruth",
            role = "Companion of Loyalty",
            era = "Era of Judges",
            emoji = "🌾",
            storyShort = "A widowed foreigner in Moab, Ruth refused to leave her grieving mother-in-law, Naomi, declaring: 'Where you go, I will go.' Traveling to Israel as an impoverished outsider, she gleaned in fields with humility. Her loyalty catch the eye of Boaz, and she became the great-grandmother of King David, and a direct ancestor of Jesus.",
            keyLesson = "🤝 Quiet devotion, everyday humility, and unyielding kindness in times of tragedy are powerful qualities that God knits directly into the lineage of His redeeming story.",
            keyScripture = "Book of Ruth"
        ),
        BibleCharacter(
            id = "c5",
            name = "Daniel",
            role = "The Uncompromising Lion",
            era = "Babylonian Exile",
            emoji = "🦁",
            storyShort = "Taken captive as a young boy, Daniel rose to become an elite advisor in pagan Babylon. Facing jealousy, he was thrown into a den of ravenous lions for refusing to stop praying to God. God supernaturally shut the lions' mouths. His integrity and miraculous gift of interpreting dreams converted pagan kings to praise the Living God.",
            keyLesson = "🛡️ Integrity is remaining faithful behind closed doors even when public laws threaten your survival. Standing for truth produces divine defense.",
            keyScripture = "Book of Daniel"
        ),
        BibleCharacter(
            id = "c6",
            name = "Esther",
            role = "Sovereign Protector",
            era = "Persian Empire",
            emoji = "👑",
            storyShort = "A young Jewish orphan who won a Persian beauty pageant, Esther became Queen just as a wicked plot arose to annihilate her entire people. Risking execution by entering the King's chambers uninvited, she bravely unmasked the conspiracy. Her wisdom and fasting saved Israel, teaching us that placements are never accidental.",
            keyLesson = "🕰️ You have been placed exactly where you are—with your unique gifts, position, and heritage—'for such a time as this.' Courage is speaking up, not staying silent.",
            keyScripture = "Book of Esther"
        ),
        BibleCharacter(
            id = "c7",
            name = "Joseph",
            role = "The Dreamer & Ruler",
            era = "Patriarchal Era",
            emoji = "👑",
            storyShort = "Sold into slavery by his own jealous brothers, Joseph spent years in Egyptian dungeons for a crime he didn't commit. Yet, God was with him, elevating him to become Ruler of Egypt through his divine gift of interpreting Pharaoh's prophetic dreams. He saved the region from catastrophic famine, eventually forgiving and providing for the brothers who betrayed him.",
            keyLesson = "🌱 What others intend for evil, God weaves together for ultimate good. Faith is staying clean in prison and humble in the palace.",
            keyScripture = "Genesis 37-50"
        ),
        BibleCharacter(
            id = "c8",
            name = "Deborah",
            role = "Prophetess & Judge",
            era = "Era of Judges",
            emoji = "⚔️",
            storyShort = "Deborah was a brilliant prophetess and the only female judge of Israel. Under a palm tree, she administered justice and rallied commander Barak to lead an army against a massive Canaanite oppression. Her fearless faith and prophecy of victory inspired Israel to rise and defeat Sisera's army, securing 40 years of absolute peace.",
            keyLesson = "🛡️ Spiritual leadership is not about gender or physical might, but the willingness to echo God's truth and march forward when others associate with fear.",
            keyScripture = "Judges 4-5"
        ),
        BibleCharacter(
            id = "c9",
            name = "David",
            role = "The Boy Shepherd & King",
            era = "United Kingdom",
            emoji = "🐑",
            storyShort = "An obscure shepherd boy who defeated the pagan giant Goliath with a single stone, David was anointed King of Israel due to his heart for God. Despite catastrophic personal failures and moral falls, his deep, tearful repentance, beautiful psalm writing, and ultimate devotion paved the way for God to declare him 'a man after My own heart.'",
            keyLesson = "🦁 God does not look at the outward appearance; He seeks a heart completely after His own. True repentance makes dry bones dance.",
            keyScripture = "1 Samuel 16 • Psalm 51"
        ),
        BibleCharacter(
            id = "c10",
            name = "Mary of Bethany",
            role = "The Devoted Disciple",
            era = "Life of Jesus",
            emoji = "💧",
            storyShort = "Mary was the sister of Martha and Lazarus. While Martha rushed to complete household chores, Mary chose the unpopular posture of sitting quietly at Jesus' feet, absorbing His words. She later poured an extremely expensive jar of pure nard perfume over Jesus' feet, rubbing it with her hair, anointing Him for His coming death.",
            keyLesson = "💧 The ultimate posture of relationship is sitting quiet at Jesus' feet. No gift is too expensive or wasted when poured on Him in love.",
            keyScripture = "Luke 10:38-42, John 12:1-8"
        )
    )

    val doctrines = listOf(
        Doctrine(
            id = "d1",
            title = "The Trinity",
            emoji = "🕊️",
            simpleExplanation = "One God in three co-equal, co-eternal Persons: Father, Son, and Holy Spirit.",
            deepIntellectualAnswer = "🧠 The Doctrine of the Trinity solves a profound philosophical dilemma: How can God be eternally Loving if love requires another? \n\n" +
                    "Before creation, God was not isolated or lonely. The Trinity reveals that our Creator is an eternal, dynamic community of perfect, self-giving love. \n\n" +
                    "💡 Crucial distinctions:\n" +
                    "• One Divine Essence (What God is): Sovereign, infinite, holy, omnipresent.\n" +
                    "• Three Distinct Persons (Who God is):\n" +
                    "  1. The Father: The ultimate Source, Initiator, and Architect.\n" +
                    "  2. The Son (Jesus): Eternally begotten, raw Word made flesh, the Redeemer.\n" +
                    "  3. The Holy Spirit: Eternally proceeding, the Divine Breath, Sanctifier, and Counselor.\n\n" +
                    "⚠️ Pitfalls to Avoid:\n" +
                    "• Modalism (The error that God merely changes masks/roles over time. A water/ice/steam analogy is actually a modalist heresy because they cannot be all three simultaneously in the same spot!)\n" +
                    "• Tritheism (The error that there are three separate gods working in a team.)",
            keyVerses = listOf("Matthew 28:19", "2 Corinthians 13:14", "Genesis 1:26")
        ),
        Doctrine(
            id = "d2",
            title = "Grace",
            emoji = "🎁",
            simpleExplanation = "The free and unmerited favor of God, transforming our status from guilty to beloved.",
            deepIntellectualAnswer = "🧠 Grace is the absolute center of theological beauty. To understand Grace intellectually, we must contrast it with Justice and Mercy:\n\n" +
                    "• ⚖️ Justice: Getting exactly what your failures deserve (guilt, separation, death).\n" +
                    "• 🛡️ Mercy: Not getting the negative consequences your failures deserve (forgiveness).\n" +
                    "• 💝 Grace: Getting the absolute, infinite divine blessings that you could never earn (adoption, eternal joy, righteousness).\n\n" +
                    "Christian Grace is revolutionary. In other religions, favor is the award for intense moral ladder-climbing. In scripture, Grace is the starter engine that empowers you to love and live cleanly. \n\n" +
                    "It is 'prevenient' (it runs after you before you care), 'justifying' (renders you legally clean), and 'sanctifying' (continually shapes you to be like Christ).",
            keyVerses = listOf("Ephesians 2:8-9", "Romans 5:20-21", "Titus 2:11-12")
        ),
        Doctrine(
            id = "d3",
            title = "Sin (Hamartia)",
            emoji = "🎯",
            simpleExplanation = "Missing the mark of God's perfect love, resulting in fracture, pride, and distance.",
            deepIntellectualAnswer = "🧠 The biblical word for sin is 'Hamartia' (an archery term meaning 'to miss the bullseye'). Sin is not merely breaking an arbitrary list of cosmic house rules; it is a profound misalignment of human desire.\n\n" +
                    "Theologian Augustine defined sin as 'Incurvatus in se' (the human heart turned inward on itself). It is replacing God with ourselves as the source of truth, security, and worship.\n\n" +
                    "🔍 Its three-layered tragedy:\n" +
                    "1. Guilt (Legal): Violating God's holy design and moral law.\n" +
                    "2. Pollution (Moral): Direct damage to our soul's beauty and capacity to love.\n" +
                    "3. Separation (Relational): Severe fracture between us, our neighbors, and the Fountain of Life.\n\n" +
                    "Sin isn't just bad behavior—it is a spiritual disease that only the Great Physician can cure using Grace.",
            keyVerses = listOf("Romans 3:23", "Romans 6:23", "Isaiah 53:6")
        ),
        Doctrine(
            id = "d4",
            title = "Salvation & Sanctification",
            emoji = "🛡️",
            simpleExplanation = "The restoration of our relationship with God through Jesus, growing into His likeness.",
            deepIntellectualAnswer = "🧠 Salvation is not a one-time celestial insurance policy, but a living, progressive relationship. Historically, theologians divide Salvation into three tenses:\n\n" +
                    "1. ⚖️ Justification (I was saved from the penalty of sin):\n" +
                    "   • A relational and legal declaration. When you trust Christ, his righteousness is credited to your ledger. You are immediate family.\n\n" +
                    "2. 🌱 Sanctification (I am being saved from the power of sin):\n" +
                    "   • A gradual, cooperative, lifelong transformation. Hosted by the Holy Spirit, it aligns your habits, character, and reflexes to look like Christ.\n\n" +
                    "3. 🌟 Glorification (I will be saved from the presence of sin):\n" +
                    "   • The final consummation at the resurrection. No more tears, decay, or temptation.",
            keyVerses = listOf("Romans 8:30", "Philippians 2:12-13", "1 Corinthians 6:11")
        ),
        Doctrine(
            id = "d5",
            title = "The Incarnation",
            emoji = "👶",
            simpleExplanation = "God the Son taking on real, biological human flesh without losing His absolute deity.",
            deepIntellectualAnswer = "🧠 The Doctrine of the Incarnation is the ultimate miracle of humility. It is known as the 'Hypostatic Union'—the perfect, unconfused, undivided blending of two full natures (Divine and Human) in the single Person of Jesus Christ.\n\n" +
                    "💡 Why this matters deeply:\n" +
                    "• Complete Deity: Jesus was not a semi-god, a good moral teacher, or an elevated angel. He is the pre-existent Creator, the raw Word who spoke galaxies into existence.\n" +
                    "• Complete Humanity: He possessed a real biological body, a human mind that learned, human emotions that wept (John 11:35), and physical nerves that felt physical agony.\n\n" +
                    "🔒 The ultimate theological necessity:\n" +
                    "As the perfect mediator, Jesus must represent BOTH parties fully. To reconcile holy God to rebellious humanity, He had to hold the hand of both. He became a helpless single-cell embryo, a crying baby, and a dusty working carpenter to sanctify our ordinary human existence.",
            keyVerses = listOf("John 1:14", "Philippians 2:5-8", "Hebrews 4:15")
        ),
        Doctrine(
            id = "d6",
            title = "Justification by Faith",
            emoji = "⚖️",
            simpleExplanation = "Being declared legally righteous before God entirely as a free gift through active trust in Christ.",
            deepIntellectualAnswer = "🧠 Justification by Faith is the material engine of the 16th-century Protestant Reformation, but its roots are purely Apostolic. It is a courtroom metaphor showing how a guilty, polluted sinner is declared completely righteous.\n\n" +
                    "💡 The Great Exchange:\n" +
                    "• Our Ledger: Our moral debt, sinful pollution, and legal guilt are placed directly on Jesus Christ at the cross. He pays our crushing spiritual bankruptcy with His life.\n" +
                    "• Christ's Ledger: His perfect, unblemished lifelong obedience, pure holiness, and divine merits are credited entirely to our account as a free, unearned gift.\n\n" +
                    "This is the heart of Romans: God remains perfectly JUST (sin is paid for in full) while becoming the JUSTIFIER of the ungodly who trust in Jesus.",
            keyVerses = listOf("Romans 5:1", "Galatians 2:16", "Romans 4:5")
        ),
        Doctrine(
            id = "d7",
            title = "The Church (Ecclesiology)",
            emoji = "⛪",
            simpleExplanation = "The living, biological body of Christ on earth—not a building, but a community of holy priesthood.",
            deepIntellectualAnswer = "🧠 Many view the 'church' as a physical brick-and-mortar temple, a corporate charity, or a weekly musical show. But scripture defines the Church (Greek: 'Ekklesia', meaning 'those called out') as a living organism.\n\n" +
                    "🛡️ Its three powerful scriptural images:\n" +
                    "1. The Body of Christ: A biological unit where Jesus is the Head. Every single member has a unique, supernatural function (1 Cor 12). If one suffers, all suffer.\n" +
                    "2. The Temple of the Spirit: Not a temple made of dead stone, but a temple built of living stones (believers), housing the very presence of God.\n" +
                    "3. The Bride of Christ: Highlighting the intense, intimate, exclusive, and permanent love that Jesus has for His covenant people.\n\n" +
                    "The local church is a hospital for sinners, a training station for disciples, and the physical hands and feet of God on this planet.",
            keyVerses = listOf("Ephesians 1:22-23", "1 Peter 2:9", "1 Corinthians 12:12-27")
        )
    )

    val quizzes = listOf(
        QuizSet(
            id = "q1",
            title = "Scripture Wisdom",
            category = "General Scripture",
            emoji = "💡",
            questions = listOf(
                QuizQuestion(
                    questionText = "Which book of the Bible contains the verse: 'The Lord is my shepherd; I shall not want'?",
                    options = listOf("Proverbs", "Psalms", "Isaiah", "Genesis"),
                    correctIndex = 1,
                    explanation = "Psalm 23:1 is a famous psalm written by King David, reflecting on God's pastoral care and provision."
                ),
                QuizQuestion(
                    questionText = "In the 'Abiding Vine' passage in John 15, what does Jesus call Himself?",
                    options = "The Good Shepherd, The Way, The True Vine, The Light of the World".split(", "),
                    correctIndex = 2,
                    explanation = "Jesus says 'I am the true vine, and my Father is the vinedresser. Abide in me...' in John 15:1-5."
                ),
                QuizQuestion(
                    questionText = "According to Proverbs 3:5-6, what are we instructed NOT to lean on?",
                    options = "Our own strength, Our own understanding, Human wisdom, Financial wealth".split(", "),
                    correctIndex = 1,
                    explanation = "Proverbs 3:5 states: 'Trust in the Lord with all your heart, and lean not on your own understanding.'"
                )
            )
        ),
        QuizSet(
            id = "q2",
            title = "Faithful Patriarchs",
            category = "Characters",
            emoji = "🐪",
            questions = listOf(
                QuizQuestion(
                    questionText = "Who was promised by God to become the 'Father of many nations'?",
                    options = listOf("Moses", "David", "Abraham", "Jacob"),
                    correctIndex = 2,
                    explanation = "Abraham (originally Abram) was given this promise in Genesis 17:5 when God changed his name."
                ),
                QuizQuestion(
                    questionText = "How old was Sarah when her promised son, Isaac, was born?",
                    options = listOf("70 years", "80 years", "90 years", "100 years"),
                    correctIndex = 2,
                    explanation = "Sarah was 90 years old and Abraham was 100 years old when Isaac was born, demonstrating God's sovereign power over nature."
                ),
                QuizQuestion(
                    questionText = "Through which queen's brave intervention was Israel saved from a wicked Persian plot of annihilation?",
                    options = listOf("Ruth", "Esther", "Sarah", "Deborah"),
                    correctIndex = 1,
                    explanation = "Queen Esther risked her life by entering the King's presence uninvited to expose Haman's plot."
                )
            )
        )
    )

    val songs = listOf(
        CcmSong(
            id = "s1",
            title = "Stages",
            artist = "Joseph O'Brien",
            album = "Stages - Single",
            emoji = "🚦",
            themeColorHex = "#FFDBCB", // Warm Salmon
            lyricSnippet = "I know You've got me in the stages / You're turning all of my pages / Even in the dark, You are working in my heart...",
            devotionalBehindSong = "🎹 An incredibly vibrant, rhythmic Christian Pop anthem highlighting trust through the process. Joseph reminds us that God doesn't rush our growth; He works step-by-step through every chapter. Every season has a beautiful, sovereign timing designed by the ultimate Author.",
            keyScripture = "Ecclesiastes 3:1 • 'To everything there is a season, a time for every purpose under heaven.'",
            spotifyUrl = "https://open.spotify.com/search/joseph%20obrien%20stages",
            youtubeUrl = "https://www.youtube.com/results?search_query=joseph+o+brien+stages",
            melodySoundNotes = listOf(261.63f, 293.66f, 329.63f, 392.00f, 440.00f, 523.25f) // C4, D4, E4, G4, A4, C5 major lift
        ),
        CcmSong(
            id = "s2",
            title = "Rescue",
            artist = "Strings & Heart",
            album = "Strings & Heart Acoustic",
            emoji = "🎻",
            themeColorHex = "#D0E4FF", // Wave Blue
            lyricSnippet = "You came down to my rescue / You split the raging waters / Broke the chains and held me tight...",
            devotionalBehindSong = "🎸 A magnificent blend of acoustic warmth and high-energy pop, 'Rescue' captures the pure awe of redemption. It speaks from a place of desperation answered by a loving Father who actively pursues and pulls us from deep waters.",
            keyScripture = "Psalm 40:2 • 'He also brought me up out of a horrible pit, out of the miry clay, and set my feet upon a rock...'",
            spotifyUrl = "https://open.spotify.com/search/strings%20and%20heart%20rescue",
            youtubeUrl = "https://www.youtube.com/results?search_query=strings+and+heart+rescue",
            melodySoundNotes = listOf(329.63f, 369.99f, 415.30f, 493.88f, 554.37f, 659.25f) // E4, F#4, G#4, B4, C#5, E5 gorgeous pop
        ),
        CcmSong(
            id = "s3",
            title = "GOOD DAY",
            artist = "Forrest Frank",
            album = "CHILD OF GOD",
            emoji = "☀️",
            themeColorHex = "#C8F0D5", // Radiant Mint
            lyricSnippet = "I'm having a good day! Safe in your grace! / No matter what the weather, I'm gonna rejoice anyway!",
            devotionalBehindSong = "☀️ A viral pop masterpiece of extreme joy and optimism! Forrest Frank pairs sunny beach-pop synths with solid faith declarations. This song makes gratitude effortless and turns any gloomy morning into a celebration of grace.",
            keyScripture = "Psalm 118:24 • 'This is the day the Lord has made; We will rejoice and be glad in it.'",
            spotifyUrl = "https://open.spotify.com/search/forrest%20frank%20good%20day",
            youtubeUrl = "https://www.youtube.com/results?search_query=forrest+frank+good+day",
            melodySoundNotes = listOf(392.00f, 440.00f, 493.88f, 587.33f, 659.25f, 783.99f) // G4, A4, B4, D5, E5, G5 sunny major
        )
    )
}
