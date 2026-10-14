# UrbanSetu & AnnotX — Project Handover & Knowledge Transfer (KT)

**Author:** Pavitra Yaligar  
**Role:** AI / ML Engineering Intern  
**Project:** UrbanSetu & AnnotX Ecosystem  
**Target Audience:** Yashas Udupa, Tarun, Kiran Laxman Gadekar, and the Engineering Team  
**Date:** October 2026  

---

## 1. Executive Summary

During my tenure as an AI/ML Intern at UrbanSetu, I led and collaborated on two core technical tracks:
1. **3D Urban Reconstruction & Digital Twin Navigation**: Generating dense 3D digital twins from handheld consumer mobile video footage using state-of-the-art vision models (DUSt3R), georeferencing localized 3D assets on real-world spatial coordinates (WGS84), and integrating real-time 3D interactive streaming into the UrbanSetu Android application.
2. **AnnotX High-Performance Object Detection & Segmentation**: Developing a hybrid, low-latency civic infrastructure detection pipeline combining open-vocabulary local inference (YOLO-World / CSPDarknet) for fast edge detection (<100ms) with Multimodal LLM reasoning (Google Gemini / GPT-4o-mini) for rich urban context analysis, COCO/YOLO/Pascal VOC export pipelines, and an end-to-end Citizen AI Grievance Scanner in Android.

This document serves as the formal knowledge transfer (KT) artifact for seamless team continuation and customer demonstration readiness.

---

## 2. Key Findings & Algorithms

### 2.1 3D Dense Reconstruction (DUSt3R vs COLMAP)
- **Problem**: Traditional photogrammetry (COLMAP Structure-from-Motion) frequently fails on handheld smartphone street video due to rapid motion blur, linear camera trajectories, and low parallax between adjacent frames.
- **Solution — DUSt3R (Dense Unconstrained Stereo 3D Reconstruction)**:
  - **Backbone**: `AsymmetricCroCo3DStereo` with cross-attention stereo matching.
  - **Global Alignment**: We implemented minimum spanning tree (MST) pose graph initialization followed by gradient descent on point-map loss across multi-view pairs.
  - **Confidence-Filtered Dense Cloud**: By detaching and filtering depth predictions using predicted confidence masks ($m > \tau$), noise and sky artifacts are eliminated, producing clean dense `.ply` point clouds suitable for 3D digital twins.
  - **Processing Pipeline**: Video $\rightarrow$ 10 FPS sub-sampled frames $\rightarrow$ Image pair matching $\rightarrow$ Pairwise inference $\rightarrow$ Global point cloud alignment $\rightarrow$ Trimesh export (`.ply` / `.glb`).

### 2.2 AnnotX: Low-Latency Detection & Segmentation Architecture
To support **Tarun's customer demonstrations** and production civic surveillance, the detection pipeline was engineered as a dual-engine architecture:

| Feature | Engine A: YOLO-World (Edge / Fast Path) | Engine B: Multimodal LLM (Cloud / Reasoning Path) |
|---|---|---|
| **Model** | `yolov8s-world.pt` (Open-Vocabulary) | Google Gemini Flash / GPT-4o-mini |
| **Latency** | **45ms – 90ms** (Low Latency) | 1.2s – 2.5s |
| **Use Case** | Real-time live camera feed, customer demos, video bounding boxes | Complex urban scene context, severity classification, report generation |
| **Classes** | Potholes, road cracks, garbage piles, broken lights, waterlogging, vehicles | Unconstrained zero-shot prompts |
| **Tiling Strategy**| 35% lower-hemisphere road sliding window for small, distant road hazards | Full-frame normalized coordinate mapping (0–1000) |

- **Synonym Expansion & Threshold Tuning**:
  Custom prompt maps expand classes (e.g., `"pothole"` $\rightarrow$ `["pothole", "road cavity", "asphalt depression", "manhole defect"]`) to maximize recall without model retraining.

### 2.3 Georeferenced Coordinate Space & Android Digital Twin
- **Geospatial Anchoring**: 3D scene coordinate frames are anchored to GPS coordinates (WGS84 `latitude`, `longitude`, `altitude`).
- **Dynamic Scene Discovery**: The Android app requests nearby assets via `GET /scenes/nearby?lat={lat}&lon={lon}&radius={r}`. When a citizen is near an asset (e.g., Silk Board junction or South Building), the app dynamically switches the active 3D model.
- **Hybrid Viewer**: Employs an optimized Android `WebView` bridge (`StreamViewer.kt`) connected to the local Blender headless streaming server or interactive WebGL canvas, allowing 60 FPS viewport control inside Compose.

---

## 3. System Architecture & Repository Structure

