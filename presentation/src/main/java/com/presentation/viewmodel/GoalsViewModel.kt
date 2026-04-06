package com.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.common.UiState
import com.domain.model.Goal
import com.domain.model.GoalCategory
import com.domain.repository.GoalRepository
import com.domain.usecase.goal.ArchiveGoalUseCase
import com.domain.usecase.goal.CompleteGoalUseCase
import com.domain.usecase.goal.CreateGoalUseCase
import com.domain.usecase.goal.GetActiveGoalsUseCase
import com.domain.usecase.goal.GetArchivedGoalsUseCase
import com.domain.usecase.goal.GetPausedGoalsUseCase
import com.domain.usecase.goal.PauseGoalUseCase
import com.domain.usecase.goal.ResumeGoalUseCase
import com.domain.usecase.goal.UpdateGoalProgressUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GoalsViewModel @Inject constructor(
    private val getActiveGoalsUseCase: GetActiveGoalsUseCase,
    private val createGoalUseCase: CreateGoalUseCase,
    private val updateGoalProgressUseCase: UpdateGoalProgressUseCase,
    private val completeGoalUseCase: CompleteGoalUseCase,
    private val pauseGoalUseCase: PauseGoalUseCase,
    private val resumeGoalUseCase: ResumeGoalUseCase,
    private val archiveGoalUseCase: ArchiveGoalUseCase,
    private val getPausedGoalsUseCase: GetPausedGoalsUseCase,
    private val getArchivedGoalsUseCase: GetArchivedGoalsUseCase,
    private val goalRepository: GoalRepository
) : ViewModel() {

    private val _goalsState = MutableStateFlow<UiState<List<Goal>>>(UiState.Loading)
    val goalsState: StateFlow<UiState<List<Goal>>> = _goalsState.asStateFlow()

    private val _pausedGoalsState = MutableStateFlow<UiState<List<Goal>>>(UiState.Loading)
    val pausedGoalsState: StateFlow<UiState<List<Goal>>> = _pausedGoalsState.asStateFlow()

    private val _archivedGoalsState = MutableStateFlow<UiState<List<Goal>>>(UiState.Loading)
    val archivedGoalsState: StateFlow<UiState<List<Goal>>> = _archivedGoalsState.asStateFlow()

    private val _completedGoalsState = MutableStateFlow<UiState<List<Goal>>>(UiState.Loading)
    val completedGoalsState: StateFlow<UiState<List<Goal>>> = _completedGoalsState.asStateFlow()

    init {
        observeGoals()
        observePausedGoals()
        observeArchivedGoals()
        observeCompletedGoals()
    }

    private fun observeGoals() {
        viewModelScope.launch {
            getActiveGoalsUseCase().collect { goals ->
                _goalsState.value = UiState.Success(goals)
            }
        }
    }

    private fun observePausedGoals() {
        viewModelScope.launch {
            getPausedGoalsUseCase().collect { goals ->
                _pausedGoalsState.value = UiState.Success(goals)
            }
        }
    }

    private fun observeArchivedGoals() {
        viewModelScope.launch {
            getArchivedGoalsUseCase().collect { goals ->
                _archivedGoalsState.value = UiState.Success(goals)
            }
        }
    }

    private fun observeCompletedGoals() {
        viewModelScope.launch {
            goalRepository.getCompletedGoals().collect { goals ->
                _completedGoalsState.value = UiState.Success(goals)
            }
        }
    }

    fun createGoal(title: String, description: String?, targetDays: Int, category: GoalCategory) {
        viewModelScope.launch {
            createGoalUseCase(title, description, targetDays, category)
        }
    }

    fun incrementProgress(goalId: Long) {
        viewModelScope.launch {
            updateGoalProgressUseCase(goalId)
        }
    }

    fun completeGoal(goalId: Long) {
        viewModelScope.launch {
            completeGoalUseCase(goalId)
        }
    }

    fun pauseGoal(goalId: Long) {
        viewModelScope.launch {
            pauseGoalUseCase(goalId)
        }
    }

    fun resumeGoal(goalId: Long) {
        viewModelScope.launch {
            resumeGoalUseCase(goalId)
        }
    }

    fun archiveGoal(goalId: Long) {
        viewModelScope.launch {
            archiveGoalUseCase(goalId)
        }
    }
}
