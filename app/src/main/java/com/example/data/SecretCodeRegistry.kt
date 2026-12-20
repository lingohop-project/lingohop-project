package com.example.data

import com.example.BuildConfig
import java.util.Locale

enum class SecretCodeEntry(
    val normalizedCode: String,
    val titleTr: String,
    val titleEn: String,
    val coinsReward: Int = 0,
    val xpReward: Int = 0,
    val refillHearts: Boolean = false,
    val streakFreezesReward: Int = 0,
    val xpBoostChargesReward: Int = 0,
    val clubBoostChargesReward: Int = 0,
    val bonusHintPacksReward: Int = 0,
    val unlockAccessoryKey: String? = null,
    val unlockAllGamepasses: Boolean = false,
    val isDebugOnly: Boolean = false
) {
    HOPPY2026(
        normalizedCode = "HOPPY2026",
        titleTr = "Hoppy 2026 Hoş Geldin Paketi (+250 Altın, +100 XP & 5/5 Kalp)",
        titleEn = "Hoppy 2026 Welcome Bundle (+250 Coins, +100 XP & Full Hearts)",
        coinsReward = 250,
        xpReward = 100,
        refillHearts = true
    ),
    GOLD500(
        normalizedCode = "GOLD500",
        titleTr = "500 Altın Hazinesi",
        titleEn = "500 Gold Coin Chest",
        coinsReward = 500
    ),
    KALPFULL(
        normalizedCode = "KALPFULL",
        titleTr = "Tam Kalp Yenileme (5/5) + 2 Seri Koruma Kalkanı",
        titleEn = "Full Hearts (5/5) + 2 Streak Freeze Shields",
        refillHearts = true,
        streakFreezesReward = 2
    ),
    HOPPYCROWN(
        normalizedCode = "HOPPYCROWN",
        titleTr = "Hoppy Kraliyet Altın Tacı + 150 Altın",
        titleEn = "Hoppy Royal Gold Crown + 150 Gold Coins",
        coinsReward = 150,
        unlockAccessoryKey = "crown"
    ),
    LINGOPRO(
        normalizedCode = "LINGOPRO",
        titleTr = "Pro Güçlendirici Paketi (3x 2x XP, 2x Kulüp Puanı, +5 Süper İpucu & +200 XP)",
        titleEn = "Pro Booster Bundle (3x 2x XP, 2x Club Boost, +5 Super Hints & +200 XP)",
        xpReward = 200,
        xpBoostChargesReward = 3,
        clubBoostChargesReward = 2,
        bonusHintPacksReward = 5
    ),
    ARENA100(
        normalizedCode = "ARENA100",
        titleTr = "Oyun Salonu Şampiyon Paketi (+300 Altın & +300 XP)",
        titleEn = "Arcade Champion Bundle (+300 Gold Coins & +300 XP)",
        coinsReward = 300,
        xpReward = 300
    ),
    TT_AIRLINES(
        normalizedCode = "TT_AIRLINES",
        titleTr = "Geliştirici Test Paketi (Tüm Gamepassler + 800 Altın)",
        titleEn = "Developer Test Bundle (All Gamepasses + 800 Coins)",
        coinsReward = 800,
        refillHearts = true,
        unlockAllGamepasses = true,
        isDebugOnly = true
    );

    companion object {
        fun normalize(raw: String): String {
            return raw.trim()
                .replace(" ", "")
                .replace("-", "")
                .replace("_", "")
                .replace("İ", "I")
                .replace("ı", "I")
                .uppercase(Locale.ENGLISH)
        }

        fun findByRawInput(
            raw: String,
            allowDebugCodes: Boolean = BuildConfig.DEBUG
        ): SecretCodeEntry? {
            val normalized = normalize(raw)
            if (normalized.isEmpty()) return null
            val entry = entries.firstOrNull { normalize(it.normalizedCode) == normalized }
                ?: return null
            if (entry.isDebugOnly && !allowDebugCodes) return null
            return entry
        }
    }
}