```
UrbanSetu/
├── app/                                 # UrbanSetu Android Application (Kotlin, Jetpack Compose)
│   └── src/main/
│       ├── assets/                      # Bundled 3D GLB models & GeoJSON hotspots
│       │   ├── SouthBuilding_Reconstruction.glb
│       │   ├── UrbanSetu_Bengaluru_Street.glb
│       │   └── hotspots.geojson
│       ├── kotlin/com/urbansetu/app/
│       │   ├── grievance/               # Real-time Grievance Scanner (Camera + AI overlay)
│       │   │   └── GrievanceScannerScreen.kt
│       │   ├── ipc/                     # Inter-Process / Network Communication APIs
│       │   │   ├── AnnotXIPC.kt         # Retrofit client for AnnotX Detection API
│       │   │   └── KiranIPC.kt          # Citizen AI schema & data contracts
│       │   ├── map/                     # 3D Digital Twin Viewer & GPS integration
│       │   │   ├── DigitalTwinScreen.kt # Dynamic scene loader & georeferenced asset overlay
│       │   │   └── StreamViewer.kt      # Hardware-accelerated WebView streaming bridge
│       │   ├── home/MainScaffold.kt     # App navigation bar with Scanner & Petitions tabs
│       │   └── nav/NavGraph.kt          # Compose Navigation routes
│       └── res/xml/network_security_config.xml # Local network IP permissions
├── Annotx/                              # AnnotX Core Machine Learning Submodule
│   ├── code/
│   │   ├── annotation/                  # Core AI Detection & Segmentation Engines
│   │   │   ├── annotator.py             # LLM orchestration & polygon mask generator
│   │   │   ├── instance_detect_segment.py # YOLO-World open-vocabulary engine with tiling
│   │   │   └── exporter.py              # COCO JSON, YOLO TXT, Pascal VOC exporters
│   │   └── webui/                       # Fast FastAPI Server & Web Studio
│   │       ├── server.py                # REST endpoints (/api/annotate, /api/augment, etc.)
│   │       └── studio.html / studio.js  # Modern interactive annotation UI
│   ├── yolov8s-world.pt                 # Pre-trained open-vocabulary weights
│   └── UrbanSetu_3D_Reconstruction.ipynb # Jupyter notebook for DUSt3R 3D pipelines
├── server.py                            # Root FastAPI gateway for multimodal inference & image cleanup
├── stream_server.py                     # Headless Blender 3D rendering & camera stream server
├── create_urban_scene.py                # Open3D point cloud procedural alignment script
└── pothole_journey.html                 # Interactive visual walkthrough of the 8-step pipeline
```

---

## 4. How to Run & Verify

### 4.1 Running AnnotX WebUI & Low-Latency API
```bash
# 1. Navigate to AnnotX webui directory
cd Annotx/code/webui

# 2. Install dependencies (if not already installed)
pip install fastapi uvicorn ultralytics opencv-python pillow google-genai aiofiles

# 3. Start the FastAPI server on port 8000
python -m uvicorn server:app --host 0.0.0.0 --port 8000 --reload
```
- Open `http://localhost:8000/` in a browser to access AnnotX Studio Pro.
- Endpoint for low-latency detection: `POST http://localhost:8000/api/annotate` with multipart image form data.

### 4.2 Running the 3D Streaming Server (Blender Headless)
```bash
# Start the Blender stream server in background mode
blender -b -P stream_server.py
```
- Listens on `http://0.0.0.0:8000/` and provides frame streams to Android's `StreamViewer.kt`.

### 4.3 Running the UrbanSetu Android App
1. Open `UrbanSetu/` in **Android Studio**.
2. Ensure Android device or emulator has network access to your dev machine (`10.0.2.2` for emulator).
3. Build and run `app` on an Android device (API 26+).
4. Tap the **Scanner** icon in the bottom bar to test live AI grievance scanning.
5. Tap **Digital Twin** to explore the georeferenced 3D models with GPS coordinate tracking.

---

## 5. Guide for Tarun (Customer Demo Readiness)

For customer demonstrations, highlight these three differentiating capabilities:
1. **Instant Edge Detection (<100ms)**: Show an image with road damage or waste in AnnotX Studio. The bounding boxes and polygon overlays appear instantly without lag using YOLO-World.
2. **Zero-Shot Custom Prompts**: Type custom prompt keywords (e.g., `"pothole, water leak, overflowing dustbin"`) to demonstrate that no model retraining is needed for new municipal categories.
3. **From Video to 3D Digital Twin**: Demonstrate how smartphone video frames are turned into high-fidelity 3D spatial models that embed directly into the civic navigation map.

---

## 6. Recommendations & Future Roadmap

1. **Application-Specific Segmentation (Post-Validation)**:
   - Implement monocular depth estimation (e.g., Depth-Anything-V2) to compute **volumetric pothole severity** (depth $\times$ surface area) to automatically estimate asphalt repair material cost.
2. **Native 3D Splatting on Mobile**:
   - Migrate from the WebView streaming bridge to native Google Filament / Vulkan rendering for `.ply` Gaussian Splats directly on Android.
3. **Automated Geotag Reconciliation**:
   - Align camera trajectory GPS metadata from smartphone EXIF tags directly to the DUSt3R point cloud coordinate system during batch processing.

---
*All code, notebooks, and configuration files are fully committed and pushed to the repository for immediate deployment.*
