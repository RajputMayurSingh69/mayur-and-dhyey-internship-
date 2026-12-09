package com.example.mayuranddhyeyinternshipproject.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class OpenFdaLabelResponse(
    val results: List<OpenFdaLabelItem> = emptyList()
)

@JsonClass(generateAdapter = true)
data class OpenFdaLabelItem(
    val id: String? = null,
    @param:Json(name = "set_id") val setId: String? = null,
    @param:Json(name = "indications_and_usage") val indicationsAndUsage: List<String>? = null,
    val purpose: List<String>? = null,
    @param:Json(name = "dosage_and_administration") val dosageAndAdministration: List<String>? = null,
    @param:Json(name = "adverse_reactions") val adverseReactions: List<String>? = null,
    val warnings: List<String>? = null,
    @param:Json(name = "do_not_use") val doNotUse: List<String>? = null,
    val overdosage: List<String>? = null,
    @param:Json(name = "when_using") val whenUsing: List<String>? = null,
    val precautions: List<String>? = null,
    val openfda: OpenFdaMetadata? = null
)

@JsonClass(generateAdapter = true)
data class OpenFdaMetadata(
    @param:Json(name = "brand_name") val brandName: List<String>? = null,
    @param:Json(name = "generic_name") val genericName: List<String>? = null,
    @param:Json(name = "manufacturer_name") val manufacturerName: List<String>? = null,
    @param:Json(name = "dosage_form") val dosageForm: List<String>? = null,
    val route: List<String>? = null
)

interface OpenFdaService {
    @GET("drug/label.json")
    suspend fun searchDrugLabels(
        @Query("search") search: String,
        @Query("limit") limit: Int = 10,
        @Query("api_key") apiKey: String? = null
    ): OpenFdaLabelResponse
}

object OpenFdaApiClient {
    const val BASE_URL = "https://api.fda.gov/"

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    private val moshi: Moshi by lazy {
        Moshi.Builder().build()
    }

    val service: OpenFdaService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OpenFdaService::class.java)
    }
}
