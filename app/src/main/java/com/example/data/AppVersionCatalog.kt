package com.example.data

import com.example.BuildConfig

data class AppReleaseNote(
    val versionName: String,
    val versionCode: Int,
    val dateLabel: String,
    val titleTr: String,
    val titleEn: String,
    val highlightsTr: List<String>,
    val highlightsEn: List<String>
)

/**
 * In-app version catalog so learners and APK testers can always see which version
 * they are running and what changed across releases from v1.0 onward.
 */
object AppVersionCatalog {
    val currentVersionName: String
        get() = BuildConfig.VERSION_NAME.ifBlank { "1.0" }

    val currentVersionCode: Int
        get() = BuildConfig.VERSION_CODE.coerceAtLeast(1)

    val releases: List<AppReleaseNote> = listOf(
        AppReleaseNote(
            versionName = "1.0 (Güncel)",
            versionCode = 1,
            dateLabel = "Güncel Yapı",
            titleTr = "Gerçek İnsan Sesi, Sade Açılış ve Güncelleme Koruması",
            titleEn = "Natural Human Voice, Clean Opening & Upgrade Safety",
            highlightsTr = listOf(
                "Özel Ders ve telaffuz sesleri doğal insan tonuna sahip Gemini ses motoruna yükseltildi (çevrimdışı yedek destekli).",
                "Açılış ekranı sadeleştirildi; gereksiz üst yazılar kaldırılarak yalnızca LingoHop logosu bırakıldı.",
                "Kuralları kabul ettikten sonra doğrudan test yerine sıcak bir karşılama ve isteğe bağlı küçük quiz daveti eklendi.",
                "Sürüm geçişlerinde veri bozulmalarından kaynaklı çökmeleri önleyen güvenli depolama katmanı eklendi.",
                "İnteraktif 3D karakter animasyonları, mikrofondaki kararsızlıklar ve başlangıç çökme sorunları giderildi."
            ),
            highlightsEn = listOf(
                "Upgraded voice playback to natural human-sounding Gemini TTS with offline neural fallback.",
                "Simplified the opening stage to show only the clean LingoHop logo without clutter.",
                "Added a warm welcome greeting after accepting the rules before starting the optional placement quiz.",
                "Added safe preference migration and corruption recovery so APK upgrades preserve progress without crashing.",
                "Fixed microphone stability, startup crashes, and added interactive animated tutor expressions."
            )
        ),
        AppReleaseNote(
            versionName = "0.9",
            versionCode = 0,
            dateLabel = "Önceki Yapı",
            titleTr = "Profil Kişiselleştirme, Forum ve Seviye Tespit Testi",
            titleEn = "Profile Personality, Forum & Placement Quiz",
            highlightsTr = listOf(
                "Özel Ders canlı arama stüdyosu, 20+ mini oyun ve 7 dilde genişletilmiş seviye havuzu eklendi.",
                "Profil fotoğrafı, sosyal bağlantılar, gizli kod bölümü ve topluluk forumu devreye alındı.",
                "Mağaza, görevler sekmesi ve cam efektli alt menü (hotbar) yenilendi."
            ),
            highlightsEn = listOf(
                "Added live Private Lesson studio, 20+ minigames, and expanded courses across 7 languages.",
                "Added profile avatars, social links, secret code redemption, and community forum.",
                "Redesigned Store, separate Quests tab, and liquid-glass bottom navigation bar."
            )
        )
    )

    fun isCompatibleSchema(savedVersion: Int, currentSchemaVersion: Int): Boolean {
        return savedVersion in 0..currentSchemaVersion
    }
}
