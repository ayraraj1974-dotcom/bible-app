package com.example.data

// Data models for the media and feed features
data class ChristianReel(
    val id: String,
    val title: String,
    val creatorName: String,
    val avatar: String, // Emoji representation
    val duration: String,
    val description: String,
    val coreTakeaway: String,
    val soundTrackTitle: String,
    val subTitles: List<String>, // Sequence of captions for autoplay simulation
    val youtubeShortsUrl: String
)

data class YouTubeChannelFeed(
    val name: String,
    val handle: String,
    val category: String,
    val description: String,
    val topVideoTitle: String,
    val emoji: String,
    val url: String
)

// Data models for science, scientists, and missionaries
data class ScienceGodArgument(
    val title: String,
    val category: String, // e.g. "Laws of Nature", "Cosmic Fine-Tuning", "Information Theory"
    val summary: String,
    val johnLennoxInsight: String,
    val keyDiscovery: String,
    val scriptureHook: String,
    val emoji: String
)

data class BelievingScientist(
    val name: String,
    val era: String,
    val field: String, 
    val contribution: String,
    val quote: String,
    val faithStory: String,
    val emoji: String
)

data class MissionaryMartyr(
    val name: String,
    val era: String,
    val region: String,
    val summary: String,
    val fullStory: String,
    val coreLegacy: String,
    val isMartyr: Boolean,
    val emoji: String
)

object WisdomAndMediaData {

    // 1. Curated Christian Shorts/Reels matching user's request (Zac Poonen, etc.)
    val christianReels = listOf(
        ChristianReel(
            id = "reel1",
            title = "Two Trees in the Garden: Spirit vs. Self-righteousness",
            creatorName = "Zac Poonen",
            avatar = "👴",
            duration = "0:59",
            description = "A powerful sermon snippet explaining the Tree of Life (clinging to Christ) versus the Tree of Knowledge (religious legalism, human goodness, and moral pride).",
            coreTakeaway = "True Christian life is not about moral self-improvement; it is having Jesus Christ as your source of life, breathing in His humility daily.",
            soundTrackTitle = "Zac Poonen - Morning Devotion Series",
            subTitles = listOf(
                "There were two trees in the garden of Eden.",
                "One was the Tree of Knowledge of Good and Evil,",
                "and the other was the Tree of Life.",
                "Most religious people live from the Tree of Knowledge.",
                "They try to do good and avoid evil in their own power.",
                "But that is only human standard legalism!",
                "God wants you to feed on the Tree of Life—which is Jesus.",
                "You need His Holy Spirit guiding and giving you power,",
                "not your own self-righteous resolution.",
                "Rest in Him. Stop trying; start abiding!"
            ),
            youtubeShortsUrl = "https://www.youtube.com/@cfcindia"
        ),
        ChristianReel(
            id = "reel2",
            title = "Why Science Can't Explain the Origin of Natural Laws",
            creatorName = "John Lennox",
            avatar = "🎓",
            duration = "1:00",
            description = "A standard Oxford lecture clip explaining that science tells us how gravity works, but cannot explain why gravity exists or why natural laws are mathematically elegant.",
            coreTakeaway = "Science presupposes the existence of order and physical laws, which are themselves the signature fingerprints of an ultimate Creator Mind.",
            soundTrackTitle = "John Lennox - Oxford Science & God Series",
            subTitles = listOf(
                "Many people believe science explains away God.",
                "But they confuse the mechanism with the agent.",
                "For example: the physical laws of a jet engine",
                "explain *how* the engine works, functionally,",
                "but they don't explain *who* built the engine (Sir Frank Whittle).",
                "And gravity tells us the mathematical mechanism of orbit,",
                "but it doesn't create gravity!",
                "In fact, science depends on the universe being orderly,",
                "which is only logical if it was designed by an orderly Mind.",
                "Science doesn't replace God. It points directly to Him!"
            ),
            youtubeShortsUrl = "https://www.youtube.com/c/JohnLennox"
        ),
        ChristianReel(
            id = "reel3",
            title = "The Definition of Absolute Grace",
            creatorName = "Paul Washer",
            avatar = "🔥",
            duration = "0:45",
            description = "A passionate sermon byte on what grace means: God paid a penalty we could never afford.",
            coreTakeaway = "God doesn't just tolerate sinners; He justifies them completely by taking our crushing debt upon His own shoulders.",
            soundTrackTitle = "Paul Washer - Heartcry Sermons",
            subTitles = listOf(
                "If we got what we truly deserved,",
                "every one of us would be lost instantly.",
                "But God, in His infinite, shocking mercy,",
                "poured out His righteous wrath on His own Son.",
                "Do not ever look at grace as a license to play with sin.",
                "Grace is the power of God to transform your soul!",
                "He loved you at your absolute worst,",
                "to raise you into His absolute best.",
                "Rely on Christ's blood alone—nothing else!"
            ),
            youtubeShortsUrl = "https://www.youtube.com/@HeartCryMissionary"
        ),
        ChristianReel(
            id = "reel4",
            title = "Our Eyes are Made for God, Not Vanity",
            creatorName = "David Platt",
            avatar = "⚓",
            duration = "0:52",
            description = "A deep warning against modern social media distractions, calling young believers to gaze on Christ's beauty.",
            coreTakeaway = "We are starving our souls in pursuit of vanity when we could be feasting on the ultimate glory of God's Word.",
            soundTrackTitle = "Radical Series with David Platt",
            subTitles = listOf(
                "Consider where we expend our hours today.",
                "Scroll, scroll, double-tap, distraction.",
                "We fill our minds with visual noise...",
                "But our spiritual eyes are made for a greater vision!",
                "They are built to gaze upon the Holy God of the universe.",
                "The next time you reach for your screen in boredom,",
                "reach for God's living Word instead.",
                "Seek His face. Let Him wash over your busy mind.",
                "You'll find a peace that no notification can ever give!"
            ),
            youtubeShortsUrl = "https://www.youtube.com/@RadicalPlatform"
        )
    )

