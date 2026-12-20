package com.example.data

import kotlin.random.Random

data class VocabItem(
    val target: String,
    val meaningEn: String,
    val pos: String,
    val example: String,
    val acceptExtra: List<String> = emptyList()
)

data class SentencePattern(
    val tokens: List<String>,
    val distractors: List<String>,
    val promptEn: String,
    val tip: String
) {
    val fullText: String
        get() = tokens.joinToString(" ")
}

data class TopicUnitSpec(
    val idSuffix: String,
    val title: String,
    val levelLabel: String,
    val subtitle: String,
    val accent: UnitAccent,
    val vocab: List<VocabItem>,
    val sentences: List<SentencePattern>
)

object CurriculumExpansionEngine {

    const val MIN_SECTIONS_PER_LESSON = 12
    private const val STAGES_PER_UNIT = 10

    private val stageArchetypes = listOf(
        "Core Vocabulary" to LessonIcon.BOOK,
        "Meaning & Recall" to LessonIcon.CHAT,
        "Listening Lab" to LessonIcon.HAND_WAVE,
        "Sentence Builder" to LessonIcon.PEOPLE,
        "Context Cloze" to LessonIcon.COFFEE,
        "Speed Matching" to LessonIcon.BOLT,
        "Dictation Sprint" to LessonIcon.CLOCK,
        "Grammar Nuance" to LessonIcon.STAR,
        "Real-Life Dialogue" to LessonIcon.CHAT,
        "Unit Mastery Test" to LessonIcon.TROPHY
    )

    private val stageArchetypesTr = listOf(
        "Temel Kelimeler" to LessonIcon.BOOK,
        "Anlam ve Hatırlama" to LessonIcon.CHAT,
        "Dinleme Pratiği" to LessonIcon.HAND_WAVE,
        "Cümle Kurulumu" to LessonIcon.PEOPLE,
        "Boşluk Tamamlama" to LessonIcon.COFFEE,
        "Hızlı Eşleştirme" to LessonIcon.BOLT,
        "Dikte ve Yazım" to LessonIcon.CLOCK,
        "Dil Bilgisi Pekiştirme" to LessonIcon.STAR,
        "Günlük Diyalog" to LessonIcon.CHAT,
        "Ünite Ustalık Sınavı" to LessonIcon.TROPHY
    )

    fun padUnitsLessonsToMinSections(
        units: List<UnitData>,
        languageCode: String,
        languageLabel: String,
        specs: List<TopicUnitSpec>,
        minSections: Int = MIN_SECTIONS_PER_LESSON
    ): List<UnitData> {
        val allVocab = specs.flatMap { it.vocab }
        val allSentences = specs.flatMap { it.sentences }
        return units.map { unit ->
            val paddedLessons = unit.lessons.mapIndexed { lIdx, lesson ->
                if (lesson.exercises.size >= minSections) {
                    lesson
                } else {
                    val extras = buildLessonExercises(
                        langCode = languageCode,
                        languageLabel = languageLabel,
                        unitKey = unit.id,
                        lessonOrder = lesson.order.coerceAtLeast(lIdx + 1),
                        unitVocab = allVocab.drop((unit.order * 3 + lIdx) % allVocab.size.coerceAtLeast(1)).ifEmpty { allVocab },
                        unitSentences = allSentences.drop((unit.order + lIdx) % allSentences.size.coerceAtLeast(1)).ifEmpty { allSentences },
                        globalVocab = allVocab,
                        startIndex = lesson.exercises.size,
                        totalNeeded = minSections,
                        idPrefix = "${lesson.id}_pad"
                    )
                    lesson.copy(exercises = lesson.exercises + extras)
                }
            }
            unit.copy(lessons = paddedLessons)
        }
    }

