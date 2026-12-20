package com.example.data

enum class StoreCoinItemId(
    val id: String,
    val titleTr: String,
    val titleEn: String,
    val subtitleTr: String,
    val subtitleEn: String,
    val coinCost: Int,
    val accessoryKey: String? = null
) {
    REFILL_HEARTS(
        id = "coin_refill_hearts",
        titleTr = "Tam Kalp Yenileme",
        titleEn = "Full Heart Refill",
        subtitleTr = "Kalplerini anında 5/5 doldurur ve yarım hata sayacını sıfırlar.",
        subtitleEn = "Instantly restores all 5 hearts and clears partial miss damage.",
        coinCost = 30
    ),
    STREAK_FREEZE(
        id = "coin_streak_freeze",
        titleTr = "Seri Koruma Kalkanı",
        titleEn = "Streak Freeze Shield",
        subtitleTr = "Bir gün ders kaçırsan bile günlük serini otomatik korur.",
        subtitleEn = "Automatically protects your daily streak if you miss a day.",
        coinCost = 50
    ),
    XP_BOOST_PACK(
        id = "coin_xp_boost",
        titleTr = "2x XP İksiri (3 Ders)",
        titleEn = "2x XP Potion (3 Lessons)",
        subtitleTr = "Sonraki 3 ders veya hız turunda kazandığın XP'yi ikiye katlar!",
        subtitleEn = "Doubles all XP earned across your next 3 lessons or blitz runs!",
        coinCost = 45
    ),
    BONUS_HINT_PACK(
        id = "coin_hint_pack",
        titleTr = "Süper İpucu Çantası (+5)",
        titleEn = "Super Hint Pack (+5)",
        subtitleTr = "Zor aşamalarda ekstra ipucu ve her kullanımda +10 XP kazandırır.",
        subtitleEn = "Adds 5 bonus hint charges that also award +10 XP on use.",
        coinCost = 35
    ),
    CLUB_BOOST_PACK(
        id = "coin_club_boost",
        titleTr = "2x Kulüp Puan Ateşi (3 Oyun)",
        titleEn = "2x Club Points Flame (3 Games)",
        subtitleTr = "Oyun Salonundaki sonraki 3 oyunda kulübüne 2 kat puan kazandırır.",
        subtitleEn = "Doubles Club leaderboard points on your next 3 arcade games.",
        coinCost = 60
    ),
    MASCOT_CROWN(
        id = "coin_mascot_crown",
        titleTr = "Maskot Kostümü: Altın Taç",
        titleEn = "Mascot Outfit: Gold Crown",
        subtitleTr = "Maskot Hoppy için parlak kraliyet altın tacı açar.",
        subtitleEn = "Unlocks a shiny golden crown accessory for Mascot Hoppy.",
        coinCost = 75,
        accessoryKey = "crown"
    ),
    MASCOT_SUNGLASSES(
        id = "coin_mascot_glasses",
        titleTr = "Maskot Kostümü: Yıldız Gözlük",
        titleEn = "Mascot Outfit: Star Shades",
        subtitleTr = "Maskot Hoppy'ye havalı güneş gözlüğü takar.",
        subtitleEn = "Unlocks cool aviator sunglasses for Mascot Hoppy.",
        coinCost = 75,
        accessoryKey = "sunglasses"
    ),
    MASCOT_BOWTIE(
        id = "coin_mascot_bowtie",
        titleTr = "Maskot Kostümü: Papyon",
        titleEn = "Mascot Outfit: Dapper Bowtie",
        subtitleTr = "Maskot Hoppy'ye şık kırmızı papyon kazandırır.",
        subtitleEn = "Unlocks a stylish crimson bowtie for Mascot Hoppy.",
        coinCost = 65,
        accessoryKey = "bowtie"
    );

    companion object {
        fun fromId(id: String): StoreCoinItemId? = entries.firstOrNull { it.id == id }
    }
}

enum class StoreSubscriptionSku(
    val skuId: String,
    val titleTr: String,
    val titleEn: String,
    val monthlyPriceTry: Long,
    val oldPriceTry: Long?,
    val inflationBadgeTr: String,
    val targetPlanTier: PlanTier?,
    val unlocksPrivateLessons: Boolean,
    val welcomeCoinsBonus: Int
) {
    PRIVATE_LESSONS(
        skuId = "lingohop_private_lessons_monthly",
        titleTr = "Maskot Özel Ders Pass",
        titleEn = "Mascot Private Lessons Pass",
        monthlyPriceTry = 15L,
        oldPriceTry = null,
        inflationBadgeTr = "ÖĞRENCİ SABİT FİYATI • ₺15/AY",
        targetPlanTier = null,
        unlocksPrivateLessons = true,
        welcomeCoinsBonus = 100
    ),
    PLUS_GAMEPASS(
        skuId = "lingohop_plus_gamepass_monthly",
        titleTr = "LingoHop Plus Aboneliği",
        titleEn = "LingoHop Plus Subscription",
        monthlyPriceTry = 59L,
        oldPriceTry = 20L,
        inflationBadgeTr = "2026 ENFLASYON GÜNCELLEMESİ",
        targetPlanTier = PlanTier.PLUS,
        unlocksPrivateLessons = false,
        welcomeCoinsBonus = 200
    ),
    PRO_GAMEPASS(
        skuId = "lingohop_pro_gamepass_monthly",
        titleTr = "Premium Pro Gamepass",
        titleEn = "Premium Pro Gamepass",
        monthlyPriceTry = 119L,
        oldPriceTry = 20L,
        inflationBadgeTr = "ESKİ ₺20 → ENFLASYON UYARLAMALI",
        targetPlanTier = PlanTier.PRO,
        unlocksPrivateLessons = true,
        welcomeCoinsBonus = 500
    );

    companion object {
        fun fromSku(skuId: String?): StoreSubscriptionSku? = entries.firstOrNull { it.skuId == skuId }
    }
}
