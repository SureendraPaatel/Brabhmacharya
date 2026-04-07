package com.domain.model

data class Achievement(
    val id: String,
    val category: AchievementCategory,
    val title: String,
    val description: String,
    val requirement: Int,
    val rarity: AchievementRarity,
    val unlocked: Boolean = false,
    val unlockedDate: Long? = null,
    val iconEmoji: String = "🏆"
)

enum class AchievementCategory(val displayName: String, val emoji: String) {
    STREAK("Streak", "🔥"),
    GROWTH("Growth", "📈"),
    JOURNAL("Journal", "📝"),
    GOAL("Goals", "🎯"),
    SPECIAL("Special", "⭐")
}

enum class AchievementRarity(val displayName: String, val color: Long) {
    COMMON("Common", 0xFF9E9E9E),
    RARE("Rare", 0xFF2196F3),
    EPIC("Epic", 0xFF9C27B0),
    LEGENDARY("Legendary", 0xFFFF9800)
}

/** The full set of achievements seeded on first install. */
object Achievements {
    val all: List<Achievement> = listOf(
        // ── Streak-based ──────────────────────────────────────────────────────
        Achievement("streak_7",   AchievementCategory.STREAK,  "First Week",         "Complete 7 consecutive days",           7,    AchievementRarity.COMMON,    iconEmoji = "🌱"),
        Achievement("streak_14",  AchievementCategory.STREAK,  "Two Weeks Strong",   "Complete 14 consecutive days",          14,   AchievementRarity.COMMON,    iconEmoji = "💪"),
        Achievement("streak_30",  AchievementCategory.STREAK,  "Consistency King",   "Complete 30 consecutive days",          30,   AchievementRarity.RARE,      iconEmoji = "👑"),
        Achievement("streak_50",  AchievementCategory.STREAK,  "Halfway Hero",       "Complete 50 consecutive days",          50,   AchievementRarity.RARE,      iconEmoji = "⚡"),
        Achievement("streak_100", AchievementCategory.STREAK,  "Century Club",       "Complete 100 consecutive days",         100,  AchievementRarity.EPIC,      iconEmoji = "💎"),
        Achievement("streak_200", AchievementCategory.STREAK,  "Iron Will",          "Complete 200 consecutive days",         200,  AchievementRarity.EPIC,      iconEmoji = "🛡️"),
        Achievement("streak_365", AchievementCategory.STREAK,  "Year Warrior",       "Complete 365 consecutive days",         365,  AchievementRarity.LEGENDARY, iconEmoji = "🎊"),
        Achievement("streak_1000",AchievementCategory.STREAK,  "Ultimate Master",    "Complete 1 000 consecutive days",       1000, AchievementRarity.LEGENDARY, iconEmoji = "🙏"),
        // ── Growth-based ──────────────────────────────────────────────────────
        Achievement("growth_110", AchievementCategory.GROWTH,  "Growth Starter",     "Reach 110% habit strength",             110,  AchievementRarity.COMMON,    iconEmoji = "🌿"),
        Achievement("growth_150", AchievementCategory.GROWTH,  "Growth Rocket",      "Reach 150% habit strength",             150,  AchievementRarity.RARE,      iconEmoji = "🚀"),
        Achievement("growth_200", AchievementCategory.GROWTH,  "Growth Legend",      "Reach 200% habit strength",             200,  AchievementRarity.EPIC,      iconEmoji = "🌟"),
        Achievement("growth_500", AchievementCategory.GROWTH,  "Growth God",         "Reach 500% habit strength",             500,  AchievementRarity.LEGENDARY, iconEmoji = "🌈"),
        // ── Journal-based ─────────────────────────────────────────────────────
        Achievement("journal_5",  AchievementCategory.JOURNAL, "First Words",        "Write 5 journal entries",               5,    AchievementRarity.COMMON,    iconEmoji = "✏️"),
        Achievement("journal_10", AchievementCategory.JOURNAL, "Reflective Soul",    "Write 10 journal entries",              10,   AchievementRarity.COMMON,    iconEmoji = "📖"),
        Achievement("journal_50", AchievementCategory.JOURNAL, "Diary Master",       "Write 50 journal entries",              50,   AchievementRarity.RARE,      iconEmoji = "📚"),
        Achievement("journal_100",AchievementCategory.JOURNAL, "Author",             "Write 100 journal entries",             100,  AchievementRarity.EPIC,      iconEmoji = "🖊️"),
        Achievement("journal_365",AchievementCategory.JOURNAL, "Writer Extraordinaire","Write 365 journal entries",           365,  AchievementRarity.LEGENDARY, iconEmoji = "📜"),
        // ── Goal-based ────────────────────────────────────────────────────────
        Achievement("goal_create_3",   AchievementCategory.GOAL, "Goal Setter",      "Create 3 goals",                        3,    AchievementRarity.COMMON,    iconEmoji = "🎯"),
        Achievement("goal_complete_1", AchievementCategory.GOAL, "First Victory",    "Complete your first goal",              1,    AchievementRarity.COMMON,    iconEmoji = "🥇"),
        Achievement("goal_complete_5", AchievementCategory.GOAL, "Goal Achiever",    "Complete 5 goals",                      5,    AchievementRarity.RARE,      iconEmoji = "🏅"),
        Achievement("goal_complete_10",AchievementCategory.GOAL, "Goal Champion",    "Complete 10 goals",                     10,   AchievementRarity.EPIC,      iconEmoji = "🏆"),
        Achievement("goal_complete_25",AchievementCategory.GOAL, "Goal Legend",      "Complete 25 goals",                     25,   AchievementRarity.LEGENDARY, iconEmoji = "👑"),
        // ── Special ───────────────────────────────────────────────────────────
        Achievement("special_checkin_total_10", AchievementCategory.SPECIAL, "Committed",       "Complete 10 total check-ins",          10,   AchievementRarity.COMMON,    iconEmoji = "✅"),
        Achievement("special_checkin_total_50", AchievementCategory.SPECIAL, "Dedicated",       "Complete 50 total check-ins",          50,   AchievementRarity.RARE,      iconEmoji = "⚡"),
        Achievement("special_comeback",         AchievementCategory.SPECIAL, "Comeback Kid",    "Recover from a streak break",          1,    AchievementRarity.RARE,      iconEmoji = "🔄"),
    )
}
