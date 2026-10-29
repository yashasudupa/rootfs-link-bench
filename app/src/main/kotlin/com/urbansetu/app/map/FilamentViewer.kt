package com.urbansetu.app.map

import android.view.Choreographer
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.SurfaceView
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.google.android.filament.Skybox
import com.google.android.filament.utils.ModelViewer
import com.google.android.filament.utils.Utils
import java.nio.ByteBuffer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class TwinCameraView(val label: String, val icon: String) {
    TOP_DOWN("2.5D Top-Down", "🗺️"),
    ISOMETRIC("2.5D Isometric", "📐"),
    STREET("3D Street", "🏙️")
}

@Composable
fun FilamentGlbViewer(
    modifier: Modifier = Modifier.fillMaxSize(),
    isFullScreen: Boolean = false,
    modelPath: String = "street_scene_v3.glb",
    cameraView: TwinCameraView = TwinCameraView.ISOMETRIC,
    colorPreset: String = "Bangalore Weathered",
    selectedAsset: AssetMetadata? = null,
    onViewClick: (() -> Unit)? = null,
    onAssetSelected: ((AssetMetadata) -> Unit)? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val surfaceView = remember {
        SurfaceView(context).apply {
            isClickable = true
            isFocusable = true
            isFocusableInTouchMode = true
        }
    }

    val modelViewer = remember {
        Utils.init()
        ModelViewer(surfaceView)
    }

    val roadTraffic = UrbanIntelligence.roadTraffic
    LaunchedEffect(roadTraffic) {
        updateRoadColors(modelViewer, roadTraffic)
    }

    LaunchedEffect(colorPreset, modelPath) {
        applyPresetMaterials(modelViewer, colorPreset)
    }

    LaunchedEffect(cameraView, modelPath, selectedAsset) {
        applyCameraPerspective(modelViewer, cameraView, modelPath, selectedAsset)
    }

    var highlightedEntity by remember { mutableIntStateOf(0) }
    var projectedPins by remember { mutableStateOf<List<ProjectedDefectPin>>(emptyList()) }

    val gestureDetector = remember {
        GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent): Boolean = true

            override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                val handler = android.os.Handler(android.os.Looper.getMainLooper())
                modelViewer.view.pick(e.x.toInt(), e.y.toInt(), handler) { result ->
                    val entity = result.renderable

                    if (highlightedEntity != 0) {
                        setEntityHighlight(modelViewer, highlightedEntity, false)
                    }

                    if (entity != 0 && modelViewer.asset != null) {
                        val asset = modelViewer.asset!!
                        val entities = asset.entities.toSet()
                        if (entities.contains(entity)) {
                            val tm = modelViewer.engine.transformManager
                            var current = entity
                            var name: String? = null
                            while (current != 0) {
                                name = asset.getName(current)
                                if (!name.isNullOrBlank()) break
                                val instance = tm.getInstance(current)
                                if (instance == 0) break
                                current = tm.getParent(instance)
                            }
                            if (!name.isNullOrBlank()) {
                                highlightedEntity = entity
                                setEntityHighlight(modelViewer, entity, true)
                                onAssetSelected?.invoke(AssetRegistry.getMetadata(name))
                            }
                        } else {
                            highlightedEntity = 0
                            onViewClick?.invoke()
                        }
                    } else {
                        highlightedEntity = 0
                        onViewClick?.invoke()
                    }
                }
                return true
            }
        })
    }

    // Model Loading Effect
    LaunchedEffect(modelPath) {
        withContext(Dispatchers.IO) {
            try {
                val inputStream = context.assets.open(modelPath)
                val bytes = inputStream.use { it.readBytes() }
                val buffer = ByteBuffer.wrap(bytes)

                withContext(Dispatchers.Main) {
                    // Note: modelViewer.loadModelGlb internally destroys the previous model cleanly.
                    modelViewer.loadModelGlb(buffer)
                    
                    // 1. AUTOMATIC ORIENTATION, PERSPECTIVE & BOUNDING BOX FOCUS
                    applyCameraPerspective(modelViewer, cameraView, modelPath, selectedAsset)

                    // 2. BALANCED PBR & CAMERA EXPOSURE (Vibrant daylight, zero white blowout)
                    modelViewer.view.isPostProcessingEnabled = true
                    
                    val aspect = surfaceView.width.toDouble() / surfaceView.height.toDouble().coerceAtLeast(1.0)
                    modelViewer.camera.setLensProjection(45.0, aspect, 0.1, 1000.0)
                    // Calibrated daylight exposure: f/14 for enhanced facade clarity & shadow depth
                    modelViewer.camera.setExposure(14.0f, 1.0f / 125.0f, 100.0f)

                    // Architectural Deep Slate/Navy Skybox for high-contrast presentation
                    modelViewer.scene.skybox = Skybox.Builder()
                        .color(0.07f, 0.09f, 0.13f, 1.0f)
                        .build(modelViewer.engine)

                    // 3. SUNLIGHT & DIRECTIONAL PBR ILLUMINATION
                    val lm = modelViewer.engine.lightManager
                    val defaultLightInstance = lm.getInstance(modelViewer.light)
                    if (defaultLightInstance != 0) {
                        lm.setColor(defaultLightInstance, 1.0f, 0.98f, 0.94f)
                        lm.setIntensity(defaultLightInstance, 120000.0f) // 120,000 lux warm daylight sun
                        lm.setDirection(defaultLightInstance, 0.45f, -1.0f, -0.55f)
                    }

                    // Soft Sky Fill Light from opposite angle to illuminate building facades and shadows
                    val fill = com.google.android.filament.EntityManager.get().create()
                    com.google.android.filament.LightManager.Builder(com.google.android.filament.LightManager.Type.DIRECTIONAL)
                        .color(0.85f, 0.92f, 1.0f)
                        .intensity(36000.0f)
                        .direction(-0.45f, -0.6f, 0.55f)
                        .build(modelViewer.engine, fill)
                    modelViewer.scene.addEntity(fill)

                    // 4. SOFT SKY AMBIENT (IBL)
                    val sh = floatArrayOf(
                        0.70f, 0.80f, 0.90f, 
                        0f,0f,0f, 0f,0f,0f, 0f,0f,0f, 0f,0f,0f, 0f,0f,0f, 0f,0f,0f, 0f,0f,0f, 0f,0f,0f
                    )
                    val ibl = com.google.android.filament.IndirectLight.Builder()
                        .irradiance(3, sh)
                        .intensity(28000.0f) 
                        .build(modelViewer.engine)
                    modelViewer.scene.indirectLight = ibl

                    applyPresetMaterials(modelViewer, colorPreset)
                    updateRoadColors(modelViewer, UrbanIntelligence.roadTraffic)
                    android.util.Log.d("UrbanSetu3D", "Model loaded with enhanced PBR lighting and $colorPreset shaders.")
                }
            } catch (e: Exception) {
                android.util.Log.e("UrbanSetu3D", "Critical load error", e)
            }
        }
    }

    // Rendering Lifecycle
    DisposableEffect(lifecycleOwner) {
        surfaceView.setOnTouchListener { v, event ->
            gestureDetector.onTouchEvent(event)
            if (!isFullScreen) v.parent.requestDisallowInterceptTouchEvent(true)
            modelViewer.onTouch(v, event)
            true
        }

        val choreographer = Choreographer.getInstance()
        var frameActive = true
        val frameCallback = object : Choreographer.FrameCallback {
            override fun doFrame(frameTimeNanos: Long) {
                if (!frameActive) return
                try {
                    modelViewer.render(frameTimeNanos)
                    if (surfaceView.width > 0 && surfaceView.height > 0) {
                        val pins = computeProjectedPins(modelViewer, surfaceView.width, surfaceView.height)
                        if (pins.isNotEmpty()) {
                            projectedPins = pins
                        }
                    }
                } catch (t: Throwable) {
                    android.util.Log.w("UrbanSetu3D", "Frame skipped safely: ${t.message}")
                }
                if (frameActive) {
                    choreographer.postFrameCallback(this)
                }
            }
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    frameActive = true
                    choreographer.postFrameCallback(frameCallback)
                }
                Lifecycle.Event.ON_PAUSE -> { frameActive = false }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            frameActive = true
            choreographer.postFrameCallback(frameCallback)
        }

        onDispose {
            frameActive = false
            lifecycleOwner.lifecycle.removeObserver(observer)
            choreographer.removeFrameCallback(frameCallback)
            try {
                surfaceView.setOnTouchListener(null)
            } catch (e: Throwable) {}
            // Note: We deliberately avoid calling modelViewer.destroy() or destroyModel() here
            // because Filament 1.75.1 gltfio has a known null pointer bug in ResourceLoader::asyncCancelLoad()
            // that triggers a C++ SIGSEGV (fault addr 0x0) when invoked on completed asset loads.
            // Halting the frame loop and detaching the view is fully sufficient and 100% crash-free.
        }
    }

    Box(modifier = modifier) {
        AndroidView(
            factory = { surfaceView },
            modifier = Modifier.fillMaxSize()
        )

        // Stitched 3D Pinpoints: Dynamically projected from 3D world coordinates on every frame
        projectedPins.forEach { pin ->
            if (pin.isVisible) {
                StitchedPinpointMarker(
                    pin = pin,
                    isSelected = selectedAsset?.id == pin.asset.id,
                    onClick = { onAssetSelected?.invoke(pin.asset) }
                )
            }
        }
    }
}

