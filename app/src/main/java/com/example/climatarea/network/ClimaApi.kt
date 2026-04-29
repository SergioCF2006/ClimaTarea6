package com.example.climatarea.network

import com.example.climatarea.model.ClimaResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface ClimaApi {
    @GET("weather")
    suspend fun obtenerClima(
        @Query("q") ciudad: String,
        @Query("appid") apiKey: String,
        @Query("units") unidades: String = "metric",
        @Query("lang") idioma: String = "es"
    ): ClimaResponse

    @GET("weather")
    suspend fun obtenerClimaPorCoordenadas(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("appid") apiKey: String,
        @Query("units") unidades: String = "metric",
        @Query("lang") idioma: String = "es"
    ): ClimaResponse

}