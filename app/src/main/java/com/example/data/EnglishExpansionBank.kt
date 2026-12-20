package com.example.data

object EnglishExpansionBank {

    val a1Topics: List<TopicUnitSpec> = listOf(
        TopicUnitSpec(
            idSuffix = "a1_home",
            title = "Home & Daily Routines",
            levelLabel = "Level A1",
            subtitle = "Morning habits, rooms, furniture & time expressions",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("wake up early", "To get out of sleep in the morning", "Phrasal Verb", "I usually wake up early on weekdays."),
                VocabItem("brush my teeth", "To clean teeth with a toothbrush", "Phrase", "Remember to brush my teeth before bed."),
                VocabItem("kitchen counter", "Flat food-prep surface in a kitchen", "Noun", "Leave the fresh bread on the kitchen counter."),
                VocabItem("turn off the lamp", "To switch a bedside light off", "Verb Phrase", "Please turn off the lamp before sleeping."),
                VocabItem("make breakfast", "To prepare morning food and tea", "Verb Phrase", "We make breakfast together every Sunday."),
                VocabItem("downstairs", "On or toward a lower floor of a house", "Adverb", "My keys are downstairs beside the front door.")
            ),
            sentences = listOf(
                SentencePattern(listOf("I", "always", "make", "coffee", "before", "work."), listOf("does", "making"), "Say you consistently prepare coffee prior to your job", "Adverbs of frequency precede main verbs."),
                SentencePattern(listOf("There", "are", "two", "chairs", "in", "the", "hall."), listOf("is", "chair"), "Mention two seats inside the hallway", "Pair 'There are' with plural nouns."),
                SentencePattern(listOf("Does", "your", "brother", "walk", "to", "school?"), listOf("Do", "walks"), "Ask if a sibling commutes on foot", "After 'Does', keep the verb in base form.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "a1_food",
            title = "Markets & Cooking",
            levelLabel = "Level A1",
            subtitle = "Fresh groceries, quantities, cafés & polite ordering",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("a loaf of bread", "One baked unit of bread", "Noun Phrase", "Could we buy a loaf of bread at the bakery?"),
                VocabItem("sparkling water", "Carbonated mineral water", "Noun", "Would you prefer still or sparkling water?"),
                VocabItem("freshly squeezed", "Juice pressed straight from fruit", "Adjective", "She ordered freshly squeezed orange juice."),
                VocabItem("check the receipt", "Inspect the printed store bill", "Verb Phrase", "Always check the receipt after paying."),
                VocabItem("medium spice", "Moderate chili heat level in food", "Noun Phrase", "I would like curry with medium spice."),
                VocabItem("a pinch of salt", "Very small amount held between fingers", "Noun Phrase", "Add a pinch of salt to the soup.")
            ),
            sentences = listOf(
                SentencePattern(listOf("May", "I", "have", "the", "menu,", "please?"), listOf("has", "menus"), "Politely request the food list", "'May I have...' is a polite café request."),
                SentencePattern(listOf("How", "much", "does", "this", "melon", "cost?"), listOf("many", "do"), "Ask the price of one singular fruit", "Use 'How much does...' for prices."),
                SentencePattern(listOf("We", "need", "a", "few", "ripe", "tomatoes."), listOf("little", "tomato"), "Express needing a small countable quantity", "Use 'a few' before plural countables.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "a1_city",
            title = "City Directions & Transit",
            levelLabel = "Level A1+",
            subtitle = "Subway stops, crosswalks, tickets & landmarks",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("across from", "Facing on the opposite side of the street", "Preposition", "The pharmacy is right across from the bank."),
                VocabItem("turn left at the corner", "Change direction left where streets meet", "Phrase", "Turn left at the corner after the library."),
                VocabItem("round-trip ticket", "Pass valid for travel both ways", "Noun", "Buying a round-trip ticket saves money."),
                VocabItem("next stop", "The upcoming transit station", "Noun", "Get off the tram at the next stop."),
                VocabItem("crosswalk", "Marked pedestrian path over a road", "Noun", "Wait at the crosswalk until the light turns green."),
                VocabItem("crowded platform", "Busy boarding area for trains", "Noun Phrase", "Mind your bag on the crowded platform.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Go", "straight", "past", "the", "post", "office."), listOf("passed", "straightly"), "Give simple straight walking directions", "'Go straight past...' passes a landmark."),
                SentencePattern(listOf("The", "ferry", "leaves", "at", "ten", "sharp."), listOf("on", "leaving"), "State an exact departure clock time", "Use Present Simple with timetables and 'at' for clock times."),
                SentencePattern(listOf("Is", "there", "a", "subway", "station", "nearby?"), listOf("Are", "near"), "Ask if a metro stop is close", "Singular stations use 'Is there a...?'")
            )
        )
    )

