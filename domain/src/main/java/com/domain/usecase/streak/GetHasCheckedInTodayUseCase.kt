package com.domain.usecase.streak

import com.common.DispatcherProvider
import com.domain.repository.StreakRepository
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GetHasCheckedInTodayUseCase @Inject constructor(
    private val repository: StreakRepository,
    private val dispatchers: DispatcherProvider
) {
    suspend operator fun invoke(): Boolean = withContext(dispatchers.io) {
        repository.hasCheckedInToday()
    }
}