    fun generateUnits(
        languageCode: String,
        languageLabel: String,
        specs: List<TopicUnitSpec>,
        startingOrder: Int,
        isTurkishFocus: Boolean = false
    ): List<UnitData> {
        val globalVocab = specs.flatMap { it.vocab }
        return specs.mapIndexed { uIndex, spec ->
            val unitOrder = startingOrder + uIndex
            val unitId = "${languageCode}_exp_${spec.idSuffix}"
            val flashcards = spec.vocab.take(6).mapIndexed { fIdx, v ->
                FlashcardItem(
                    id = "${unitId}_fc_${fIdx + 1}",
                    term = v.target,
                    partOfSpeech = v.pos,
                    meaning = v.meaningEn,
                    exampleSentence = v.example
                )
            }

            val lessons = (1..STAGES_PER_UNIT).map { stageNum ->
                val (stageName, stageIcon) = if (isTurkishFocus) {
                    stageArchetypesTr[(stageNum - 1) % stageArchetypesTr.size]
                } else {
                    stageArchetypes[(stageNum - 1) % stageArchetypes.size]
                }
                val lessonId = "${unitId}_s$stageNum"
                val difficultyBonus = ((unitOrder - 1) * 2).coerceAtMost(40) + stageNum * 2
                val rotatedVocab = rotateList(spec.vocab, stageNum - 1)
                val rotatedSentences = rotateList(spec.sentences, stageNum - 1)

                val exercises = buildLessonExercises(
                    langCode = languageCode,
                    languageLabel = languageLabel,
                    unitKey = unitId,
                    lessonOrder = stageNum,
                    unitVocab = rotatedVocab,
                    unitSentences = rotatedSentences,
                    globalVocab = globalVocab,
                    startIndex = 0,
                    totalNeeded = MIN_SECTIONS_PER_LESSON,
                    idPrefix = lessonId
                )

                LessonData(
                    id = lessonId,
                    unitId = unitId,
                    order = stageNum,
                    title = "${spec.levelLabel} • $stageName",
                    description = "${spec.title} (${stageNum}/$STAGES_PER_UNIT)",
                    xpReward = 25 + difficultyBonus,
                    coinReward = 15 + (stageNum * 2),
                    icon = stageIcon,
                    exercises = exercises
                )
            }

            UnitData(
                id = unitId,
                order = unitOrder,
                title = spec.title,
                levelLabel = spec.levelLabel,
                subtitle = spec.subtitle,
                accent = spec.accent,
                flashcards = flashcards,
                lessons = lessons
            )
        }
    }

