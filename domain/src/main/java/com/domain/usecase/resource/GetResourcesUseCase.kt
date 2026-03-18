package com.domain.usecase.resource

import com.domain.model.Resource
import com.domain.repository.ResourceRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetResourcesUseCase @Inject constructor(
    private val repository: ResourceRepository
) {
    operator fun invoke(): Flow<List<Resource>> = repository.getAllResources()
}

