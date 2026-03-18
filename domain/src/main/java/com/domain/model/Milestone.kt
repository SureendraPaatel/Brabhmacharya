package com.domain.model
data class Milestone(
    val id: Long = 0,
    val days: Int,
    val achievedDate: Long,
    val title: String,
    val description: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        val MILESTONES = listOf(7, 14, 21, 30, 50, 75, 100, 200, 365, 500, 1000)
        
        fun getTitleForDays(days: Int): String = when (days) {
            7 -> "First Week Complete! 🎉"
            14 -> "Two Weeks Strong! 💪"
            21 -> "Three Weeks of Dedication! 🌟"
            30 -> "One Month Milestone! 🏆"
            50 -> "50 Days of Excellence! ⭐"
            75 -> "75 Days Champion! 👑"
            100 -> "100 Days Warrior! 🛡️"
            200 -> "200 Days Legend! 🔥"
            365 -> "One Year Anniversary! 🎊"
            500 -> "500 Days Master! 🧘"
            1000 -> "1000 Days Guru! 🙏"
            else -> "$days Days Achieved!"
        }
        
        fun getDescriptionForDays(days: Int): String = when (days) {
            7 -> "You've completed your first week! This is just the beginning of your journey."
            14 -> "Two weeks of commitment shows true dedication. Keep going!"
            21 -> "Three weeks! They say it takes 21 days to form a habit. You're there!"
            30 -> "A full month of practice. You're building something extraordinary."
            50 -> "50 days of consistency. Your willpower is inspiring!"
            75 -> "75 days! You're proving that discipline is your superpower."
            100 -> "100 days! You've reached a major milestone. Incredible achievement!"
            200 -> "200 days of unwavering commitment. You're unstoppable!"
            365 -> "One full year! You've transformed your life. Congratulations!"
            500 -> "500 days! You're a true master of self-discipline."
            1000 -> "1000 days! You've achieved legendary status. Remarkable!"
            else -> "Keep up the amazing work!"
        }
    }
}
