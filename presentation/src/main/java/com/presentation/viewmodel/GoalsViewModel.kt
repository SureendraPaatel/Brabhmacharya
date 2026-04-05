package com.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.common.UiState
import com.domain.model.Goal
import com.domain.model.GoalCategory
import com.domain.usecase.goal.CompleteGoalUseCase
import com.domain.usecase.goal.CreateGoalUseCase
import com.domain.usecase.goal.GetActiveGoalsUseCase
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
    private val completeGoalUseCase: CompleteGoalUseCase
) : ViewModel() {

    private val _goalsState = MutableStateFlow<UiState<List<Goal>>>(UiState.Loading)
    val goalsState: StateFlow<UiState<List<Goal>>> = _goalsState.asStateFlow()

    init {
        observeGoals()
    }

    private fun observeGoals() {
        viewModelScope.launch {
            getActiveGoalsUseCase().collect { goals ->
                _goalsState.value = UiState.Success(goals)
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
}
