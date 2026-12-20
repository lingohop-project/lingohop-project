package com.example.data

object EnglishCourseData {
    val course: CourseData by lazy {
        CourseData(
        languageCode = "en",
        languageName = "English",
        badgeLabel = "EN",
        flagEmoji = "\uD83C\uDDFA\uD83C\uDDF8",
        uiStrings = CourseUiStrings(
            openingTitle = "English Study Hub",
            openingSubtitle = "Structured CEFR units (A1–C2), challenging drills, flashcards, and voice practice.",
            openingStartButton = "OPEN CURRICULUM",
            homeGreeting = "English Curriculum",
            unitsSectionTitle = "Course Units",
            stageGridTitleSuffix = "Stages",
            flashcardsButtonLabel = "Flashcards",
            matchPracticeButtonLabel = "Word Match",
            stageLabelPrefix = "Stage",
            lockedLabel = "Complete the previous stage to unlock",
            checkAnswerLabel = "CHECK ANSWER",
            nextExerciseLabel = "NEXT QUESTION",
            finishLessonLabel = "COMPLETE STAGE",
            correctBannerTitle = "Great work!",
            incorrectBannerTitle = "Review solution:",
            listeningNormalLabel = "Listen",
            listeningSlowLabel = "0.7x Slow",
            typeAnswerPlaceholder = "Type your answer...",
            wordBankTapHint = "Tap word tiles below to assemble the sentence",
            tapMatchHint = "Tap an English phrase, then tap its matching meaning",
            lessonCompleteTitle = "Good Job!",
            lessonCompleteSubtitle = "Stage cleared — your skills and rewards are growing!",
            lessonEffortTitle = "Good Job Trying!",
            lessonEffortSubtitle = "You get 5 hearts a day (2 mistakes = 1 heart). Refill hearts and jump right back in!",
            xpEarnedLabel = "XP",
            coinsEarnedLabel = "COINS",
            accuracyLabel = "ACCURACY",
            backToStagesLabel = "BACK TO STAGES",
            refillAndRetryLabel = "REFILL HEARTS & RETRY",
            refillHeartsLabel = "Refill Hearts"
        ),
        units = (listOf(
            // UNIT 1: A1 FOUNDATIONS & TRICKY ESSENTIALS
            UnitData(
                id = "unit_basics",
                order = 1,
                title = "Unit 1: Foundations & Tricky Basics",
                levelLabel = "Level A1",
                subtitle = "Articles (a/an/the), prepositions, register & subject-verb traps",
                accent = UnitAccent.ROYAL_BLUE,
                flashcards = listOf(
                    FlashcardItem(
                        id = "fc_b1",
                        term = "An honest answer",
                        partOfSpeech = "Article Rule",
                        meaning = "Use 'an' before silent-H vowel sounds like 'honest' and 'hour'.",
                        exampleSentence = "Thank you for giving me an honest answer."
                    ),
                    FlashcardItem(
                        id = "fc_b2",
                        term = "On Monday / At noon",
                        partOfSpeech = "Prepositions",
                        meaning = "Use 'on' for specific days, 'at' for exact times, and 'in' for months/years.",
                        exampleSentence = "Our seminar begins at 9:30 on Monday."
                    ),
                    FlashcardItem(
                        id = "fc_b3",
                        term = "Does she have...?",
                        partOfSpeech = "Question Form",
                        meaning = "Never say 'Does she has'; 'does' already carries third-person agreement.",
                        exampleSentence = "Does she have enough time before the train?"
                    ),
                    FlashcardItem(
                        id = "fc_b4",
                        term = "There are / There is",
                        partOfSpeech = "Agreement",
                        meaning = "Match 'is' or 'are' with the real noun that follows (plural vs singular).",
                        exampleSentence = "There are several umbrellas by the front door."
                    ),
                    FlashcardItem(
                        id = "fc_b5",
                        term = "Seldom / Hardly ever",
                        partOfSpeech = "Adverbs of Frequency",
                        meaning = "Frequency adverbs come before regular verbs, but after 'to be'.",
                        exampleSentence = "He rarely drinks coffee after dinner."
                    )
                ),
                lessons = listOf(
                    LessonData(
                        id = "en_basics_1",
                        unitId = "unit_basics",
                        order = 1,
                        title = "Register & Articles",
                        description = "Catch silent-letter article traps & formal greetings",
                        xpReward = 25,
                        coinReward = 20,
                        icon = LessonIcon.HAND_WAVE,
                        exercises = listOf(
                            MultipleChoiceExercise(
                                id = "b1_e1",
                                prompt = "Choose the only sentence using 'a' or 'an' accurately:",
                                highlightedWord = "Sound vs Spelling",
                                audioText = "He waited an hour before entering the university hall.",
                                options = listOf(
                                    "He waited an hour before entering the university hall.",
                                    "He waited a hour before entering a university hall.",
                                    "He waited an hour before entering an university hall.",
                                    "He waited a honest friend at the gate."
                                ),
                                correctIndex = 0,
                                explanation = "'Hour' starts with a silent 'h' (vowel sound -> 'an'), while 'university' starts with a /y/ consonant sound ('a')."
                            ),
                            TapMatchExercise(
                                id = "b1_match",
                                prompt = "Match each preposition phrase with its exact time rule:",
                                pairs = listOf(
                                    TapMatchPair("m1", "At midnight", "Exact point of time"),
                                    TapMatchPair("m2", "On Friday evening", "Specific day or date"),
                                    TapMatchPair("m3", "In November", "Month, season, or year"),
                                    TapMatchPair("m4", "At the weekend", "Fixed weekend expression")
                                ),
                                explanation = "Mixing up in/on/at is one of the commonest A1 traps—anchor on exact point (at), day (on), longer span (in)."
                            ),
                            WordBankExercise(
                                id = "b1_e2",
                                prompt = "Assemble the polite introduction with correct word order:",
                                sourcePrompt = "Ask politely how the guest's journey was this morning",
                                wordBank = listOf("your", "morning?", "How", "this", "journey", "was", "were", "did"),
                                correctSequence = listOf("How", "was", "your", "journey", "this", "morning?"),
                                audioText = "How was your journey this morning?",
                                explanation = "'Journey' is singular, so pair 'How' with singular past 'was' ('How was your journey...?')."
                            ),
                            FillInBlankExercise(
                                id = "b1_e3",
                                prompt = "Fill in the missing preposition for an exact clock time:",
                                sentenceBefore = "The morning briefing begins precisely ",
                                sentenceAfter = " 8:15 a.m.",
                                acceptedAnswers = listOf("at"),
                                hint = "2-letter preposition for exact hours",
                                audioText = "The morning briefing begins precisely at 8:15 a.m.",
                                explanation = "Exact clock times always require 'at'."
                            ),
                            ListeningExercise(
                                id = "b1_e4",
                                prompt = "Listen closely for minimal-pair sounds and pick what you hear:",
                                audioText = "We leave near the old bridge, not live near it.",
                                mode = ListeningMode.CHOICE,
                                options = listOf(
                                    "We leave near the old bridge, not live near it.",
                                    "We live near the old bridge, not leave near it.",
                                    "We left near the cold ridge, not live on it.",
                                    "We lead near the old bridge, not lean near it."
                                ),
                                correctAnswer = "We leave near the old bridge, not live near it.",
                                explanation = "Listen to the long /iː/ vowel in 'leave' vs the short /ɪ/ vowel in 'live'."
                            )
                        )
                    ),
                    LessonData(
                        id = "en_basics_2",
                        unitId = "unit_basics",
                        order = 2,
                        title = "Agreement & Questions",
                        description = "Master tricky pronouns, plurals & question inversion",
                        xpReward = 25,
                        coinReward = 20,
                        icon = LessonIcon.PEOPLE,
                        exercises = listOf(
                            MultipleChoiceExercise(
                                id = "b2_e1",
                                prompt = "Pick the sentence with flawless subject-verb agreement:",
                                highlightedWord = "Agreement Trap",
                                audioText = "Everyone in the two classrooms is ready for the quiz.",
                                options = listOf(
                                    "Everyone in the two classrooms is ready for the quiz.",
                                    "Everyone in the two classrooms are ready for the quiz.",
                                    "Each of the students have their own notebook.",
                                    "Neither of the answers sound completely accurate."
                                ),
                                correctIndex = 0,
                                explanation = "Indefinite pronouns like 'everyone', 'each', and 'neither' take a singular verb ('is', 'has', 'sounds')."
                            ),
                            FillInBlankExercise(
                                id = "b2_e2",
                                prompt = "Complete the wh-question without adding a redundant auxiliary error:",
                                sentenceBefore = "Where ",
                                sentenceAfter = " your older sister study architecture?",
                                acceptedAnswers = listOf("does"),
                                hint = "Present simple auxiliary for singular third person",
                                audioText = "Where does your older sister study architecture?",
                                explanation = "'Your older sister' is singular (she), so present simple questions require 'does'."
                            ),
                            WordBankExercise(
                                id = "b2_e3",
                                prompt = "Place the frequency adverb in its exact natural position:",
                                sourcePrompt = "Say that David rarely arrives late for practice",
                                wordBank = listOf("rarely", "for", "arrives", "David", "late", "practice.", "is"),
                                correctSequence = listOf("David", "rarely", "arrives", "late", "for", "practice."),
                                audioText = "David rarely arrives late for practice.",
                                explanation = "Frequency adverbs like 'rarely' sit directly before action verbs ('rarely arrives')."
                            ),
                            ListeningExercise(
                                id = "b2_e4",
                                prompt = "Type the exact sentence you hear (watch punctuation/spelling):",
                                audioText = "Neither of my cousins lives in Ankara",
                                mode = ListeningMode.TYPE_WHAT_YOU_HEAR,
                                correctAnswer = "Neither of my cousins lives in Ankara",
                                hint = "7 words; remember singular verb 'lives'!",
                                explanation = "'Neither of + plural noun' takes a singular verb ('lives') in careful English."
                            )
                        )
                    ),
                    LessonData(
                        id = "en_basics_3",
                        unitId = "unit_basics",
                        order = 3,
                        title = "Countables & Negatives",
                        description = "Distinguish much/many/few/little and double negatives",
                        xpReward = 30,
                        coinReward = 25,
                        icon = LessonIcon.CHAT,
                        exercises = listOf(
                            MultipleChoiceExercise(
                                id = "b3_e1",
                                prompt = "Which sentence is grammatically sound with an uncountable noun?",
                                highlightedWord = "Uncountables",
                                audioText = "She gave me very useful advice about the interview.",
                                options = listOf(
                                    "She gave me very useful advice about the interview.",
                                    "She gave me many useful advices about the interview.",
                                    "She gave me a useful advice about the interview.",
                                    "She didn't gave me any advice about the interview."
                                ),
                                correctIndex = 0,
                                explanation = "'Advice', 'information', and 'luggage' are uncountable in English—never pluralized or paired with 'a'."
                            ),
                            WordBankExercise(
                                id = "b3_e2",
                                prompt = "Form a polite negative request without double negatives:",
                                sourcePrompt = "Say there isn't any sugar left in the jar",
                                wordBank = listOf("any", "There", "left", "in", "isn't", "sugar", "the", "jar.", "no"),
                                correctSequence = listOf("There", "isn't", "any", "sugar", "left", "in", "the", "jar."),
                                audioText = "There isn't any sugar left in the jar.",
                                explanation = "Avoid double negatives: pair 'isn't' with 'any', never 'no'."
                            ),
                            FillInBlankExercise(
                                id = "b3_e3",
                                prompt = "Choose between 'few' and 'little' for uncountable time:",
                                sentenceBefore = "We have very ",
                                sentenceAfter = " time left before the gate closes.",
                                acceptedAnswers = listOf("little"),
                                hint = "Used for uncountable nouns (meaning 'not enough')",
                                audioText = "We have very little time left before the gate closes.",
                                explanation = "Use 'little' with uncountable nouns ('time', 'water') and 'few' with plural countables."
                            ),
                            ListeningExercise(
                                id = "b3_e4",
                                prompt = "Listen and pick the sentence matching exact quantity & tense:",
                                audioText = "Hardly anyone noticed the mistake in the brochure.",
                                mode = ListeningMode.CHOICE,
                                options = listOf(
                                    "Hardly anyone noticed the mistake in the brochure.",
                                    "Hardly someone didn't notice the mistake in the brochure.",
                                    "Nearly everyone corrected the mistake on the brochure.",
                                    "Hardly anyone notices the mistake at the station."
                                ),
                                correctAnswer = "Hardly anyone noticed the mistake in the brochure.",
                                explanation = "'Hardly' is already negative, so pair it with 'anyone' and a positive verb."
                            )
                        )
                    )
                )
            ),

            // UNIT 2: A2 REAL-LIFE FLUENCY & PAST/FUTURE
            UnitData(
                id = "unit_everyday",
                order = 2,
                title = "Unit 2: Real-Life Fluency",
                levelLabel = "Level A2",
                subtitle = "Irregular past verbs, indirect questions, comparatives & requests",
                accent = UnitAccent.INDIGO,
                flashcards = listOf(
                    FlashcardItem(
                        id = "fc_e1",
                        term = "Could you tell me where...?",
                        partOfSpeech = "Indirect Question",
                        meaning = "After 'Could you tell me', use normal statement order—not inverted question order.",
                        exampleSentence = "Could you tell me where the nearest pharmacy is?"
                    ),
                    FlashcardItem(
                        id = "fc_e2",
                        term = "Caught / Taught / Bought",
                        partOfSpeech = "Irregular Past",
                        meaning = "Watch spelling & pronunciation of irregular past tense verbs.",
                        exampleSentence = "She taught physics before she caught the evening flight."
                    ),
                    FlashcardItem(
                        id = "fc_e3",
                        term = "Far more reliable",
                        partOfSpeech = "Comparative Modifier",
                        meaning = "Amplify comparatives with 'much', 'far', or 'a lot'—never 'very more'.",
                        exampleSentence = "The night train is far more reliable than the bus."
                    ),
                    FlashcardItem(
                        id = "fc_e4",
                        term = "Used to + Verb",
                        partOfSpeech = "Past Habit",
                        meaning = "Describes repeated habits or states in the past that no longer happen.",
                        exampleSentence = "I used to commute by bicycle every summer."
                    ),
                    FlashcardItem(
                        id = "fc_e5",
                        term = "Look forward to + -ing",
                        partOfSpeech = "Prepositional Verb",
                        meaning = "Here 'to' is a preposition, so the verb that follows takes -ing.",
                        exampleSentence = "We look forward to welcoming you next week."
                    )
                ),
                lessons = listOf(
                    LessonData(
                        id = "en_everyday_1",
                        unitId = "unit_everyday",
                        order = 1,
                        title = "Indirect Questions",
                        description = "Master embedded question word order & polite modals",
                        xpReward = 30,
                        coinReward = 25,
                        icon = LessonIcon.STAR,
                        exercises = listOf(
                            MultipleChoiceExercise(
                                id = "e1_e1",
                                prompt = "Which indirect question has the right word order?",
                                highlightedWord = "Word Order Trap",
                                audioText = "Do you happen to know when the museum closes?",
                                options = listOf(
                                    "Do you happen to know when the museum closes?",
                                    "Do you happen to know when does the museum close?",
                                    "Do you happen to know when closes the museum?",
                                    "Do you happen knowing when does the museum close?"
                                ),
                                correctIndex = 0,
                                explanation = "Inside an indirect question ('Do you know when...'), never invert or use 'does'—keep subject + verb."
                            ),
                            TapMatchExercise(
                                id = "e1_match",
                                prompt = "Match each polite A2 structure to its exact grammatical rule:",
                                pairs = listOf(
                                    TapMatchPair("em1", "Would you mind opening...", "Takes gerund (-ing)"),
                                    TapMatchPair("em2", "Could you possibly lend...", "Takes bare infinitive"),
                                    TapMatchPair("em3", "Look forward to hearing...", "'to' + gerund (-ing)"),
                                    TapMatchPair("em4", "Used to live there", "Past state no longer true")
                                ),
                                explanation = "Remember: 'Would you mind + V-ing' and 'look forward to + V-ing' are high-frequency traps!"
                            ),
                            WordBankExercise(
                                id = "e1_e2",
                                prompt = "Build an embedded polite question without inverting:",
                                sourcePrompt = "Politely ask where the boarding gate is",
                                wordBank = listOf("the", "where", "tell", "me", "Could", "you", "boarding", "gate", "is?"),
                                correctSequence = listOf("Could", "you", "tell", "me", "where", "the", "boarding", "gate", "is?"),
                                audioText = "Could you tell me where the boarding gate is?",
                                explanation = "'is?' stays at the end after 'the boarding gate' in indirect questions."
                            ),
                            FillInBlankExercise(
                                id = "e1_e3",
                                prompt = "Complete the polite request using the required verb form:",
                                sentenceBefore = "Would you mind ",
                                sentenceAfter = " down the volume just a little?",
                                acceptedAnswers = listOf("turning"),
                                hint = "'-ing' form of 'turn'",
                                audioText = "Would you mind turning down the volume just a little?",
                                explanation = "Always follow 'Would you mind...' with a gerund (-ing)."
                            ),
                            ListeningExercise(
                                id = "e1_e4",
                                prompt = "Type the embedded question you hear:",
                                audioText = "I wonder why he didn't reply earlier",
                                mode = ListeningMode.TYPE_WHAT_YOU_HEAR,
                                correctAnswer = "I wonder why he didn't reply earlier",
                                hint = "7 words starting with 'I wonder why...'",
                                explanation = "'I wonder why + subject + verb' follows indirect question order."
                            )
                        )
                    ),
                    LessonData(
                        id = "en_everyday_2",
                        unitId = "unit_everyday",
                        order = 2,
                        title = "Irregular Past & Habits",
                        description = "Nail tricky irregulars (bring/teach/lose) & 'used to'",
                        xpReward = 30,
                        coinReward = 25,
                        icon = LessonIcon.COFFEE,
                        exercises = listOf(
                            MultipleChoiceExercise(
                                id = "e2_e1",
                                prompt = "Select the sentence with the correct past irregular & negative:",
                                highlightedWord = "Irregular Verbs",
                                audioText = "She brought her laptop, yet she didn't bring the charger.",
                                options = listOf(
                                    "She brought her laptop, yet she didn't bring the charger.",
                                    "She brang her laptop, yet she didn't brought the charger.",
                                    "She bought her laptop, yet she didn't brought the charger.",
                                    "She brought her laptop, yet she doesn't brought the charger."
                                ),
                                correctIndex = 0,
                                explanation = "Past of 'bring' is 'brought' (not 'brang'), and after 'didn't' always return to the base verb ('bring')."
                            ),
                            WordBankExercise(
                                id = "e2_e2",
                                prompt = "Express a past habit in negative form:",
                                sourcePrompt = "Say he didn't use to enjoy spicy food",
                                wordBank = listOf("use", "spicy", "didn't", "to", "He", "enjoy", "food.", "used"),
                                correctSequence = listOf("He", "didn't", "use", "to", "enjoy", "spicy", "food."),
                                audioText = "He didn't use to enjoy spicy food.",
                                explanation = "In questions and negatives with 'did/didn't', drop the -d: 'didn't use to'!"
                            ),
                            FillInBlankExercise(
                                id = "e2_e3",
                                prompt = "Write the irregular past simple of 'catch':",
                                sentenceBefore = "Luckily, we ",
                                sentenceAfter = " the last ferry back to the island.",
                                acceptedAnswers = listOf("caught"),
                                hint = "Rhymes with 'taught' (6 letters)",
                                audioText = "Luckily, we caught the last ferry back to the island.",
                                explanation = "Catch -> caught -> caught."
                            ),
                            ListeningExercise(
                                id = "e2_e4",
                                prompt = "Listen carefully and pick the exact past sentence:",
                                audioText = "He chose the quieter seat beside the window.",
                                mode = ListeningMode.CHOICE,
                                options = listOf(
                                    "He chose the quieter seat beside the window.",
                                    "He chooses the quietest seat behind the window.",
                                    "He lost the quieter sheet inside the window.",
                                    "He chose the quicker street beyond the meadow."
                                ),
                                correctAnswer = "He chose the quieter seat beside the window.",
                                explanation = "Past simple of 'choose' is 'chose' (/tʃoʊz/), while present is 'choose' (/tʃuːz/)."
                            )
                        )
                    ),
                    LessonData(
                        id = "en_everyday_3",
                        unitId = "unit_everyday",
                        order = 3,
                        title = "Comparatives & Travel",
                        description = "Use modifiers (far/much), 'as...as' & travel prepositions",
                        xpReward = 35,
                        coinReward = 30,
                        icon = LessonIcon.CLOCK,
                        exercises = listOf(
                            MultipleChoiceExercise(
                                id = "e3_e1",
                                prompt = "Which comparative sentence uses an accurate intensifier?",
                                highlightedWord = "Comparison Trap",
                                audioText = "This route is far less crowded than the coastal highway.",
                                options = listOf(
                                    "This route is far less crowded than the coastal highway.",
                                    "This route is very less crowded than the coastal highway.",
                                    "This route is more crowded as the coastal highway.",
                                    "This route is the most crowded than the coastal highway."
                                ),
                                correctIndex = 0,
                                explanation = "Never use 'very' before comparatives; modify comparatives with 'far', 'much', or 'considerably'."
                            ),
                            FillInBlankExercise(
                                id = "e3_e2",
                                prompt = "Complete the equality comparison:",
                                sentenceBefore = "Today's exam wasn't nearly as difficult ",
                                sentenceAfter = " last term's.",
                                acceptedAnswers = listOf("as"),
                                hint = "2-letter pair for 'as + adj + ...'",
                                audioText = "Today's exam wasn't nearly as difficult as last term's.",
                                explanation = "Negative equality uses 'not (nearly) as + adjective + as'."
                            ),
                            WordBankExercise(
                                id = "e3_e3",
                                prompt = "Build a precise transport sentence:",
                                sourcePrompt = "Say we arrived at the airport two hours early",
                                wordBank = listOf("arrived", "airport", "hours", "We", "two", "at", "the", "early.", "to"),
                                correctSequence = listOf("We", "arrived", "at", "the", "airport", "two", "hours", "early."),
                                audioText = "We arrived at the airport two hours early.",
                                explanation = "Use 'arrive at' for buildings/airports/stations and 'arrive in' for cities or countries."
                            ),
                            ListeningExercise(
                                id = "e3_e4",
                                prompt = "Type what you hear (watch prepositions):",
                                audioText = "The museum is much larger than it looks",
                                mode = ListeningMode.TYPE_WHAT_YOU_HEAR,
                                correctAnswer = "The museum is much larger than it looks",
                                hint = "8 words comparing size",
                                explanation = "'much larger than' strengthens the comparative naturally."
                            )
                        )
                    )
                )
            ),

            // UNIT 3: B1 INTERMEDIATE LOGIC & CONDITIONALS
            UnitData(
                id = "unit_grammar",
                order = 3,
                title = "Unit 3: Intermediate Logic",
                levelLabel = "Level B1",
                subtitle = "Present Perfect vs Past, 1st/2nd Conditionals & Phrasal Verbs",
                accent = UnitAccent.TEAL,
                flashcards = listOf(
                    FlashcardItem(
                        id = "fc_g1",
                        term = "Since vs For",
                        partOfSpeech = "Present Perfect",
                        meaning = "'Since' marks a starting point (since 2021); 'for' measures total duration (for four years).",
                        exampleSentence = "I have worked on this project since April."
                    ),
                    FlashcardItem(
                        id = "fc_g2",
                        term = "If I were you...",
                        partOfSpeech = "2nd Conditional",
                        meaning = "Hypothetical present/future uses Past Simple in the if-clause and 'would' in the result.",
                        exampleSentence = "If I were you, I would double-check the deadline."
                    ),
                    FlashcardItem(
                        id = "fc_g3",
                        term = "Call off / Put off",
                        partOfSpeech = "Phrasal Verbs",
                        meaning = "'Call off' means cancel completely; 'put off' means postpone to a later time.",
                        exampleSentence = "They put off the match until Friday due to fog."
                    ),
                    FlashcardItem(
                        id = "fc_g4",
                        term = "Has gone vs Has been",
                        partOfSpeech = "Present Perfect",
                        meaning = "'Has gone' means the person is still away; 'has been' means they visited and returned.",
                        exampleSentence = "Nora has been to Lisbon twice."
                    ),
                    FlashcardItem(
                        id = "fc_g5",
                        term = "Unless = If not",
                        partOfSpeech = "Conditional Connector",
                        meaning = "'Unless' already carries a negative meaning, so follow it with a positive verb.",
                        exampleSentence = "We'll miss the connection unless we hurry."
                    )
                ),
                lessons = listOf(
                    LessonData(
                        id = "en_grammar_1",
                        unitId = "unit_grammar",
                        order = 1,
                        title = "Present Perfect vs Past",
                        description = "Choose accurately between unfinished time & finished past",
                        xpReward = 35,
                        coinReward = 30,
                        icon = LessonIcon.BOOK,
                        exercises = listOf(
                            MultipleChoiceExercise(
                                id = "g1_e1",
                                prompt = "Which sentence pairs time marker and verb tense correctly?",
                                highlightedWord = "Tense Contrast",
                                audioText = "She has lived in Izmir since she graduated in 2019.",
                                options = listOf(
                                    "She has lived in Izmir since she graduated in 2019.",
                                    "She lived in Izmir since she has graduated in 2019.",
                                    "She has lived in Izmir when she graduated in 2019.",
                                    "She is living in Izmir for six years now."
                                ),
                                correctIndex = 0,
                                explanation = "Main clause uses Present Perfect ('has lived') for ongoing state up to now; the 'since'-clause takes Past Simple ('graduated')."
                            ),
                            TapMatchExercise(
                                id = "g1_match",
                                prompt = "Match each B1 tense marker to its natural verb form:",
                                pairs = listOf(
                                    TapMatchPair("gm1", "Since childhood", "Present Perfect continuous/simple"),
                                    TapMatchPair("gm2", "Three days ago", "Finished Past Simple"),
                                    TapMatchPair("gm3", "Already / Yet", "Result connected to now"),
                                    TapMatchPair("gm4", "While we were driving", "Background Past Continuous")
                                ),
                                explanation = "Finished time markers like 'ago' or 'last year' forbid Present Perfect."
                            ),
                            FillInBlankExercise(
                                id = "g1_e2",
                                prompt = "Distinguish between 'since' and 'for':",
                                sentenceBefore = "Our team has collaborated on open-source tools ",
                                sentenceAfter = " nearly a decade.",
                                acceptedAnswers = listOf("for"),
                                hint = "Used before a duration ('a decade')",
                                audioText = "Our team has collaborated on open-source tools for nearly a decade.",
                                explanation = "'Nearly a decade' is a length of time (duration), so use 'for'."
                            ),
                            WordBankExercise(
                                id = "g1_e3",
                                prompt = "Build a sentence contrasting 'has been' vs 'has gone':",
                                sourcePrompt = "Say Maya has never been to Prague before",
                                wordBank = listOf("has", "Prague", "never", "Maya", "before.", "to", "been", "gone"),
                                correctSequence = listOf("Maya", "has", "never", "been", "to", "Prague", "before."),
                                audioText = "Maya has never been to Prague before.",
                                explanation = "For life experiences up to now, always use 'has/have been to'."
                            ),
                            ListeningExercise(
                                id = "g1_e4",
                                prompt = "Listen and select the exact interrupted past action:",
                                audioText = "The power went out just as I was saving my essay.",
                                mode = ListeningMode.CHOICE,
                                options = listOf(
                                    "The power went out just as I was saving my essay.",
                                    "The power was going out just as I saved my essay.",
                                    "The power has gone out right when I save my essay.",
                                    "The tower fell down just as I was leaving my desk."
                                ),
                                correctAnswer = "The power went out just as I was saving my essay.",
                                explanation = "The sudden interrupting event takes Past Simple ('went out'), interrupting the longer action ('was saving')."
                            )
                        )
                    ),
                    LessonData(
                        id = "en_grammar_2",
                        unitId = "unit_grammar",
                        order = 2,
                        title = "Conditionals & Unless",
                        description = "Navigate 1st/2nd conditionals and avoid 'will' in if-clauses",
                        xpReward = 40,
                        coinReward = 30,
                        icon = LessonIcon.BOLT,
                        exercises = listOf(
                            MultipleChoiceExercise(
                                id = "g2_e1",
                                prompt = "Select the flawless Second Conditional sentence:",
                                highlightedWord = "Hypothetical",
                                audioText = "If the lab had better sensors, we would detect anomalies sooner.",
                                options = listOf(
                                    "If the lab had better sensors, we would detect anomalies sooner.",
                                    "If the lab would have better sensors, we detected anomalies sooner.",
                                    "If the lab has better sensors, we would detect anomalies sooner.",
                                    "If the lab had better sensors, we will detect anomalies sooner."
                                ),
                                correctIndex = 0,
                                explanation = "Second Conditional: If + Past Simple ('had'), ... would + base verb ('would detect')."
                            ),
                            FillInBlankExercise(
                                id = "g2_e2",
                                prompt = "Supply the conditional conjunction meaning 'if not':",
                                sentenceBefore = "You won't qualify for the finals ",
                                sentenceAfter = " you submit your scorecard before noon.",
                                acceptedAnswers = listOf("unless"),
                                hint = "6 letters, replaces 'if you don't'",
                                audioText = "You won't qualify for the finals unless you submit your scorecard before noon.",
                                explanation = "'Unless' means 'if not', taking a positive verb right after it."
                            ),
                            WordBankExercise(
                                id = "g2_e3",
                                prompt = "Build a conditional sentence without putting 'will' in the time clause:",
                                sourcePrompt = "Promise to text them as soon as the flight lands",
                                wordBank = listOf("lands.", "as", "soon", "I'll", "text", "you", "as", "the", "flight", "will"),
                                correctSequence = listOf("I'll", "text", "you", "as", "soon", "as", "the", "flight", "lands."),
                                audioText = "I'll text you as soon as the flight lands.",
                                explanation = "After 'as soon as', 'when', or 'if', use Present Simple ('lands') for future meaning—never 'will'."
                            ),
                            ListeningExercise(
                                id = "g2_e4",
                                prompt = "Type the hypothetical advice you hear:",
                                audioText = "If I were in your shoes I would renegotiate",
                                mode = ListeningMode.TYPE_WHAT_YOU_HEAR,
                                correctAnswer = "If I were in your shoes I would renegotiate",
                                hint = "10 words ending in 'renegotiate'",
                                explanation = "'If I were in your shoes, I would...' gives empathetic advice."
                            )
                        )
                    ),
                    LessonData(
                        id = "en_grammar_3",
                        unitId = "unit_grammar",
                        order = 3,
                        title = "Phrasal Verbs & Passive",
                        description = "Master separable phrasal verbs and active-to-passive shifts",
                        xpReward = 45,
                        coinReward = 35,
                        icon = LessonIcon.TROPHY,
                        exercises = listOf(
                            MultipleChoiceExercise(
                                id = "g3_e1",
                                prompt = "Which sentence uses 'call off' vs 'put off' accurately?",
                                highlightedWord = "Phrasal Precision",
                                audioText = "Because two speakers fell ill, they put off the forum until next Friday.",
                                options = listOf(
                                    "Because two speakers fell ill, they put off the forum until next Friday.",
                                    "Because two speakers fell ill, they called off the forum until next Friday.",
                                    "Because two speakers fell ill, they turned off the forum until next Friday.",
                                    "Because two speakers fell ill, they gave off the forum until next Friday."
                                ),
                                correctIndex = 0,
                                explanation = "'Put off' means postpone to a later date ('until next Friday'), whereas 'call off' cancels permanently."
                            ),
                            FillInBlankExercise(
                                id = "g3_e2",
                                prompt = "Complete the passive sentence in Past Simple:",
                                sentenceBefore = "All three bridges ",
                                sentenceAfter = " designed by an engineer from Eskişehir.",
                                acceptedAnswers = listOf("were"),
                                hint = "Plural past auxiliary for passive",
                                audioText = "All three bridges were designed by an engineer from Eskişehir.",
                                explanation = "'All three bridges' is plural and historical, requiring 'were designed'."
                            ),
                            WordBankExercise(
                                id = "g3_e3",
                                prompt = "Put the pronoun inside the separable phrasal verb:",
                                sourcePrompt = "Say you will look up the word and write it down",
                                wordBank = listOf("and", "write", "it", "down.", "I'll", "look", "the", "word", "up", "them"),
                                correctSequence = listOf("I'll", "look", "the", "word", "up", "and", "write", "it", "down."),
                                audioText = "I'll look the word up and write it down.",
                                explanation = "Pronouns ('it') MUST sit between the verb and particle ('write it down', never 'write down it')."
                            ),
                            ListeningExercise(
                                id = "g3_e4",
                                prompt = "Listen and pick the sentence matching passive meaning:",
                                audioText = "The delayed shipment is being inspected at customs right now.",
                                mode = ListeningMode.CHOICE,
                                options = listOf(
                                    "The delayed shipment is being inspected at customs right now.",
                                    "The delayed shipment has inspected customs right now.",
                                    "The delayed shipment was inspecting at customs yesterday.",
                                    "Customs officers were being delayed by the shipment."
                                ),
                                correctAnswer = "The delayed shipment is being inspected at customs right now.",
                                explanation = "Present Continuous Passive uses 'is/are + being + past participle' for actions happening right now."
                            )
                        )
                    )
                )
            )
        ) + EnglishAdvancedUnitsData.units
    ).let { rawBaseUnits ->
        val allEnSpecs = EnglishExpansionBank.a1Topics +
            EnglishExpansionBank.a2Topics +
            EnglishExpansionBank.b1Topics +
            EnglishExpansionBank.b2Topics +
            EnglishExpansionBank.c1Topics +
            EnglishExpansionBank.c2Topics

        val paddedBase = CurriculumExpansionEngine.padUnitsLessonsToMinSections(
            units = rawBaseUnits,
            languageCode = "en",
            languageLabel = "English",
            specs = allEnSpecs
        )

        val baseA1 = paddedBase[0].copy(order = 1)
        val expA1 = CurriculumExpansionEngine.generateUnits("en", "English", EnglishExpansionBank.a1Topics, startingOrder = 2)
        val baseA2 = paddedBase[1].copy(order = 5)
        val expA2 = CurriculumExpansionEngine.generateUnits("en", "English", EnglishExpansionBank.a2Topics, startingOrder = 6)
        val baseB1 = paddedBase[2].copy(order = 9)
        val expB1 = CurriculumExpansionEngine.generateUnits("en", "English", EnglishExpansionBank.b1Topics, startingOrder = 10)
        val baseB2 = paddedBase[3].copy(order = 13)
        val expB2 = CurriculumExpansionEngine.generateUnits("en", "English", EnglishExpansionBank.b2Topics, startingOrder = 14)
        val baseC1 = paddedBase[4].copy(order = 17)
        val expC1 = CurriculumExpansionEngine.generateUnits("en", "English", EnglishExpansionBank.c1Topics, startingOrder = 18)
        val baseC2 = paddedBase[5].copy(order = 20)
        val expC2 = CurriculumExpansionEngine.generateUnits("en", "English", EnglishExpansionBank.c2Topics, startingOrder = 21)
        val masteryMarathon = CurriculumExpansionEngine.generateMasteryExpansionUnits(
            languageCode = "en",
            languageLabel = "English",
            specs = allEnSpecs,
            startingOrder = 23,
            unitsToAdd = 108
        )

        listOf(baseA1) + expA1 +
            listOf(baseA2) + expA2 +
            listOf(baseB1) + expB1 +
            listOf(baseB2) + expB2 +
            listOf(baseC1) + expC1 +
            listOf(baseC2) + expC2 +
            masteryMarathon
    }
    )
    }
}
