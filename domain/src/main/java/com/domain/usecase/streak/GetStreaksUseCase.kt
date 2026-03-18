package com.domain.usecase.streak

import com.domain.model.Streak
import com.domain.repository.StreakRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetStreaksUseCase @Inject constructor(
    private val repository: StreakRepository
) {
    operator fun invoke(): Flow<List<Streak>> = repository.getAllStreaks()
}