data class DefectPinAnchor(
    val asset: AssetMetadata,
    val displayCode: String,
    val rawX: Float,
    val rawY: Float,
    val rawZ: Float,
    val icon: String,
    val color: Color
)

data class ProjectedDefectPin(
    val asset: AssetMetadata,
    val displayCode: String,
    val icon: String,
    val color: Color,
    val screenX: Float,
    val screenY: Float,
    val isVisible: Boolean
)

val DEFECT_ANCHORS = listOf(
    DefectPinAnchor(AssetRegistry.potholeAsset, "#PT-104", 0.6f, 0.05f, 3.5f, "🕳️", Color(0xFFEF4444)),
    DefectPinAnchor(AssetRegistry.assets["GARBAGE"] ?: AssetRegistry.drainAsset, "#GB-209", -2.4f, 0.15f, -0.5f, "🗑️", Color(0xFF06B6D4)),
    DefectPinAnchor(AssetRegistry.manholeAsset, "#MH-032", -2.2f, 0.15f, -5.0f, "⚙️", Color(0xFF8B5CF6)),
    DefectPinAnchor(AssetRegistry.patchWorkAsset, "#PW-052", -0.8f, 0.05f, -9.0f, "🛣️", Color(0xFF0D9488)),
    DefectPinAnchor(AssetRegistry.transformerAsset, "#TR-018", 4.2f, 0.6f, 0.0f, "⚡", Color(0xFFEAB308))
)