    /**
     * Generates +520 (52 mastery units x 10 stages) progressive levels per language
     * spanning A1+ -> C2 Mastery Sprint, Context Lab, Dialogue Drills & Grand Marathon.
     */
    fun generateMasteryExpansionUnits(
        languageCode: String,
        languageLabel: String,
        specs: List<TopicUnitSpec>,
        startingOrder: Int,
        unitsToAdd: Int = 52,
        isTurkishFocus: Boolean = false
    ): List<UnitData> {
        if (specs.isEmpty() || unitsToAdd <= 0) return emptyList()
        val globalVocab = specs.flatMap { it.vocab }
        val masteryTiers = if (isTurkishFocus) {
            listOf("Hız Kampı", "Bağlam Atölyesi", "Akıcılık Pratiği", "Uzman Maratonu")
        } else {
            listOf("Sprint Review", "Context Lab", "Fluency Drill", "Mastery Marathon")
        }
        val levelBands = listOf("Level A1+", "Level A2+", "Level B1+", "Level B2+", "Level C1+", "Level C2")

        return (0 until unitsToAdd).map { idx ->
            val spec = specs[idx % specs.size]
            val cycle = idx / specs.size
            val unitOrder = startingOrder + idx
            val tierTag = masteryTiers[(idx + cycle) % masteryTiers.size]
            val bandLabel = levelBands[(idx * levelBands.size) / unitsToAdd]
            val unitId = "${languageCode}_m500_u${idx + 1}"

            val rotatedUnitVocab = rotateList(spec.vocab, idx + cycle + 1)
            val rotatedSentences = rotateList(spec.sentences, idx + cycle + 1)
            val flashcards = rotatedUnitVocab.take(5).mapIndexed { fIdx, v ->
                FlashcardItem(
                    id = "${unitId}_fc_${fIdx + 1}",
                    term = v.target,
                    partOfSpeech = v.pos,
                    meaning = v.meaningEn,
                    exampleSentence = v.example
                )
            }

            val lessons = (1..STAGES_PER_UNIT).map { stageNum ->
                val (stageName, stageIcon) = if (isTurkishFocus) {
                    stageArchetypesTr[(stageNum + idx - 1) % stageArchetypesTr.size]
                } else {
                    stageArchetypes[(stageNum + idx - 1) % stageArchetypes.size]
                }
                val lessonId = "${unitId}_s$stageNum"
                val difficultyBonus = ((idx * 2) + stageNum * 2).coerceAtMost(80)
                val stageVocab = rotateList(rotatedUnitVocab, stageNum)
                val stageSentences = rotateList(rotatedSentences, stageNum)

                val exercises = buildLessonExercises(
                    langCode = languageCode,
                    languageLabel = languageLabel,
                    unitKey = unitId,
                    lessonOrder = stageNum + idx,
                    unitVocab = stageVocab,
                    unitSentences = stageSentences,
                    globalVocab = globalVocab,
                    startIndex = 0,
                    totalNeeded = MIN_SECTIONS_PER_LESSON,
                    idPrefix = lessonId
                )

                LessonData(
                    id = lessonId,
                    unitId = unitId,
                    order = stageNum,
                    title = "$bandLabel • $stageName",
                    description = "${spec.title} ($tierTag ${stageNum}/$STAGES_PER_UNIT)",
                    xpReward = 30 + difficultyBonus,
                    coinReward = 18 + (stageNum * 2),
                    icon = stageIcon,
                    exercises = exercises
                )
            }

            UnitData(
                id = unitId,
                order = unitOrder,
                title = "${spec.title} • $tierTag #${idx + 1}",
                levelLabel = bandLabel,
                subtitle = "${spec.subtitle} ($tierTag)",
                accent = UnitAccent.entries[idx % UnitAccent.entries.size],
                flashcards = flashcards,
                lessons = lessons
            )
        }
    }

    private fun buildLessonExercises(
        langCode: String,
        languageLabel: String,
        unitKey: String,
        lessonOrder: Int,
        unitVocab: List<VocabItem>,
        unitSentences: List<SentencePattern>,
        globalVocab: List<VocabItem>,
        startIndex: Int,
        totalNeeded: Int,
        idPrefix: String
    ): List<Exercise> {
        val result = mutableListOf<Exercise>()
        val seedBase = (unitKey.hashCode() * 31) + (lessonOrder * 97)

        for (step in startIndex until totalNeeded) {
            val rng = Random(seedBase + step * 131)
            val vocab = unitVocab[(step + lessonOrder) % unitVocab.size]
            val sentence = unitSentences[(step + lessonOrder) % unitSentences.size]
            val exId = "${idPrefix}_ex_${step + 1}"

            val exercise: Exercise = when (step % 6) {
                0 -> buildMeaningMc(
                    exId = exId,
                    languageLabel = languageLabel,
                    vocab = vocab,
                    distractorPool = globalVocab,
                    rng = rng
                )
                1 -> buildTapMatch(
                    exId = exId,
                    languageLabel = languageLabel,
                    unitVocab = unitVocab,
                    globalVocab = globalVocab,
                    offset = step + lessonOrder,
                    rng = rng
                )
                2 -> buildWordBank(
                    exId = exId,
                    languageLabel = languageLabel,
                    sentence = sentence,
                    rng = rng
                )
                3 -> buildFillBlank(
                    exId = exId,
                    languageLabel = languageLabel,
                    vocab = vocab,
                    langCode = langCode
                )
                4 -> buildListeningChoice(
                    exId = exId,
                    languageLabel = languageLabel,
                    vocab = vocab,
                    distractorPool = globalVocab,
                    rng = rng
                )
                else -> if (step % 12 == 5) {
                    buildReverseMc(
                        exId = exId,
                        languageLabel = languageLabel,
                        vocab = vocab,
                        distractorPool = globalVocab,
                        rng = rng
                    )
                } else {
                    buildListeningDictation(
                        exId = exId,
                        sentence = sentence
                    )
                }
            }
            result += exercise
        }
        return result
    }

