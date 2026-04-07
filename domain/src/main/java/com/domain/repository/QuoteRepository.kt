package com.domain.repository

import com.domain.model.Quote
import kotlinx.coroutines.flow.Flow

interface QuoteRepository {
    fun getAllQuotes(): Flow<List<Quote>>
    suspend fun getDailyQuote(): Quote
    suspend fun getRandomQuote(): Quote
}