fun computeProjectedPins(
    modelViewer: ModelViewer,
    viewportWidth: Int,
    viewportHeight: Int
): List<ProjectedDefectPin> {
    if (viewportWidth <= 0 || viewportHeight <= 0) return emptyList()
    val asset = modelViewer.asset ?: return emptyList()
    val tm = modelViewer.engine.transformManager
    val rootInstance = tm.getInstance(asset.root)
    if (rootInstance == 0) return emptyList()

    val modelMatrix = FloatArray(16)
    tm.getWorldTransform(rootInstance, modelMatrix)

    val viewMatrix = FloatArray(16)
    modelViewer.camera.getViewMatrix(viewMatrix)

    val projMatrixD = DoubleArray(16)
    modelViewer.camera.getCullingProjectionMatrix(projMatrixD)
    val projMatrix = FloatArray(16)
    for (i in 0 until 16) projMatrix[i] = projMatrixD[i].toFloat()

    val mvMatrix = FloatArray(16)
    android.opengl.Matrix.multiplyMM(mvMatrix, 0, viewMatrix, 0, modelMatrix, 0)

    val mvpMatrix = FloatArray(16)
    android.opengl.Matrix.multiplyMM(mvpMatrix, 0, projMatrix, 0, mvMatrix, 0)

    val inVec = FloatArray(4)
    val clip = FloatArray(4)

    return DEFECT_ANCHORS.map { anchor ->
        inVec[0] = anchor.rawX
        inVec[1] = anchor.rawY
        inVec[2] = anchor.rawZ
        inVec[3] = 1.0f

        android.opengl.Matrix.multiplyMV(clip, 0, mvpMatrix, 0, inVec, 0)
        val w = clip[3]

        if (w > 0.01f) {
            val ndcX = clip[0] / w
            val ndcY = clip[1] / w
            val ndcZ = clip[2] / w

            val isVisible = ndcZ in -1.0f..1.0f && ndcX in -1.3f..1.3f && ndcY in -1.3f..1.3f
            val screenX = (ndcX + 1.0f) * 0.5f * viewportWidth.toFloat()
            val screenY = (1.0f - ndcY) * 0.5f * viewportHeight.toFloat()

            ProjectedDefectPin(
                asset = anchor.asset,
                displayCode = anchor.displayCode,
                icon = anchor.icon,
                color = anchor.color,
                screenX = screenX,
                screenY = screenY,
                isVisible = isVisible
            )
        } else {
            ProjectedDefectPin(
                asset = anchor.asset,
                displayCode = anchor.displayCode,
                icon = anchor.icon,
                color = anchor.color,
                screenX = 0f,
                screenY = 0f,
                isVisible = false
            )
        }
    }
}

