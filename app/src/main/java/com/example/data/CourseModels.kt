package com.example.data

enum class UnitAccent {
    ROYAL_BLUE,
    INDIGO,
    TEAL
}

enum class LessonIcon {
    HAND_WAVE,
    PEOPLE,
    CHAT,
    COFFEE,
    CLOCK,
    STAR,
    BOOK,
    BOLT,
    TROPHY
}

enum class ListeningMode {
    CHOICE,
    TYPE_WHAT_YOU_HEAR
}

data class FlashcardItem(
    val id: String,
    val term: String,
    val partOfSpeech: String,
    val meaning: String,
    val exampleSentence: String
)

data class TapMatchPair(
    val id: String,
    val promptWord: String,
    val matchMeaning: String
)

data class CourseUiStrings(
    val openingTitle: String,
    val openingSubtitle: String,
    val openingStartButton: String,
    val homeGreeting: String,
    val unitsSectionTitle: String,
    val stageGridTitleSuffix: String,
    val flashcardsButtonLabel: String,
    val matchPracticeButtonLabel: String,
    val stageLabelPrefix: String,
    val lockedLabel: String,
    val checkAnswerLabel: String,
    val nextExerciseLabel: String,
    val finishLessonLabel: String,
    val correctBannerTitle: String,
    val incorrectBannerTitle: String,
    val listeningNormalLabel: String,
    val listeningSlowLabel: String,
    val typeAnswerPlaceholder: String,
    val wordBankTapHint: String,
    val tapMatchHint: String,
    val lessonCompleteTitle: String,
    val lessonCompleteSubtitle: String,
    val lessonEffortTitle: String,
    val lessonEffortSubtitle: String,
    val xpEarnedLabel: String,
    val coinsEarnedLabel: String,
    val accuracyLabel: String,
    val backToStagesLabel: String,
    val refillAndRetryLabel: String,
    val refillHeartsLabel: String
)

data class CourseData(
    val languageCode: String,
    val languageName: String,
    val badgeLabel: String,
    val flagEmoji: String,
    val uiStrings: CourseUiStrings,
    val units: List<UnitData>
)

data class UnitData(
    val id: String,
    val order: Int,
    val title: String,
    val levelLabel: String,
    val subtitle: String,
    val accent: UnitAccent,
    val flashcards: List<FlashcardItem>,
    val lessons: List<LessonData>
)

data class LessonData(
    val id: String,
    val unitId: String,
    val order: Int,
    val title: String,
    val description: String,
    val xpReward: Int,
    val coinReward: Int,
    val icon: LessonIcon,
    val exercises: List<Exercise>
)

sealed interface Exercise {
    val id: String
    val prompt: String
    val explanation: String
}

data class MultipleChoiceExercise(
    override val id: String,
    override val prompt: String,
    val highlightedWord: String? = null,
    val audioText: String? = null,
    val options: List<String>,
    val correctIndex: Int,
    override val explanation: String
) : Exercise

data class WordBankExercise(
    override val id: String,
    override val prompt: String,
    val sourcePrompt: String,
    val wordBank: List<String>,
    val correctSequence: List<String>,
    val audioText: String? = null,
    override val explanation: String
) : Exercise

data class FillInBlankExercise(
    override val id: String,
    override val prompt: String,
    val sentenceBefore: String,
    val sentenceAfter: String,
    val acceptedAnswers: List<String>,
    val hint: String? = null,
    val audioText: String? = null,
    override val explanation: String
) : Exercise

data class ListeningExercise(
    override val id: String,
    override val prompt: String,
    val audioText: String,
    val mode: ListeningMode,
    val options: List<String> = emptyList(),
    val correctAnswer: String,
    val hint: String? = null,
    override val explanation: String
) : Exercise

data class TapMatchExercise(
    override val id: String,
    override val prompt: String,
    val pairs: List<TapMatchPair>,
    override val explanation: String
) : Exercise

object CourseRegistry {
    private const val MAX_CACHED_EXTRA_COURSES = 2

    val allLanguageMetas: List<CourseMeta> = GlobalLanguagesCatalog.allLanguageMetas

    private val metaByCode: Map<String, CourseMeta> =
        allLanguageMetas.associateBy { it.languageCode }

    private val cacheLock = Any()
    private val courseCache = object : LinkedHashMap<String, CourseData>(4, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, CourseData>?): Boolean {
            return size > MAX_CACHED_EXTRA_COURSES
        }
    }

    fun getMeta(languageCode: String): CourseMeta? {
        return metaByCode[languageCode.lowercase()]
    }

    fun getCourse(languageCode: String): CourseData {
        val code = languageCode.lowercase()
        if (code == "en") return EnglishCourseData.course

        synchronized(cacheLock) {
            courseCache[code]?.let { return it }
        }

        val built = buildCourse(code) ?: return EnglishCourseData.course
        synchronized(cacheLock) {
            courseCache[code] = built
        }
        return built
    }

    fun buildCourseForInspection(languageCode: String): CourseData {
        val code = languageCode.lowercase()
        return buildCourse(code) ?: EnglishCourseData.course
    }

    private fun buildCourse(code: String): CourseData? {
        return when (code) {
            "en" -> EnglishCourseData.course
            "tr" -> WorldCoursesData.buildTurkishCourse()
            "es" -> WorldCoursesData.buildSpanishCourse()
            "fr" -> WorldCoursesData.buildFrenchCourse()
            "de" -> WorldCoursesData.buildGermanCourse()
            "ar" -> WorldCoursesData.buildArabicCourse()
            "ja" -> WorldCoursesData.buildJapaneseCourse()
            else -> if (GlobalLanguagesCatalog.hasExtraLanguage(code)) {
                GlobalLanguagesCatalog.buildExtraCourse(code)
            } else {
                null
            }
        }
    }
}