    // 2. High-quality recommended YouTube Channels under Media
    val youtubeFeeds = listOf(
        YouTubeChannelFeed(
            name = "CFC India",
            handle = "@cfcindia",
            category = "Sermons & Bible Study",
            description = "Sermons by Zac Poonen and elders at Christian Fellowship Church, focusing on a godly life, freedom from sin, and authentic spiritual discipleship.",
            topVideoTitle = "The Way of the Cross vs. The Way of Self",
            emoji = "👴",
            url = "https://www.youtube.com/@cfcindia"
        ),
        YouTubeChannelFeed(
            name = "John Lennox (Official Page)",
            handle = "@JohnLennoxOfficial",
            category = "Science & Apologetics",
            description = "Features brilliant talks, public debates with atheists, and mathematical insights by Oxford Professor Dr. John Lennox on faith, science, and philosophy.",
            topVideoTitle = "Has Science Buried God? Public Oxford Forum",
            emoji = "🎓",
            url = "https://www.youtube.com/c/JohnLennoxOfficial"
        ),
        YouTubeChannelFeed(
            name = "BibleProject",
            handle = "@BibleProject",
            category = "Bible Animation & Theology",
            description = "Gorgeous, award-winning hand-drawn animated explainers that show how the entire Bible is a unified story that leads to Jesus Christ.",
            topVideoTitle = "How to Read the Bible Series: Literary Styles",
            emoji = "✏️",
            url = "https://www.youtube.com/@BibleProject"
        ),
        YouTubeChannelFeed(
            name = "Socrates in the City",
            handle = "@SocratesInTheCity",
            category = "Intellectual Dialogue",
            description = "Hosted by Eric Metaxas, featuring deep, humorous, and challenging interviews with leading Christian intellectuals, scientists, and historians.",
            topVideoTitle = "A Conversational Dialogue with Dr. John Lennox",
            emoji = "🎙️",
            url = "https://www.youtube.com/@SocratesInTheCity"
        ),
        YouTubeChannelFeed(
            name = "Desiring God",
            handle = "@desiringgod",
            category = "Daily Devotional & Theology",
            description = "Sermons, podcasts, and clips by John Piper on finding joy in God alone, highlighting that 'God is most glorified in us when we are most satisfied in Him.'",
            topVideoTitle = "Don't Waste Your Life: Classic Sermon Series",
            emoji = "🕊️",
            url = "https://www.youtube.com/@desiringgod"
        )
    )

