package com.urbansetu.app.map

import android.view.Choreographer
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.SurfaceView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.google.android.filament.Skybox
import com.google.android.filament.utils.ModelViewer
import com.google.android.filament.utils.Utils
import java.nio.ByteBuffer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun FilamentGlbViewer(
    modifier: Modifier = Modifier.fillMaxSize(),
    isFullScreen: Boolean = false,
    modelPath: String = "UrbanSetu_Bengaluru_Street.glb",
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

    var highlightedEntity by remember { mutableIntStateOf(0) }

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
                    // Safe cleanup of previous model
                    try {
                        modelViewer.destroyModel()
                    } catch (e: Exception) {
                    }

                    modelViewer.loadModelGlb(buffer)
                    modelViewer.transformToUnitCube()

                    // 1. Fix Orientation & Position (-x axis issue)
                    modelViewer.asset?.let { asset ->
                        val tm = modelViewer.engine.transformManager
                        val rootInstance = tm.getInstance(asset.root)
                        val m = FloatArray(16)
                        tm.getTransform(rootInstance, m)
                        
                        // User reported "-x axis". We apply a 90-degree Y rotation 
                        // to bring the building into view and align it.
                        val rotated = FloatArray(16)
                        // Simple 90-degree Y rotation matrix multiplication (column-major)
                        // [ 0 0 1 ]   [ m0 m4 m8  m12 ]
                        // [ 0 1 0 ] * [ m1 m5 m9  m13 ]
                        // [-1 0 0 ]   [ m2 m6 m10 m14 ]
                        rotated[0] = m[8];  rotated[4] = m[12]; rotated[8] = m[0];   rotated[12] = m[4]
                        rotated[1] = m[9];  rotated[5] = m[13]; rotated[9] = m[1];   rotated[13] = m[5]
                        rotated[2] = m[10]; rotated[6] = m[14]; rotated[10] = m[2];  rotated[14] = m[6]
                        rotated[3] = m[11]; rotated[7] = m[15]; rotated[11] = m[3];  rotated[15] = m[7]
                        
                        // For now, let's use a standard 90 deg rotation to see if it improves
                        val rot90 = floatArrayOf(
                            0f, 0f, 1f, 0f,
                            0f, 1f, 0f, 0f,
                            -1f, 0f, 0f, 0f,
                            0f, 0f, 0f, 1f
                        )
                        tm.setTransform(rootInstance, rot90)
                        // Re-center if needed
                        modelViewer.transformToUnitCube()
                    }

                    // 2. Enhance Clarity & Lighting
                    modelViewer.view.isPostProcessingEnabled = true
                    modelViewer.view.camera?.let { camera ->
                        camera.setLensProjection(45.0, surfaceView.width.toDouble() / surfaceView.height.toDouble().coerceAtLeast(1.0), 0.01, 2000.0)
                        
                        // Lower EV100 = Brighter image. 
                        // Reconstructed models often have dark textures; setting to 10.0 (overcast day/bright interior)
                        camera.setExposure(10.0f) 
                    }

                    // Background - Neutral bright grey
                    modelViewer.scene.skybox = Skybox.Builder()
                        .color(0.4f, 0.4f, 0.45f, 1.0f)
                        .build(modelViewer.engine)

                    // Indirect Light (Ambient/IBL) - High intensity for visibility
                    val sh = floatArrayOf(
                        1.0f, 1.0f, 1.0f,
                        0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f,
                        0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f,
                        0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f,
                        0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f
                    )
                    val ibl = com.google.android.filament.IndirectLight.Builder()
                        .irradiance(3, sh)
                        .intensity(110000.0f)
                        .build(modelViewer.engine)
                    modelViewer.scene.indirectLight = ibl

                    // Main Sun Light - Boosted and aimed at the front
                    val light = com.google.android.filament.EntityManager.get().create()
                    com.google.android.filament.LightManager.Builder(com.google.android.filament.LightManager.Type.DIRECTIONAL)
                        .color(1.0f, 1.0f, 1.0f)
                        .intensity(300000.0f)
                        .direction(0.0f, -1.0f, 1.0f)
                        .castShadows(true)
                        .build(modelViewer.engine, light)
                    modelViewer.scene.addEntity(light)

                    // Secondary Fill Light
                    val fill = com.google.android.filament.EntityManager.get().create()
                    com.google.android.filament.LightManager.Builder(com.google.android.filament.LightManager.Type.DIRECTIONAL)
                        .color(0.9f, 0.95f, 1.0f)
                        .intensity(150000.0f)
                        .direction(0.0f, 0.0f, -1.0f)
                        .build(modelViewer.engine, fill)
                    modelViewer.scene.addEntity(fill)

                    updateRoadColors(modelViewer, UrbanIntelligence.roadTraffic)
                    
                    // Boost visual quality
                    modelViewer.view.sampleCount = 4
                    modelViewer.view.antiAliasing = com.google.android.filament.View.AntiAliasing.FXAA
                    
                    android.util.Log.d("UrbanSetu3D", "Model loaded with MAXIMUM clarity and orientation fix")
                }
            } catch (e: Exception) {
                android.util.Log.e("UrbanSetu3D", "Load error: $modelPath", e)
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
                if (frameActive) {
                    modelViewer.render(frameTimeNanos)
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
                modelViewer.destroyModel()
                modelViewer.engine.destroy()
            } catch (e: Exception) {
                android.util.Log.e("UrbanSetu3D", "Cleanup error", e)
            }
        }
    }

    AndroidView(
        factory = { surfaceView },
        modifier = modifier
    )
}

fun updateRoadColors(modelViewer: ModelViewer, status: TrafficStatus) {
    val asset = modelViewer.asset ?: return
    val rm = modelViewer.engine.renderableManager
    val color = status.color

    asset.entities.forEach { entity ->
        val name = asset.getName(entity) ?: ""
        if (name.contains("MAIN_ROAD", ignoreCase = true)) {
            val instance = rm.getInstance(entity)
            if (instance != 0) {
                for (i in 0 until rm.getPrimitiveCount(instance)) {
                    val mi = rm.getMaterialInstanceAt(instance, i)
                    try {
                        mi.setParameter("baseColorFactor", color.red, color.green, color.blue, 1.0f)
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
