package com.domain.repository

import com.domain.model.Resource
import com.domain.model.ResourceCategory
import kotlinx.coroutines.flow.Flow

interface ResourceRepository {
    fun getAllResources(): Flow<List<Resource>>
    fun getResourcesByCategory(category: ResourceCategory): Flow<List<Resource>>
    suspend fun getResourceById(id: String): Resource?
    fun searchResources(query: String): Flow<List<Resource>>
}