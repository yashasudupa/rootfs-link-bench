package com.urbansetu.app.map

import android.view.Choreographer
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.SurfaceView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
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
                    try { modelViewer.destroyModel() } catch (e: Exception) {}

                    modelViewer.loadModelGlb(buffer)
                    
                    // 1. AUTOMATIC ORIENTATION & BOUNDING BOX FOCUS
                    modelViewer.transformToUnitCube()
                    
                    modelViewer.asset?.let { asset ->
                        val tm = modelViewer.engine.transformManager
                        val rootInstance = tm.getInstance(asset.root)
                        val m = FloatArray(16)
                        tm.getTransform(rootInstance, m)
                        
                        // Fix for "-x axis" problem: Rotate 90 degrees around Y and flip X if needed
                        // This uses a standard rotation matrix to ensure the model faces forward
                        val rot = floatArrayOf(
                            0f, 0f, 1f, 0f,
                            0f, 1f, 0f, 0f,
                            -1f, 0f, 0f, 0f,
                            0f, 0f, 0f, 1f
                        )
                        val res = FloatArray(16)
                        android.opengl.Matrix.multiplyMM(res, 0, m, 0, rot, 0)
                        tm.setTransform(rootInstance, res)
                    }

                    // 2. PHOTOGRAMMETRY OPTIMIZATION Presets
                    modelViewer.view.apply {
                        isPostProcessingEnabled = true
                        
                        // Disable Tone Mapping to prevent it from crushing dark textures to black
                        // toneMapping = com.google.android.filament.View.ToneMapping.LINEAR 
                        
                        // Boost Exposure (Lower EV100 = Brighter scene)
                        camera?.let { cam ->
                            cam.setLensProjection(45.0, surfaceView.width.toDouble() / surfaceView.height.toDouble().coerceAtLeast(1.0), 0.1, 1000.0)
                            cam.setExposure(10.0f) // Professional daylight/indoor brightness
                        }
                    }

                    // Brightened Professional Background
                    modelViewer.scene.skybox = Skybox.Builder()
                        .color(0.15f, 0.15f, 0.2f, 1.0f)
                        .build(modelViewer.engine)

                    // 3. CINEMATIC MULTI-DIRECTIONAL LIGHTING
                    // This "wraps" the building in light so no side is black
                    val sun = com.google.android.filament.EntityManager.get().create()
                    com.google.android.filament.LightManager.Builder(com.google.android.filament.LightManager.Type.DIRECTIONAL)
                        .color(1.0f, 0.95f, 0.9f).intensity(150000.0f).direction(0.5f, -1.0f, 0.5f).build(modelViewer.engine, sun)
                    modelViewer.scene.addEntity(sun)

                    val fill = com.google.android.filament.EntityManager.get().create()
                    com.google.android.filament.LightManager.Builder(com.google.android.filament.LightManager.Type.DIRECTIONAL)
                        .color(0.9f, 0.9f, 1.0f).intensity(80000.0f).direction(-0.5f, -0.5f, -1.0f).build(modelViewer.engine, fill)
                    modelViewer.scene.addEntity(fill)

                    // 4. SHADOW-LESS AMBIENT (IBL Substitute)
                    val sh = floatArrayOf(
                        1.5f, 1.5f, 1.5f, 
                        0f,0f,0f, 0f,0f,0f, 0f,0f,0f, 0f,0f,0f, 0f,0f,0f, 0f,0f,0f, 0f,0f,0f, 0f,0f,0f
                    )
                    val ibl = com.google.android.filament.IndirectLight.Builder()
                        .irradiance(3, sh)
                        .intensity(60000.0f) 
                        .build(modelViewer.engine)
                    modelViewer.scene.indirectLight = ibl

                    // 5. MATERIAL "SAFE CLARITY" FIX
                    modelViewer.asset?.let { asset ->
                        val rm = modelViewer.engine.renderableManager
                        asset.entities.forEach { entity ->
                            val instance = rm.getInstance(entity)
                            if (instance != 0) {
                                for (i in 0 until rm.getPrimitiveCount(instance)) {
                                    val mi = rm.getMaterialInstanceAt(instance, i)
                                    try {
                                        // Force roughness to be visible (prevents the "shiny black" look)
                                        mi.setParameter("roughnessFactor", 0.6f)
                                        mi.setParameter("metallicFactor", 0.0f)
                                        // Lightly glow the original textures to ensure they are visible
                                        mi.setParameter("emissiveFactor", 0.15f, 0.15f, 0.15f)
                                    } catch (e: Exception) {}
                                }
                            }
                        }
                    }

                    updateRoadColors(modelViewer, UrbanIntelligence.roadTraffic)
                    android.util.Log.d("UrbanSetu3D", "Model re-processed with orientation and clarity fix.")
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
            } catch (e: Exception) {}
        }
    }

    Box(modifier = modifier) {
        AndroidView(
            factory = { surfaceView },
            modifier = Modifier.fillMaxSize()
        )
        // VISUAL FEEDBACK OVERLAY
        Text(
            text = "Digital Twin: Advanced Clarity Mode",
            color = Color.Cyan,
            modifier = Modifier.padding(16.dp).background(Color.Black.copy(alpha = 0.6f))
        )
    }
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