    private fun buildMeaningMc(
        exId: String,
        languageLabel: String,
        vocab: VocabItem,
        distractorPool: List<VocabItem>,
        rng: Random
    ): MultipleChoiceExercise {
        val distractors = distractorPool
            .asSequence()
            .filter { it.meaningEn != vocab.meaningEn }
            .map { it.meaningEn }
            .distinct()
            .shuffled(rng)
            .take(3)
            .toList()
        val rawOptions = (listOf(vocab.meaningEn) + distractors).distinct()
        val padded = if (rawOptions.size < 4) {
            rawOptions + listOf("Good evening", "Tomorrow morning", "Quiet room", "Quick answer")
                .filter { it !in rawOptions }
                .take(4 - rawOptions.size)
        } else {
            rawOptions
        }
        val shuffled = padded.shuffled(rng)
        val correctIdx = shuffled.indexOf(vocab.meaningEn).coerceAtLeast(0)
        return MultipleChoiceExercise(
            id = exId,
            prompt = "Choose the accurate meaning for this $languageLabel expression:",
            highlightedWord = vocab.target,
            audioText = cleanAudioText(vocab.target),
            options = shuffled,
            correctIndex = correctIdx,
            explanation = "\"${vocab.target}\" (${vocab.pos}) means \"${vocab.meaningEn}\". Example: ${vocab.example}"
        )
    }

    private fun buildReverseMc(
        exId: String,
        languageLabel: String,
        vocab: VocabItem,
        distractorPool: List<VocabItem>,
        rng: Random
    ): MultipleChoiceExercise {
        val distractors = distractorPool
            .asSequence()
            .filter { it.target != vocab.target }
            .map { it.target }
            .distinct()
            .shuffled(rng)
            .take(3)
            .toList()
        val rawOptions = (listOf(vocab.target) + distractors).distinct()
        val padded = if (rawOptions.size < 4) {
            rawOptions + listOf("Option A", "Option B", "Option C")
                .filter { it !in rawOptions }
                .take(4 - rawOptions.size)
        } else {
            rawOptions
        }
        val shuffled = padded.shuffled(rng)
        val correctIdx = shuffled.indexOf(vocab.target).coerceAtLeast(0)
        return MultipleChoiceExercise(
            id = exId,
            prompt = "Select the matching $languageLabel phrase for \"${vocab.meaningEn}\":",
            highlightedWord = vocab.meaningEn,
            audioText = cleanAudioText(vocab.target),
            options = shuffled,
            correctIndex = correctIdx,
            explanation = "\"${vocab.meaningEn}\" is expressed as \"${vocab.target}\"."
        )
    }

    private fun buildTapMatch(
        exId: String,
        languageLabel: String,
        unitVocab: List<VocabItem>,
        globalVocab: List<VocabItem>,
        offset: Int,
        rng: Random
    ): TapMatchExercise {
        val candidates = (rotateList(unitVocab, offset) + globalVocab.shuffled(rng))
            .distinctBy { it.target }
            .distinctBy { it.meaningEn }
            .take(4)
        val pairs = candidates.mapIndexed { idx, v ->
            TapMatchPair(
                id = "${exId}_p$idx",
                promptWord = v.target,
                matchMeaning = v.meaningEn
            )
        }
        return TapMatchExercise(
            id = exId,
            prompt = "Match all 4 $languageLabel expressions with their meanings:",
            pairs = pairs,
            explanation = "Associating terms directly with meanings reinforces fast recall across $languageLabel."
        )
    }

    private fun buildWordBank(
        exId: String,
        languageLabel: String,
        sentence: SentencePattern,
        rng: Random
    ): WordBankExercise {
        val bank = (sentence.tokens + sentence.distractors.take(2)).shuffled(rng)
        return WordBankExercise(
            id = exId,
            prompt = "Assemble the $languageLabel sentence in natural word order:",
            sourcePrompt = sentence.promptEn,
            wordBank = bank,
            correctSequence = sentence.tokens,
            audioText = cleanAudioText(sentence.fullText),
            explanation = "${sentence.tip} Sentence: \"${sentence.fullText}\""
        )
    }

