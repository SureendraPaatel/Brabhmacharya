package com.presentation.resources

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.domain.model.Resource
import com.domain.model.ResourceCategory
import com.domain.usecase.resource.GetResourcesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class ResourcesViewModel @Inject constructor(
    getResources: GetResourcesUseCase
) : ViewModel() {
    
    val resources: StateFlow<List<Resource>> = getResources()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    
    fun getResourcesByCategory(category: ResourceCategory): List<Resource> {
        return resources.value.filter { it.category == category }
    }
}