@Composable
fun GroundDefectVisual(
    assetId: String,
    code: String,
    pinColor: Color,
    isSelected: Boolean,
    pulseScale: Float
) {
    val isPothole = assetId.contains("POTHOLE", ignoreCase = true) || code.contains("PT", ignoreCase = true)
    val isManhole = assetId.contains("MANHOLE", ignoreCase = true) || code.contains("MH", ignoreCase = true)
    val isGarbage = assetId.contains("GARBAGE", ignoreCase = true) || assetId.contains("DRAIN", ignoreCase = true) || code.contains("GB", ignoreCase = true)
    val isPatch = assetId.contains("PATCH", ignoreCase = true) || code.contains("PW", ignoreCase = true)

    when {
        isPothole -> {
            // Realistic Waterlogged Pothole Cavity on road surface (Calibrated size)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .width(36.dp)
                    .height(18.dp)
            ) {
                // Outer jagged broken asphalt rim
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF1E2128))
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) Color(0xFFEF4444) else Color(0xFF333842),
                            shape = RoundedCornerShape(50)
                        )
                )
                // Sunken dark cavity depression
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .fillMaxHeight(0.82f)
                        .clip(RoundedCornerShape(50))
                        .background(
                            androidx.compose.ui.graphics.Brush.radialGradient(
                                colors = listOf(Color(0xFF090A0D), Color(0xFF16181F))
                            )
                        )
                )
                // Reflective water puddle with specular gloss
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.68f)
                        .fillMaxHeight(0.65f)
                        .clip(RoundedCornerShape(50))
                        .background(
                            androidx.compose.ui.graphics.Brush.linearGradient(
                                colors = listOf(Color(0xFF0D1B2A), Color(0xFF1B263B).copy(alpha = 0.85f))
                            )
                        )
                )
                // Pothole water shimmer highlight
                Box(
                    modifier = Modifier
                        .size(width = 10.dp, height = 2.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF93C5FD).copy(alpha = 0.65f))
                        .align(Alignment.Center)
                )
            }
        }
        isManhole -> {
            // Realistic Cast-Iron Utility Manhole Cover (Calibrated size)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .width(28.dp)
                    .height(15.dp)
            ) {
                // Hazard Yellow/Amber collar warning ring
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .border(1.2.dp, Color(0xFFD97706), CircleShape)
                )
                // Cast iron outer frame
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.90f)
                        .fillMaxHeight(0.90f)
                        .clip(CircleShape)
                        .background(Color(0xFF23252B))
                        .border(0.8.dp, Color(0xFF3F444E), CircleShape)
                )
                // Inner raised concentric rib plate
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.65f)
                        .fillMaxHeight(0.65f)
                        .clip(CircleShape)
                        .background(Color(0xFF2C3038))
                        .border(0.8.dp, Color(0xFF18191D), CircleShape)
                )
                // Center pick notch
                Box(
                    modifier = Modifier
                        .size(width = 4.dp, height = 1.5.dp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(Color(0xFF0F1013))
                )
            }
        }
        isGarbage -> {
            // Realistic Solid Waste Dump Cluster (Calibrated size)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .width(38.dp)
                    .height(20.dp)
            ) {
                // Base debris shadow mound
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .fillMaxHeight(0.70f)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF38322A))
                )
                // White municipal refuse sack
                Box(
                    modifier = Modifier
                        .offset(x = (-5).dp, y = (-2).dp)
                        .size(11.dp, 9.dp)
                        .clip(RoundedCornerShape(40))
                        .background(Color(0xFFF1F5F9))
                )
                // Heavy black industrial trash sack
                Box(
                    modifier = Modifier
                        .offset(x = 4.dp, y = (-2).dp)
                        .size(12.dp, 10.dp)
                        .clip(RoundedCornerShape(45))
                        .background(Color(0xFF1E293B))
                )
                // Green bio-waste bag
                Box(
                    modifier = Modifier
                        .offset(x = (-1).dp, y = 2.dp)
                        .size(9.dp, 7.dp)
                        .clip(RoundedCornerShape(40))
                        .background(Color(0xFF15803D))
                )
            }
        }
        isPatch -> {
            // Bituminous Road Trench Patch
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .width(34.dp)
                    .height(15.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xFF131417))
                        .border(0.8.dp, Color(0xFF0A0A0C), RoundedCornerShape(2.dp))
                )
            }
        }
        else -> {
            // Standard ground pulse anchor
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp * pulseScale)
                        .clip(CircleShape)
                        .border(1.2.dp, pinColor.copy(alpha = 0.7f), CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(pinColor)
                )
            }
        }
    }
}

