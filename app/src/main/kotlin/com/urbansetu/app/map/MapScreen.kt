package com.urbansetu.app.map

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import android.util.Base64

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex

import coil.compose.AsyncImage
import coil.request.ImageRequest

import com.google.android.gms.maps.GoogleMapOptions
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng

import com.google.maps.android.compose.Circle
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.roundToInt
import kotlin.random.Random


// ============================================================
// DATA MODELS
// ============================================================

data class Issues(
    val citizens: List<String> = emptyList(),
    val children: List<String> = emptyList(),
    val neighbourhood: List<String> = emptyList()
)

data class ImageAnalysis(
    val litter_count: Int = 0,
    val litter_area_ratio: Double = 0.0,
    val haze_score: Double = 0.0,
    val vehicles: Map<String, Int> = emptyMap(),
    val issues: Issues = Issues(),
    val reward: RewardResult? = null
)

data class RewardBreakdownItem(
    val name: String,
    val points: Int,
    val reason: String
)

data class RewardResult(
    val points_total: Int = 0,
    val breakdown: List<RewardBreakdownItem> = emptyList(),
    val confidence: Double = 0.0,
    val explanation: String = ""
)

data class AnalyzeResponse(
    val annotatedImageUrl: String?,
    val annotatedImageB64: String?,
    val analysis: ImageAnalysis?,
    val reward: RewardResult?
)

data class Vehicle(
    val id: String,
    var position: LatLng,
    var heading: Float,
    var speedMps: Float,
    val type: String
)

sealed class Recommendation {

    data class EcoTask(
        val id: String,
        val title: String,
        val description: String,
        val rewardPoints: Int
    ) : Recommendation()

    data class AwarenessUpload(
        val id: String,
        val title: String,
        val description: String
    ) : Recommendation()

    data class DriverCheck(
        val id: String,
        val vehicleType: String,
        val description: String,
        val rewardPoints: Int
    ) : Recommendation()
}


// ============================================================
// BACKEND API
// ============================================================

interface BackendApi {

    @Multipart
    @POST("api/analyze-upload")
    suspend fun uploadImage(
        @Part image: MultipartBody.Part,
        @Part("latitude") latitude: RequestBody?,
        @Part("longitude") longitude: RequestBody?,
        @Part("userId") userId: RequestBody?
    ): Response<AnalyzeResponse>
}


fun createBackendApi(
    baseUrl: String = "http://10.0.2.2:8000/"
): BackendApi {

    return Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(BackendApi::class.java)
}


// ============================================================
// IMAGE HELPERS
// ============================================================

fun bitmapFromBase64String(
    dataUri: String
): Bitmap? {

    val base64Part =
        if (dataUri.startsWith("data:")) {
            dataUri.substringAfter(",")
        } else {
            dataUri
        }

    return try {

        val decoded = Base64.decode(
            base64Part,
            Base64.DEFAULT
        )

        BitmapFactory.decodeByteArray(
            decoded,
            0,
            decoded.size
        )

    } catch (_: Exception) {
        null
    }
}


suspend fun readBytesFromUri(
    context: Context,
    uri: Uri
): ByteArray = withContext(Dispatchers.IO) {

    context.contentResolver
        .openInputStream(uri)
        ?.use { input ->
            input.readBytes()
        }
        ?: ByteArray(0)
}


fun createImageMultipart(
    bytes: ByteArray,
    filename: String = "upload.jpg"
): MultipartBody.Part {

    val requestBody =
        bytes.toRequestBody(
            "image/jpeg".toMediaTypeOrNull()
        )

    return MultipartBody.Part.createFormData(
        "image",
        filename,
        requestBody
    )
}


fun strPart(
    value: String?
): RequestBody? {

    return value?.toRequestBody(
        "text/plain".toMediaTypeOrNull()
    )
}


// ============================================================
// FALLBACK ANALYSIS
// ============================================================

fun localImageAnalysisFallback(
    bytes: ByteArray
): ImageAnalysis {

    val estimatedLitter =
        (bytes.size % 20)

    val areaRatio =
        (estimatedLitter.toDouble() / 100.0)
            .coerceIn(0.0, 1.0)

    val reward =
        RewardResult(
            points_total =
                (100 - estimatedLitter)
                    .coerceAtLeast(0),

            breakdown =
                listOf(
                    RewardBreakdownItem(
                        name = "cleanliness",
                        points =
                            (100 - estimatedLitter)
                                .coerceAtLeast(0),
                        reason = "Local demo calculation"
                    )
                ),

            confidence = 0.5,

            explanation =
                "Local fallback analysis"
        )

    return ImageAnalysis(

        litter_count =
            estimatedLitter,

        litter_area_ratio =
            areaRatio,

        haze_score = 0.1,

        vehicles =
            mapOf(
                "car" to estimatedLitter % 3
            ),

        issues =
            Issues(
                citizens =
                    listOf("Demo citizen issue"),

                children =
                    listOf("Demo child safety issue"),

                neighbourhood =
                    listOf("Demo neighbourhood issue")
            ),

        reward = reward
    )
}


// ============================================================
// TIME / TRAFFIC
// ============================================================

fun generateTimeslots(): List<String> {

    val formatter =
        DateTimeFormatter.ofPattern("h:mm a")

    return (0..23).map { hour ->

        LocalTime
            .of(hour, 0)
            .format(formatter)
    }
}


fun approxTrafficForTime(
    timeslot: String
): String {

    return try {

        val formatter =
            DateTimeFormatter.ofPattern("h:mm a")

        val time =
            LocalTime.parse(
                timeslot,
                formatter
            )

        when (time.hour) {

            in 8..10 ->
                "high"

            in 17..19 ->
                "high"

            in 0..5 ->
                "low"

            in 11..15 ->
                "medium"

            else ->
                "normal"
        }

    } catch (_: Exception) {
        "normal"
    }
}


// ============================================================
// GEO HELPERS
// ============================================================

private fun metersToDegreesLat(
    meters: Double
): Double {

    return meters / 111111.0
}


