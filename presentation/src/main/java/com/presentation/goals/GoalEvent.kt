package com.presentation.goals
sealed class GoalEvent {
    data object GoalCreated : GoalEvent()
    data object GoalCompleted : GoalEvent()
    data class Error(val message: String) : GoalEvent()
}
