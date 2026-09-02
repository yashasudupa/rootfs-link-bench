package com.urbansetu.app.map

import androidx.compose.ui.platform.LocalContext
import android.view.Choreographer
import android.view.SurfaceView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.filament.utils.ModelViewer
import com.google.android.filament.utils.Utils
import java.nio.ByteBuffer

@Composable
fun DigitalTwinScreen() {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7FA))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        Text(
            text = "UrbanSetu",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Bengaluru Digital Twin",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "A smart 3D representation of an urban environment",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(400.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.Black
            )
        ) {
            FilamentGlbViewer()
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Featuring",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        TechCard(
            title = "Digital Twin",
            description = "Interactive digital representation of the urban environment"
        )

        TechCard(
            title = "3D Urban Environment",
            description = "Buildings, roads, trees and urban infrastructure"
        )

        TechCard(
            title = "Smart Traffic Intelligence",
            description = "Traffic conditions and vehicle movement simulation"
        )

        TechCard(
            title = "Environmental Insights",
            description = "Environmental indicators for the selected urban area"
        )

        TechCard(
            title = "AI-Powered Urban Analytics",
            description = "Data-driven insights for smarter urban planning"
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Environmental Overview",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Text(
                    text = "Environmental Index",
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "82 / 100",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Good environmental condition"
                )
            }
        }
    }
}

@Composable
private fun FilamentGlbViewer() {

    val context = LocalContext.current

    val surfaceView = remember {
        SurfaceView(context)
    }

    val modelViewer = remember {
        Utils.init()
        ModelViewer(surfaceView)
    }

    DisposableEffect(Unit) {

        surfaceView.setOnTouchListener(modelViewer)

        val inputStream = surfaceView.context.assets.open(
            "UrbanSetu_Bengaluru_Street.glb"
        )

        val bytes = inputStream.use {
            it.readBytes()
        }

        modelViewer.loadModelGlb(
            ByteBuffer.wrap(bytes)
        )

        modelViewer.transformToUnitCube()

        val choreographer = Choreographer.getInstance()

        val frameCallback = object : Choreographer.FrameCallback {
            override fun doFrame(frameTimeNanos: Long) {
                modelViewer.render(frameTimeNanos)
                choreographer.postFrameCallback(this)
            }
        }

        choreographer.postFrameCallback(frameCallback)

        onDispose {
            choreographer.removeFrameCallback(frameCallback)
            modelViewer.destroyModel()
            modelViewer.engine.destroy()
        }
    }

    AndroidView(
        factory = {
            surfaceView
        },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun TechCard(
    title: String,
    description: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}