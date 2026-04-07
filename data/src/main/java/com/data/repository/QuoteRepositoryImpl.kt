package com.data.repository

import android.content.Context
import com.domain.model.Quote
import com.domain.repository.QuoteRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.json.JSONArray
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QuoteRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : QuoteRepository {

    private val quotes: List<Quote> by lazy { loadQuotes() }

    private fun loadQuotes(): List<Quote> {
        return try {
            val json = context.assets.open("quotes.json").bufferedReader().use { it.readText() }
            val array = JSONArray(json)
            List(array.length()) { i ->
                val obj = array.getJSONObject(i)
                Quote(
                    text = obj.getString("text"),
                    author = obj.getString("author")
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override fun getAllQuotes(): Flow<List<Quote>> = flow {
        emit(quotes)
    }

    override suspend fun getDailyQuote(): Quote {
        if (quotes.isEmpty()) return Quote("Every day is a new beginning.", "Unknown")
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return quotes[dayOfYear % quotes.size]
    }

    override suspend fun getRandomQuote(): Quote {
        if (quotes.isEmpty()) return Quote("Every day is a new beginning.", "Unknown")
        return quotes.random()
    }
}
