package com.example.a206714_yurunhe_rimaniza_project2.net

import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

data class CurrentWeatherDto(
    @SerializedName("temperature_2m") val temperature: Double? = null,
    @SerializedName("precipitation") val precipitation: Double? = null,
    @SerializedName("rain") val rain: Double? = null,
    @SerializedName("time") val time: String? = null
)

data class WeatherResponse(
    @SerializedName("current") val current: CurrentWeatherDto? = null
)

/** Open-Meteo current weather: free, no API key required. */
interface WeatherApi {
    @GET("v1/forecast")
    suspend fun current(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,precipitation,rain",
        @Query("timezone") timezone: String = "auto"
    ): WeatherResponse
}

object WeatherApiClient {

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val client: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(logging)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    val api: WeatherApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WeatherApi::class.java)
    }
}
