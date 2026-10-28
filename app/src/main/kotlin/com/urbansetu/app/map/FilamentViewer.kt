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

                    updateRoadColors(modelViewer, UrbanIntelligence.roadTraffic)
                    android.util.Log.d("UrbanSetu3D", "Model loaded with enhanced PBR lighting.")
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
    DefectPinAnchor(AssetRegistry.potholeAsset, "#PT-104", 1.2f, 0.05f, 6.0f, "🕳️", Color(0xFFEF4444)),
    DefectPinAnchor(AssetRegistry.drainAsset, "#GB-209", -5.5f, 0.15f, -8.0f, "🗑️", Color(0xFF06B6D4)),
    DefectPinAnchor(AssetRegistry.manholeAsset, "#MH-032", 2.2f, 0.05f, -32.0f, "⚙️", Color(0xFF8B5CF6)),
    DefectPinAnchor(AssetRegistry.patchWorkAsset, "#PW-052", -1.8f, 0.05f, -18.0f, "🛣️", Color(0xFF0D9488)),
    DefectPinAnchor(AssetRegistry.transformerAsset, "#TR-018", 6.2f, 0.6f, 0.0f, "⚡", Color(0xFFEAB308))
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
            .offset(x = xDp - 36.dp, y = yDp - 46.dp)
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

            // Vertical Needle Stem
            Box(
                modifier = Modifier
                    .width(1.5.dp)
                    .height(13.dp)
                    .background(pin.color.copy(alpha = 0.85f))
            )

            // Ground Anchor Dot & Pulsing Radar Ring
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp * pulseScale)
                        .clip(CircleShape)
                        .border(1.2.dp, pin.color.copy(alpha = 0.7f), CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(pin.color)
                )
            }
        }
    }
}

fun updateRoadColors(modelViewer: ModelViewer, status: TrafficStatus) {
    val asset = modelViewer.asset ?: return
    val rm = modelViewer.engine.renderableManager
    val color = status.color

    asset.entities.forEach { entity ->
        val name = asset.getName(entity) ?: ""
        if (name.equals("MAIN_ROAD_ASPHALT", ignoreCase = true)) {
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

