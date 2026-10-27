package com.urbansetu.app.ipc

import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import java.util.concurrent.TimeUnit

data class ChatRequest(val message: String)
data class ChatResponse(val response: String)
data class AnnotateResponse(val annotations: List<Any>?, val message: String?)
data class AugmentResponse(val augmentations: List<Any>?, val output_dir: String?, val count: Int?)

data class SceneMetadata(
    val scene_id: String,
    val name: String,
    val city: String,
    val origin_lat: Double,
    val origin_lon: Double,
    val coordinate_transform: String,
    val asset_url: String,
    val distance_m: Int?
)

interface AnnotXService {

    @Multipart
    @POST("/api/annotate")
    suspend fun annotate(
        @Part file: MultipartBody.Part,
        @Part("format") format: RequestBody,
        @Part("method") method: RequestBody,
        @Part("class_names") classNames: RequestBody?
    ): AnnotateResponse

    @Multipart
    @POST("/api/augment")
    suspend fun augment(
        @Part file: MultipartBody.Part
    ): AugmentResponse

    @POST("/api/chat")
    suspend fun chat(@Body request: ChatRequest): ChatResponse

    @Multipart
    @POST("/api/environmental_score")
    suspend fun getEnvironmentalScore(
        @Part file: MultipartBody.Part
    ): ChatResponse

    @Multipart
    @POST("/api/recommendations")
    suspend fun getRecommendations(
        @Part file: MultipartBody.Part
    ): ChatResponse

    @retrofit2.http.GET("/scenes/nearby")
    suspend fun getNearbyScenes(
        @retrofit2.http.Query("lat") lat: Double,
        @retrofit2.http.Query("lon") lon: Double,
        @retrofit2.http.Query("radius") radius: Double = 1000.0
    ): List<SceneMetadata>
}

object AnnotXIPC {
    private const val BASE_URL = "http://8.234.69.97:8000" // Virtual Machine / Emulator IP

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    val api: AnnotXService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AnnotXService::class.java)
    }
}
