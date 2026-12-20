package com.example.data

enum class EnglishPlacementLevel(
    val code: String,
    val badge: String,
    val titleTr: String,
    val subtitleTr: String,
    val sampleEnglish: String,
    val targetUnitOrder: Int
) {
    STARTER(
        code = "STARTER",
        badge = "0",
        titleTr = "Sıfırdan Başla",
        subtitleTr = "Hiç İngilizce bilmiyorum veya en baştan sağlam temel kurmak istiyorum.",
        sampleEnglish = "\"Hello, nice to meet you!\"",
        targetUnitOrder = 1
    ),
    A1(
        code = "A1",
        badge = "A1",
        titleTr = "A1 • Başlangıç",
        subtitleTr = "Temel selamlaşma ve günlük kelimeleri biliyorum, cümle yapısını zorlaştırarak pekiştireceğim.",
        sampleEnglish = "\"Despite the early hour, she rarely misses her morning commute.\"",
        targetUnitOrder = 1
    ),
    A2(
        code = "A2",
        badge = "A2",
        titleTr = "A2 • Temel Seviye",
        subtitleTr = "Günlük konuşmaları kurabiliyorum. A1'i atla, doğrudan A2 ile başla!",
        sampleEnglish = "\"Had I left five minutes earlier, I wouldn't have missed the ferry.\"",
        targetUnitOrder = 5
    ),
    B1(
        code = "B1",
        badge = "B1",
        titleTr = "B1 • Orta Seviye",
        subtitleTr = "Zaman kiplerini ve iş/seyahat dilini anlıyorum. A1–A2'yi atla, B1'den devam et!",
        sampleEnglish = "\"Provided that the proposal meets our criteria, we'll proceed.\"",
        targetUnitOrder = 9
    ),
    B2(
        code = "B2",
        badge = "B2",
        titleTr = "B2 • Orta-Üstü",
        subtitleTr = "Karmaşık cümleler ve deyimleri çözebiliyorum. A1–B1'i atla, B2'den devam et!",
        sampleEnglish = "\"Much as I appreciate the gesture, the terms remain untenable.\"",
        targetUnitOrder = 13
    ),
    C1(
        code = "C1",
        badge = "C1",
        titleTr = "C1 • İleri Seviye",
        subtitleTr = "Akıcı konuşuyor, devrik yapı ve akademik İngilizce arıyorum. C1'den başla!",
        sampleEnglish = "\"Seldom have I encountered such an incisive yet nuanced critique.\"",
        targetUnitOrder = 17
    ),
    C2(
        code = "C2",
        badge = "C2",
        titleTr = "C2 • Uzmanlık Düzeyi",
        subtitleTr = "Üst düzey deyimler, ince anlam farkları ve edebi sözdizimiyle kendini sına!",
        sampleEnglish = "\"Were it not for his laconic brevity, the treatise might seem pedantic.\"",
        targetUnitOrder = 20
    );

    companion object {
        fun fromCode(raw: String?): EnglishPlacementLevel {
            return entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: STARTER
        }

        fun preCompletedLessonIds(course: CourseData, level: EnglishPlacementLevel): Set<String> {
            if (level.targetUnitOrder <= 1) return emptySet()
            return course.units
                .filter { it.order < level.targetUnitOrder }
                .flatMap { it.lessons }
                .map { it.id }
                .toSet()
        }
    }
}
