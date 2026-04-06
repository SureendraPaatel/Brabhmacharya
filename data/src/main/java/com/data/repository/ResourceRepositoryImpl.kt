package com.data.repository

import android.content.Context
import com.domain.model.Resource
import com.domain.model.ResourceCategory
import com.domain.repository.ResourceRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.json.JSONArray
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ResourceRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : ResourceRepository {

    private val resources: List<Resource> by lazy { loadResources() }

    private fun loadResources(): List<Resource> {
        return try {
            val json = context.assets.open("resources.json").bufferedReader().use { it.readText() }
            val array = JSONArray(json)
            List(array.length()) { i ->
                val obj = array.getJSONObject(i)
                val categoryName = obj.getString("category")
                val category = try {
                    ResourceCategory.valueOf(categoryName)
                } catch (e: IllegalArgumentException) {
                    ResourceCategory.GETTING_STARTED
                }
                val tagsArray = obj.optJSONArray("tags")
                val tags = if (tagsArray != null) {
                    List(tagsArray.length()) { j -> tagsArray.getString(j) }
                } else emptyList()
                Resource(
                    id = obj.getString("id"),
                    title = obj.getString("title"),
                    content = obj.getString("content"),
                    category = category,
                    readTimeMinutes = obj.optInt("readTimeMinutes", 5),
                    icon = obj.optString("icon", "📖"),
                    tags = tags
                )
            }
        } catch (e: Exception) {
            hardcodedResources()
        }
    }

    private fun hardcodedResources(): List<Resource> = listOf(
        Resource(
            id = "getting_started_1",
            title = "What is Brahmacharya?",
            content = """
                Brahmacharya is one of the five yamas (ethical principles) in yoga philosophy, representing the practice of celibacy and self-restraint. The word itself comes from two Sanskrit words: "Brahma" (the divine, or ultimate reality) and "charya" (behavior or conduct). 
                
                Brahmacharya is often misunderstood as merely abstaining from sexual activity. However, its deeper meaning encompasses the conservation and redirection of vital energy (known as "prana" or "ojas") toward spiritual growth, creativity, and self-realization.
                
                In practice, brahmacharya involves:
                - Moderation and mindfulness in all sensory pleasures
                - Channeling vital energy into productive and spiritual pursuits
                - Building mental clarity and focus
                - Developing willpower and self-discipline
                - Cultivating deeper relationships based on spiritual connection
                
                The practice doesn't require perfection but rather consistent effort and a commitment to growth.
            """.trimIndent(),
            category = ResourceCategory.GETTING_STARTED,
            readTimeMinutes = 5,
            icon = "🕉️",
            tags = listOf("basics", "philosophy", "introduction")
        ),
        Resource(
            id = "getting_started_2",
            title = "Benefits of the Practice",
            content = """
                Practitioners of brahmacharya report numerous physical, mental, and spiritual benefits:
                
                **Physical Benefits:**
                - Increased energy and vitality
                - Better physical health and immunity
                - Improved sleep quality
                - Enhanced athletic performance
                
                **Mental Benefits:**
                - Sharper focus and concentration
                - Improved memory and cognitive function
                - Greater emotional stability
                - Reduced anxiety and stress
                - Enhanced creativity
                
                **Spiritual Benefits:**
                - Deepened meditation practice
                - Greater sense of purpose and direction
                - Heightened awareness and presence
                - Stronger connection to inner self
                
                These benefits compound over time. Many practitioners notice improvements within days or weeks, with profound changes emerging over months and years of consistent practice.
            """.trimIndent(),
            category = ResourceCategory.BENEFITS,
            readTimeMinutes = 4,
            icon = "💡",
            tags = listOf("benefits", "health", "mental-clarity")
        ),
        Resource(
            id = "daily_practice_1",
            title = "Building Your Daily Routine",
            content = """
                A consistent daily routine is the foundation of successful brahmacharya practice. Here are key elements to consider:
                
                **Morning Practices:**
                - Wake up early (ideally before sunrise)
                - Cold shower or bath to invigorate the body
                - Morning meditation (10-30 minutes)
                - Physical exercise or yoga
                - Journaling your intentions for the day
                
                **Throughout the Day:**
                - Maintain mindfulness in your activities
                - Practice mindful eating
                - Limit exposure to stimulating content
                - Take regular breaks for breathing exercises
                
                **Evening Practices:**
                - Wind down with calming activities
                - Evening meditation or prayer
                - Review your day in your journal
                - Sleep at a consistent time
                
                Start with small, manageable changes. It's better to maintain a simple routine consistently than to attempt an elaborate one that becomes unsustainable.
            """.trimIndent(),
            category = ResourceCategory.DAILY_PRACTICE,
            readTimeMinutes = 5,
            icon = "📅",
            tags = listOf("routine", "daily-practice", "habits")
        ),
        Resource(
            id = "meditation_1",
            title = "Meditation for Self-Discipline",
            content = """
                Meditation is one of the most powerful tools for supporting brahmacharya practice. Regular meditation builds the mental strength and awareness needed to maintain self-discipline.
                
                **Basic Breath Meditation:**
                1. Sit comfortably with your spine erect
                2. Close your eyes and take a few deep breaths
                3. Allow your breathing to return to its natural rhythm
                4. Focus your attention on the sensation of breath at your nostrils
                5. When your mind wanders, gently return attention to the breath
                6. Practice for 10-20 minutes
                
                **Trataka (Concentration Practice):**
                Fix your gaze on a candle flame or a point on the wall. This practice builds concentration and mental stability.
                
                **Body Scan Meditation:**
                Systematically move your attention through your body, releasing tension and cultivating awareness.
                
                The key is regularity. Even 10 minutes daily will produce significant benefits over time.
            """.trimIndent(),
            category = ResourceCategory.MEDITATION,
            readTimeMinutes = 6,
            icon = "🧘",
            tags = listOf("meditation", "mindfulness", "concentration")
        ),
        Resource(
            id = "streaks_1",
            title = "Understanding Streaks and Progress",
            content = """
                Tracking your progress through streaks is a powerful motivational tool, but it's important to understand them in the right context.
                
                **Why Streaks Matter:**
                - They create a sense of momentum and accountability
                - Provide concrete evidence of your commitment
                - Help you identify patterns and triggers
                - Build confidence through incremental wins
                
                **Common Milestone Achievements:**
                - 7 days: First week complete
                - 21 days: Initial habit formation
                - 30 days: One month milestone
                - 90 days: Strong foundation established
                - 365 days: Year of transformation
                
                **Handling Setbacks:**
                A setback is not a failure – it's information. When a streak breaks:
                1. Acknowledge what happened without judgment
                2. Identify the trigger or circumstance
                3. Learn from it and plan to handle it better
                4. Restart immediately with renewed commitment
                
                Remember: The goal is progress, not perfection. Every day you practice is a victory.
            """.trimIndent(),
            category = ResourceCategory.UNDERSTANDING_STREAKS,
            readTimeMinutes = 4,
            icon = "🔥",
            tags = listOf("streaks", "motivation", "progress", "milestones")
        ),
        Resource(
            id = "goal_setting_1",
            title = "Setting Meaningful Goals",
            content = """
                Goals give direction to your practice and help maintain motivation during challenging periods.
                
                **SMART Goals for Brahmacharya:**
                - **Specific**: Define exactly what you want to achieve
                - **Measurable**: Track your progress with concrete metrics
                - **Achievable**: Set challenging but realistic targets
                - **Relevant**: Ensure goals align with your values
                - **Time-bound**: Set deadlines to create urgency
                
                **Types of Supporting Goals:**
                1. **Streak goals**: Maintain practice for X days
                2. **Habit goals**: Meditate daily, exercise regularly
                3. **Avoidance goals**: Limit specific triggers
                4. **Growth goals**: Read, learn, develop new skills
                
                **Goal Review Process:**
                - Review goals weekly
                - Celebrate small wins
                - Adjust as needed without abandoning the core intention
                - Share with a trusted accountability partner
                
                Start with 1-3 goals. Quality of commitment matters more than quantity.
            """.trimIndent(),
            category = ResourceCategory.GOAL_SETTING,
            readTimeMinutes = 5,
            icon = "🎯",
            tags = listOf("goals", "planning", "motivation")
        ),
        Resource(
            id = "faq_1",
            title = "Frequently Asked Questions",
            content = """
                **Q: How do I deal with urges?**
                A: Urges are temporary waves of energy. When they arise: acknowledge without judgment, breathe deeply, redirect your attention to a productive activity, and remember your reasons for practicing. Over time, urges decrease in intensity and frequency.
                
                **Q: What if I relapse?**
                A: Relapses are common, especially in the beginning. Don't be harsh on yourself. Analyze what led to it, learn from it, and start again. The path is about persistence over time, not a single unbroken streak.
                
                **Q: How long before I see results?**
                A: Most people notice improvements in energy and focus within 1-2 weeks. Deeper changes in mental clarity and emotional stability typically emerge after 30-90 days. Physical benefits compound over months.
                
                **Q: Is this practice compatible with relationships?**
                A: Brahmacharya is about balance and mindfulness, not isolation. Many practitioners maintain healthy, loving relationships while practicing moderation and conscious living.
                
                **Q: How important is diet?**
                A: Diet plays a significant role. A sattvic (pure) diet – fresh fruits, vegetables, whole grains, minimal stimulants – supports the practice. Avoid heavily processed foods, excessive caffeine, and alcohol.
            """.trimIndent(),
            category = ResourceCategory.FAQ,
            readTimeMinutes = 6,
            icon = "❓",
            tags = listOf("faq", "questions", "guidance")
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
        val lower = query.lowercase()
        emit(resources.filter {
            it.title.lowercase().contains(lower) ||
                it.content.lowercase().contains(lower) ||
                it.tags.any { tag -> tag.lowercase().contains(lower) }
        })
    }
}
