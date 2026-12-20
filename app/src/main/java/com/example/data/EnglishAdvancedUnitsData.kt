package com.example.data

object EnglishAdvancedUnitsData {
    val units: List<UnitData> = listOf(
        // UNIT 4: B2 UPPER-INTERMEDIATE
        UnitData(
            id = "unit_b2",
            order = 4,
            title = "Unit 4: Upper-Intermediate Mastery",
            levelLabel = "Level B2",
            subtitle = "Third conditionals, idioms, reported speech & nuance",
            accent = UnitAccent.ROYAL_BLUE,
            flashcards = listOf(
                FlashcardItem(
                    id = "fc_b2_1",
                    term = "Read between the lines",
                    partOfSpeech = "Idiom",
                    meaning = "Infer an unstated or hidden meaning behind someone's words.",
                    exampleSentence = "If you read between the lines, her email signals quiet disagreement."
                ),
                FlashcardItem(
                    id = "fc_b2_2",
                    term = "Had I known...",
                    partOfSpeech = "Inverted 3rd Conditional",
                    meaning = "Formal way of saying 'If I had known...' about an unreal past.",
                    exampleSentence = "Had I known about the delay, I would have taken the express train."
                ),
                FlashcardItem(
                    id = "fc_b2_3",
                    term = "On the fence",
                    partOfSpeech = "Idiom",
                    meaning = "Undecided between two competing options or viewpoints.",
                    exampleSentence = "I am still on the fence about accepting the overseas transfer."
                ),
                FlashcardItem(
                    id = "fc_b2_4",
                    term = "By the time + Past Simple",
                    partOfSpeech = "Time Clause",
                    meaning = "Pairs with the Past Perfect to show an earlier completed event.",
                    exampleSentence = "By the time we arrived, the keynote speech had already concluded."
                ),
                FlashcardItem(
                    id = "fc_b2_5",
                    term = "Bite the bullet",
                    partOfSpeech = "Idiom",
                    meaning = "Face an unavoidable, unpleasant task with quiet courage.",
                    exampleSentence = "We finally bit the bullet and refactored the entire legacy codebase."
                )
            ),
            lessons = listOf(
                LessonData(
                    id = "en_b2_1",
                    unitId = "unit_b2",
                    order = 1,
                    title = "Unreal Past & Regrets",
                    description = "Master 3rd conditionals, mixed conditionals & 'wish'",
                    xpReward = 45,
                    coinReward = 35,
                    icon = LessonIcon.BOLT,
                    exercises = listOf(
                        MultipleChoiceExercise(
                            id = "b2_1_e1",
                            prompt = "Which sentence correctly expresses an unreal past condition with a present result?",
                            highlightedWord = "Mixed Conditional",
                            audioText = "If she had taken that fellowship, she would be living in Vienna now.",
                            options = listOf(
                                "If she had taken that fellowship, she would be living in Vienna now.",
                                "If she took that fellowship, she would have lived in Vienna now.",
                                "If she would have taken that fellowship, she lived in Vienna now.",
                                "Had she take that fellowship, she will be living in Vienna now."
                            ),
                            correctIndex = 0,
                            explanation = "Mixed conditionals pair Past Perfect ('had taken') in the if-clause with 'would + infinitive/continuous' for a present consequence."
                        ),
                        TapMatchExercise(
                            id = "b2_1_match",
                            prompt = "Match each B2 conditional structure to its precise function:",
                            pairs = listOf(
                                TapMatchPair("b2m1", "Had I known", "Formal unreal past condition"),
                                TapMatchPair("b2m2", "If only I hadn't spoken", "Strong regret about the past"),
                                TapMatchPair("b2m3", "It's high time we left", "Urgent overdue action now"),
                                TapMatchPair("b2m4", "Suppose you won", "Hypothetical future scenario")
                            ),
                            explanation = "Structures like 'It's high time + past simple' express urgency about the present."
                        ),
                        WordBankExercise(
                            id = "b2_1_e2",
                            prompt = "Assemble the formal inverted third conditional:",
                            sourcePrompt = "Express that earlier preparation would have prevented the failure",
                            wordBank = listOf("prepared", "Had", "more,", "they", "wouldn't", "they", "fail", "have", "failed."),
                            correctSequence = listOf("Had", "they", "prepared", "more,", "they", "wouldn't", "have", "failed."),
                            audioText = "Had they prepared more, they wouldn't have failed.",
                            explanation = "Omitting 'if' moves 'Had' before the subject: 'Had they prepared..., they wouldn't have failed.'"
                        ),
                        FillInBlankExercise(
                            id = "b2_1_e3",
                            prompt = "Complete the regret using the right verb pattern:",
                            sentenceBefore = "I wish I ",
                            sentenceAfter = " listened to your warning before signing the contract.",
                            acceptedAnswers = listOf("had", "'d"),
                            hint = "Unreal past regret after 'wish'",
                            audioText = "I wish I had listened to your warning before signing the contract.",
                            explanation = "Use 'wish + Past Perfect (had + V3)' for regrets about past decisions."
                        ),
                        ListeningExercise(
                            id = "b2_1_e4",
                            prompt = "Listen closely and pick the exact sentence spoken:",
                            audioText = "By the time the rescue team arrived, the storm had already subsided.",
                            mode = ListeningMode.CHOICE,
                            options = listOf(
                                "By the time the rescue team arrived, the storm had already subsided.",
                                "By the time the rescue team arrives, the storm already subsided.",
                                "Until the rescue team arrived, the storm was still subsiding.",
                                "Before the rescue team had arrived, the storm would subside."
                            ),
                            correctAnswer = "By the time the rescue team arrived, the storm had already subsided.",
                            explanation = "'By the time + Past Simple' sets the earlier action in Past Perfect ('had subsided')."
                        )
                    )
                ),
                LessonData(
                    id = "en_b2_2",
                    unitId = "unit_b2",
                    order = 2,
                    title = "Idioms & Discourse Markers",
                    description = "Navigate contrast, concession & natural figurative phrases",
                    xpReward = 45,
                    coinReward = 35,
                    icon = LessonIcon.CHAT,
                    exercises = listOf(
                        MultipleChoiceExercise(
                            id = "b2_2_e1",
                            prompt = "Choose the sentence that uses 'despite' with accurate grammar:",
                            highlightedWord = "Concession",
                            audioText = "Despite having limited funding, the lab delivered breakthrough results.",
                            options = listOf(
                                "Despite having limited funding, the lab delivered breakthrough results.",
                                "Despite of having limited funding, the lab delivered breakthrough results.",
                                "Despite that they had limited funding, the lab delivered breakthrough results.",
                                "Although having limited funding, the lab delivered breakthrough results."
                            ),
                            correctIndex = 0,
                            explanation = "'Despite' takes a noun or gerund (-ing) directly—never 'despite of' or a finite clause."
                        ),
                        FillInBlankExercise(
                            id = "b2_2_e2",
                            prompt = "Complete the idiom meaning 'undecided between two choices':",
                            sentenceBefore = "She's still sitting on the ",
                            sentenceAfter = " about whether to relocate to Zurich.",
                            acceptedAnswers = listOf("fence"),
                            hint = "A wooden barrier between two yards",
                            audioText = "She's still sitting on the fence about whether to relocate to Zurich.",
                            explanation = "'On the fence' means hesitating between two options without choosing."
                        ),
                        WordBankExercise(
                            id = "b2_2_e3",
                            prompt = "Build a nuanced contrast sentence:",
                            sourcePrompt = "Acknowledge the prototype's elegance while noting its cost",
                            wordBank = listOf("elegant,", "costly.", "prototype", "the", "Even", "though", "is", "it", "remains", "despite"),
                            correctSequence = listOf("Even", "though", "the", "prototype", "is", "elegant,", "it", "remains", "costly."),
                            audioText = "Even though the prototype is elegant, it remains costly.",
                            explanation = "'Even though' introduces a full finite clause before the contrasting main clause."
                        ),
                        ListeningExercise(
                            id = "b2_2_e4",
                            prompt = "Type the exact idiomatic sentence you hear:",
                            audioText = "We decided to bite the bullet and tell the truth",
                            mode = ListeningMode.TYPE_WHAT_YOU_HEAR,
                            correctAnswer = "We decided to bite the bullet and tell the truth",
                            hint = "Starts with 'We decided to...'",
                            explanation = "'Bite the bullet' means facing a tough situation directly."
                        )
                    )
                ),
                LessonData(
                    id = "en_b2_3",
                    unitId = "unit_b2",
                    order = 3,
                    title = "Complex Passive & Reporting",
                    description = "Master impersonal passives, modals in past & reporting verbs",
                    xpReward = 50,
                    coinReward = 40,
                    icon = LessonIcon.STAR,
                    exercises = listOf(
                        MultipleChoiceExercise(
                            id = "b2_3_e1",
                            prompt = "Which sentence expresses logical deduction about the past?",
                            highlightedWord = "Past Modals",
                            audioText = "He can't have forgotten the meeting; I reminded him ten minutes ago.",
                            options = listOf(
                                "He can't have forgotten the meeting; I reminded him ten minutes ago.",
                                "He mustn't have forgotten the meeting; I reminded him ten minutes ago.",
                                "He couldn't forget the meeting; I reminded him ten minutes ago.",
                                "He shouldn't have forgotten the meeting; I reminded him ten minutes ago."
                            ),
                            correctIndex = 0,
                            explanation = "Use 'can't have + V3' (never 'mustn't have') when you are almost certain something didn't happen."
                        ),
                        FillInBlankExercise(
                            id = "b2_3_e2",
                            prompt = "Complete the impersonal passive reporting structure:",
                            sentenceBefore = "The ancient manuscript is ",
                            sentenceAfter = " to have been written in the 12th century.",
                            acceptedAnswers = listOf("believed", "thought", "said", "reported", "known"),
                            hint = "Past participle reporting verb (e.g., 'believed')",
                            audioText = "The ancient manuscript is believed to have been written in the 12th century.",
                            explanation = "'is believed/thought/said to have been...' distances the speaker from an unverified claim."
                        ),
                        WordBankExercise(
                            id = "b2_3_e3",
                            prompt = "Convert into formal reported speech with a reporting verb:",
                            sourcePrompt = "Report that Liam denied leaking the confidential report",
                            wordBank = listOf("denied", "leaking", "Liam", "report.", "confidential", "the", "to"),
                            correctSequence = listOf("Liam", "denied", "leaking", "the", "confidential", "report."),
                            audioText = "Liam denied leaking the confidential report.",
                            explanation = "'Deny' is always followed by a gerund (-ing) or 'that'-clause, never 'to + infinitive'."
                        ),
                        ListeningExercise(
                            id = "b2_3_e4",
                            prompt = "Listen carefully and pick the accurate passive sentence:",
                            audioText = "The bridge ought to have been inspected before winter.",
                            mode = ListeningMode.CHOICE,
                            options = listOf(
                                "The bridge ought to have been inspected before winter.",
                                "The bridge ought to be inspecting before winter.",
                                "The bridge must be inspected since last winter.",
                                "The bridge had ought to inspect before winter."
                            ),
                            correctAnswer = "The bridge ought to have been inspected before winter.",
                            explanation = "'Ought to have been + V3' criticizes a past passive obligation that was neglected."
                        )
                    )
                )
            )
        ),

        // UNIT 5: C1 ADVANCED RHETORIC & PRECISION
        UnitData(
            id = "unit_c1",
            order = 5,
            title = "Unit 5: Advanced Rhetoric",
            levelLabel = "Level C1",
            subtitle = "Inversion, cleft clauses, academic lexis & hedging",
            accent = UnitAccent.INDIGO,
            flashcards = listOf(
                FlashcardItem(
                    id = "fc_c1_1",
                    term = "Seldom have I...",
                    partOfSpeech = "Negative Inversion",
                    meaning = "Place a negative adverbial first and invert auxiliary + subject for emphasis.",
                    exampleSentence = "Seldom have I witnessed such poise under relentless scrutiny."
                ),
                FlashcardItem(
                    id = "fc_c1_2",
                    term = "Unprecedented",
                    partOfSpeech = "Adjective (C1)",
                    meaning = "Never having happened or existed in the past.",
                    exampleSentence = "The summit drew unprecedented international consensus."
                ),
                FlashcardItem(
                    id = "fc_c1_3",
                    term = "Corroborate",
                    partOfSpeech = "Verb (C1)",
                    meaning = "Confirm or support a statement or theory with independent evidence.",
                    exampleSentence = "Satellite telemetry corroborated the oceanographer's hypothesis."
                ),
                FlashcardItem(
                    id = "fc_c1_4",
                    term = "Having exhausted...",
                    partOfSpeech = "Perfect Participle",
                    meaning = "Shows one action was fully finished before the main clause began.",
                    exampleSentence = "Having exhausted all diplomatic avenues, the envoy returned home."
                ),
                FlashcardItem(
                    id = "fc_c1_5",
                    term = "In no way should...",
                    partOfSpeech = "Emphasis",
                    meaning = "Categorical formal denial requiring inverted word order.",
                    exampleSentence = "In no way should this caveat undermine the study's validity."
                )
            ),
            lessons = listOf(
                LessonData(
                    id = "en_c1_1",
                    unitId = "unit_c1",
                    order = 1,
                    title = "Inversion & Cleft Focus",
                    description = "Master formal negative adverbial inversion and cleft emphasis",
                    xpReward = 55,
                    coinReward = 45,
                    icon = LessonIcon.BOLT,
                    exercises = listOf(
                        MultipleChoiceExercise(
                            id = "c1_1_e1",
                            prompt = "Which sentence applies negative inversion with complete accuracy?",
                            highlightedWord = "Negative Inversion",
                            audioText = "Not only did the audit uncover discrepancies, but it also exposed negligence.",
                            options = listOf(
                                "Not only did the audit uncover discrepancies, but it also exposed negligence.",
                                "Not only the audit uncovered discrepancies, but it also exposed negligence.",
                                "Not only did the audit uncovered discrepancies, it also exposed negligence.",
                                "Not only had uncovered the audit discrepancies, but it exposed negligence."
                            ),
                            correctIndex = 0,
                            explanation = "'Not only' at the start triggers auxiliary inversion ('did the audit uncover') with bare infinitive."
                        ),
                        TapMatchExercise(
                            id = "c1_1_match",
                            prompt = "Pair each C1 inverted opener with its natural continuation:",
                            pairs = listOf(
                                TapMatchPair("c1m1", "Hardly had we landed", "when the sirens began"),
                                TapMatchPair("c1m2", "No sooner had she arrived", "than the debate resumed"),
                                TapMatchPair("c1m3", "Little did they realize", "what lay ahead"),
                                TapMatchPair("c1m4", "Only after midnight", "did the fog clear")
                            ),
                            explanation = "Notice exact correlative pairs: 'Hardly... when', 'No sooner... than', and delayed inversion in 'Only after... did...'."
                        ),
                        WordBankExercise(
                            id = "c1_1_e2",
                            prompt = "Construct an inverted sentence starting with 'Under no circumstances':",
                            sourcePrompt = "Forbid revealing the source under any condition",
                            wordBank = listOf("circumstances", "you", "no", "Under", "disclose", "should", "the", "source.", "must"),
                            correctSequence = listOf("Under", "no", "circumstances", "should", "you", "disclose", "the", "source."),
                            audioText = "Under no circumstances should you disclose the source.",
                            explanation = "Negative prepositional phrases at the front invert the modal ('should') and subject ('you')."
                        ),
                        FillInBlankExercise(
                            id = "c1_1_e3",
                            prompt = "Supply the exact correlative conjunction:",
                            sentenceBefore = "No sooner had the treaty been ratified ",
                            sentenceAfter = " disputes erupted along the border.",
                            acceptedAnswers = listOf("than"),
                            hint = "Do NOT use 'when' with 'No sooner'",
                            audioText = "No sooner had the treaty been ratified than disputes erupted along the border.",
                            explanation = "'No sooner' always pairs with 'than', whereas 'Hardly/Scarcely' pair with 'when'."
                        ),
                        ListeningExercise(
                            id = "c1_1_e4",
                            prompt = "Listen and choose the exact cleft sentence you hear:",
                            audioText = "What struck the committee most was his disarming candor.",
                            mode = ListeningMode.CHOICE,
                            options = listOf(
                                "What struck the committee most was his disarming candor.",
                                "That struck the committee most was his alarming scandal.",
                                "Which struck the committee most was his disarming humor.",
                                "What stuck with the committee was his charming manner."
                            ),
                            correctAnswer = "What struck the committee most was his disarming candor.",
                            explanation = "Wh-clefts ('What struck... was...') spotlight the key noun phrase at the end."
                        )
                    )
                ),
                LessonData(
                    id = "en_c1_2",
                    unitId = "unit_c1",
                    order = 2,
                    title = "Academic Collocations",
                    description = "Distinguish near-synonyms and formal hedging in essays",
                    xpReward = 55,
                    coinReward = 45,
                    icon = LessonIcon.BOOK,
                    exercises = listOf(
                        MultipleChoiceExercise(
                            id = "c1_2_e1",
                            prompt = "Which verb collocates naturally with 'the adverse effects' in formal writing?",
                            highlightedWord = "Collocation",
                            audioText = "Prompt policy intervention helped mitigate the adverse effects.",
                            options = listOf("mitigate", "dwindle", "deteriorate", "evade"),
                            correctIndex = 0,
                            explanation = "You 'mitigate' (lessen the severity of) adverse effects or risks."
                        ),
                        FillInBlankExercise(
                            id = "c1_2_e2",
                            prompt = "Provide the C1 verb meaning 'confirm with independent evidence':",
                            sentenceBefore = "Two separate witnesses stepped forward to ",
                            sentenceAfter = " the journalist's timeline.",
                            acceptedAnswers = listOf("corroborate", "substantiate", "verify"),
                            hint = "Starts with 'corr...'",
                            audioText = "Two separate witnesses stepped forward to corroborate the journalist's timeline.",
                            explanation = "'Corroborate' specifically means confirming testimony or findings via independent proof."
                        ),
                        WordBankExercise(
                            id = "c1_2_e3",
                            prompt = "Build a balanced academic hedging statement:",
                            sourcePrompt = "State that the findings tentatively suggest a correlation",
                            wordBank = listOf("The", "findings", "appear", "to", "a", "suggest", "causal", "link.", "proves"),
                            correctSequence = listOf("The", "findings", "appear", "to", "suggest", "a", "causal", "link."),
                            audioText = "The findings appear to suggest a causal link.",
                            explanation = "Academic hedging combines 'appear to' and 'suggest' to avoid overstating causality."
                        ),
                        ListeningExercise(
                            id = "c1_2_e4",
                            prompt = "Type the formal sentence you hear:",
                            audioText = "The evidence remains largely circumstantial",
                            mode = ListeningMode.TYPE_WHAT_YOU_HEAR,
                            correctAnswer = "The evidence remains largely circumstantial",
                            hint = "5 words ending in 'circumstantial'",
                            explanation = "'Circumstantial evidence' implies inference rather than direct proof."
                        )
                    )
                ),
                LessonData(
                    id = "en_c1_3",
                    unitId = "unit_c1",
                    order = 3,
                    title = "Participles & Subjunctive",
                    description = "Eliminate dangling modifiers and use mandative subjunctives",
                    xpReward = 60,
                    coinReward = 50,
                    icon = LessonIcon.TROPHY,
                    exercises = listOf(
                        MultipleChoiceExercise(
                            id = "c1_3_e1",
                            prompt = "Identify the sentence FREE of a dangling participle modifier:",
                            highlightedWord = "Participle Clause",
                            audioText = "Having analyzed the samples, the chemist published her findings.",
                            options = listOf(
                                "Having analyzed the samples, the chemist published her findings.",
                                "Having analyzed the samples, the findings were quickly published.",
                                "Walking through the archive, a rare folio caught her eye.",
                                "Exhausted by the climb, the summit finally came into view."
                            ),
                            correctIndex = 0,
                            explanation = "The subject right after the comma must be the person doing the participle action ('the chemist')."
                        ),
                        FillInBlankExercise(
                            id = "c1_3_e2",
                            prompt = "Complete the formal mandative subjunctive clause:",
                            sentenceBefore = "The board insisted that the auditor ",
                            sentenceAfter = " granted unrestricted access.",
                            acceptedAnswers = listOf("be"),
                            hint = "Bare subjunctive form of 'to be'",
                            audioText = "The board insisted that the auditor be granted unrestricted access.",
                            explanation = "After verbs of demand ('insist', 'recommend', 'mandate'), use the bare subjunctive ('be')."
                        ),
                        TapMatchExercise(
                            id = "c1_3_match",
                            prompt = "Match each C1 conjunction/adverbial to its formal meaning:",
                            pairs = listOf(
                                TapMatchPair("c1m5", "Notwithstanding", "In spite of / Nevertheless"),
                                TapMatchPair("c1m6", "Albeit", "Although / Even if (concisely)"),
                                TapMatchPair("c1m7", "Inasmuch as", "To the extent that / Since"),
                                TapMatchPair("c1m8", "Lest", "For fear that / So as not to")
                            ),
                            explanation = "Compact formal connectors tighten persuasive and legal writing."
                        )
                    )
                )
            )
        ),

        // UNIT 6: C2 PROFICIENCY & LITERARY PRECISION
        UnitData(
            id = "unit_c2",
            order = 6,
            title = "Unit 6: C2 Mastery & Nuance",
            levelLabel = "Level C2",
            subtitle = "Rare idioms, register shifts, subjunctive & rhetorical precision",
            accent = UnitAccent.TEAL,
            flashcards = listOf(
                FlashcardItem(
                    id = "fc_c2_1",
                    term = "Laconic",
                    partOfSpeech = "Adjective (C2)",
                    meaning = "Using remarkably few words; pithy and concise to the point of mystery.",
                    exampleSentence = "His laconic reply spoke volumes about the team's exhaustion."
                ),
                FlashcardItem(
                    id = "fc_c2_2",
                    term = "Ephemeral",
                    partOfSpeech = "Adjective (C2)",
                    meaning = "Lasting for only a fleeting, short span of time.",
                    exampleSentence = "Fame in the digital era often proves fiercely ephemeral."
                ),
                FlashcardItem(
                    id = "fc_c2_3",
                    term = "Equivocal",
                    partOfSpeech = "Adjective (C2)",
                    meaning = "Open to multiple interpretations; deliberately ambiguous or evasive.",
                    exampleSentence = "The spokesperson offered an equivocal response that settled nothing."
                ),
                FlashcardItem(
                    id = "fc_c2_4",
                    term = "Were it not for...",
                    partOfSpeech = "Inverted 2nd Conditional",
                    meaning = "Elevated conditional meaning 'If it were not for...'",
                    exampleSentence = "Were it not for your candor, the oversight would persist."
                ),
                FlashcardItem(
                    id = "fc_c2_5",
                    term = "Be that as it may",
                    partOfSpeech = "C2 Discourse Phrase",
                    meaning = "Concedes a point before pivoting to a decisive counterargument.",
                    exampleSentence = "Be that as it may, our core deadline cannot shift."
                )
            ),
            lessons = listOf(
                LessonData(
                    id = "en_c2_1",
                    unitId = "unit_c2",
                    order = 1,
                    title = "C2 Lexical Precision",
                    description = "Distinguish subtle shades of rare advanced adjectives & verbs",
                    xpReward = 70,
                    coinReward = 60,
                    icon = LessonIcon.STAR,
                    exercises = listOf(
                        MultipleChoiceExercise(
                            id = "c2_1_e1",
                            prompt = "Which adjective describes a deliberately ambiguous, non-committal statement?",
                            highlightedWord = "Precision Lexis",
                            audioText = "Investors grew wary of the CEO's equivocal remarks.",
                            options = listOf("equivocal", "lucid", "categorical", "trenchant"),
                            correctIndex = 0,
                            explanation = "'Equivocal' means intentionally vague or open to double interpretation, unlike 'lucid' (clear) or 'categorical' (unconditional)."
                        ),
                        TapMatchExercise(
                            id = "c2_1_match",
                            prompt = "Match each C2 word to its sharpest definition:",
                            pairs = listOf(
                                TapMatchPair("c2m1", "Laconic", "Terse, using very few words"),
                                TapMatchPair("c2m2", "Ephemeral", "Short-lived and fleeting"),
                                TapMatchPair("c2m3", "Ubiquitous", "Found seemingly everywhere"),
                                TapMatchPair("c2m4", "Magnanimous", "Generous and forgiving toward rivals")
                            ),
                            explanation = "Mastering subtle register words prevents imprecise phrasing at C2 level."
                        ),
                        FillInBlankExercise(
                            id = "c2_1_e2",
                            prompt = "Supply the C2 adjective meaning 'seeming to exist everywhere at once':",
                            sentenceBefore = "Smartphone notifications have become ",
                            sentenceAfter = " in modern urban life.",
                            acceptedAnswers = listOf("ubiquitous", "omnipresent"),
                            hint = "Starts with 'ubiq...'",
                            audioText = "Smartphone notifications have become ubiquitous in modern urban life.",
                            explanation = "'Ubiquitous' captures the sense of appearing everywhere simultaneously."
                        ),
                        ListeningExercise(
                            id = "c2_1_e3",
                            prompt = "Listen carefully and pick the verbatim C2 critique:",
                            audioText = "Far from being exhaustive, the monograph offers merely a cursory glance.",
                            mode = ListeningMode.CHOICE,
                            options = listOf(
                                "Far from being exhaustive, the monograph offers merely a cursory glance.",
                                "Far from being exhausting, the monograph offers a curious dance.",
                                "Rather than exhaustive, the biography gives a decisive stance.",
                                "Far from exhausted, the author gives a thorough glance."
                            ),
                            correctAnswer = "Far from being exhaustive, the monograph offers merely a cursory glance.",
                            explanation = "Notice the contrast between 'exhaustive' (thorough) and 'cursory' (hasty/superficial)."
                        )
                    )
                ),
                LessonData(
                    id = "en_c2_2",
                    unitId = "unit_c2",
                    order = 2,
                    title = "Syntactic & Idiomatic Flair",
                    description = "Master archaic-formal conditionals, frontings & rare idioms",
                    xpReward = 75,
                    coinReward = 65,
                    icon = LessonIcon.BOOK,
                    exercises = listOf(
                        MultipleChoiceExercise(
                            id = "c2_2_e1",
                            prompt = "Select the flawless inverted second-conditional phrasing:",
                            highlightedWord = "Literary Syntax",
                            audioText = "Were the committee to reverse its ruling, precedent would crumble.",
                            options = listOf(
                                "Were the committee to reverse its ruling, precedent would crumble.",
                                "Should the committee reversed its ruling, precedent would crumble.",
                                "Was the committee to reverse its ruling, precedent will crumble.",
                                "Were the committee reversing its ruling, precedent had crumbled."
                            ),
                            correctIndex = 0,
                            explanation = "'Were + subject + to-infinitive' expresses an unlikely hypothetical future in formal prose."
                        ),
                        WordBankExercise(
                            id = "c2_2_e2",
                            prompt = "Build the elevated concessive sentence:",
                            sourcePrompt = "Concede the point before insisting that our deadline stands",
                            wordBank = listOf("it", "Be", "as", "that", "may,", "stands.", "deadline", "our", "though"),
                            correctSequence = listOf("Be", "that", "as", "it", "may,", "our", "deadline", "stands."),
                            audioText = "Be that as it may, our deadline stands.",
                            explanation = "'Be that as it may' is a fixed C2 subjunctive formula meaning 'even if that is true'."
                        ),
                        FillInBlankExercise(
                            id = "c2_2_e3",
                            prompt = "Complete the rare prepositional idiom:",
                            sentenceBefore = "The veteran diplomat refused to throw caution to the ",
                            sentenceAfter = " during negotiations.",
                            acceptedAnswers = listOf("wind", "winds"),
                            hint = "Air in motion",
                            audioText = "The veteran diplomat refused to throw caution to the wind during negotiations.",
                            explanation = "'Throw caution to the wind' means abandoning prudence to take a bold risk."
                        ),
                        ListeningExercise(
                            id = "c2_2_e4",
                            prompt = "Type the inverted formal sentence you hear:",
                            audioText = "Were it not for your foresight we would be stranded",
                            mode = ListeningMode.TYPE_WHAT_YOU_HEAR,
                            correctAnswer = "Were it not for your foresight we would be stranded",
                            hint = "Starts with 'Were it not for...'",
                            explanation = "'Were it not for...' replaces 'If it weren't for...' in elevated speech and writing."
                        )
                    )
                ),
                LessonData(
                    id = "en_c2_3",
                    unitId = "unit_c2",
                    order = 3,
                    title = "Nuance & Error Detection",
                    description = "Spot subtle grammatical flaws that trip up even fluent speakers",
                    xpReward = 85,
                    coinReward = 75,
                    icon = LessonIcon.TROPHY,
                    exercises = listOf(
                        MultipleChoiceExercise(
                            id = "c2_3_e1",
                            prompt = "Which sentence uses 'comprise' and 'compose' in strict C2 standard usage?",
                            highlightedWord = "Strict Usage",
                            audioText = "The anthology comprises twelve essays from four continents.",
                            options = listOf(
                                "The anthology comprises twelve essays from four continents.",
                                "The anthology is comprised of twelve essays from four continents.",
                                "Twelve essays comprise the entire anthology together.",
                                "The anthology composes twelve essays from four continents."
                            ),
                            correctIndex = 0,
                            explanation = "In strict style, the whole 'comprises' the parts (never 'is comprised of' or parts comprising the whole)."
                        ),
                        FillInBlankExercise(
                            id = "c2_3_e2",
                            prompt = "Choose the exact preposition after 'tantamount':",
                            sentenceBefore = "Refusing to vote was tantamount ",
                            sentenceAfter = " endorsing the status quo.",
                            acceptedAnswers = listOf("to"),
                            hint = "Short 2-letter preposition",
                            audioText = "Refusing to vote was tantamount to endorsing the status quo.",
                            explanation = "'Tantamount to + gerund/noun' means practically equivalent to."
                        ),
                        WordBankExercise(
                            id = "c2_3_e3",
                            prompt = "Assemble the parallel comparative structure:",
                            sourcePrompt = "Express that scrutiny increased right alongside the company's growth",
                            wordBank = listOf("grew,", "became.", "company", "the", "The", "fiercer", "scrutiny", "the", "larger", "the"),
                            correctSequence = listOf("The", "larger", "the", "company", "grew,", "the", "fiercer", "the", "scrutiny", "became."),
                            audioText = "The larger the company grew, the fiercer the scrutiny became.",
                            explanation = "Double comparatives ('The + comparative..., the + comparative...') emphasize proportionate escalation."
                        ),
                        ListeningExercise(
                            id = "c2_3_e4",
                            prompt = "Listen and select the exact C2 conclusion:",
                            audioText = "Suffice it to say that the outcome defied every forecast.",
                            mode = ListeningMode.CHOICE,
                            options = listOf(
                                "Suffice it to say that the outcome defied every forecast.",
                                "Sufficient to say that the outcome denied every forecast.",
                                "Suffice to saying that the outcome defined every forecast.",
                                "It suffices to say the income delayed every forecast."
                            ),
                            correctAnswer = "Suffice it to say that the outcome defied every forecast.",
                            explanation = "'Suffice it to say...' is an idiomatic subjunctive opener meaning 'it is enough to say'."
                        )
                    )
                )
            )
        )
    )
}