    // 3. Science & God Apologetics arguments (John Lennox style)
    val scienceGodArguments = listOf(
        ScienceGodArgument(
            title = "The Intelligibility of the Cosmos",
            category = "Fundamental Physics",
            summary = "The universe is mathematically orderly, and the human mind is capable of understanding it. Why should that be so?",
            johnLennoxInsight = "If our brains are simply the random product of mindless cosmic collisions seeking nothing but survival, we have absolutely no rational reason to trust their capacity for abstract physics or truth itself. A rational cosmos is proof of a Rational Designer.",
            keyDiscovery = "Albert Einstein himself noted that the most incomprehensible thing about the universe is that it is comprehensible. Science relies on this order as an unprovable article of faith.",
            scriptureHook = "Genesis 1:1 - 'In the beginning God created...' (Ordering chaos into elegant physical law).",
            emoji = "🌌"
        ),
        ScienceGodArgument(
            title = "Cosmic Fine-Tuning",
            category = "Astrophysics & Cosmology",
            summary = "Over 40 fundamental physical constants (like the force of gravity, electromagnetism, and the atomic mass ratio) are tuned with precision up to 1 part in 10^120. If any of these were altered by a hair's breadth, life would be flatly impossible.",
            johnLennoxInsight = "The argument for Cosmic Fine-Tuning isn't a god-of-the-gaps fallback. It is our best modern science pointing directly towards a cosmic Architect who designed a complex life-bearing home with unimaginable precision.",
            keyDiscovery = "Astrophysicist Sir Fred Hoyle (historically an atheist) admitted his atheism was severely shaken, saying: 'A common-sense interpretation of the facts suggests a super-intellect has monkeyed with physics, chemistry, and biology.'",
            scriptureHook = "Isaiah 45:18 - 'God Himself, who formed the earth and made it, who did not create it in vain, who formed it to be inhabited...'",
            emoji = "🔬"
        ),
        ScienceGodArgument(
            title = "DNA and Information Theory",
            category = "Molecular Biology",
            summary = "DNA contains active, digital instructions (expressed in a 4-letter chemical alphabet) that guide cellular assembly. Information is not physical; it is non-material.",
            johnLennoxInsight = "Information is an independent, non-physical commodity. If you find a name written in the sand on a beach (e.g., 'John'), you never assume it was written by the wind or waves—you logically infer an intelligent sender. How much more when you find 3 billion digital characters of code in every single human cell?",
            keyDiscovery = "The discovery of the double-helix structure of DNA by Watson & Crick, and the mapping of the human genome. Dr. Francis Collins, Director of the Human Genome Project, called DNA the 'Language of God.'",
            scriptureHook = "Psalm 139:14-16 - 'I am fearfully and wonderfully made... Your eyes saw my substance, being yet unformed. And in Your book they all were written...'",
            emoji = "🧬"
        ),
        ScienceGodArgument(
            title = "The Origin of Law (Who Wrote Gravity?)",
            category = "Philosophy of Science",
            summary = "Natural laws describe *what* matter does under certain conditions, but they do not possess creative energy. Natural laws cannot create the universe.",
            johnLennoxInsight = "Stephen Hawking famously wrote that because there is a law like gravity, the universe can create itself from nothing. But gravity is a law, which assumes a universe exists! A law cannot create matter, nor can a law write itself.",
            keyDiscovery = "Newtonian physics and relativity showing that gravity is a description of physical relationships, not a creative force in and of itself.",
            scriptureHook = "Colossians 1:17 - 'And He is before all things, and in Him all things consist (are held together).'",
            emoji = "📐"
        )
    )