@Composable
fun StitchedPinpointMarker(
    pin: ProjectedDefectPin,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val density = androidx.compose.ui.platform.LocalDensity.current
    val xDp = with(density) { pin.screenX.toDp() }
    val yDp = with(density) { pin.screenY.toDp() }

    val infiniteTransition = androidx.compose.animation.core.rememberInfiniteTransition(label = "pin_${pin.displayCode}")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.35f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(1200, easing = androidx.compose.animation.core.FastOutSlowInEasing),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Box(
        modifier = Modifier
            .offset(x = xDp - 36.dp, y = yDp - 54.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(72.dp)
        ) {
            // Floating Pill Badge
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) pin.color else Color(0xFF0F172A).copy(alpha = 0.94f),
                border = androidx.compose.foundation.BorderStroke(
                    1.2.dp,
                    if (isSelected) Color.White else pin.color
                ),
                shadowElevation = if (isSelected) 8.dp else 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(pin.icon, fontSize = 9.sp)
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = pin.displayCode,
                        color = Color.White,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }

            // Vertical Needle Stem pointing down to defect
            Box(
                modifier = Modifier
                    .width(1.5.dp)
                    .height(13.dp)
                    .background(pin.color.copy(alpha = 0.85f))
            )

            // Realistic 3D Ground Defect (Pothole Cavity, Cast-Iron Manhole, Garbage Dump)
            GroundDefectVisual(
                assetId = pin.asset.id,
                code = pin.displayCode,
                pinColor = pin.color,
                isSelected = isSelected,
                pulseScale = pulseScale
            )
        }
    }
}

data class TwinMaterialPalette(
    val roadColor: FloatArray,
    val buildingColor: FloatArray,
    val curbColor: FloatArray,
    val defectColor: FloatArray,
    val skyboxColor: FloatArray,
    val sunColor: FloatArray,
    val sunIntensity: Float,
    val roadRoughness: Float = 0.85f,
    val roadMetallic: Float = 0.10f
)

