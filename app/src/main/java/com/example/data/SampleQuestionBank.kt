package com.example.data

import com.example.model.AchievementBadge
import com.example.model.Difficulty
import com.example.model.QuizCategory
import com.example.model.QuizPack
import com.example.model.QuizQuestion
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object SampleQuestionBank {

    val categories: List<QuizCategory> = listOf(
        QuizCategory("general_knowledge", "General Knowledge", "World facts, culture, inventions & everyday wonders", "public", 0xFF7386B8, 12),
        QuizCategory("science_tech", "Science & Technology", "Physics, chemistry, space, biology & breakthroughs", "science", 0xFF4B5E8E, 14),
        QuizCategory("history", "History", "Ancient empires, revolutions, leaders & timelines", "history_edu", 0xFFC49228, 10),
        QuizCategory("geography", "Geography", "Capitals, oceans, landmarks & tectonic marvels", "explore", 0xFF3E6B1C, 11),
        QuizCategory("sports", "Sports", "Olympics, athletics, tennis, basketball & records", "sports", 0xFFE77C5B, 9),
        QuizCategory("movies_entertainment", "Movies & Entertainment", "Cinema classics, Oscars, music & pop culture", "movie", 0xFFC75231, 10),
        QuizCategory("cricket", "Cricket", "World Cups, Test legends, IPL & iconic knocks", "sports_cricket", 0xFF346B18, 8),
        QuizCategory("football", "Football", "Champions League, World Cups, clubs & tactics", "sports_soccer", 0xFF4F6D9A, 10),
        QuizCategory("mathematics", "Mathematics", "Number theory, algebra, geometry & quick mental math", "calculate", 0xFF20211E, 10),
        QuizCategory("logical_reasoning", "Logical Reasoning", "Patterns, syllogisms, sequences & deduction", "psychology", 0xFF5D7A64, 9),
        QuizCategory("computers_programming", "Computers & Programming", "Algorithms, Kotlin, systems, networks & AI", "code", 0xFF5A6F9E, 12),
        QuizCategory("riddles_brain_teasers", "Riddles & Brain Teasers", "Lateral thinking puzzles, wordplay & paradoxes", "lightbulb", 0xFFD97736, 8),
        QuizCategory("business_finance", "Business & Finance", "Markets, startups, economics & valuation", "trending_up", 0xFF6B7E32, 9),
        QuizCategory("current_affairs", "Current Affairs", "Global summits, treaties, climate & tech milestones", "newspaper", 0xFFB85642, 8)
    )

    val badges: List<AchievementBadge> = listOf(
        AchievementBadge("first_victory", "First Victory", "Complete your very first quiz in FicKle", "military_tech", 50),
        AchievementBadge("brain_master", "Brain Master", "Reach Level 5 or earn 2,000+ total XP", "psychology", 150),
        AchievementBadge("speed_demon", "Speed Demon", "Finish a 10+ question quiz in under 45 seconds", "bolt", 120),
        AchievementBadge("perfect_score", "Perfect Score", "Score 100% accuracy on any quiz", "verified", 200),
        AchievementBadge("streak_7", "7-Day Streak", "Maintain a 7-day active streak", "local_fire_department", 250),
        AchievementBadge("quiz_champion", "Quiz Champion", "Complete 10 quizzes across any game mode", "emoji_events", 180),
        AchievementBadge("ai_architect", "AI Architect", "Play an AI-generated custom quiz", "auto_awesome", 100),
        AchievementBadge("survival_legend", "Survival Legend", "Answer 8+ questions in a row in Survival Mode", "shield", 220)
    )

    val allQuestions: List<QuizQuestion> = listOf(
        // General Knowledge
        QuizQuestion("gk_1", "Which gas makes up approximately 78% of Earth's atmosphere?", listOf("Nitrogen", "Oxygen", "Carbon Dioxide", "Argon"), 0, "Earth's dry air is ~78.08% nitrogen and ~20.95% oxygen.", "It sits right before oxygen on the periodic table.", "general_knowledge", "Easy"),
        QuizQuestion("gk_2", "Which country gifted the Statue of Liberty to the United States?", listOf("France", "United Kingdom", "Spain", "Netherlands"), 0, "France gifted the copper statue designed by Frédéric Auguste Bartholdi in 1886.", "Think of Paris and Gustave Eiffel.", "general_knowledge", "Easy"),
        QuizQuestion("gk_3", "What is the hardest naturally occurring mineral on the Mohs scale?", listOf("Diamond", "Corundum", "Quartz", "Topaz"), 0, "Diamond ranks 10 on the Mohs scale of mineral hardness.", "Used on industrial cutting tips and engagement rings.", "general_knowledge", "Easy"),
        QuizQuestion("gk_4", "In music notation, how many beats does a dotted half note receive in 4/4 time?", listOf("3 beats", "2 beats", "4 beats", "1.5 beats"), 0, "A dot adds half the note's original value: 2 + 1 = 3 beats.", "A half note is 2 beats plus half of 2.", "general_knowledge", "Medium"),
        QuizQuestion("gk_5", "Which language has the most native speakers worldwide?", listOf("Mandarin Chinese", "Spanish", "English", "Hindi"), 0, "Mandarin Chinese has over 900 million native speakers.", "Spoken across China and Taiwan.", "general_knowledge", "Medium"),
        QuizQuestion("gk_6", "Which museum in Paris houses the Mona Lisa?", listOf("The Louvre", "Musée d'Orsay", "Centre Pompidou", "Musée Rodin"), 0, "Leonardo da Vinci's Mona Lisa has been on permanent display at the Louvre since 1797.", "Famous for its glass pyramid entrance.", "general_knowledge", "Easy"),

        // Science & Technology
        QuizQuestion("st_1", "What is the approximate speed of light in a vacuum?", listOf("300,000 km/s", "150,000 km/s", "30,000 km/s", "1,080,000 km/s"), 0, "Light travels at 299,792,458 meters per second (~300,000 km/s) in vacuum.", "Close to 3 × 10^8 m/s.", "science_tech", "Easy"),
        QuizQuestion("st_2", "Which organelle is primarily responsible for producing ATP in eukaryotic cells?", listOf("Mitochondrion", "Golgi apparatus", "Ribosome", "Lysosome"), 0, "Mitochondria generate most of the cell's supply of adenosine triphosphate (ATP).", "Often called the powerhouse of the cell.", "science_tech", "Easy"),
        QuizQuestion("st_3", "Which planet in our solar system has the most confirmed moons?", listOf("Saturn", "Jupiter", "Uranus", "Neptune"), 0, "Saturn leads with over 140 confirmed moons, surpassing Jupiter.", "Famous for its icy rings.", "science_tech", "Medium"),
        QuizQuestion("st_4", "What particle mediates the electromagnetic force in quantum electrodynamics?", listOf("Photon", "Gluon", "Boson W", "Graviton"), 0, "Photons are massless gauge bosons that mediate electromagnetic interactions.", "A quantum of light.", "science_tech", "Hard"),
        QuizQuestion("st_5", "At standard atmospheric pressure, which element is liquid at room temperature besides mercury?", listOf("Bromine", "Gallium", "Cesium", "Iodine"), 0, "Bromine (Br) is a reddish-brown liquid at 20°C; gallium melts slightly above room temperature (~29.8°C).", "A halogen with atomic number 35.", "science_tech", "Hard"),
        QuizQuestion("st_6", "What is the Chandrasekhar limit (~1.4 solar masses) used to determine?", listOf("Max mass of a stable white dwarf", "Min mass for a black hole event horizon", "Escape velocity of a neutron star", "Fusion threshold of brown dwarfs"), 0, "Above ~1.44 solar masses, electron degeneracy pressure cannot support a white dwarf against collapse.", "Named after Subrahmanyan Chandrasekhar.", "science_tech", "Expert"),

        // History
        QuizQuestion("hi_1", "In which year did the Apollo 11 mission first land humans on the Moon?", listOf("1969", "1965", "1971", "1967"), 0, "Neil Armstrong and Buzz Aldrin landed on the Moon on July 20, 1969.", "Late 1960s space race climax.", "history", "Easy"),
        QuizQuestion("hi_2", "Which ancient civilization built the citadel of Machu Picchu?", listOf("Inca", "Maya", "Aztec", "Olmec"), 0, "Built in the 15th century by the Inca Empire in modern-day Peru.", "High in the Peruvian Andes.", "history", "Easy"),
        QuizQuestion("hi_3", "Who was the first female Prime Minister of a modern nation (1960)?", listOf("Sirimavo Bandaranaike", "Indira Gandhi", "Golda Meir", "Margaret Thatcher"), 0, "Sirimavo Bandaranaike became Prime Minister of Ceylon (Sri Lanka) in July 1960.", "Led Sri Lanka in 1960.", "history", "Hard"),
        QuizQuestion("hi_4", "The Treaty of Westphalia (1648) ended which major European conflict?", listOf("Thirty Years' War", "Seven Years' War", "Hundred Years' War", "War of Spanish Succession"), 0, "The Peace of Westphalia ended the Thirty Years' War and reshaped European sovereignty.", "1618–1648 conflict.", "history", "Medium"),
        QuizQuestion("hi_5", "Which empire was ruled by Mansa Musa in the 14th century?", listOf("Mali Empire", "Songhai Empire", "Ghana Empire", "Axumite Empire"), 0, "Mansa Musa ruled the wealthy Mali Empire in West Africa (c. 1312–1337).", "Centered around Timbuktu and gold trade.", "history", "Medium"),

        // Geography
        QuizQuestion("ge_1", "What is the capital city of Australia?", listOf("Canberra", "Sydney", "Melbourne", "Brisbane"), 0, "Canberra was chosen as a compromise between Sydney and Melbourne in 1908.", "It is NOT Sydney or Melbourne.", "geography", "Easy"),
        QuizQuestion("ge_2", "Which strait separates Europe from Africa at its narrowest point (~14 km)?", listOf("Strait of Gibraltar", "Bosphorus Strait", "Strait of Hormuz", "Strait of Magellan"), 0, "The Strait of Gibraltar connects the Atlantic Ocean to the Mediterranean Sea.", "Between Spain and Morocco.", "geography", "Medium"),
        QuizQuestion("ge_3", "Which river flows through the most countries in the world?", listOf("Danube", "Nile", "Amazon", "Rhine"), 0, "The Danube flows through or borders 10 European countries.", "Passes through Vienna, Budapest, and Belgrade.", "geography", "Hard"),
        QuizQuestion("ge_4", "Mount Kilimanjaro, Africa's highest peak, is located in which country?", listOf("Tanzania", "Kenya", "Ethiopia", "Uganda"), 0, "Kilimanjaro is a dormant volcano in northeastern Tanzania.", "Near the Kenyan border, in northern Tanzania.", "geography", "Easy"),
        QuizQuestion("ge_5", "Which desert is the largest non-polar desert on Earth?", listOf("Sahara", "Gobi", "Arabian", "Kalahari"), 0, "The Sahara covers ~9.2 million square kilometers across North Africa.", "Stretches across North Africa.", "geography", "Easy"),

        // Sports
        QuizQuestion("sp_1", "How many players are on a standard basketball team on the court at once?", listOf("5", "6", "7", "11"), 0, "Each basketball team fields 5 players on the court during play.", "Point guard through center.", "sports", "Easy"),
        QuizQuestion("sp_2", "Which tennis tournament is played on grass courts?", listOf("Wimbledon", "Roland-Garros", "US Open", "Australian Open"), 0, "Wimbledon is the only Grand Slam currently played on natural grass.", "Held in London every summer.", "sports", "Easy"),
        QuizQuestion("sp_3", "Who holds the men's 100m world record of 9.58 seconds?", listOf("Usain Bolt", "Tyson Gay", "Yohan Blake", "Justin Gatlin"), 0, "Usain Bolt set the 9.58s record in Berlin at the 2009 World Championships.", "Jamaican sprint legend.", "sports", "Easy"),
        QuizQuestion("sp_4", "In Olympic boxing, how many minutes is each round in elite men's bouts?", listOf("3 minutes", "2 minutes", "4 minutes", "5 minutes"), 0, "Elite men's Olympic boxing consists of three 3-minute rounds.", "Same duration as pro boxing rounds.", "sports", "Medium"),
        QuizQuestion("sp_5", "Which country won the most gold medals at the 2024 Paris Summer Olympics?", listOf("United States", "China", "Japan", "France"), 0, "The USA and China tied at 40 golds each, with the USA topping total medal count (126).", "Tied at 40 golds, led total medals.", "sports", "Medium"),

        // Movies & Entertainment
        QuizQuestion("mo_1", "Which 2019 South Korean film became the first non-English movie to win the Oscar for Best Picture?", listOf("Parasite", "Minari", "Oldboy", "Train to Busan"), 0, "Bong Joon-ho's Parasite swept 4 Oscars including Best Picture at the 92nd Academy Awards.", "Directed by Bong Joon-ho.", "movies_entertainment", "Easy"),
        QuizQuestion("mo_2", "Who composed the iconic film scores for 'Inception', 'Interstellar', and 'Dune'?", listOf("Hans Zimmer", "John Williams", "Howard Shore", "Ludwig Göransson"), 0, "German composer Hans Zimmer created the scores for all three sci-fi epics.", "Known for powerful brass and organ motifs.", "movies_entertainment", "Easy"),
        QuizQuestion("mo_3", "In 'The Matrix', which color pill does Neo swallow to learn the truth?", listOf("Red pill", "Blue pill", "Green pill", "Silver pill"), 0, "Morpheus offers the red pill to wake up from the simulated reality.", "Opposite of staying asleep in the simulation.", "movies_entertainment", "Easy"),
        QuizQuestion("mo_4", "Which animated studio produced 'Spirited Away'?", listOf("Studio Ghibli", "Toei Animation", "Kyoto Animation", "Madhouse"), 0, "Hayao Miyazaki directed Spirited Away at Studio Ghibli in 2001.", "Co-founded by Hayao Miyazaki.", "movies_entertainment", "Medium"),
        QuizQuestion("mo_5", "Who directed the 1994 classic 'Pulp Fiction'?", listOf("Quentin Tarantino", "Martin Scorsese", "Coen Brothers", "David Fincher"), 0, "Quentin Tarantino wrote and directed Pulp Fiction, winning the Palme d'Or.", "Known for nonlinear storytelling.", "movies_entertainment", "Easy"),

        // Cricket
        QuizQuestion("cr_1", "Who is the only cricketer to score 100 international centuries?", listOf("Sachin Tendulkar", "Virat Kohli", "Ricky Ponting", "Jacques Kallis"), 0, "Sachin Tendulkar scored 51 Test and 49 ODI centuries for India.", "Indian 'Master Blaster'.", "cricket", "Easy"),
        QuizQuestion("cr_2", "Which bowler holds the record for the most Test cricket wickets (800)?", listOf("Muttiah Muralitharan", "Shane Warne", "James Anderson", "Anil Kumble"), 0, "Sri Lankan off-spinner Muttiah Muralitharan retired with exactly 800 Test wickets.", "Sri Lankan spin wizard.", "cricket", "Medium"),
        QuizQuestion("cr_3", "Who hit 6 sixes in an over off Stuart Broad in the 2007 T20 World Cup?", listOf("Yuvraj Singh", "MS Dhoni", "Chris Gayle", "AB de Villiers"), 0, "Yuvraj Singh struck 6 consecutive sixes in Durban on September 19, 2007.", "Reached 50 in just 12 balls in the same match.", "cricket", "Easy"),
        QuizQuestion("cr_4", "Which team won the inaugural ICC T20 World Cup in 2007?", listOf("India", "Pakistan", "Australia", "South Africa"), 0, "MS Dhoni's young Indian squad defeated Pakistan by 5 runs in Johannesburg.", "Final decided by Misbah-ul-Haq's scoop shot.", "cricket", "Medium"),
        QuizQuestion("cr_5", "What is the maximum number of overs a single bowler can bowl in a 50-over ODI match?", listOf("10 overs", "8 overs", "12 overs", "15 overs"), 0, "Each bowler is limited to one-fifth (10 overs) of a 50-over innings.", "20% of 50 overs.", "cricket", "Easy"),

        // Football
        QuizQuestion("fb_1", "Which club has won the most UEFA Champions League titles?", listOf("Real Madrid", "AC Milan", "Bayern Munich", "Liverpool"), 0, "Real Madrid holds the all-time record with 15 European Cup / Champions League trophies.", "Los Blancos from Madrid.", "football", "Easy"),
        QuizQuestion("fb_2", "Which country won the 2022 FIFA World Cup in Qatar?", listOf("Argentina", "France", "Croatia", "Brazil"), 0, "Argentina defeated France on penalties after a thrilling 3–3 final.", "Captained by Lionel Messi.", "football", "Easy"),
        QuizQuestion("fb_3", "Who scored the fastest hat-trick in Premier League history (2 min 56 sec)?", listOf("Sadio Mané", "Robbie Fowler", "Erling Haaland", "Sergio Agüero"), 0, "Sadio Mané scored 3 goals in 176 seconds for Southampton vs Aston Villa in 2015.", "Happened while playing for Southampton.", "football", "Hard"),
        QuizQuestion("fb_4", "Which player has won the most Ballon d'Or awards?", listOf("Lionel Messi", "Cristiano Ronaldo", "Michel Platini", "Johan Cruyff"), 0, "Lionel Messi has won a record 8 Ballon d'Or trophies.", "Argentine forward.", "football", "Easy"),
        QuizQuestion("fb_5", "In football tactics, what does 'Gegenpressing' emphasize?", listOf("Immediate high counter-pressing after losing possession", "Parking two banks of four deep in the box", "Playing strictly long balls to a target striker", "Swapping wingers every 10 minutes"), 0, "Popularized by Ralf Rangnick and Jürgen Klopp, gegenpressing wins the ball back within seconds of losing it.", "German term meaning 'counter-pressing'.", "football", "Medium"),

        // Mathematics
        QuizQuestion("ma_1", "What is the value of 15% of 240?", listOf("36", "32", "38", "42"), 0, "10% of 240 is 24, and 5% is 12; 24 + 12 = 36.", "Break 15% into 10% + 5%.", "mathematics", "Easy"),
        QuizQuestion("ma_2", "What is the only even prime number?", listOf("2", "0", "4", "6"), 0, "2 is divisible only by 1 and itself; every larger even number is divisible by 2.", "Smallest prime number.", "mathematics", "Easy"),
        QuizQuestion("ma_3", "What is the sum of the interior angles of a regular hexagon?", listOf("720°", "540°", "600°", "900°"), 0, "Formula (n - 2) × 180° gives (6 - 2) × 180° = 720°.", "A hexagon has 6 sides.", "mathematics", "Medium"),
        QuizQuestion("ma_4", "If log₂(x) = 5, what is x?", listOf("32", "10", "25", "64"), 0, "log₂(x) = 5 means 2^5 = 32.", "Raise 2 to the 5th power.", "mathematics", "Medium"),
        QuizQuestion("ma_5", "What is the derivative of f(x) = 3x³ - 4x + 7?", listOf("9x² - 4", "3x² - 4", "9x² + 7", "6x² - 4"), 0, "Using the power rule, d/dx(3x³) = 9x², d/dx(-4x) = -4, and d/dx(7) = 0.", "Multiply exponent by coefficient and subtract 1.", "mathematics", "Hard"),

        // Logical Reasoning
        QuizQuestion("lr_1", "Find the next number in the sequence: 2, 6, 12, 20, 30, ?", listOf("42", "40", "44", "38"), 0, "Differences increase by 2 each step: +4, +6, +8, +10, so +12 gives 42.", "Look at the differences between consecutive numbers.", "logical_reasoning", "Easy"),
        QuizQuestion("lr_2", "All Bloops are Razzies. All Razzies are Lazzies. Therefore:", listOf("All Bloops are Lazzies", "All Lazzies are Bloops", "No Bloops are Lazzies", "Some Razzies are not Lazzies"), 0, "By transitive syllogism: A ⊂ B and B ⊂ C implies A ⊂ C.", "Classic A -> B -> C syllogism.", "logical_reasoning", "Easy"),
        QuizQuestion("lr_3", "If 'CLOUD' is coded as 'DMPVE', how is 'BRAIN' coded?", listOf("CSBJO", "CSBJM", "ARZHM", "CTBJO"), 0, "Each letter shifts forward by +1 in the alphabet: B->C, R->S, A->B, I->J, N->O.", "Check the letter shift between C and D.", "logical_reasoning", "Medium"),
        QuizQuestion("lr_4", "A clock shows 3:15. What is the acute angle between the hour and minute hands?", listOf("7.5°", "0°", "15°", "22.5°"), 0, "At 3:15, the minute hand is at 90°, while the hour hand moved 15/60 of 30° = 7.5° past 3 (97.5°). Difference = 7.5°.", "The hour hand moves 0.5° every minute.", "logical_reasoning", "Hard"),
        QuizQuestion("lr_5", "Five runners finish a race. Maya beat Liam, Liam beat Noah, Zara beat Maya, and Eli finished behind Noah. Who won?", listOf("Zara", "Maya", "Liam", "Noah"), 0, "Order from first to last: Zara > Maya > Liam > Noah > Eli.", "Chain the inequalities.", "logical_reasoning", "Medium"),

        // Computers & Programming
        QuizQuestion("cp_1", "What is the average time complexity of looking up a key in a well-distributed HashMap?", listOf("O(1)", "O(log n)", "O(n)", "O(n log n)"), 0, "Hash tables compute bucket indices directly in constant average time O(1).", "Constant time.", "computers_programming", "Easy"),
        QuizQuestion("cp_2", "In Kotlin, which keyword marks a function that can pause and resume without blocking a thread?", listOf("suspend", "async", "yield", "defer"), 0, "Kotlin Coroutines use the `suspend` modifier for non-blocking suspension points.", "Core keyword in Kotlin Coroutines.", "computers_programming", "Easy"),
        QuizQuestion("cp_3", "Which HTTP status code indicates 'Too Many Requests' (rate limiting)?", listOf("429", "403", "502", "409"), 0, "HTTP 429 Too Many Requests signals the client has exceeded rate limits.", "In the 4xx client error range.", "computers_programming", "Medium"),
        QuizQuestion("cp_4", "Which data structure operates strictly in LIFO (Last-In, First-Out) order?", listOf("Stack", "Queue", "Min-Heap", "Trie"), 0, "A Stack pushes and pops elements from the top, making the last item added the first removed.", "Think of a stack of plates.", "computers_programming", "Easy"),
        QuizQuestion("cp_5", "In Jetpack Compose, what API survives configuration changes like screen rotation across a composable lifecycle?", listOf("rememberSaveable", "remember", "derivedStateOf", "SideEffect"), 0, "`rememberSaveable` stores state in the saved instance state Bundle across recreations.", "Extends `remember` with Bundle persistence.", "computers_programming", "Medium"),

        // Riddles & Brain Teasers
        QuizQuestion("rb_1", "I speak without a mouth and hear without ears. I have no body, but I come alive with wind. What am I?", listOf("An echo", "A shadow", "A cloud", "A whisper"), 0, "An echo repeats sound waves off surfaces without a physical body.", "Shout into a canyon.", "riddles_brain_teasers", "Easy"),
        QuizQuestion("rb_2", "The more of them you take, the more you leave behind. What are they?", listOf("Footsteps", "Memories", "Photos", "Breaths"), 0, "Every step you take leaves a footprint behind you.", "Walking on sand.", "riddles_brain_teasers", "Easy"),
        QuizQuestion("rb_3", "What has keys that open no locks, space but no room, and allows you to enter without going inside?", listOf("A keyboard", "A piano", "A map", "A calendar"), 0, "A computer keyboard has keys, a space bar, and an Enter key.", "Used by programmers every day.", "riddles_brain_teasers", "Easy"),
        QuizQuestion("rb_4", "A farmer has 17 sheep and all but 9 run away. How many sheep are left?", listOf("9", "8", "17", "0"), 0, "'All but 9' means 9 sheep stayed behind.", "Read 'all but 9' carefully.", "riddles_brain_teasers", "Medium"),
        QuizQuestion("rb_5", "What 5-letter English word becomes shorter when you add two letters to it?", listOf("Short", "Small", "Brief", "Little"), 0, "Adding '-er' to 'short' literally spells 'shorter'.", "It's a wordplay pun!", "riddles_brain_teasers", "Medium"),

        // Business & Finance
        QuizQuestion("bf_1", "What does EBITDA stand for in corporate finance?", listOf("Earnings Before Interest, Taxes, Depreciation, and Amortization", "Equity Balance In Total Debt Assets", "Estimated Business Income After Tax Deductions", "Earnings Beyond Initial Trade and Dividend Assets"), 0, "EBITDA measures core operating profitability before financing, tax, and non-cash accounting charges.", "Common metric for company valuation.", "business_finance", "Medium"),
        QuizQuestion("bf_2", "If a company's P/E (Price-to-Earnings) ratio is 25 and EPS is $4, what is the share price?", listOf("$100", "$6.25", "$29", "$200"), 0, "Share Price = P/E × EPS = 25 × $4 = $100.", "Multiply P/E by Earnings Per Share.", "business_finance", "Easy"),
        QuizQuestion("bf_3", "What term describes a prolonged 20%+ decline in stock market prices from recent highs?", listOf("Bear market", "Bull market", "Stagflation", "Yield inversion"), 0, "A bear market is typically defined as a 20% or greater drop from a recent peak.", "Opposite of a bull market.", "business_finance", "Easy"),
        QuizQuestion("bf_4", "Which metric measures the revenue a SaaS business expects from a customer over their entire relationship?", listOf("LTV (Lifetime Value)", "CAC (Customer Acquisition Cost)", "MRR (Monthly Recurring Revenue)", "ARR (Annual Run Rate)"), 0, "Customer Lifetime Value (LTV) estimates total gross profit or revenue per customer.", "Often compared against CAC (LTV:CAC).", "business_finance", "Medium"),
        QuizQuestion("bf_5", "In macroeconomics, what happens when a central bank raises interest rates?", listOf("Borrowing becomes costlier, cooling inflation", "Money supply rapidly expands", "Bond yields fall to zero immediately", "Consumer credit becomes cheaper"), 0, "Higher policy rates increase borrowing costs, slowing spending and inflationary pressure.", "Monetary tightening tool.", "business_finance", "Medium"),

        // Current Affairs
        QuizQuestion("ca_1", "Which international accord aims to limit global warming well below 2°C above pre-industrial levels?", listOf("The Paris Agreement", "The Kyoto Protocol", "The Basel III Accord", "The Schengen Agreement"), 0, "Adopted in 2015 by nearly 200 nations, the Paris Agreement targets 1.5°C–2°C warming limits.", "Signed in France in 2015.", "current_affairs", "Easy"),
        QuizQuestion("ca_2", "Which space telescope launched in December 2021 observes the early universe in infrared light?", listOf("James Webb Space Telescope", "Hubble Space Telescope", "Chandra Observatory", "Kepler Telescope"), 0, "JWST orbits the Sun-Earth L2 point with a 6.5-meter gold-coated segmented mirror.", "Named after a former NASA administrator.", "current_affairs", "Easy"),
        QuizQuestion("ca_3", "Which European city hosted the 2024 Summer Olympic and Paralympic Games?", listOf("Paris", "Madrid", "Rome", "London"), 0, "Paris hosted the Summer Olympics in July–August 2024, 100 years after its 1924 Games.", "City on the Seine.", "current_affairs", "Easy"),
        QuizQuestion("ca_4", "What does 'COP' stand for in the UN's annual climate summits (e.g., COP29, COP30)?", listOf("Conference of the Parties", "Coalition on Planet", "Council of Policy", "Climate Operations Pact"), 0, "COP stands for Conference of the Parties to the UN Framework Convention on Climate Change.", "Annual UNFCCC gathering.", "current_affairs", "Medium"),
        QuizQuestion("ca_5", "Which BRICS expansion in 2024 added Egypt, Ethiopia, Iran, and the UAE?", listOf("BRICS+", "G20 Plus", "ASEAN", "Mercosur"), 0, "The BRICS grouping expanded in January 2024 to include new Middle Eastern and African members.", "Originally Brazil, Russia, India, China, South Africa.", "current_affairs", "Hard")
    )

    val featuredQuizzes: List<QuizPack> by lazy {
        listOf(
            QuizPack(
                id = "feat_brain_blitz",
                title = "Ultimate Brain Blitz",
                subtitle = "A fast-paced mix of science, logic, and world trivia",
                categoryId = "general_knowledge",
                difficulty = Difficulty.Medium,
                questionCount = 10,
                isFeatured = true,
                questions = buildQuestionsForCategory("general_knowledge", 10)
            ),
            QuizPack(
                id = "feat_cosmic_tech",
                title = "Cosmic Science & AI",
                subtitle = "Explore physics, biology, and modern computing",
                categoryId = "science_tech",
                difficulty = Difficulty.Hard,
                questionCount = 10,
                isFeatured = true,
                questions = buildQuestionsForCategory("science_tech", 10)
            ),
            QuizPack(
                id = "feat_world_cup",
                title = "Stadium Legends",
                subtitle = "Football & Cricket iconic records and finals",
                categoryId = "football",
                difficulty = Difficulty.Medium,
                questionCount = 10,
                isFeatured = true,
                isTrending = true,
                questions = (allQuestions.filter { it.categoryId == "football" || it.categoryId == "cricket" }).shuffled().take(10)
            )
        )
    }

    val trendingQuizzes: List<QuizPack> by lazy {
        listOf(
            QuizPack(
                id = "trend_kotlin_dev",
                title = "Code & Algorithms",
                subtitle = "Test your CS fundamentals and Kotlin instincts",
                categoryId = "computers_programming",
                difficulty = Difficulty.Medium,
                questionCount = 5,
                isTrending = true,
                questions = buildQuestionsForCategory("computers_programming", 5)
            ),
            QuizPack(
                id = "trend_mind_benders",
                title = "Mind-Bending Riddles",
                subtitle = "Lateral thinking puzzles that trick fast readers",
                categoryId = "riddles_brain_teasers",
                difficulty = Difficulty.Medium,
                questionCount = 5,
                isTrending = true,
                questions = buildQuestionsForCategory("riddles_brain_teasers", 5)
            ),
            QuizPack(
                id = "trend_wall_street",
                title = "Markets & Startups",
                subtitle = "Valuation, macroeconomics & SaaS metrics",
                categoryId = "business_finance",
                difficulty = Difficulty.Hard,
                questionCount = 5,
                isTrending = true,
                questions = buildQuestionsForCategory("business_finance", 5)
            )
        )
    }

    fun todayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun buildDailyChallengeQuestions(count: Int = 10): List<QuizQuestion> {
        val seed = todayDateKey().hashCode().toLong()
        return allQuestions.shuffled(kotlin.random.Random(seed)).take(count)
    }

    fun buildQuestionsForCategory(
        categoryId: String,
        count: Int,
        difficulty: Difficulty? = null,
        extraCustomQuestions: List<QuizQuestion> = emptyList()
    ): List<QuizQuestion> {
        val pool = (allQuestions + extraCustomQuestions).distinctBy { it.prompt }
        val byCategory = if (categoryId == "all") pool else pool.filter { it.categoryId == categoryId }
        val byDiff = if (difficulty != null) {
            val exact = byCategory.filter { it.difficulty.equals(difficulty.label, ignoreCase = true) }
            val rest = byCategory.filterNot { it.difficulty.equals(difficulty.label, ignoreCase = true) }
            exact.shuffled() + rest.shuffled()
        } else {
            byCategory.shuffled()
        }
        val padded = if (byDiff.size >= count) {
            byDiff.take(count)
        } else {
            val remaining = (pool - byDiff.toSet()).shuffled()
            (byDiff + remaining).take(count)
        }
        return padded
    }

    fun buildQuickPlayQuestions(count: Int = 10, extraCustomQuestions: List<QuizQuestion> = emptyList()): List<QuizQuestion> {
        return (allQuestions + extraCustomQuestions).distinctBy { it.prompt }.shuffled().take(count)
    }
}
