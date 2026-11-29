
package com.angi.binhphuoc.data

import com.angi.binhphuoc.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

data class FoodCategory(
    val id: Long,
    val name: String,
    val icon: String
)

data class Restaurant(
    val id: String,
    val name: String,
    val description: String,
    val address: String,
    val phone: String,
    val priceMin: Int,
    val priceMax: Int,
    val latitude: Double?,
    val longitude: Double?
)

object SupabaseRepository {

    private val baseUrl =
    BuildConfig.SUPABASE_URL
        .trim()
        .trimEnd('/')
        .removeSuffix("/rest/v1")

    private val apiKey =
        BuildConfig.SUPABASE_KEY

    private suspend fun request(
        endpoint: String
    ): String = withContext(Dispatchers.IO) {

        require(baseUrl.startsWith("https://")) {
            "Supabase URL chưa được cấu hình"
        }

        require(apiKey.isNotBlank()) {
            "Supabase Key chưa được cấu hình"
        }

        val connection = URL(
            "$baseUrl/rest/v1/$endpoint"
        ).openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            connection.setRequestProperty(
                "apikey", apiKey
            )

            if (!apiKey.startsWith("sb_publishable_")) {
                connection.setRequestProperty(
                    "Authorization", "Bearer $apiKey"
                )
            }

            connection.setRequestProperty(
                "Accept", "application/json"
            )

            val code = connection.responseCode

            val stream = if (code in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val response = stream.bufferedReader().use {
                it.readText()
            }

            if (code !in 200..299) {
                error("Supabase HTTP $code: $response")
            }

            response

        } finally {
            connection.disconnect()
        }
    }

    suspend fun getCategories(): List<FoodCategory> {
        val json = JSONArray(
            request(
                "categories?select=id,name,icon,sort_order&order=sort_order.asc"
            )
        )

        return (0 until json.length()).map { index ->
            val item = json.getJSONObject(index)

            FoodCategory(
                id = item.getLong("id"),
                name = item.getString("name"),
                icon = item.optString("icon", "restaurant")
            )
        }
    }

    suspend fun getRestaurants(): List<Restaurant> {
        val json = JSONArray(
            request(
                "restaurants?select=id,name,description,address,phone,price_min,price_max,latitude,longitude&status=eq.approved&order=name.asc"
            )
        )

        return (0 until json.length()).map { index ->
            val item = json.getJSONObject(index)

            Restaurant(
                id = item.getString("id"),
                name = item.getString("name"),
                description = item.optString("description", ""),
                address = item.optString("address", ""),
                phone = item.optString("phone", ""),
                priceMin = item.optInt("price_min", 0),
                priceMax = item.optInt("price_max", 0),
                latitude = if (item.isNull("latitude")) null
                    else item.optDouble("latitude"),
                longitude = if (item.isNull("longitude")) null
                    else item.optDouble("longitude")
            )
        }
    }
}
