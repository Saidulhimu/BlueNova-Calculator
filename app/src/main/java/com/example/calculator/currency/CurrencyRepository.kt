package com.example.calculator.currency

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

sealed class RatesFetchResult {
    data class Success(val rates: Map<String, Double>, val timestamp: Long, val isLive: Boolean) : RatesFetchResult()
    data class Cached(val rates: Map<String, Double>, val timestamp: Long, val warning: String) : RatesFetchResult()
    data class Error(val message: String) : RatesFetchResult()
}

class CurrencyRepository(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("bluenova_currency_cache", Context.MODE_PRIVATE)
    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    // In-memory cache
    private var inMemoryRates: Map<String, Double>? = null
    private var inMemoryTimestamp: Long? = null

    init {
        loadCachedRates()
    }

    private fun loadCachedRates() {
        val cachedJson = prefs.getString("cached_rates_json", null)
        val timestamp = prefs.getLong("cached_rates_time", 0L)
        if (!cachedJson.isNullOrEmpty() && timestamp > 0L) {
            try {
                val json = JSONObject(cachedJson)
                val map = mutableMapOf<String, Double>()
                val keys = json.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    map[k] = json.getDouble(k)
                }
                inMemoryRates = map
                inMemoryTimestamp = timestamp
            } catch (e: Exception) {
                // Ignore parse errors on corrupted cache
            }
        }
    }

    suspend fun getExchangeRates(forceRefresh: Boolean = false): RatesFetchResult = withContext(Dispatchers.IO) {
        // If not forcing refresh and in-memory cache is recent (< 30 minutes), return it
        val now = System.currentTimeMillis()
        if (!forceRefresh && inMemoryRates != null && inMemoryTimestamp != null && (now - inMemoryTimestamp!! < 30 * 60 * 1000)) {
            return@withContext RatesFetchResult.Success(inMemoryRates!!, inMemoryTimestamp!!, isLive = true)
        }

        try {
            val request = Request.Builder()
                .url("https://open.er-api.com/v6/latest/USD")
                .header("User-Agent", "BlueNovaCalculator/1.0")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext fallbackToCacheOrError("Server returned code ${response.code}")
                }

                val bodyStr = response.body?.string()
                    ?: return@withContext fallbackToCacheOrError("Empty response from currency server")

                val root = JSONObject(bodyStr)
                val resultStatus = root.optString("result", "")
                if (resultStatus != "success") {
                    return@withContext fallbackToCacheOrError("API response status was not successful")
                }

                val ratesObj = root.getJSONObject("rates")
                val parsedRates = mutableMapOf<String, Double>()
                val keys = ratesObj.keys()
                while (keys.hasNext()) {
                    val code = keys.next()
                    parsedRates[code] = ratesObj.getDouble(code)
                }

                val fetchTime = System.currentTimeMillis()
                inMemoryRates = parsedRates
                inMemoryTimestamp = fetchTime

                // Save to local cache
                prefs.edit()
                    .putString("cached_rates_json", ratesObj.toString())
                    .putLong("cached_rates_time", fetchTime)
                    .apply()

                return@withContext RatesFetchResult.Success(parsedRates, fetchTime, isLive = true)
            }
        } catch (e: IOException) {
            return@withContext fallbackToCacheOrError("Network connection error: ${e.localizedMessage}")
        } catch (e: Exception) {
            return@withContext fallbackToCacheOrError("Failed to fetch rates: ${e.localizedMessage}")
        }
    }

    private fun fallbackToCacheOrError(reason: String): RatesFetchResult {
        return if (inMemoryRates != null && inMemoryTimestamp != null) {
            val dateStr = formatTimestamp(inMemoryTimestamp!!)
            RatesFetchResult.Cached(
                inMemoryRates!!,
                inMemoryTimestamp!!,
                "Offline: Using cached rates from $dateStr ($reason)"
            )
        } else {
            RatesFetchResult.Error("Unable to fetch live rates and no offline rates are cached: $reason")
        }
    }

    /**
     * Converts an amount from one currency to another using the USD-based rates table.
     * Rate = Target_USD_rate / Base_USD_rate
     */
    fun calculateConversion(
        amount: Double,
        baseCurrency: String,
        targetCurrency: String,
        rates: Map<String, Double>
    ): Double? {
        val baseRate = rates[baseCurrency.uppercase()] ?: return null
        val targetRate = rates[targetCurrency.uppercase()] ?: return null
        if (baseRate <= 0.0) return null

        // USD amount = amount / baseRate
        // target amount = USD amount * targetRate
        return (amount / baseRate) * targetRate
    }

    fun getPairRate(
        baseCurrency: String,
        targetCurrency: String,
        rates: Map<String, Double>
    ): Double? {
        return calculateConversion(1.0, baseCurrency, targetCurrency, rates)
    }

    fun formatTimestamp(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}