    // 4. Famous Scientists who possessed robust Christian faith
    val believingScientists = listOf(
        BelievingScientist(
            name = "Sir Isaac Newton",
            era = "1643 - 1727",
            field = "Physics & Mathematics",
            contribution = "Formulated the three Laws of Motion, Law of Universal Gravitation, and co-invented Calculus.",
            quote = "This most beautiful system of the sun, planets, and comets, could only proceed from the counsel and dominion of an intelligent and powerful Being.",
            faithStory = "Newton spent more hours writing theological treatises and studying Biblical texts than he did writing physics. He viewed his gravitational equations not as a replacement for God, but as mathematical expressions of God’s magnificent, orderly governance over creation.",
            emoji = "🍎"
        ),
        BelievingScientist(
            name = "Blaise Pascal",
            era = "1623 - 1662",
            field = "Mathematics & Philosophy",
            contribution = "Pioneered probability theory, invented the mechanical calculator, and formulated Pascal's Law of pressure.",
            quote = "It is the heart which experiences God, and not the reason. This, then, is faith: God felt by the heart, not by the reason.",
            faithStory = "On November 23, 1654, Pascal experienced an intense mystical encounter with God. He wrote down the experience on a parchment and sewed it into the lining of his coat for the rest of his life. After this encounter, he wrote his famous philosophic work, 'Pensées' (Thoughts), defending faith against skepticism.",
            emoji = "📐"
        ),
        BelievingScientist(
            name = "Dr. Francis Collins",
            era = "1950 - Present",
            field = "Genetics & Medicine",
            contribution = "Led the historic Human Genome Project, successfully mapping 3 billion base-pairs of human DNA. Former Director of NIH.",
            quote = "The God of the Bible is also the God of the genome. He can be worshipped in the cathedral or in the laboratory. His creation is majestic, awesome, and true.",
            faithStory = "Originally an aggressive atheist, Dr. Collins was challenged by a dying patient's simple question about life after death. He began studying philosophy (C.S. Lewis) and was struck by the logical order of science and the universal Moral Law. He surrendered his life to Jesus Christ and is a vocal leader explaining how evolutionary genetics correlates beautifully with a Sovereign Creator.",
            emoji = "🧬"
        ),
        BelievingScientist(
            name = "James Clerk Maxwell",
            era = "1831 - 1879",
            field = "Electromagnetism & Thermodynamics",
            contribution = "Unified electricity, magnetism, and light into one elegant set of Maxwell's Equations. Placed physics on its third modern paradigm.",
            quote = "Almighty God, Who hast created man in Thine own image, and made him a living soul... teach us to study the works of Thy hands.",
            faithStory = "Einstein considered Maxwell's equations the greatest achievement since Newton. Maxwell was a deeply devoted elder in Scotland who studied theological scriptures. Near his early death, he whispered: 'I have looked into most philosophical systems, and I have found their failure... but the gospel of Jesus Christ has saved me.'",
            emoji = "⚡"
        ),
        BelievingScientist(
            name = "Galileo Galilei",
            era = "1564 - 1642",
            field = "Astronomy & Physics",
            contribution = "Pioneered observational astronomy, built the telescope, discovered Jupiter's moons, and proved heliocentrism.",
            quote = "The Holy Bible was designed to teach us how one goes to heaven, not how the heavens go. Both the Bible and Nature proceed from the Divine Word.",
            faithStory = "Contrary to simple historic myths of flat warfare between science and faith, Galileo remained a devout Catholic his entire life. He argued that God wrote two complementary books: the Book of Scripture (for moral/spiritual salvation) and the Book of Nature (expressed in the language of mathematics).",
            emoji = "🔭"
        ),
        BelievingScientist(
            name = "Michael Faraday",
            era = "1791 - 1867",
            field = "Electromagnetism & Chemistry",
            contribution = "Discovered electromagnetic induction, diamagnetism, Pascal's laws of electrolysis, and invented the electric motor.",
            quote = "Speculations? I have none. I am resting on certainties. 'I know whom I have believed and am persuaded that he is able to keep that which I have committed unto him against that day.'",
            faithStory = "Faraday was arguably one of the greatest experimentalists in world history. He was also a deeply committed elder in a Sandemanian Christian congregation in London. He regularly took turns preaching Sundays and believed that exploring forces like electric currents was simply investigating the invisible cords with which the Creator binds physical elements together.",
            emoji = "⚡"
        ),
        BelievingScientist(
            name = "Gregor Mendel",
            era = "1822 - 1884",
            field = "Genetics & Botany",
            contribution = "Discovered the fundamental laws of inheritance through breeding pea plants, founding modern Genetics.",
            quote = "The value of life is not in its duration, but in its donation. The Creator of nature has designed microscopic laws of beautiful, mathematical inheritance.",
            faithStory = "Mendel was an Austrian Augustinian friar who spent his entire adult life inside St. Thomas's Abbey. Conducting thousands of careful genetic studies in his abbey’s quiet gardens, Mendel saw his biological breakthroughs as uncovering the exquisite microscopic rules written into nature by the divine Designer.",
            emoji = "🌱"
        )
    )

