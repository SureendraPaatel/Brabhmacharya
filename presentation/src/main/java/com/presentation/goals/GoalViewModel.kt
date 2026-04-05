package com.presentation.goals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.domain.model.GoalCategory
import com.domain.model.Goal
import com.common.Result
import com.domain.usecase.goal.CompleteGoalUseCase
import com.domain.usecase.goal.CreateGoalUseCase
import com.domain.usecase.goal.GetActiveGoalsUseCase
import com.domain.usecase.goal.UpdateGoalProgressUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GoalViewModel @Inject constructor(
    getActiveGoals: GetActiveGoalsUseCase,
    private val createGoal: CreateGoalUseCase,
    private val updateGoalProgress: UpdateGoalProgressUseCase,
    private val completeGoal: CompleteGoalUseCase
) : ViewModel() {
    
    val activeGoals: StateFlow<List<Goal>> = getActiveGoals()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    
    private val _events = MutableSharedFlow<GoalEvent>()
    val events: SharedFlow<GoalEvent> = _events.asSharedFlow()
    
    fun createNewGoal(
        title: String,
        description: String?,
        targetDays: Int,
        category: GoalCategory
    ) {
        viewModelScope.launch {
            when (val result = createGoal(title, description, targetDays, category)) {
                is Result.Success -> {
                    _events.emit(GoalEvent.GoalCreated)
                }
                is Result.Error -> {
                    _events.emit(GoalEvent.Error(result.message ?: "Failed to create goal"))
                }
                else -> {}
            }
        }
    }
    
    fun incrementProgress(goalId: Long) {
        viewModelScope.launch {
            updateGoalProgress(goalId, increment = true)
        }
    }
    
    fun markComplete(goalId: Long) {
        viewModelScope.launch {
            when (completeGoal(goalId)) {
                is Result.Success -> {
                    _events.emit(GoalEvent.GoalCompleted)
                }
                is Result.Error -> {
                    _events.emit(GoalEvent.Error("Failed to complete goal"))
                }
                else -> {}
            }
        }
    }
}