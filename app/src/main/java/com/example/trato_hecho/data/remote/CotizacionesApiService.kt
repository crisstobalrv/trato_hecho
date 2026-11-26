package com.example.trato_hecho.data.remote

import com.example.trato_hecho.data.model.CotizacionDto
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface CotizacionesApiService {

    @GET("api/cotizaciones")
    suspend fun listarCotizaciones(): List<CotizacionDto>

    @POST("api/cotizaciones")
    suspend fun crearCotizacion(@Body cotizacion: CotizacionDto): CotizacionDto

    @PUT("api/cotizaciones/{id}")
    suspend fun actualizarCotizacion(@Path("id") id: Int, @Body cotizacion: CotizacionDto): CotizacionDto

    @DELETE("api/cotizaciones/{id}")
    suspend fun eliminarCotizacion(@Path("id") id: Int): Response<Unit>
}

object CotizacionesRetrofitClient {
    private const val BASE_URL = "http://localhost:8083/"

    val instance: CotizacionesApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CotizacionesApiService::class.java)
    }
}