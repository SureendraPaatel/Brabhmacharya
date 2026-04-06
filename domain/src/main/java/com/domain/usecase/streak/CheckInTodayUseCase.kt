package com.domain.usecase.streak

import com.common.DispatcherProvider
import com.datastore.PreferencesRepository
import com.domain.repository.StreakRepository
import com.domain.usecase.achievement.CheckAchievementsUseCase
import kotlinx.coroutines.withContext
import javax.inject.Inject
import com.common.Result

class CheckInTodayUseCase @Inject constructor(
    private val repository: StreakRepository,
    private val dispatchers: DispatcherProvider,
    private val checkAchievementsUseCase: CheckAchievementsUseCase,
    private val preferencesRepository: PreferencesRepository
) {
    suspend operator fun invoke(
        successful: Boolean,
        notes: String? = null,
        mood: Int? = null
    ): Result<Long> = withContext(dispatchers.io) {
        try {
            val id = repository.checkInToday(successful, notes, mood)
            checkAchievementsUseCase()
            preferencesRepository.addXP(10)
            Result.Success(id)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}
