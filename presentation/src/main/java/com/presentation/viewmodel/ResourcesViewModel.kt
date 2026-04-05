package com.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.common.UiState
import com.domain.model.Resource
import com.domain.usecase.resource.GetResourcesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ResourcesViewModel @Inject constructor(
    private val getResourcesUseCase: GetResourcesUseCase
) : ViewModel() {

    private val _resourcesState = MutableStateFlow<UiState<List<Resource>>>(UiState.Loading)
    val resourcesState: StateFlow<UiState<List<Resource>>> = _resourcesState.asStateFlow()

    private val _selectedResourceState = MutableStateFlow<UiState<Resource>>(UiState.Idle)
    val selectedResourceState: StateFlow<UiState<Resource>> = _selectedResourceState.asStateFlow()

    private var allResources: List<Resource> = emptyList()

    init {
        loadResources()
    }

    private fun loadResources() {
        viewModelScope.launch {
            getResourcesUseCase().collect { resources ->
                allResources = resources
                _resourcesState.value = UiState.Success(resources)
            }
        }
    }

    fun loadResource(id: String) {
        val resource = allResources.find { it.id == id }
        if (resource != null) {
            _selectedResourceState.value = UiState.Success(resource)
        } else {
            _selectedResourceState.value = UiState.Error("Resource not found")
        }
    }
}