private fun metersToDegreesLng(
    meters: Double,
    latitude: Double
): Double {

    val cosValue =
        cos(
            Math.toRadians(latitude)
        ).coerceAtLeast(0.01)

    return meters /
            (111111.0 * cosValue)
}


private fun haversineMeters(
    lat1: Double,
    lon1: Double,
    lat2: Double,
    lon2: Double
): Double {

    val earthRadius =
        6371000.0

    val dLat =
        Math.toRadians(lat2 - lat1)

    val dLon =
        Math.toRadians(lon2 - lon1)

    val a =
        sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) *
                cos(Math.toRadians(lat2)) *
                sin(dLon / 2).pow(2)

    val c =
        2.0 *
                atan2(
                    sqrt(a),
                    sqrt(1.0 - a)
                )

    return earthRadius * c
}


private fun lerpLatLng(
    a: LatLng,
    b: LatLng,
    t: Double
): LatLng {

    return LatLng(

        a.latitude +
                (b.latitude - a.latitude) * t,

        a.longitude +
                (b.longitude - a.longitude) * t
    )
}


private fun computeBearing(
    from: LatLng,
    to: LatLng
): Float {

    val lat1 =
        Math.toRadians(from.latitude)

    val lon1 =
        Math.toRadians(from.longitude)

    val lat2 =
        Math.toRadians(to.latitude)

    val lon2 =
        Math.toRadians(to.longitude)

    val dLon =
        lon2 - lon1

    val y =
        sin(dLon) * cos(lat2)

    val x =
        cos(lat1) * sin(lat2) -
                sin(lat1) *
                cos(lat2) *
                cos(dLon)

    return (
            Math.toDegrees(
                atan2(y, x)
            ).toFloat() + 360f
            ) % 360f
}


// ============================================================
// GENERATE DEMO STREETS
// ============================================================

private fun generateGridPaths(
    center: LatLng,
    radiusMeters: Double = 200.0,
    spacingMeters: Double = 40.0
): List<List<LatLng>> {

    val paths =
        mutableListOf<List<LatLng>>()

    val latSpan =
        metersToDegreesLat(
            radiusMeters
        )

    val lngSpan =
        metersToDegreesLng(
            radiusMeters,
            center.latitude
        )

    val spacingLat =
        metersToDegreesLat(
            spacingMeters
        )

    val spacingLng =
        metersToDegreesLng(
            spacingMeters,
            center.latitude
        )

    val latMin =
        center.latitude - latSpan

    val latMax =
        center.latitude + latSpan

    val lngMin =
        center.longitude - lngSpan

    val lngMax =
        center.longitude + lngSpan

    var lng =
        lngMin

    while (lng <= lngMax) {

        val line =
            mutableListOf<LatLng>()

        var lat =
            latMin

        while (lat <= latMax) {

            if (
                haversineMeters(
                    center.latitude,
                    center.longitude,
                    lat,
                    lng
                ) <= radiusMeters
            ) {

                line.add(
                    LatLng(
                        lat,
                        lng
                    )
                )
            }

            lat += spacingLat
        }

        if (line.size >= 2) {
            paths.add(line)
        }

        lng += spacingLng
    }


    var lat =
        latMin

    while (lat <= latMax) {

        val line =
            mutableListOf<LatLng>()

        var currentLng =
            lngMin

        while (currentLng <= lngMax) {

            if (
                haversineMeters(
                    center.latitude,
                    center.longitude,
                    lat,
                    currentLng
                ) <= radiusMeters
            ) {

                line.add(
                    LatLng(
                        lat,
                        currentLng
                    )
                )
            }

            currentLng += spacingLng
        }

        if (line.size >= 2) {
            paths.add(line)
        }

        lat += spacingLat
    }

    return paths
}


// ============================================================
// DEMO BUILDING ICON
// ============================================================

private fun makeBuildingBitmap3D(
    widthPx: Int = 80,
    heightPx: Int = 120,
    color: Int = 0xFF8B4513.toInt()
): Bitmap {

    val bitmap =
        Bitmap.createBitmap(
            widthPx,
            heightPx,
            Bitmap.Config.ARGB_8888
        )

    val canvas =
        Canvas(bitmap)

    val paint =
        Paint(Paint.ANTI_ALIAS_FLAG)

    paint.style =
        Paint.Style.FILL

    // Main building
    paint.color =
        color

    canvas.drawRect(
        0f,
        heightPx * 0.2f,
        widthPx * 0.75f,
        heightPx.toFloat(),
        paint
    )

    // Roof
    paint.color =
        lightenColor(
            color,
            0.25f
        )

    canvas.drawRect(
        0f,
        0f,
        widthPx * 0.75f,
        heightPx * 0.2f,
        paint
    )

    // Right side = depth effect
    paint.color =
        darkenColor(
            color,
            0.35f
        )

    canvas.drawRect(
        widthPx * 0.75f,
        heightPx * 0.2f,
        widthPx.toFloat(),
        heightPx.toFloat(),
        paint
    )

    // Windows
    paint.color =
        0xFFFFE082.toInt()

    val windowWidth =
        widthPx * 0.12f

    val windowHeight =
        heightPx * 0.08f

    for (row in 0..3) {

        for (column in 0..3) {

            val left =
                widthPx * 0.10f +
                        column * widthPx * 0.16f

            val top =
                heightPx * 0.32f +
                        row * heightPx * 0.14f

            canvas.drawRect(
                left,
                top,
                left + windowWidth,
                top + windowHeight,
                paint
            )
        }
    }

    return bitmap
}


private fun lightenColor(
    color: Int,
    factor: Float
): Int {

    val r =
        ((color shr 16 and 0xFF) +
                (255 - (color shr 16 and 0xFF)) *
                factor)
            .toInt()

    val g =
        ((color shr 8 and 0xFF) +
                (255 - (color shr 8 and 0xFF)) *
                factor)
            .toInt()

    val b =
        ((color and 0xFF) +
                (255 - (color and 0xFF)) *
                factor)
            .toInt()

    return (
            color and -0x1000000
            ) or
            (r shl 16) or
            (g shl 8) or
            b
}


