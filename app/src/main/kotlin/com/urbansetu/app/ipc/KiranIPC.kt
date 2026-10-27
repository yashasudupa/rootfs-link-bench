package com.urbansetu.app.ipc

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

// ==========================================
// Pavitra's Data Contracts for Kiran's Modules
// ==========================================

data class LocationData(
    val latitude: Double,
    val longitude: Double,
    val address: String? = null
)

data class AIAnalysis(
    val category: String,          // e.g., "Pothole", "Garbage", "Broken Streetlight"
    val confidenceScore: Float,    // e.g., 0.95
    val boundingBox: List<Int>? = null // [x_min, y_min, w, h] from AnnotX
)

data class GrievanceRequest(
    val location: LocationData,
    val cvOutput: AIAnalysis,
    val description: String,
    val imageBase64: String? = null // Optional: Send raw image or URL depending on Kiran's setup
)

data class GrievanceResponse(
    val grievanceId: String,
    val status: String,
    val trackingUrl: String,
    val message: String
)

// ==========================================
// Kiran's API Interface
// ==========================================
interface KiranServices {

    // Target 1: Pavitra's location + AI/CV output feeding Kiran's grievance workflow
    @POST("/api/grievances/submit")
    suspend fun submitGrievance(@Body request: GrievanceRequest): GrievanceResponse

}

object KiranIPC {
    // Assuming Kiran's backend is on the same VM or a different one. 
    // This can be configured later.
    private const val KIRAN_BASE_URL = "http://10.0.2.2:8001" 

    val api: KiranServices by lazy {
        Retrofit.Builder()
            .baseUrl(KIRAN_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(KiranServices::class.java)
    }
}