fun getPaletteForPreset(presetName: String): TwinMaterialPalette {
    return when {
        presetName.contains("Post-Monsoon", ignoreCase = true) || presetName.contains("Wet", ignoreCase = true) -> {
            TwinMaterialPalette(
                roadColor = floatArrayOf(0.05f, 0.06f, 0.08f), // Ultra-dark wet slick tarmac
                buildingColor = floatArrayOf(0.38f, 0.42f, 0.48f), // Cool slate overcast buildings
                curbColor = floatArrayOf(0.24f, 0.28f, 0.34f),
                defectColor = floatArrayOf(0.02f, 0.03f, 0.04f),
                skyboxColor = floatArrayOf(0.05f, 0.07f, 0.11f),
                sunColor = floatArrayOf(0.85f, 0.90f, 1.0f),
                sunIntensity = 70000.0f,
                roadRoughness = 0.20f, // Wet specular sheen
                roadMetallic = 0.40f
            )
        }
        presetName.contains("High-Contrast", ignoreCase = true) || presetName.contains("Audit", ignoreCase = true) -> {
            TwinMaterialPalette(
                roadColor = floatArrayOf(0.11f, 0.15f, 0.22f), // Navy audit tarmac
                buildingColor = floatArrayOf(0.92f, 0.94f, 0.97f), // High-contrast clean white facades
                curbColor = floatArrayOf(0.95f, 0.75f, 0.10f), // Vivid hazard yellow curbs
                defectColor = floatArrayOf(0.95f, 0.20f, 0.20f), // Vivid audit red for defects
                skyboxColor = floatArrayOf(0.04f, 0.07f, 0.15f),
                sunColor = floatArrayOf(1.0f, 1.0f, 1.0f),
                sunIntensity = 110000.0f,
                roadRoughness = 0.65f,
                roadMetallic = 0.05f
            )
        }
        presetName.contains("Koramangala", ignoreCase = true) || presetName.contains("Commercial", ignoreCase = true) -> {
            TwinMaterialPalette(
                roadColor = floatArrayOf(0.18f, 0.20f, 0.24f),
                buildingColor = floatArrayOf(0.88f, 0.85f, 0.78f), // Warm commercial sandstone
                curbColor = floatArrayOf(0.72f, 0.75f, 0.80f),
                defectColor = floatArrayOf(0.85f, 0.55f, 0.15f),
                skyboxColor = floatArrayOf(0.12f, 0.16f, 0.22f),
                sunColor = floatArrayOf(1.0f, 0.97f, 0.90f),
                sunIntensity = 125000.0f,
                roadRoughness = 0.80f,
                roadMetallic = 0.10f
            )
        }
        else -> {
            // "Bangalore Weathered Corridor" (Default matching Sir's photo)
            TwinMaterialPalette(
                roadColor = floatArrayOf(0.145f, 0.157f, 0.184f), // #25282F real weathered asphalt
                buildingColor = floatArrayOf(0.839f, 0.827f, 0.820f), // #D6D3D1 Bangalore granite/concrete facade
                curbColor = floatArrayOf(0.658f, 0.635f, 0.620f), // Weathered curb concrete
                defectColor = floatArrayOf(0.067f, 0.071f, 0.082f), // Pothole cavity shadow #111215
                skyboxColor = floatArrayOf(0.08f, 0.11f, 0.17f),
                sunColor = floatArrayOf(1.0f, 0.98f, 0.94f),
                sunIntensity = 120000.0f,
                roadRoughness = 0.88f,
                roadMetallic = 0.08f
            )
        }
    }
}

