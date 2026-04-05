package com.data.repository

import com.domain.model.Resource
import com.domain.model.ResourceCategory
import com.domain.repository.ResourceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ResourceRepositoryImpl @Inject constructor() : ResourceRepository {
    
    private val resources = listOf(
        Resource(
            id = "getting_started_1",
            title = "What is Brahmacharya?",
            content = """
                Brahmacharya is the practice of self-control and discipline. This app helps you:
                
                • Track your daily progress
                • Build consistent habits
                • Reflect through journaling
                • Set and achieve goals
                • Monitor your growth over time
                
                Start your journey today by checking in daily and watching your streak grow!
            """.trimIndent(),
            category = ResourceCategory.GETTING_STARTED,
            readTimeMinutes = 2
        ),
        Resource(
            id = "getting_started_2",
            title = "How to Use This App",
            content = """
                Getting started is simple:
                
                1. Daily Check-In: Track your progress each day
                2. Add Notes: Record your thoughts and feelings
                3. Set Goals: Create meaningful objectives
                4. Journal: Write detailed reflections
                5. Review Analytics: Monitor your progress
                
                Consistency is key. Make checking in part of your daily routine!
            """.trimIndent(),
            category = ResourceCategory.GETTING_STARTED,
            readTimeMinutes = 3
        ),
        Resource(
            id = "daily_practice_1",
            title = "Morning Routine",
            content = """
                Start your day with intention:
                
                1. Wake up at a consistent time
                2. Practice gratitude (3 things you're thankful for)
                3. Set your daily intention
                4. Check in with yourself
                5. Plan your day
                
                A strong morning sets the tone for the entire day.
            """.trimIndent(),
            category = ResourceCategory.DAILY_PRACTICE,
            readTimeMinutes = 3
        ),
        Resource(
            id = "daily_practice_2",
            title = "Evening Reflection",
            content = """
                End your day mindfully:
                
                1. Review your day's activities
                2. Check in on the app
                3. Write in your journal
                4. Acknowledge your progress
                5. Set tomorrow's intention
                
                Evening reflection helps you learn and grow from each day.
            """.trimIndent(),
            category = ResourceCategory.DAILY_PRACTICE,
            readTimeMinutes = 3
        ),
        Resource(
            id = "streaks_1",
            title = "Understanding Streaks",
            content = """
                Streaks represent consecutive days of success:
                
                • Current Streak: Your ongoing success days
                • Longest Streak: Your personal best
                • Milestones: Achievements at 7, 30, 100+ days
                
                Don't worry if you break a streak - what matters is getting back on track quickly!
            """.trimIndent(),
            category = ResourceCategory.UNDERSTANDING_STREAKS,
            readTimeMinutes = 2
        ),
        Resource(
            id = "goals_1",
            title = "SMART Goals Framework",
            content = """
                Create effective goals using SMART criteria:
                
                • Specific: Clearly defined
                • Measurable: Track progress
                • Achievable: Realistic targets
                • Relevant: Aligned with values
                • Time-bound: Set deadlines
                
                Example: "Practice meditation for 10 minutes daily for 30 days"
            """.trimIndent(),
            category = ResourceCategory.GOAL_SETTING,
            readTimeMinutes = 4
        ),
        Resource(
            id = "meditation_1",
            title = "Beginner's Guide to Meditation",
            content = """
                Start your meditation practice:
                
                1. Find a quiet space
                2. Sit comfortably with straight spine
                3. Close your eyes or soft gaze
                4. Focus on your breath
                5. When mind wanders, gently return focus
                
                Start with 5 minutes and gradually increase. Consistency matters more than duration.
            """.trimIndent(),
            category = ResourceCategory.MEDITATION,
            readTimeMinutes = 5
        ),
        Resource(
            id = "faq_1",
            title = "Frequently Asked Questions",
            content = """
                Q: What if I miss a day?
                A: Don't worry! Simply check in the next day and start a new streak.
                
                Q: Can I edit past entries?
                A: Currently, focus on today. Learn from the past, live in the present.
                
                Q: How do I stay motivated?
                A: Review your progress regularly, set meaningful goals, and celebrate milestones!
                
                Q: Is my data private?
                A: Yes! All data is encrypted and stored locally on your device.
            """.trimIndent(),
            category = ResourceCategory.FAQ,
            readTimeMinutes = 3
        ),
        Resource(
            id = "benefits_1",
            title = "Benefits of Daily Practice",
            content = """
                Regular practice brings numerous benefits:
                
                • Improved self-discipline
                • Better emotional regulation
                • Increased mental clarity
                • Enhanced focus and productivity
                • Greater sense of purpose
                • Improved relationships
                • Better sleep quality
                • Reduced stress and anxiety
                
                These benefits compound over time with consistent practice.
            """.trimIndent(),
            category = ResourceCategory.BENEFITS,
            readTimeMinutes = 4
        )
    )
    
    override fun getAllResources(): Flow<List<Resource>> = flow {
        emit(resources)
    }
    
    override fun getResourcesByCategory(category: ResourceCategory): Flow<List<Resource>> = flow {
        emit(resources.filter { it.category == category })
    }
    
    override suspend fun getResourceById(id: String): Resource? {
        return resources.find { it.id == id }
    }
    
    override fun searchResources(query: String): Flow<List<Resource>> = flow {
        emit(resources.filter {
            it.title.contains(query, ignoreCase = true) ||
            it.content.contains(query, ignoreCase = true)
        })
    }
}