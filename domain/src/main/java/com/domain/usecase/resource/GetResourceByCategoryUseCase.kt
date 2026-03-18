package com.domain.usecase.resource

import com.domain.model.Resource
import com.domain.model.ResourceCategory
import com.domain.repository.ResourceRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetResourceByCategoryUseCase @Inject constructor(
    private val repository: ResourceRepository
) {
    operator fun invoke(category: ResourceCategory): Flow<List<Resource>> {
        return repository.getResourcesByCategory(category)
    }
}