fun applyPresetMaterials(modelViewer: ModelViewer, presetName: String) {
    val asset = modelViewer.asset ?: return
    val rm = modelViewer.engine.renderableManager
    val tm = modelViewer.engine.transformManager
    val palette = getPaletteForPreset(presetName)

    try {
        modelViewer.scene.skybox = Skybox.Builder()
            .color(palette.skyboxColor[0], palette.skyboxColor[1], palette.skyboxColor[2], 1.0f)
            .build(modelViewer.engine)
    } catch (e: Exception) {}

    try {
        val lm = modelViewer.engine.lightManager
        val lightInst = lm.getInstance(modelViewer.light)
        if (lightInst != 0) {
            lm.setColor(lightInst, palette.sunColor[0], palette.sunColor[1], palette.sunColor[2])
            lm.setIntensity(lightInst, palette.sunIntensity)
        }
    } catch (e: Exception) {}

    asset.entities.forEach { entity ->
        var current = entity
        var name = asset.getName(current)
        while (name.isNullOrBlank() && current != 0) {
            val inst = tm.getInstance(current)
            if (inst == 0) break
            current = tm.getParent(inst)
            if (current != 0) {
                name = asset.getName(current)
            }
        }
        val entityName = (name ?: "").lowercase()

        val instance = rm.getInstance(entity)
        if (instance != 0) {
            val count = rm.getPrimitiveCount(instance)
            for (i in 0 until count) {
                val mi = rm.getMaterialInstanceAt(instance, i)
                try {
                    when {
                        // Road / Asphalt / Tarmac / Street / Ground
                        entityName.contains("road") || entityName.contains("asphalt") || entityName.contains("tarmac") || 
                        entityName.contains("street") || entityName.contains("ground") || entityName.contains("floor") -> {
                            mi.setParameter("baseColorFactor", palette.roadColor[0], palette.roadColor[1], palette.roadColor[2], 1.0f)
                            mi.setParameter("roughnessFactor", palette.roadRoughness)
                            mi.setParameter("metallicFactor", palette.roadMetallic)
                        }
                        // Buildings / Facade / Roof / Shop / Balcony / Walls
                        entityName.contains("bldg") || entityName.contains("facade") || entityName.contains("balc") || 
                        entityName.contains("ledge") || entityName.contains("shop") || entityName.contains("wall") || 
                        entityName.contains("roof") || entityName.contains("building") -> {
                            mi.setParameter("baseColorFactor", palette.buildingColor[0], palette.buildingColor[1], palette.buildingColor[2], 1.0f)
                            mi.setParameter("roughnessFactor", 0.70f)
                            mi.setParameter("metallicFactor", 0.05f)
                        }
                        // Curbs / Sidewalks / Footpath / Crosswalk / Marking
                        entityName.contains("curb") || entityName.contains("sidewalk") || entityName.contains("footpath") || 
                        entityName.contains("crosswalk") || entityName.contains("marking") -> {
                            mi.setParameter("baseColorFactor", palette.curbColor[0], palette.curbColor[1], palette.curbColor[2], 1.0f)
                            mi.setParameter("roughnessFactor", 0.85f)
                        }
                        // Defects (Potholes, Cavities, Manholes, Drains, Trenches)
                        entityName.contains("pothole") || entityName.contains("cavity") || entityName.contains("patch") || 
                        entityName.contains("hole") || entityName.contains("drain") || entityName.contains("manhole") || 
                        entityName.contains("trench") -> {
                            mi.setParameter("baseColorFactor", palette.defectColor[0], palette.defectColor[1], palette.defectColor[2], 1.0f)
                            if (presetName.contains("High-Contrast", ignoreCase = true)) {
                                mi.setParameter("emissiveFactor", 0.7f, 0.15f, 0.15f)
                            } else {
                                mi.setParameter("emissiveFactor", 0.0f, 0.0f, 0.0f)
                            }
                        }
                    }
                } catch (e: Exception) {}
            }
        }
    }
}

fun updateRoadColors(modelViewer: ModelViewer, status: TrafficStatus) {
    val asset = modelViewer.asset ?: return
    val rm = modelViewer.engine.renderableManager
    val tm = modelViewer.engine.transformManager
    val color = status.color

    asset.entities.forEach { entity ->
        var current = entity
        var name = asset.getName(current)
        while (name.isNullOrBlank() && current != 0) {
            val inst = tm.getInstance(current)
            if (inst == 0) break
            current = tm.getParent(inst)
            if (current != 0) {
                name = asset.getName(current)
            }
        }
        val entityName = (name ?: "").lowercase()

        if (entityName.contains("road") || entityName.contains("asphalt") || entityName.contains("tarmac")) {
            val instance = rm.getInstance(entity)
            if (instance != 0) {
                for (i in 0 until rm.getPrimitiveCount(instance)) {
                    val mi = rm.getMaterialInstanceAt(instance, i)
                    try {
                        mi.setParameter("baseColorFactor", color.red * 0.45f, color.green * 0.45f, color.blue * 0.45f, 1.0f)
                    } catch (e: Exception) {}
                }
            }
        }
    }
}

fun setEntityHighlight(modelViewer: ModelViewer, entity: Int, highlight: Boolean) {
    val rm = modelViewer.engine.renderableManager
    val instance = rm.getInstance(entity)
    if (instance != 0) {
        val count = rm.getPrimitiveCount(instance)
        for (i in 0 until count) {
            val mi = rm.getMaterialInstanceAt(instance, i)
            try {
                if (highlight) {
                    mi.setParameter("emissiveFactor", 0.3f, 0.3f, 0.1f)
                } else {
                    mi.setParameter("emissiveFactor", 0.0f, 0.0f, 0.0f)
                }
            } catch (e: Exception) {}
        }
    }
}