    val a2Topics: List<TopicUnitSpec> = listOf(
        TopicUnitSpec(
            idSuffix = "a2_travel",
            title = "Airports & Hotels",
            levelLabel = "Level A2",
            subtitle = "Check-in desks, boarding delays, reservations & luggage",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("boarding pass", "Document allowing entry onto an airplane", "Noun", "Keep your boarding pass handy at security."),
                VocabItem("missed the connection", "Arrived too late for the next flight", "Verb Phrase", "We missed the connection because of fog."),
                VocabItem("carry-on bag", "Small suitcase kept inside the cabin", "Noun", "Pack essentials in your carry-on bag."),
                VocabItem("late checkout", "Permission to stay in a hotel past noon", "Noun", "We requested late checkout until 2 p.m."),
                VocabItem("fully booked", "Having zero vacant rooms or seats left", "Adjective", "Every seaside hotel was fully booked."),
                VocabItem("customs declaration", "Official list of goods brought across borders", "Noun", "Complete your customs declaration before landing.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Could", "you", "confirm", "our", "reservation", "number?"), listOf("confirming", "us"), "Ask hotel staff to verify a booking code", "Keep base verb after 'Could you'."),
                SentencePattern(listOf("Our", "luggage", "arrived", "at", "carousel", "four."), listOf("luggages", "in"), "Say suitcases reached baggage claim 4", "'Luggage' is always uncountable in English."),
                SentencePattern(listOf("She", "packed", "lighter", "clothes", "than", "usual."), listOf("more", "light"), "Compare packing weight this trip", "Short adjectives take -er + 'than'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "a2_health",
            title = "Wellness & Appointments",
            levelLabel = "Level A2",
            subtitle = "Symptoms, clinic advice, fitness routines & recovery",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("sore throat", "Pain or scratchiness when swallowing", "Noun", "Warm tea soothes a persistent sore throat."),
                VocabItem("prescription", "Doctor's authorized note for medicine", "Noun", "Take this prescription to the local pharmacy."),
                VocabItem("sprained ankle", "Twisted joint injury from stepping awkwardly", "Noun", "Ice helps reduce swelling on a sprained ankle."),
                VocabItem("schedule a checkup", "Book a routine medical examination", "Verb Phrase", "You should schedule a checkup next month."),
                VocabItem("recover quickly", "Return to good health rapidly", "Verb Phrase", "Rest well so you recover quickly."),
                VocabItem("stay hydrated", "Drink enough water throughout the day", "Verb Phrase", "Athletes stay hydrated during summer training.")
            ),
            sentences = listOf(
                SentencePattern(listOf("You", "ought", "to", "rest", "your", "ankle."), listOf("resting", "shoulds"), "Advise resting an injured joint", "'Ought to' takes a bare infinitive."),
                SentencePattern(listOf("I", "have", "had", "a", "headache", "since", "noon."), listOf("for", "has"), "State an ongoing pain since 12:00", "Use 'since' for starting points."),
                SentencePattern(listOf("Did", "you", "take", "your", "vitamins", "yet?"), listOf("took", "took"), "Ask if daily vitamins were taken", "After 'Did', return to base verb 'take'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "a2_work",
            title = "Office & Teamwork",
            levelLabel = "Level A2+",
            subtitle = "Meetings, deadlines, polite emails & task updates",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("meet the deadline", "Finish work by the agreed due date", "Verb Phrase", "Our design squad will meet the deadline easily."),
                VocabItem("reschedule", "Move an appointment to another date", "Verb", "May we reschedule Tuesday's call to Thursday?"),
                VocabItem("take notes", "Write down key details during talks", "Verb Phrase", "I always take notes during client interviews."),
                VocabItem("attached file", "Document included inside an email", "Noun Phrase", "Please review the budget in the attached file."),
                VocabItem("share feedback", "Offer helpful comments on someone's work", "Verb Phrase", "Teammates share feedback after every demo."),
                VocabItem("out of office", "Temporarily away from work duties", "Phrase", "Set an out of office reply before vacation.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Please", "let", "me", "know", "your", "availability."), listOf("knowing", "to"), "Politely ask when someone is free", "'Let someone know' takes a bare verb."),
                SentencePattern(listOf("He", "used", "to", "commute", "by", "ferry."), listOf("use", "commuting"), "Describe a past commute habit", "Positive past habits use 'used to + verb'."),
                SentencePattern(listOf("We", "are", "looking", "forward", "to", "meeting", "you."), listOf("meet", "for"), "Express excitement about meeting someone", "Always use -ing after 'look forward to'.")
            )
        )
    )

    val b1Topics: List<TopicUnitSpec> = listOf(
        TopicUnitSpec(
            idSuffix = "b1_tech",
            title = "Digital Life & Privacy",
            levelLabel = "Level B1",
            subtitle = "Software updates, cybersecurity habits & online etiquette",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("two-factor login", "Security check requiring two proofs", "Noun", "Enable two-factor login on every vital account."),
                VocabItem("back up data", "Copy files safely to another drive", "Phrasal Verb", "Did you back up data before updating?"),
                VocabItem("bandwidth", "Maximum rate of data transfer", "Noun", "Video streams require higher bandwidth."),
                VocabItem("phishing attempt", "Deceptive message trying to steal data", "Noun", "Delete any suspicious phishing attempt immediately."),
                VocabItem("patch a bug", "Release code fixing a software flaw", "Verb Phrase", "Engineers rushed to patch a bug overnight."),
                VocabItem("streamline", "Make a workflow simpler and faster", "Verb", "Automation can streamline repetitive billing.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Unless", "you", "update", "now,", "bugs", "may", "persist."), listOf("don't", "will"), "Warn bugs remain if an update is skipped", "'Unless' replaces 'if not' with a positive verb."),
                SentencePattern(listOf("The", "database", "has", "been", "encrypted", "since", "May."), listOf("for", "was"), "State encryption active since May", "Combine passive Present Perfect with 'since'."),
                SentencePattern(listOf("She", "set", "up", "the", "server", "by", "herself."), listOf("hers", "on"), "Note she configured the server alone", "Reflexive 'by herself' stresses independence.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "b1_media",
            title = "News, Opinions & Debate",
            levelLabel = "Level B1",
            subtitle = "Agreeing tactfully, evaluating sources & expressing stance",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("reliable source", "Trustworthy provider of verified facts", "Noun Phrase", "Always cross-check claims with a reliable source."),
                VocabItem("broadly speaking", "In general terms without minor exceptions", "Adverbial", "Broadly speaking, urban transit improved this year."),
                VocabItem("valid point", "Logical, well-supported argument", "Noun Phrase", "You raised a valid point about housing supply."),
                VocabItem("take into account", "Consider a factor before deciding", "Idiom", "Planners must take into account seasonal tourism."),
                VocabItem("contradict", "Assert the opposite of a statement", "Verb", "Fresh measurements contradict the earlier rumor."),
                VocabItem("misleading", "Giving a false or deceptive impression", "Adjective", "The headline proved surprisingly misleading.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Even", "though", "the", "chart", "looks", "clear,", "verify", "it."), listOf("Despite", "look"), "Advise checking a chart despite apparent clarity", "'Even though' introduces a full clause."),
                SentencePattern(listOf("If", "I", "were", "the", "editor,", "I'd", "cut", "jargon."), listOf("was", "will"), "Imagine editing an article yourself", "Hypothetical 'If I were...' uses 'would'."),
                SentencePattern(listOf("The", "article", "was", "written", "by", "two", "analysts."), listOf("wrote", "from"), "Identify the article's authors in passive voice", "Passive agents follow 'by'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "b1_nature",
            title = "Climate & Sustainability",
            levelLabel = "Level B1+",
            subtitle = "Renewable power, biodiversity, conservation & impact",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("renewable energy", "Power from naturally replenished sources", "Noun", "Solar panels generate clean renewable energy."),
                VocabItem("carbon footprint", "Total greenhouse emissions from activity", "Noun", "Rail travel shrinks your carbon footprint."),
                VocabItem("preserve habitats", "Protect natural homes of wildlife", "Verb Phrase", "Wetlands help preserve habitats for migratory birds."),
                VocabItem("scarcity", "Shortage or insufficient supply", "Noun", "Prolonged drought worsened regional water scarcity."),
                VocabItem("cut down on", "Reduce consumption of something", "Phrasal Verb", "Households tried to cut down on single-use plastics."),
                VocabItem("run out of", "Exhaust the remaining supply", "Phrasal Verb", "Several reservoirs could run out of water by August.")
            ),
            sentences = listOf(
                SentencePattern(listOf("They", "called", "off", "the", "hike", "due", "to", "hail."), listOf("put", "because"), "Report a trip cancellation caused by hail", "'Call off' cancels; 'due to' precedes a noun."),
                SentencePattern(listOf("Solar", "turbines", "are", "far", "cheaper", "than", "before."), listOf("very", "as"), "Note solar equipment dropped sharply in cost", "Strengthen comparatives with 'far'."),
                SentencePattern(listOf("Have", "you", "ever", "visited", "a", "wind", "farm?"), listOf("Did", "visit"), "Ask about lifetime experience with wind turbines", "Life experience questions use Present Perfect.")
            )
        )
    )

    val b2Topics: List<TopicUnitSpec> = listOf(
        TopicUnitSpec(
            idSuffix = "b2_finance",
            title = "Economics & Negotiation",
            levelLabel = "Level B2",
            subtitle = "Budgets, trade-offs, risk management & formal proposals",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("break even", "Reach neither profit nor financial loss", "Verb Phrase", "The startup expects to break even next quarter."),
                VocabItem("feasible", "Practical and realistically achievable", "Adjective", "Is a six-week rollout economically feasible?"),
                VocabItem("allocate funds", "Assign budget money to a specific use", "Verb Phrase", "Councils must allocate funds to transit safety."),
                VocabItem("incentive", "Motivator encouraging specific action", "Noun", "Tax credits offer an incentive for clean retrofit."),
                VocabItem("outweigh", "Be more important or valuable than", "Verb", "Long-term savings outweigh the upfront expense."),
                VocabItem("renegotiate", "Reopen talks to revise contract terms", "Verb", "Both suppliers agreed to renegotiate shipping rates.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Had", "we", "hedged", "earlier,", "losses", "would", "be", "smaller."), listOf("If", "will"), "Express an unreal past financial regret with present effect", "Inverted mixed conditional omits 'if'."),
                SentencePattern(listOf("Despite", "rising", "costs,", "margins", "remained", "steady."), listOf("Although", "of"), "Show profits stayed stable despite expenses", "'Despite' takes a noun or -ing phrase directly."),
                SentencePattern(listOf("It", "is", "high", "time", "management", "audited", "expenses."), listOf("audit", "audits"), "Urge immediate overdue expense auditing", "'It's high time + Past Simple' conveys urgency.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "b2_culture",
            title = "Arts, Film & Critique",
            levelLabel = "Level B2",
            subtitle = "Nuanced reviews, storytelling craft & metaphorical idioms",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("thought-provoking", "Stimulating deep reflection and discussion", "Adjective", "The documentary offered a thought-provoking ending."),
                VocabItem("overrated", "Praised more highly than merit warrants", "Adjective", "Critics found the sequel slightly overrated."),
                VocabItem("subtle interplay", "Delicate mutual influence between elements", "Noun Phrase", "Watch the subtle interplay of light and shadow."),
                VocabItem("hit the nail on the head", "Describe a truth with exact precision", "Idiom", "Her review hit the nail on the head."),
                VocabItem("masterpiece", "Work of extraordinary artistic skill", "Noun", "The restored fresco remains an architectural masterpiece."),
                VocabItem("compelling", "Holding attention through vivid credibility", "Adjective", "The cast delivered a compelling courtroom drama.")
            ),
            sentences = listOf(
                SentencePattern(listOf("She", "denied", "copying", "any", "scenes", "from", "classics."), listOf("to", "copy"), "Report a denial of imitation", "'Deny' is followed by a gerund (-ing)."),
                SentencePattern(listOf("The", "novel", "is", "said", "to", "have", "inspired", "dozens."), listOf("saying", "has"), "Use impersonal passive to attribute literary influence", "Use 'is said to have + V3'."),
                SentencePattern(listOf("You", "can't", "have", "missed", "that", "plot", "twist!"), listOf("mustn't", "miss"), "Express disbelief that someone overlooked a twist", "Negative past certainty takes 'can't have + V3'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "b2_science",
            title = "Research & Discovery",
            levelLabel = "Level B2+",
            subtitle = "Hypotheses, data bias, peer review & causation vs correlation",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("control group", "Baseline subjects untreated in an experiment", "Noun", "Compare results carefully against the control group."),
                VocabItem("statistical fluke", "Random coincidence mistaken for pattern", "Noun Phrase", "Replicating trials rules out a statistical fluke."),
                VocabItem("replicate", "Repeat an experiment to confirm results", "Verb", "Independent labs struggled to replicate the trial."),
                VocabItem("anomalous", "Deviating markedly from expected norms", "Adjective", "Sensors flagged an anomalous spike in salinity."),
                VocabItem("rigorous", "Thorough, strict, and methodically accurate", "Adjective", "Peer review enforces rigorous standards."),
                VocabItem("preliminary", "Introductory or tentative before final proof", "Adjective", "Preliminary findings point toward faster recovery.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Provided", "the", "sample", "stays", "pure,", "tests", "hold."), listOf("will", "staying"), "State a condition for valid lab testing", "'Provided (that)' takes Present Simple for future."),
                SentencePattern(listOf("The", "equipment", "ought", "to", "have", "been", "calibrated."), listOf("be", "calibrating"), "Criticize missed past calibration", "'Ought to have been + V3' marks unfulfilled duty."),
                SentencePattern(listOf("By", "midnight,", "the", "telescope", "had", "captured", "six", "frames."), listOf("captures", "capturing"), "Report frames completed prior to midnight", "'By + time' triggers Past Perfect.")
            )
        )
    )

    val c1Topics: List<TopicUnitSpec> = listOf(
        TopicUnitSpec(
            idSuffix = "c1_policy",
            title = "Law, Governance & Ethics",
            levelLabel = "Level C1",
            subtitle = "Precedent, accountability, formal hedging & clauses",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("precedent", "Earlier ruling guiding later decisions", "Noun", "That verdict established a binding legal precedent."),
                VocabItem("accountable", "Obligated to justify decisions or actions", "Adjective", "Public agencies must remain accountable to citizens."),
                VocabItem("circumvent", "Find a clever loophole around a rule", "Verb", "New regulations prevent firms from circumventing audits."),
                VocabItem("stipulate", "Demand or specify formally in an agreement", "Verb", "The charter stipulates transparent disclosure."),
                VocabItem("untenable", "Impossible to defend against logical objection", "Adjective", "Further delays quickly became politically untenable."),
                VocabItem("caveat", "Important warning or limiting condition", "Noun", "Interpret the projection with one major caveat.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Seldom", "have", "regulators", "acted", "with", "such", "speed."), listOf("acted", "has"), "Emphasize rare rapid regulatory action via inversion", "Negative adverbial 'Seldom' inverts auxiliary + subject."),
                SentencePattern(listOf("The", "counsel", "insisted", "that", "records", "be", "sealed."), listOf("are", "were"), "Use formal mandative subjunctive after 'insisted'", "Use bare infinitive 'be' in mandative clauses."),
                SentencePattern(listOf("Not", "only", "did", "costs", "fall,", "but", "trust", "grew."), listOf("fell", "does"), "Invert after 'Not only' at the sentence start", "Invert 'did + subject + base verb'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "c1_academics",
            title = "Academic Discourse",
            levelLabel = "Level C1+",
            subtitle = "Nuanced synthesis, concessions, participle prose & precision",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("discrepancy", "Unexpected mismatch between two records", "Noun", "Auditors flagged a minor discrepancy in inventory."),
                VocabItem("substantiate", "Provide solid evidence backing a claim", "Verb", "Archival letters substantiate the historian's claim."),
                VocabItem("nuanced", "Characterized by subtle shades of distinction", "Adjective", "Complex policy demands a nuanced appraisal."),
                VocabItem("juxtapose", "Place contrasting ideas side by side", "Verb", "The essay juxtaposes rural folklore with industrialism."),
                VocabItem("extrapolate", "Estimate unknown trends from existing data", "Verb", "Avoid extrapolating too boldly from small polls."),
                VocabItem("disproportionate", "Too large or small relative to a standard", "Adjective", "Rural towns bore a disproportionate share of outages.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Having", "reviewed", "every", "draft,", "she", "endorsed", "publication."), listOf("It", "reviewing"), "Begin with a clear perfect participle clause", "Match the participle actor ('she') right after the comma."),
                SentencePattern(listOf("No", "sooner", "had", "talks", "begun", "than", "progress", "stalled."), listOf("when", "did"), "Connect rapid events using 'No sooner... than'", "Always pair 'No sooner' with 'than'."),
                SentencePattern(listOf("What", "matters", "most", "is", "methodological", "rigor."), listOf("That", "are"), "Focus on rigor with a Wh-cleft clause", "'What matters most is...' spotlights the predicate.")
            )
        )
    )

    val c2Topics: List<TopicUnitSpec> = listOf(
        TopicUnitSpec(
            idSuffix = "c2_rhetoric",
            title = "Rhetoric & Literary Style",
            levelLabel = "Level C2",
            subtitle = "Archaic-formal inversions, parallelisms & rare idioms",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("trenchant", "Vigorous, incisive, and sharply articulated", "Adjective", "Her trenchant rebuttal dismantled the proposal."),
                VocabItem("perspicacious", "Having acute insight and keen discernment", "Adjective", "A perspicacious observer spots shifts early."),
                VocabItem("equivocate", "Speak evasively to avoid clear commitment", "Verb", "Politicians rarely gain credibility when they equivocate."),
                VocabItem("panacea", "Supposed cure-all for every complex problem", "Noun", "Technology alone is no panacea for civic apathy."),
                VocabItem("sine qua non", "Indispensable essential prerequisite", "Noun", "Trust remains the sine qua non of diplomacy."),
                VocabItem("recalcitrant", "Stubbornly resisting authority or discipline", "Adjective", "Even recalcitrant factions joined the final truce.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Were", "it", "not", "for", "candor,", "errors", "would", "multiply."), listOf("Was", "unless"), "Express an elevated hypothetical condition", "'Were it not for...' omits 'if' formally."),
                SentencePattern(listOf("The", "simpler", "the", "rule,", "the", "swifter", "compliance."), listOf("simplest", "more"), "Construct a tight double comparative", "Keep parallel 'The + comp..., the + comp...'."),
                SentencePattern(listOf("Lest", "memories", "fade,", "chroniclers", "preserved", "every", "letter."), listOf("Unless", "fading"), "Explain preventive preservation using 'lest'", "'Lest' means 'for fear that'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "c2_mastery",
            title = "Executive & Philosophical Nuance",
            levelLabel = "Level C2",
            subtitle = "Subjunctive mastery, fine lexical distinctions & register",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("magnanimous", "Noble and generous in forgiving rivals", "Adjective", "The champion offered a magnanimous tribute in victory."),
                VocabItem("cursory", "Hasty and lacking thorough depth", "Adjective", "Even a cursory reading reveals two errors."),
                VocabItem("tantamount", "Virtually equivalent in effect or seriousness", "Adjective", "Silence was tantamount to tacit approval."),
                VocabItem("inexorable", "Impossible to halt or persuade otherwise", "Adjective", "Demographic trends exert an inexorable pull."),
                VocabItem("obfuscate", "Deliberately render obscure or confusing", "Verb", "Dense legalese should never obfuscate basic rights."),
                VocabItem("ephemeral", "Lasting for only a fleeting moment", "Adjective", "Seasonal viral trends are notoriously ephemeral.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Be", "that", "as", "it", "may,", "integrity", "prevails."), listOf("Though", "was"), "Concede a claim before affirming principle", "Fixed formula: 'Be that as it may'."),
                SentencePattern(listOf("Suffice", "it", "to", "say", "precedent", "held", "firm."), listOf("Sufficient", "says"), "Introduce a concise summary idiomatically", "'Suffice it to say...' opens concise conclusions."),
                SentencePattern(listOf("Far", "from", "resolving", "tensions,", "the", "memo", "deepened", "doubt."), listOf("resolve", "to"), "Contrast expected resolution with deeper doubt", "'Far from + V-ing' emphasizes the opposite result.")
            )
        )
    )
}
