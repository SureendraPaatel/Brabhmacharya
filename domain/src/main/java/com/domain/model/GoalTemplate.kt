package com.domain.model

data class GoalTemplate(
    val title: String,
    val description: String,
    val targetDays: Int,
    val category: GoalCategory
)

object GoalTemplates {

    val all = listOf(
        GoalTemplate(
            title = "7-Day Brahmacharya Challenge",
            description = "Begin your journey with a focused 7-day practice.",
            targetDays = 7,
            category = GoalCategory.DISCIPLINE
        ),
        GoalTemplate(
            title = "21-Day Habit Formation",
            description = "It takes 21 days to form a new habit. Build your foundation.",
            targetDays = 21,
            category = GoalCategory.PERSONAL
        ),
        GoalTemplate(
            title = "30-Day Mental Clarity",
            description = "One month of dedicated practice for mental clarity and focus.",
            targetDays = 30,
            category = GoalCategory.MENTAL
        ),
        GoalTemplate(
            title = "90-Day Transformation",
            description = "Three months of sustained practice for deep transformation.",
            targetDays = 90,
            category = GoalCategory.SPIRITUAL
        ),
        GoalTemplate(
            title = "Daily Morning Meditation",
            description = "Meditate every morning for 30 days to build a lasting practice.",
            targetDays = 30,
            category = GoalCategory.SPIRITUAL
        ),
        GoalTemplate(
            title = "Physical Fitness Month",
            description = "30 days of daily exercise to strengthen body and mind.",
            targetDays = 30,
            category = GoalCategory.HEALTH
        ),
        GoalTemplate(
            title = "100-Day Warrior",
            description = "Reach the legendary 100-day milestone through daily commitment.",
            targetDays = 100,
            category = GoalCategory.DISCIPLINE
        ),
        GoalTemplate(
            title = "365-Day Annual Journey",
            description = "A full year of consistent practice. The ultimate commitment.",
            targetDays = 365,
            category = GoalCategory.SPIRITUAL
        ),
        GoalTemplate(
            title = "Cold Shower Challenge",
            description = "30 days of cold showers to build resilience and discipline.",
            targetDays = 30,
            category = GoalCategory.HEALTH
        ),
        GoalTemplate(
            title = "Digital Detox Week",
            description = "7 days of mindful technology use for mental clarity.",
            targetDays = 7,
            category = GoalCategory.MENTAL
        )
    )

    val byCategory: Map<GoalCategory, List<GoalTemplate>>
        get() = all.groupBy { it.category }
}