private fun darkenColor(
    color: Int,
    factor: Float
): Int {

    val r =
        ((color shr 16 and 0xFF) *
                (1f - factor))
            .toInt()

    val g =
        ((color shr 8 and 0xFF) *
                (1f - factor))
            .toInt()

    val b =
        ((color and 0xFF) *
                (1f - factor))
            .toInt()

    return (
            color and -0x1000000
            ) or
            (r shl 16) or
            (g shl 8) or
            b
}


// ============================================================
// LITTER ICON
// ============================================================

private fun makeLitterBitmap(
    sizePx: Int = 40
): Bitmap {

    val bitmap =
        Bitmap.createBitmap(
            sizePx,
            sizePx,
            Bitmap.Config.ARGB_8888
        )

    val canvas =
        Canvas(bitmap)

    val paint =
        Paint(Paint.ANTI_ALIAS_FLAG)

    paint.color =
        0xFFFFA500.toInt()

    canvas.drawOval(
        RectF(
            sizePx * 0.15f,
            sizePx * 0.2f,
            sizePx * 0.85f,
            sizePx * 0.7f
        ),
        paint
    )

    paint.color =
        0xFF444444.toInt()

    canvas.drawRect(
        sizePx * 0.35f,
        sizePx * 0.7f,
        sizePx * 0.65f,
        sizePx * 0.9f,
        paint
    )

    return bitmap
}


// ============================================================
// MAIN MAP SCREEN
// ============================================================

@Composable
fun MapScreen(
    modifier: Modifier = Modifier,
    onOpenDigitalTwin: (() -> Unit)? = null
) {

    MapScreenWith3DSimEco(
        modifier = modifier,
        onOpenDigitalTwin = onOpenDigitalTwin
    )
}


// ============================================================
// 3D MAP SCREEN
// ============================================================