    private fun buildFillBlank(
        exId: String,
        languageLabel: String,
        vocab: VocabItem,
        langCode: String
    ): FillInBlankExercise {
        val baseTerm = cleanAudioText(vocab.target)
        val parenRoman = Regex("""\(([^)]+)\)""").find(vocab.target)?.groupValues?.getOrNull(1)?.trim()
        val acceptable = (listOfNotNull(baseTerm, vocab.target, parenRoman) + vocab.acceptExtra)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()

        val firstWord = baseTerm.split(" ").firstOrNull().orEmpty()
        val hintText = if (firstWord.length >= 2) {
            "Starts with '${firstWord.take(2)}...' (${vocab.pos})"
        } else {
            vocab.pos
        }

        val sentenceDisplay = vocab.example
        val idx = sentenceDisplay.indexOf(baseTerm, ignoreCase = true)
        val (before, after, answers) = if (idx >= 0 && baseTerm.length >= 2 && langCode != "ja" && langCode != "ar") {
            val b = sentenceDisplay.substring(0, idx)
            val a = sentenceDisplay.substring(idx + baseTerm.length)
            Triple(b, a, acceptable)
        } else {
            Triple(
                "Type the $languageLabel expression for \"${vocab.meaningEn}\": ",
                "",
                acceptable
            )
        }

        return FillInBlankExercise(
            id = exId,
            prompt = "Complete the $languageLabel expression:",
            sentenceBefore = before,
            sentenceAfter = after,
            acceptedAnswers = answers,
            hint = hintText,
            audioText = cleanAudioText(vocab.example.ifBlank { baseTerm }),
            explanation = "The expected phrase is \"$baseTerm\" (${vocab.meaningEn})."
        )
    }

    private fun buildListeningChoice(
        exId: String,
        languageLabel: String,
        vocab: VocabItem,
        distractorPool: List<VocabItem>,
        rng: Random
    ): ListeningExercise {
        val targetClean = cleanAudioText(vocab.target)
        val distractors = distractorPool
            .asSequence()
            .map { cleanAudioText(it.target) }
            .filter { it != targetClean }
            .distinct()
            .shuffled(rng)
            .take(3)
            .toList()
        val rawOptions = (listOf(targetClean) + distractors).distinct()
        val shuffled = rawOptions.shuffled(rng)
        return ListeningExercise(
            id = exId,
            prompt = "Listen to the $languageLabel audio and select the exact phrase:",
            audioText = targetClean,
            mode = ListeningMode.CHOICE,
            options = shuffled,
            correctAnswer = targetClean,
            explanation = "Audio played: \"$targetClean\" — ${vocab.meaningEn}."
        )
    }

    private fun buildListeningDictation(
        exId: String,
        sentence: SentencePattern
    ): ListeningExercise {
        val clean = cleanAudioText(sentence.fullText)
            .replace(Regex("[.!?¿¡]+$"), "")
            .trim()
        val wordCount = clean.split(" ").size
        val firstWord = clean.split(" ").firstOrNull().orEmpty()
        return ListeningExercise(
            id = exId,
            prompt = "Listen carefully and type what you hear:",
            audioText = clean,
            mode = ListeningMode.TYPE_WHAT_YOU_HEAR,
            correctAnswer = clean,
            hint = "$wordCount word(s); starts with \"$firstWord\" (${sentence.promptEn})",
            explanation = "Spoken sentence: \"$clean\" — ${sentence.promptEn}."
        )
    }

    private fun cleanAudioText(raw: String): String {
        val parenIdx = raw.indexOf(" (")
        return if (parenIdx > 0) {
            raw.substring(0, parenIdx).trim()
        } else {
            raw.trim()
        }
    }

    private fun <T> rotateList(items: List<T>, shift: Int): List<T> {
        if (items.isEmpty()) return items
        val s = ((shift % items.size) + items.size) % items.size
        return items.drop(s) + items.take(s)
    }
}