fun applyCameraPerspective(
    modelViewer: ModelViewer,
    view: TwinCameraView,
    modelPath: String = "",
    selectedAsset: AssetMetadata? = null
) {
    try {
        val asset = modelViewer.asset ?: return
        val tm = modelViewer.engine.transformManager
        val rootInstance = tm.getInstance(asset.root)
        if (rootInstance == 0) return

        modelViewer.transformToUnitCube()
        val baseTransform = FloatArray(16)
        tm.getTransform(rootInstance, baseTransform)

        val alignedBase = FloatArray(16)
        val isYUp = modelPath.contains("option_a", ignoreCase = true) || 
                    modelPath.contains("corridor", ignoreCase = true) || 
                    modelPath.contains("street_scene", ignoreCase = true) ||
                    modelPath.contains("VirtualCity", ignoreCase = true)

        if (isYUp) {
            // Standard glTF upright orientation (Y-up)
            System.arraycopy(baseTransform, 0, alignedBase, 0, 16)
        } else {
            // Photogrammetry / corridor raw scan: Fix Z-up coordinate axis
            val baseRot = floatArrayOf(
                0f, 0f, 1f, 0f,
                0f, 1f, 0f, 0f,
                -1f, 0f, 0f, 0f,
                0f, 0f, 0f, 1f
            )
            android.opengl.Matrix.multiplyMM(alignedBase, 0, baseTransform, 0, baseRot, 0)
        }

        val perspectiveMatrix = FloatArray(16)
        android.opengl.Matrix.setIdentityM(perspectiveMatrix, 0)

        if (selectedAsset != null) {
            // Close-up pinpoint inspection zoom (2.4x magnification centered on defect)
            android.opengl.Matrix.rotateM(perspectiveMatrix, 0, 30f, 1f, 0f, 0f)
            android.opengl.Matrix.rotateM(perspectiveMatrix, 0, 36f, 0f, 1f, 0f)

            val (offX, offZ) = when (selectedAsset.id) {
                "POTHOLE" -> Pair(-0.06f, -0.08f)
                "DRAIN" -> Pair(0.18f, 0.04f)
                "MANHOLE" -> Pair(-0.12f, 0.16f)
                "PATCH_WORK" -> Pair(0.14f, -0.18f)
                "TRANSFORMER" -> Pair(-0.22f, -0.08f)
                else -> Pair(0f, 0f)
            }
            android.opengl.Matrix.translateM(perspectiveMatrix, 0, offX, -0.02f, offZ)
            android.opengl.Matrix.scaleM(perspectiveMatrix, 0, 2.45f, 2.45f, 2.45f)
        } else {
            when (view) {
                TwinCameraView.TOP_DOWN -> {
                    // 2.5D Top-Down aerial view: 75 degrees pitch, 1.35x zoom looking straight down
                    android.opengl.Matrix.rotateM(perspectiveMatrix, 0, 75f, 1f, 0f, 0f)
                    android.opengl.Matrix.scaleM(perspectiveMatrix, 0, 1.35f, 1.35f, 1.35f)
                }
                TwinCameraView.ISOMETRIC -> {
                    // Architectural 2.5D Isometric view: 28 deg pitch, 38 deg yaw, zoomed 1.48x to fill frame
                    android.opengl.Matrix.rotateM(perspectiveMatrix, 0, 28f, 1f, 0f, 0f)
                    android.opengl.Matrix.rotateM(perspectiveMatrix, 0, 38f, 0f, 1f, 0f)
                    android.opengl.Matrix.translateM(perspectiveMatrix, 0, 0f, -0.05f, 0f)
                    android.opengl.Matrix.scaleM(perspectiveMatrix, 0, 1.48f, 1.48f, 1.48f)
                }
                TwinCameraView.STREET -> {
                    // 3D Street perspective: Ground level (8 deg pitch), zoomed 1.65x for immersive street view
                    android.opengl.Matrix.rotateM(perspectiveMatrix, 0, 8f, 1f, 0f, 0f)
                    android.opengl.Matrix.rotateM(perspectiveMatrix, 0, 18f, 0f, 1f, 0f)
                    android.opengl.Matrix.translateM(perspectiveMatrix, 0, 0f, 0.04f, 0f)
                    android.opengl.Matrix.scaleM(perspectiveMatrix, 0, 1.65f, 1.65f, 1.65f)
                }
            }
        }

        val finalTransform = FloatArray(16)
        android.opengl.Matrix.multiplyMM(finalTransform, 0, alignedBase, 0, perspectiveMatrix, 0)
        tm.setTransform(rootInstance, finalTransform)
    } catch (e: Exception) {
        android.util.Log.e("UrbanSetu3D", "Error applying camera perspective", e)
    }
}

