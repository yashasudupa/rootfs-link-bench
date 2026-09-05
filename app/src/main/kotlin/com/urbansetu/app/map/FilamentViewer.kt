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

@Composable
fun FilamentGlbViewer(
    modifier: Modifier = Modifier.fillMaxSize(),
    isFullScreen: Boolean = false,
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

                    // Reset previous highlight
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

    DisposableEffect(lifecycleOwner) {
        surfaceView.setOnTouchListener { v, event ->
            gestureDetector.onTouchEvent(event)
            if (!isFullScreen) {
                v.parent.requestDisallowInterceptTouchEvent(true)
            }
            modelViewer.onTouch(v, event)
            true
        }

        try {
            val inputStream = surfaceView.context.assets.open(
                "UrbanSetu_Bengaluru_Street.glb"
            )
            val bytes = inputStream.use { it.readBytes() }
            modelViewer.loadModelGlb(ByteBuffer.wrap(bytes))
            modelViewer.transformToUnitCube()
            updateRoadColors(modelViewer, UrbanIntelligence.roadTraffic)

            modelViewer.scene.skybox = Skybox.Builder()
                .color(0.0f, 0.0f, 0.0f, 1.0f)
                .build(modelViewer.engine)
            modelViewer.view.isPostProcessingEnabled = true
        } catch (e: Exception) {
            e.printStackTrace()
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