@Composable
fun MapScreenWith3DSimEco(
    modifier: Modifier = Modifier,
    onOpenDigitalTwin: (() -> Unit)? = null
) {
    val primaryTwin = AssetRegistry.primaryTwin
    var showTwinBottomSheet by remember { mutableStateOf(false) }
    var activeTwinAsset by remember { mutableStateOf<AssetMetadata?>(null) }

    val context =
        LocalContext.current

    val scope =
        rememberCoroutineScope()


    // --------------------------------------------------------
    // CAMERA
    // --------------------------------------------------------

    val cameraPositionState =
        rememberCameraPositionState {

            position =
                CameraPosition.fromLatLngZoom(
                    LatLng(
                        12.9716,
                        77.5946
                    ),
                    15f
                )
        }


    // --------------------------------------------------------
    // MAP PROPERTIES
    // --------------------------------------------------------

    val mapProperties =
        remember {

            mutableStateOf(
                MapProperties(
                    mapType = MapType.HYBRID,

                    // Enable Google Maps 3D buildings
                    isBuildingEnabled = true
                )
            )
        }


    // --------------------------------------------------------
    // MAP DATA
    // --------------------------------------------------------

    val streets =
        remember {
            mutableStateListOf<List<LatLng>>()
        }

    val buildings =
        remember {
            mutableStateListOf<Pair<LatLng, Int>>()
        }

    val litter =
        remember {
            mutableStateListOf<LatLng>()
        }

    val vehicles =
        remember {
            mutableStateListOf<Vehicle>()
        }


    // --------------------------------------------------------
    // NAVIGATION
    // --------------------------------------------------------

    var runningNavigation by
    remember {
        mutableStateOf(false)
    }

    val navPath =
        remember {
            mutableStateListOf<LatLng>()
        }


    // --------------------------------------------------------
    // SELECTED AREA
    // --------------------------------------------------------

    var selectionCenter by
    remember {
        mutableStateOf<LatLng?>(null)
    }

    val selectionRadius =
        200.0


    // --------------------------------------------------------
    // DOUBLE TAP
    // --------------------------------------------------------

    var lastTapTime by
    remember {
        mutableStateOf(0L)
    }

    var lastTapPosition by
    remember {
        mutableStateOf<LatLng?>(null)
    }


    // --------------------------------------------------------
    // UI
    // --------------------------------------------------------

    var infoText by
    remember {
        mutableStateOf(
            "Long press the map to generate a 3D area"
        )
    }

    var trafficPredictionText by
    remember {
        mutableStateOf(
            "Traffic: normal"
        )
    }


    // --------------------------------------------------------
    // REWARDS
    // --------------------------------------------------------

    val userPoints =
        remember {
            mutableStateOf(0)
        }

    val completedTasks =
        remember {
            mutableStateListOf<String>()
        }


    // --------------------------------------------------------
    // RECOMMENDATIONS
    // --------------------------------------------------------

    val recommendations =
        remember {
            mutableStateListOf<Recommendation>()
        }


    // --------------------------------------------------------
    // DIALOG
    // --------------------------------------------------------

    var showDialog by
    remember {
        mutableStateOf(false)
    }

    var dialogTitle by
    remember {
        mutableStateOf("")
    }

    var dialogMessage by
    remember {
        mutableStateOf("")
    }


    // --------------------------------------------------------
    // BACKEND
    // --------------------------------------------------------

    val backendApi =
        remember {
            createBackendApi()
        }


    // --------------------------------------------------------
    // IMAGE
    // --------------------------------------------------------

    var uploadedImageUri by
    remember {
        mutableStateOf<Uri?>(null)
    }

    var lastAnalysis by
    remember {
        mutableStateOf<ImageAnalysis?>(null)
    }

    var lastReward by
    remember {
        mutableStateOf<RewardResult?>(null)
    }

    var uploading by
    remember {
        mutableStateOf(false)
    }

    var uploadError by
    remember {
        mutableStateOf<String?>(null)
    }


    // --------------------------------------------------------
    // IMAGE PICKER
    // --------------------------------------------------------

    val imagePicker =
        rememberLauncherForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->

            if (uri == null) {
                return@rememberLauncherForActivityResult
            }

            uploadedImageUri =
                uri

            scope.launch {

                try {

                    uploading = true
                    uploadError = null

                    val bytes =
                        readBytesFromUri(
                            context,
                            uri
                        )

                    if (bytes.isEmpty()) {

                        uploadError =
                            "Could not read image"

                        return@launch
                    }

                    val target =
                        cameraPositionState
                            .position
                            .target

                    val response =
                        backendApi.uploadImage(

                            image =
                                createImageMultipart(
                                    bytes
                                ),

                            latitude =
                                strPart(
                                    target.latitude.toString()
                                ),

                            longitude =
                                strPart(
                                    target.longitude.toString()
                                ),

                            userId =
                                strPart(
                                    "user_123"
                                )
                        )


                    if (response.isSuccessful) {

                        val body =
                            response.body()

                        lastAnalysis =
                            body?.analysis

                        lastReward =
                            body?.reward

                        body?.reward?.let { reward ->

                            userPoints.value +=
                                reward.points_total
                        }

                        infoText =
                            "Image analysed successfully"

                    } else {

                        val fallback =
                            localImageAnalysisFallback(
                                bytes
                            )

                        lastAnalysis =
                            fallback

                        lastReward =
                            fallback.reward

                        userPoints.value +=
                            fallback.reward?.points_total
                                ?: 0

                        uploadError =
                            "Server returned ${response.code()}. Local demo analysis used."
                    }

                } catch (error: Exception) {

                    val fallback =
                        localImageAnalysisFallback(
                            ByteArray(100)
                        )

                    lastAnalysis =
                        fallback

                    lastReward =
                        fallback.reward

                    userPoints.value +=
                        fallback.reward?.points_total
                            ?: 0

                    uploadError =
                        error.message
                            ?: "Upload failed. Local demo analysis used."

                } finally {

                    uploading = false
                }
            }
        }


    // --------------------------------------------------------
    // BUILDING ICON
    // --------------------------------------------------------

    val buildingBitmap =
        remember {

            makeBuildingBitmap3D(
                widthPx = 80,
                heightPx = 120
            )
        }


    // --------------------------------------------------------
    // LITTER ICON
    // --------------------------------------------------------

    val litterBitmap =
        remember {

            makeLitterBitmap(
                sizePx = 40
            )
        }


    // --------------------------------------------------------
    // VEHICLE ANIMATION
    // --------------------------------------------------------

    LaunchedEffect(Unit) {

        while (true) {

            vehicles.forEach { vehicle ->

                val distance =
                    vehicle.speedMps * 0.7

                val radians =
                    Math.toRadians(
                        vehicle.heading.toDouble()
                    )

                val dLat =
                    metersToDegreesLat(
                        distance * cos(radians)
                    )

                val dLng =
                    metersToDegreesLng(
                        distance * sin(radians),
                        vehicle.position.latitude
                    )

                vehicle.position =
                    LatLng(
                        vehicle.position.latitude + dLat,
                        vehicle.position.longitude + dLng
                    )
            }

            delay(700L)
        }
    }


    // --------------------------------------------------------
    // NAVIGATION ANIMATION
    // --------------------------------------------------------

    LaunchedEffect(
        runningNavigation,
        navPath.size
    ) {

        if (
            !runningNavigation ||
            navPath.size < 2
        ) {
            return@LaunchedEffect
        }

        while (runningNavigation) {

            for (
            index in 0 until navPath.size - 1
            ) {

                val start =
                    navPath[index]

                val end =
                    navPath[index + 1]

                val bearing =
                    computeBearing(
                        start,
                        end
                    )

                for (step in 1..40) {

                    if (!runningNavigation) {
                        break
                    }

                    val t =
                        step / 40.0

                    val position =
                        lerpLatLng(
                            start,
                            end,
                            t
                        )

                    cameraPositionState.position =
                        CameraPosition.Builder()
                            .target(position)
                            .zoom(18f)
                            .tilt(60f)
                            .bearing(bearing)
                            .build()

                    delay(50L)
                }
            }
        }
    }


    // ========================================================
    // UI
    // ========================================================

    Box(
        modifier =
            modifier.fillMaxSize()
    ) {


        // ====================================================
        // GOOGLE MAP
        // ====================================================

        GoogleMap(

            modifier =
                Modifier.fillMaxSize(),

            cameraPositionState =
                cameraPositionState,

            properties =
                mapProperties.value,

            onMapLongClick = { latLng ->

                // Move camera to selected location
                cameraPositionState.position =
                    CameraPosition.Builder()
                        .target(latLng)
                        .zoom(17.5f)
                        .tilt(60f)
                        .bearing(0f)
                        .build()


                // Generate streets
                val newStreets =
                    generateGridPaths(
                        center = latLng,
                        radiusMeters = selectionRadius,
                        spacingMeters = 40.0
                    )

                streets.clear()
                streets.addAll(newStreets)


                // Generate buildings
                buildings.clear()

                val random =
                    Random(
                        latLng.latitude.hashCode() xor
                                latLng.longitude.hashCode()
                    )

                newStreets.forEach { street ->

                    street.forEachIndexed { index, point ->

                        if (
                            index % 2 == 0 &&
                            random.nextFloat() < 0.45f
                        ) {

                            val height =
                                random.nextInt(
                                    1,
                                    5
                                )

                            buildings.add(
                                point to height
                            )
                        }
                    }
                }


                // Generate litter
                litter.clear()

                newStreets.forEach { street ->

                    for (
                    index in 0 until street.size - 1
                    ) {

                        if (
                            random.nextFloat() < 0.08f
                        ) {

                            litter.add(
                                lerpLatLng(
                                    street[index],
                                    street[index + 1],
                                    random.nextDouble()
                                )
                            )
                        }
                    }
                }


                // Generate vehicles
                vehicles.clear()

                if (newStreets.isNotEmpty()) {

                    spawnVehiclesOnStreet(
                        vehicles,
                        newStreets.first(),
                        6
                    )
                }


                selectionCenter =
                    latLng

                infoText =
                    "3D area generated: " +
                            "${selectionRadius.toInt()}m radius | " +
                            "Streets: ${streets.size} | " +
                            "Buildings: ${buildings.size} | " +
                            "Vehicles: ${vehicles.size} | " +
                            "Litter: ${litter.size}"
            },


            onMapClick = { latLng ->

                val now =
                    System.currentTimeMillis()

                val previousTime =
                    lastTapTime

                val previousPosition =
                    lastTapPosition


                if (
                    now - previousTime <= 350 &&
                    previousPosition != null
                ) {

                    val distance =
                        haversineMeters(
                            previousPosition.latitude,
                            previousPosition.longitude,
                            latLng.latitude,
                            latLng.longitude
                        )


                    if (distance <= 30) {

                        if (streets.isNotEmpty()) {

                            val street =
                                streets[
                                    Random.nextInt(
                                        streets.size
                                    )
                                ]

                            recommendations.clear()

                            recommendations.add(
                                Recommendation.EcoTask(
                                    id = "eco_task",
                                    title = "Use off-peak travel",
                                    description =
                                        "Choose a less busy time to reduce congestion.",
                                    rewardPoints = 6
                                )
                            )

                            recommendations.add(
                                Recommendation.DriverCheck(
                                    id = "driver_check",
                                    vehicleType = "Taxi",
                                    description =
                                        "Encourage drivers to keep vehicles clean.",
                                    rewardPoints = 10
                                )
                            )

                            recommendations.add(
                                Recommendation.AwarenessUpload(
                                    id = "awareness",
                                    title = "Upload cleanliness photo",
                                    description =
                                        "Upload a photo to raise awareness."
                                )
                            )


                            navPath.clear()

                            val step =
                                max(
                                    1,
                                    street.size / 6
                                )

                            street.forEachIndexed { index, point ->

                                if (
                                    index % step == 0
                                ) {

                                    navPath.add(
                                        point
                                    )
                                }
                            }


                            vehicles.clear()

                            spawnVehiclesOnStreet(
                                vehicles,
                                street,
                                6
                            )


                            infoText =
                                "Street selected. " +
                                        "Recommendations and navigation path generated."
                        }
                    }


                    lastTapTime = 0L
                    lastTapPosition = null

                } else {

                    lastTapTime = now
                    lastTapPosition = latLng
                }
            }

        ) {


            // =================================================
            // STREETS
            // =================================================

            streets.forEach { street ->

                Polyline(
                    points = street,
                    width = 7f
                )
            }


            // =================================================
            // BUILDINGS
            // =================================================

            buildings.forEach { building ->

                val position =
                    building.first

                val height =
                    building.second

                val scale =
                    (0.55f + height * 0.25f)
                        .coerceIn(
                            0.55f,
                            1.6f
                        )

                val bitmap =
                    Bitmap.createScaledBitmap(

                        buildingBitmap,

                        (
                                buildingBitmap.width *
                                        scale
                                ).toInt().coerceAtLeast(1),

                        (
                                buildingBitmap.height *
                                        scale
                                ).toInt().coerceAtLeast(1),

                        true
                    )


                Marker(

                    state =
                        MarkerState(
                            position
                        ),

                    title =
                        "3D Building",

                    snippet =
                        "Building height level: $height",

                    icon =
                        BitmapDescriptorFactory
                            .fromBitmap(
                                bitmap
                            ),

                    anchor =
                        Offset(
                            0.5f,
                            1.0f
                        ),

                    zIndex =
                        10f
                )
            }


            // =================================================
            // LITTER
            // =================================================

            litter.forEach { position ->

                Marker(

                    state =
                        MarkerState(
                            position
                        ),

                    title =
                        "Litter",

                    snippet =
                        "Cleanliness issue",

                    icon =
                        BitmapDescriptorFactory
                            .fromBitmap(
                                litterBitmap
                            ),

                    zIndex =
                        20f
                )
            }


            // =================================================
            // VEHICLES
            // =================================================

            vehicles.forEach { vehicle ->

                Marker(

                    state =
                        MarkerState(
                            vehicle.position
                        ),

                    title =
                        vehicle.type,

                    snippet =
                        "${"%.1f".format(vehicle.speedMps)} m/s",

                    icon =
                        BitmapDescriptorFactory
                            .defaultMarker(
                                BitmapDescriptorFactory
                                    .HUE_AZURE
                            ),

                    rotation =
                        vehicle.heading,

                    anchor =
                        Offset(
                            0.5f,
                            0.5f
                        ),

                    zIndex =
                        30f
                )
            }


            // =================================================
            // NAVIGATION PATH
            // =================================================

            if (navPath.size >= 2) {

                Polyline(

                    points =
                        navPath,

                    width =
                        12f
                )
            }


            // =================================================
            // GEOREFERENCED 3D DIGITAL TWIN (SILK BOARD CORRIDOR)
            // =================================================
            Marker(
                state = MarkerState(LatLng(primaryTwin.latitude, primaryTwin.longitude)),
                title = "Indiranagar 100ft Road 3D Digital Twin",
                snippet = "Geo-Referenced Defect Site • Tap to open 3D Twin",
                icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_CYAN),
                zIndex = 40f,
                onClick = {
                    activeTwinAsset = null
                    showTwinBottomSheet = true
                    false
                },
                onInfoWindowClick = {
                    onOpenDigitalTwin?.invoke()
                }
            )

            primaryTwin.localizedAssets.forEach { asset ->
                val lat = asset.latitude ?: primaryTwin.latitude
                val lng = asset.longitude ?: primaryTwin.longitude
                Marker(
                    state = MarkerState(LatLng(lat, lng)),
                    title = asset.name,
                    snippet = "${asset.category.label} • ${asset.defectStatus}",
                    icon = BitmapDescriptorFactory.defaultMarker(
                        when (asset.id) {
                            "POTHOLE" -> BitmapDescriptorFactory.HUE_RED
                            "GARBAGE" -> BitmapDescriptorFactory.HUE_ORANGE
                            "PATCH_WORK" -> BitmapDescriptorFactory.HUE_YELLOW
                            else -> BitmapDescriptorFactory.HUE_VIOLET
                        }
                    ),
                    zIndex = 35f,
                    onClick = {
                        activeTwinAsset = asset
                        showTwinBottomSheet = true
                        false
                    },
                    onInfoWindowClick = {
                        onOpenDigitalTwin?.invoke()
                    }
                )
            }

            // =================================================
            // SELECTED AREA
            // =================================================

            selectionCenter?.let { center ->

                Circle(

                    center =
                        center,

                    radius =
                        selectionRadius,

                    strokeWidth =
                        3f
                )
            }
        }


        // ====================================================
        // TOP MENU
        // ====================================================

        MapTopActionIcon(

            modifier =
                Modifier
                    .align(
                        Alignment.TopEnd
                    )
                    .padding(12.dp),

            timeslots =
                generateTimeslots(),

            onUploadClicked = {

                imagePicker.launch(
                    "image/*"
                )
            },

            onTimeslotSelected = { time ->

                val traffic =
                    approxTrafficForTime(
                        time
                    )

                trafficPredictionText =
                    "Traffic: $traffic"

                dialogTitle =
                    "Traffic Prediction"

                dialogMessage =
                    "Time: $time\nTraffic: $traffic"

                showDialog =
                    true
            },

            userPointsState =
                userPoints
        )


        // ====================================================
        // BOTTOM PANEL
        // ====================================================

        Card(

            modifier =
                Modifier
                    .align(
                        Alignment.BottomCenter
                    )
                    .fillMaxWidth()
                    .padding(12.dp),

            shape =
                RoundedCornerShape(
                    16.dp
                ),

            elevation =
                CardDefaults
                    .cardElevation(
                        defaultElevation = 8.dp
                    )
        ) {

            Column(

                modifier =
                    Modifier
                        .padding(12.dp)
                        .heightIn(
                            max = 300.dp
                        )
            ) {

                Text(
                    text =
                        infoText,

                    style =
                        MaterialTheme
                            .typography
                            .bodyMedium
                )


                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )


                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(
                            8.dp
                        )
                ) {

                    Button(

                        onClick = {

                            runningNavigation =
                                !runningNavigation

                            if (runningNavigation) {

                                infoText =
                                    "3D navigation started. Camera will tilt and move along the route."

                            } else {

                                infoText =
                                    "Navigation stopped."
                            }
                        }

                    ) {

                        Text(
                            if (runningNavigation)
                                "Stop Navigation"
                            else
                                "Inspect in 3D Digital Twin"
                        )
                    }


                    OutlinedButton(

                        onClick = {

                            streets.clear()
                            buildings.clear()
                            litter.clear()
                            vehicles.clear()
                            navPath.clear()
                            recommendations.clear()

                            selectionCenter =
                                null

                            runningNavigation =
                                false

                            infoText =
                                "Map cleared"
                        }

                    ) {

                        Text(
                            "Clear"
                        )
                    }
                }


                Spacer(
                    modifier =
                        Modifier.height(6.dp)
                )


                Text(
                    trafficPredictionText
                )


                Text(
                    "Your points: ${userPoints.value}"
                )


                if (uploading) {

                    Text(
                        "Processing image..."
                    )
                }


                uploadError?.let { error ->

                    Text(
                        "Info: $error",
                        color =
                            MaterialTheme
                                .colorScheme
                                .error
                    )
                }


                uploadedImageUri?.let { uri ->

                    Spacer(
                        modifier =
                            Modifier.height(6.dp)
                    )

                    AsyncImage(

                        model =
                            ImageRequest.Builder(
                                context
                            )
                                .data(uri)
                                .crossfade(true)
                                .build(),

                        contentDescription =
                            "Uploaded image",

                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(90.dp),

                        contentScale =
                            ContentScale.Crop
                    )
                }


                lastAnalysis?.let { analysis ->

                    Spacer(
                        modifier =
                            Modifier.height(6.dp)
                    )

                    Text(
                        "Analysis"
                    )

                    Text(
                        "Litter: ${analysis.litter_count}"
                    )

                    Text(
                        "Litter area: ${
                            "%.2f".format(
                                analysis.litter_area_ratio
                            )
                        }"
                    )

                    Text(
                        "Haze: ${
                            "%.2f".format(
                                analysis.haze_score
                            )
                        }"
                    )
                }


                lastReward?.let { reward ->

                    Text(
                        "Reward: +${reward.points_total} points"
                    )
                }


                if (
                    recommendations.isNotEmpty()
                ) {

                    Spacer(
                        modifier =
                            Modifier.height(6.dp)
                    )

                    Text(
                        "Recommendations"
                    )


                    recommendations.forEach { recommendation ->

                        when (recommendation) {

                            is Recommendation.EcoTask -> {

                                Button(

                                    modifier =
                                        Modifier.fillMaxWidth(),

                                    onClick = {

                                        if (
                                            !completedTasks.contains(
                                                recommendation.id
                                            )
                                        ) {

                                            completedTasks.add(
                                                recommendation.id
                                            )

                                            userPoints.value +=
                                                recommendation.rewardPoints

                                            dialogTitle =
                                                "Eco Task Completed"

                                            dialogMessage =
                                                "You earned ${recommendation.rewardPoints} points."

                                            showDialog =
                                                true
                                        }
                                    }

                                ) {

                                    Text(
                                        "${recommendation.title} +${recommendation.rewardPoints}"
                                    )
                                }
                            }


                            is Recommendation.DriverCheck -> {

                                Button(

                                    modifier =
                                        Modifier.fillMaxWidth(),

                                    onClick = {

                                        if (
                                            !completedTasks.contains(
                                                recommendation.id
                                            )
                                        ) {

                                            completedTasks.add(
                                                recommendation.id
                                            )

                                            userPoints.value +=
                                                recommendation.rewardPoints
                                        }
                                    }

                                ) {

                                    Text(
                                        "Verify ${recommendation.vehicleType} +${recommendation.rewardPoints}"
                                    )
                                }
                            }


                            is Recommendation.AwarenessUpload -> {

                                OutlinedButton(

                                    modifier =
                                        Modifier.fillMaxWidth(),

                                    onClick = {

                                        imagePicker.launch(
                                            "image/*"
                                        )
                                    }

                                ) {

                                    Text(
                                        recommendation.title
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ====================================================
        // FLOATING 3D DIGITAL TWIN SHORTCUT (TOP CENTER)
        // ====================================================
        androidx.compose.material3.Surface(
            shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
            color = androidx.compose.ui.graphics.Color(0xFF0F172A).copy(alpha = 0.94f),
            border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFF0D9488)),
            shadowElevation = 6.dp,
            modifier = androidx.compose.ui.Modifier
                .align(Alignment.TopCenter)
                .padding(top = 16.dp)
                .clickable { activeTwinAsset = null; onOpenDigitalTwin?.invoke() }
        ) {
            Row(
                modifier = androidx.compose.ui.Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = androidx.compose.ui.Modifier
                        .size(8.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(androidx.compose.ui.graphics.Color(0xFF2DD4BF))
                )
                Spacer(androidx.compose.ui.Modifier.width(8.dp))
                Text(
                    text = "Indiranagar 3D Twin • Geo-Verified Defect",
                    color = androidx.compose.ui.graphics.Color.White,
                    fontSize = 11.5.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
                Spacer(androidx.compose.ui.Modifier.width(6.dp))
                androidx.compose.material3.Surface(
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
                    color = androidx.compose.ui.graphics.Color(0xFF0D9488)
                ) {
                    Text(
                        text = "3D VIEW",
                        color = androidx.compose.ui.graphics.Color.White,
                        fontSize = 8.5.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        modifier = androidx.compose.ui.Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // ====================================================
        // GEOREFERENCED 3D DIGITAL TWIN BOTTOM CARD
        // ====================================================
        AnimatedVisibility(
            visible = showTwinBottomSheet,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
            modifier = androidx.compose.ui.Modifier
                .align(Alignment.BottomCenter)
                .padding(14.dp)
        ) {
            Card(
                modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
            ) {
                Column(modifier = androidx.compose.ui.Modifier.padding(16.dp)) {
                    Row(
                        modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            androidx.compose.material3.Surface(
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp),
                                color = androidx.compose.ui.graphics.Color(0xFF0D9488)
                            ) {
                                Text(
                                    text = "3D TWIN",
                                    color = androidx.compose.ui.graphics.Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                    modifier = androidx.compose.ui.Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(androidx.compose.ui.Modifier.width(8.dp))
                            Text(
                                text = activeTwinAsset?.name ?: primaryTwin.title,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                fontSize = 14.sp,
                                color = androidx.compose.ui.graphics.Color(0xFF0F172A)
                            )
                        }

                        IconButton(
                            onClick = { showTwinBottomSheet = false },
                            modifier = androidx.compose.ui.Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close", modifier = androidx.compose.ui.Modifier.size(16.dp))
                        }
                    }

                    Spacer(androidx.compose.ui.Modifier.height(6.dp))
                    Text(
                        text = activeTwinAsset?.details
                            ?: "Georeferenced photogrammetry 3D digital twin at Outer Ring Road, Silk Board. Contains verified road surface defect #PT-104 for municipal remediation.",
                        fontSize = 12.sp,
                        color = androidx.compose.ui.graphics.Color(0xFF475569)
                    )

                    Spacer(androidx.compose.ui.Modifier.height(8.dp))
                    Row(
                        modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "GPS: ${activeTwinAsset?.latitude ?: primaryTwin.latitude}° N, ${activeTwinAsset?.longitude ?: primaryTwin.longitude}° E",
                            fontSize = 11.sp,
                            color = androidx.compose.ui.graphics.Color(0xFF64748B),
                            fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                        )
                        Text(
                            text = "Ward 174 • Civic Grid",
                            fontSize = 11.sp,
                            color = androidx.compose.ui.graphics.Color(0xFF0D9488),
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                        )
                    }

                    Spacer(androidx.compose.ui.Modifier.height(12.dp))

                    Button(
                        onClick = {
                            showTwinBottomSheet = false
                            onOpenDigitalTwin?.invoke()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color(0xFF0D9488)),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
                        modifier = androidx.compose.ui.Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, modifier = androidx.compose.ui.Modifier.size(16.dp))
                        Spacer(androidx.compose.ui.Modifier.width(8.dp))
                        Text(
                            text = "Open 3D Digital Twin (Filament Engine)",
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }


    // ========================================================
    // DIALOG
    // ========================================================

    if (showDialog) {

        AlertDialog(

            onDismissRequest = {
                showDialog = false
            },

            title = {
                Text(
                    dialogTitle
                )
            },

            text = {
                Text(
                    dialogMessage
                )
            },

            confirmButton = {

                Button(

                    onClick = {
                        showDialog = false
                    }

                ) {

                    Text(
                        "OK"
                    )
                }
            }
        )
    }
}


// ============================================================
// TOP ACTION MENU
// ============================================================

@Composable
fun MapTopActionIcon(

    timeslots: List<String>,

    onUploadClicked: () -> Unit,

    onTimeslotSelected: (String) -> Unit,

    userPointsState: MutableState<Int>,

    modifier: Modifier = Modifier
) {

    var expanded by
    remember {
        mutableStateOf(false)
    }

    var metroFrequency by
    remember {
        mutableStateOf(0)
    }

    var evFrequency by
    remember {
        mutableStateOf(0)
    }

    var showRedeemDialog by
    remember {
        mutableStateOf(false)
    }


    Column(

        modifier =
            modifier.zIndex(20f),

        horizontalAlignment =
            Alignment.End
    ) {

        IconButton(

            onClick = {
                expanded = !expanded
            },

            modifier =
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        MaterialTheme
                            .colorScheme
                            .primary
                    )
        ) {

            Icon(

                imageVector =
                    Icons.Default.MoreVert,

                contentDescription =
                    "Menu",

                tint =
                    Color.White
            )
        }


        AnimatedVisibility(

            visible =
                expanded,

            enter =
                fadeIn() +
                        expandVertically(),

            exit =
                fadeOut() +
                        shrinkVertically()
        ) {

            Card(

                modifier =
                    Modifier
                        .widthIn(
                            max = 340.dp
                        )
                        .shadow(
                            8.dp,
                            RoundedCornerShape(
                                12.dp
                            )
                        ),

                shape =
                    RoundedCornerShape(
                        12.dp
                    ),

                elevation =
                    CardDefaults
                        .cardElevation(
                            defaultElevation = 8.dp
                        )
            ) {

                Column(

                    modifier =
                        Modifier.padding(
                            10.dp
                        )
                ) {

                    Row(

                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clickable {

                                    onUploadClicked()

                                    expanded =
                                        false
                                }
                                .padding(8.dp),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Icon(

                            imageVector =
                                Icons.Default.Upload,

                            contentDescription =
                                "Upload",

                            tint =
                                MaterialTheme
                                    .colorScheme
                                    .primary
                        )


                        Spacer(
                            modifier =
                                Modifier.width(
                                    10.dp
                                )
                        )


                        Text(
                            "Upload awareness image"
                        )
                    }


                    HorizontalDivider()


                    Text(
                        "Select timeslot",
                        modifier =
                            Modifier.padding(
                                top = 10.dp,
                                start = 6.dp
                            )
                    )


                    Row(

                        modifier =
                            Modifier
                                .horizontalScroll(
                                    rememberScrollState()
                                )
                                .padding(6.dp),

                        horizontalArrangement =
                            Arrangement.spacedBy(
                                6.dp
                            )
                    ) {

                        timeslots.forEach { time ->

                            FilterChip(

                                selected =
                                    false,

                                onClick = {

                                    onTimeslotSelected(
                                        time
                                    )

                                    expanded =
                                        false
                                },

                                label = {
                                    Text(time)
                                }
                            )
                        }
                    }


                    HorizontalDivider()


                    Row(

                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(6.dp),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(
                            "Metro rides: $metroFrequency"
                        )

                        Spacer(
                            modifier =
                                Modifier.width(
                                    8.dp
                                )
                        )

                        Button(

                            onClick = {
                                metroFrequency++
                            }

                        ) {

                            Text(
                                "+1"
                            )
                        }
                    }


                    Row(

                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(6.dp),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(
                            "EV rides: $evFrequency"
                        )

                        Spacer(
                            modifier =
                                Modifier.width(
                                    8.dp
                                )
                        )

                        Button(

                            onClick = {
                                evFrequency++
                            }

                        ) {

                            Text(
                                "+1"
                            )
                        }
                    }


                    if (
                        metroFrequency >= 10
                    ) {

                        Text(
                            "Metro reward unlocked!"
                        )
                    }


                    if (
                        evFrequency >= 5
                    ) {

                        Text(
                            "EV reward unlocked!"
                        )
                    }


                    HorizontalDivider()


                    Row(

                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clickable {

                                    showRedeemDialog =
                                        true
                                }
                                .padding(8.dp),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Icon(

                            imageVector =
                                Icons.Default.Star,

                            contentDescription =
                                "Rewards",

                            tint =
                                MaterialTheme
                                    .colorScheme
                                    .primary
                        )


                        Spacer(
                            modifier =
                                Modifier.width(
                                    10.dp
                                )
                        )


                        Text(
                            "Redeem rewards"
                        )
                    }
                }
            }
        }
    }


    if (showRedeemDialog) {

        AlertDialog(

            onDismissRequest = {
                showRedeemDialog = false
            },

            title = {
                Text(
                    "Redeem Rewards"
                )
            },

            text = {

                Column {

                    Text(
                        "Available rewards:"
                    )

                    Spacer(
                        modifier =
                            Modifier.height(
                                8.dp
                            )
                    )

                    Text(
                        "Domino's - 20% off"
                    )

                    Text(
                        "Adidas - 15% off"
                    )

                    Text(
                        "BookMyShow - ₹100 cashback"
                    )

                    Spacer(
                        modifier =
                            Modifier.height(
                                12.dp
                            )
                    )

                    Text(
                        "Your points: ${userPointsState.value}"
                    )
                }
            },

            confirmButton = {

                Button(

                    onClick = {

                        if (
                            userPointsState.value >= 50
                        ) {

                            userPointsState.value -=
                                50
                        }

                        showRedeemDialog =
                            false
                    }

                ) {

                    Text(
                        "Redeem for 50 pts"
                    )
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {
                        showRedeemDialog = false
                    }

                ) {

                    Text(
                        "Cancel"
                    )
                }
            }
        )
    }
}


// ============================================================
// VEHICLE SPAWNER
// ============================================================

private fun spawnVehiclesOnStreet(

    vehicles: MutableList<Vehicle>,

    street: List<LatLng>,

    count: Int
) {

    if (street.size < 2) {
        return
    }


    val random =
        Random(
            System.currentTimeMillis()
        )


    repeat(count) {

        val index =
            random.nextInt(
                street.size - 1
            )

        val t =
            random.nextDouble()


        val position =
            lerpLatLng(
                street[index],
                street[index + 1],
                t
            )


        val heading =
            computeBearing(
                street[index],
                street[index + 1]
            )


        vehicles.add(

            Vehicle(

                id =
                    "vehicle_${System.nanoTime()}",

                position =
                    position,

                heading =
                    heading,

                speedMps =
                    random
                        .nextInt(4, 10)
                        .toFloat(),

                type =
                    listOf(
                        "Taxi",
                        "Auto",
                        "Bus",
                        "Car"
                    ).random()
            )
        )
    }
}