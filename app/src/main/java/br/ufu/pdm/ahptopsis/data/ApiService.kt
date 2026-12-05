package br.ufu.pdm.ahptopsis.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

interface ApiService {

    @GET("remote/catalog.json")
    suspend fun getCatalog(): CatalogDto

    companion object {
        // JSON estático hospedado no próprio repositório (branch main), só leitura.
        private const val BASE_URL =
            "https://raw.githubusercontent.com/joao-snunes/ahp_topsis_mobile/main/"

        fun create(): ApiService = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