    // 5. Inspiring lives of famous Missionaries & Martyrs
    val missionariesAndMartyrs = listOf(
        MissionaryMartyr(
            name = "Jim Elliot",
            era = "1927 - 1956",
            region = "Ecuadorian Amazon",
            summary = "Martyred at age 28 by the wild Waodani (Auca) tribal members whom he trekked into the deep jungle to serve with Christ's gospel.",
            fullStory = "Jim Elliot was an exceptional college scholar who chose to decline easy American comfort to evangelize unreached jungle tribes. In January 1956, after months of dropping friendly gifts from a plane, Jim and four colleagues landed on a sandy riverbank in Ecuador. They were attacked with wooden spears. Having promised never to use their firearms against those who did not know Christ's salvation, they accepted martyrdom. Jim's wife, Elisabeth Elliot, famously went BACK to the jungle two years later to live with and forgive the very tribe that speared her husband, successfully converting them to the peace of Christ.",
            coreLegacy = "His famous diary entry has inspired millions of missionaries: 'He is no fool who gives what he cannot keep to gain what he cannot lose.'",
            isMartyr = true,
            emoji = "🏹"
        ),
        MissionaryMartyr(
            name = "James Hudson Taylor",
            era = "1832 - 1905",
            region = "Inland China",
            summary = "Founded the China Inland Mission, spending 51 years dressing, living, eating, and laboring as an ordinary native Chinese to spread the gospel.",
            fullStory = "Hudson Taylor believed standard western methods in China were too rigid and imperial. He caused a massive scandal by adopting native Chinese clothing and shaving his head except for a traditional braid. He refused to solicit funds publicly, trusting God completely to supply. His team of over 800 missionaries founded hundreds of schools, brought tens of thousands of Chinese people to the Lord, and established a network of native-led churches that survive to this day.",
            coreLegacy = "Modeled radical faith-missions and deep cultural identification: 'God's work done in God's way will never lack God's supplies.'",
            isMartyr = false,
            emoji = "⛵"
        ),
        MissionaryMartyr(
            name = "Amy Carmichael",
            era = "1867 - 1951",
            region = "Tamil Nadu, India",
            summary = "Dedicated 55 years of uninterrupted service rescuing thousands of child-temple prostitutes and orphans, dressed in traditional Indian sarees.",
            fullStory = "Amy Carmichael was born in Ireland but heard God's call to India. Finding a dark, hidden child-trafficking ring where children were 'married' to temple deities, Amy formed the Dohnavur Fellowship. She dyed her skin with coffee extracts and wore sarees to go unnoticed while retrieving girls and boys from dangerous temple environments. She spent the final 20 years of her life bedridden after an injury, yet wrote dozens of beautiful spiritual books that inspired a generation.",
            coreLegacy = "Rescued over 2,000 children and pioneered compassionate pediatric care: 'You can give without loving, but you cannot love without giving.'",
            isMartyr = false,
            emoji = "👧"
        ),
        MissionaryMartyr(
            name = "Saint Stephen",
            era = "c. 34 AD",
            region = "Jerusalem, Judea",
            summary = "The first Christian martyr listed in scriptures, stoned to death after delivering a fearless defense of Christ before the Sanhedrin.",
            fullStory = "Stephen was one of the seven original helpers chosen to serve widows. Full of grace and wisdom, he confronted local religious authorities with historical scriptures. Outraged, they dragged him out of the city gates to stone him. As heavy boulders crushed him, Stephen prayed, 'Lord, do not charge them with this sin!' and fell asleep. The young prosecutor who supervised his stoning was Saul of Tarsus, who later became Apostle Paul.",
            coreLegacy = "The ultimate model of radical courage, showing forgiveness toward your executioners in imitation of Jesus on the cross.",
            isMartyr = true,
            emoji = "🪨"
        ),
        MissionaryMartyr(
            name = "Bishop Polycarp of Smyrna",
            era = "c. 69 - 155 AD",
            region = "Smyrna, Roman Empire",
            summary = "Direct disciple of the Apostle John. Burned alive at the age of 86 for refusing to swear loyalty to Caesar as Lord.",
            fullStory = "The Roman proconsul tried to persuade the aged Bishop: 'Simply curse Christ, swear by the fortune of Caesar, and I will set you free!' Polycarp famously replied: 'Eighty and six years have I served Him, and He has done me no wrong. How then can I blaspheme my King and Savior?' He was burned at the stake, praising God until his final breath, which ignited an explosion of growth for the early Church.",
            coreLegacy = "Showed that a lifetime of serving Jesus produces absolute steadfastness under the threat of agonizing death.",
            isMartyr = true,
            emoji = "🔥"
        ),
        MissionaryMartyr(
            name = "Brother Andrew (God's Smuggler)",
            era = "1928 - 2022",
            region = "Soviet Union & Middle East",
            summary = "Famously smuggled countless Bibles past the heavily guarded borders of communist countries in a small, bright blue Volkswagen Beetle.",
            fullStory = "Andrew van der Bijl was a Dutch missionary who felt a fire to help Christians trapped behind the Iron Curtain under hostile anti-religious regimes. Armed only with scripture translations and prayer, he repeatedly drove a packed VW Beetle past armed border checkpoints. He famously prayed: 'Lord, in your dust-cloud, make seeing eyes blind.' The guards miraculously failed to spot stacks of bibles right in front of them. He founded 'Open Doors' to continue supporting persecuted believers globally.",
            coreLegacy = "A champion of creative, daring courage for our brothers in chains: 'When we pray, God works. No lock is too strong for Him.'",
            isMartyr = false,
            emoji = "🚗"
        ),
        MissionaryMartyr(
            name = "Adoniram Judson",
            era = "1788 - 1850",
            region = "Burma (now Myanmar)",
            summary = "Pioneered mission work in Burma for 37 continuous years, suffering in agonizing death shackles, but printing the first Burmese Bible.",
            fullStory = "Adoniram Judson was the first American overseas missionary. Arriving in Rangoon, Burma, he spent six silent years learning the language. Accused of espionage, he was cast into the horrific Ava death prison, hung by his feet in iron chains under blistering heat. His devoted wife smuggled his handwritten Bible translation notes inside a pillow. Though he lost his wife and children to tropical fever, he persevered, completing a massive Burmese dictionary and full Bible translation. Today, over 3,000 Baptist churches stand in Myanmar celebrating his labor.",
            coreLegacy = "A testimony of extreme perseverance that transformed a nation's language: 'The prospects are as bright as the promises of God.'",
            isMartyr = false,
            emoji = "📖"
        )
    )
}
