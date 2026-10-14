# UrbanSetu & AnnotX — Comprehensive Project Handover & Knowledge Transfer (KT)

**Author:** Pavitra Yaligar  
**Role:** AI / ML Engineering Intern  
**Project:** UrbanSetu & AnnotX Ecosystem  
**Target Audience:** Yashas Udupa, Tarun, Kiran Laxman Gadekar, and the Engineering Team  
**Date:** October 2026  
**Document Status:** Complete Handover for Technical Relieving Clearance  

---

## 1. Executive Summary

During my tenure as an AI/ML Engineering Intern at UrbanSetu, I spearheaded and implemented the end-to-end computer vision, 3D photogrammetry, digital twin streaming, and edge machine learning pipelines. My work spanned the entire lifecycle of the project—from initial mobile framework exploration to high-fidelity 3D reconstruction using both classical photogrammetry (COLMAP + OpenMVS) and deep-learning reconstruction (DUSt3R), followed by real-time streaming to Android and low-latency edge object detection in AnnotX.

This document synthesizes all experimental findings, benchmark metrics, architectural implementations, and operational procedures for full organizational knowledge retention.

---

## 2. 10-Stage Progression & Engineering Milestones

```
Stage 1: Flutter Environment Setup & Analysis
    ↓
Stage 2: Android Native & Filament 3D Architecture
    ↓
Stage 3: Git/GitHub Branching & Submodule Workflow
    ↓
Stage 4: Synthetic 3D Street Generation (Blender Python)
    ↓
Stage 5: Silk Board Real-World Video Reconstruction Challenges
    ↓
Stage 6: Multi-View SfM (COLMAP) of South Building (128 Views)
    ↓
Stage 7: Dense MVS & Texturing (OpenMVS: 4.1M Points)
    ↓
Stage 8: Mesh Decimation & Mobile GLB Optimization (12.75 MB)
    ↓
Stage 9: Blender Headless HTTP MJPEG Streaming Server
    ↓
Stage 10: AnnotX Edge Detection (YOLO-World) & DUSt3R AI 3D Reconstruction
```

| Stage | Focus Area | Core Deliverable / Verified Outcome |
|---|---|---|
| **1** | Flutter Setup & Exploration | Evaluated cross-platform UI, analyzed dependencies, mapped architecture. |
| **2** | Native Android Jetpack Compose | Transitioned 3D viewer to native Android with Filament and WebView bridges. |
| **3** | Version Control & PR Workflow | Maintained clean branching on `feature/digital-twin-3d` and AnnotX submodules. |
| **4** | Synthetic Street Scene Generation | Built `create_urban_scene.py` generating procedural roads, vehicles, and potholes. |
| **5** | Mobile Video Photogrammetry | Diagnosed motion blur, low parallax, and feature tracking limits in forward video. |
| **6** | Classical SfM (COLMAP) | Reconstructed South Building: **128 registered cameras, 100,828 sparse points, 0.566px error**. |
| **7** | Dense MVS (OpenMVS) | Point cloud densification to **4.1 million dense points**, meshed and textured. |
| **8** | Mesh Decimation & Optimization | Optimized raw multi-million polygon mesh to **243k vertices, 486k faces (12.75 MB GLB)**. |
| **9** | Headless Blender Streaming | Developed `stream_server.py` serving interactive 60 FPS MJPEG streams to mobile. |
| **10** | Edge AI & DUSt3R Reconstruction | Deployed **YOLO-World (<90ms)** for civic demo and DUSt3R transformer for dense video 3D. |

---

## 3. Detailed Algorithmic Findings & Comparative Analysis

### 3.1 Classical Photogrammetry: COLMAP + OpenMVS (South Building Benchmark)
For structured multi-view image datasets, classical Structure-from-Motion (SfM) combined with Multi-View Stereo (MVS) delivered high millimeter-level geometric precision:

- **Feature Extraction & Matching**: SIFT (Scale-Invariant Feature Transform) with exhaustive two-view matching.
- **Bundle Adjustment**: Joint non-linear least-squares optimization minimizing reprojection error across all camera poses and 3D landmarks:
  $$\min_{\{R_i, t_i, X_j\}} \sum_{i} \sum_{j} \rho\left(\|x_{ij} - \pi(R_i X_j + t_i)\|^2\right)$$
- **Verified Benchmark Metrics**:
  - Registered Images: **128 / 128 (100% registration)**
  - Sparse 3D Points: **100,828 points**
  - Mean Reprojection Error: **0.566 pixels** (demonstrating outstanding geometric convergence)
  - Dense Point Cloud (OpenMVS `DensifyPointCloud`): **~4,100,000 points**
  - Raw Reconstructed Mesh: Over 2.5 million polygons.

### 3.2 Mobile Asset Optimization: Mesh Decimation
Directly deploying a multi-million polygon mesh to mobile devices leads to memory crashes and GPU thermal throttling.
- **Optimization Strategy**: Quadric Error Metric (QEM) surface simplification:
  - Vertices reduced to: **~243,000 vertices**
  - Faces reduced to: **~486,000 triangular faces**
  - Final GLB File Size: **12.75 MB** (embedded in Android assets: `SouthBuilding_Reconstruction.glb`)
  - Result: Smooth 60 FPS rendering without visual degradation on handheld devices.

### 3.3 The Forward-Video Dilemma & Deep Learning: DUSt3R
When attempting 3D reconstruction from single-pass vehicle/smartphone video (e.g., Silk Board junction), COLMAP failed due to narrow optical baselines, linear motion blur, and feature repetition on asphalt.
- **DUSt3R Innovation**:
  - Leverages the `AsymmetricCroCo3DStereo` Vision Transformer backbone.
  - Predicts dense pointmaps $X \in \mathbb{R}^{H \times W \times 3}$ directly in camera space for arbitrary uncalibrated image pairs.
  - Aligns multi-view pairwise predictions globally using Minimum Spanning Tree (MST) pose initialization followed by gradient descent on pairwise point alignment loss.
  - Filters noisy background points via confidence thresholding ($m > \tau$), solving the forward-motion video reconstruction challenge where SfM fails.

### 3.4 AnnotX: Dual-Engine Edge Detection & Segmentation
To provide **Tarun** with a robust, low-latency platform for enterprise client demonstrations, AnnotX uses a dual-engine paradigm:
1. **Engine A (Fast Edge Path — YOLO-World `yolov8s-world.pt`)**:
   - **Inference Latency**: **45ms – 90ms**
   - **Open-Vocabulary Prompt Tuning**: Real-time detection across civic categories without retraining.
   - **Lower-Hemisphere Sliding Window**: 35% lower ground tile scan designed specifically for detecting small or distant road defects, potholes, and garbage.
   - **Dynamic Synonym Expansion**: Automatically maps keywords (e.g., `"pothole"` $\rightarrow$ `["pothole", "road cavity", "asphalt depression", "manhole defect"]`).
2. **Engine B (Cloud Reasoning Path — Gemini Multimodal / GPT-4o-mini)**:
   - Evaluates overall urban distress, calculates haze scores, and generates automated civic reports.

---

## 4. Digital Twin Visualization Architectures: Filament vs Blender Stream

During development, two distinct 3D visualization architectures were evaluated and implemented:

```
Architecture A (Native Mobile Rendering via Filament):
GLB Asset → Android App (Assets) → Google Filament Engine → Mobile GPU → Interactive 3D Viewport

Architecture B (Headless Server-Side Stream via Blender):
GLB Asset → Headless Blender (Laptop/Server) → Real-Time Camera Render → HTTP MJPEG Stream → Android WebView
```

- **Architecture A (Native Filament)**: Best for offline, self-contained mobile applications with lightweight assets (<15MB).
- **Architecture B (Blender Streaming - `stream_server.py`)**: Best for extremely dense municipal digital twins (100MB+), offloading all heavy geometry rendering to server GPUs while streaming 60 FPS interactive video to the citizen app.

---

## 5. System Deliverables & Repository Structure

```
UrbanSetu/
├── app/                                 # UrbanSetu Android Application (Kotlin, Jetpack Compose)
│   └── src/main/
│       ├── assets/                      # Bundled 3D GLB models & GeoJSON hotspots
│       │   ├── SouthBuilding_Reconstruction.glb (12.75 MB Optimized GLB)
│       │   ├── UrbanSetu_Bengaluru_Street.glb   (1.15 MB Street GLB)
│       │   └── hotspots.geojson
│       ├── kotlin/com/urbansetu/app/
│       │   ├── grievance/               # Grievance Scanner (Camera + AI overlay)
│       │   │   └── GrievanceScannerScreen.kt
│       │   ├── ipc/                     # Inter-Process / Network Communication APIs
│       │   │   ├── AnnotXIPC.kt         # Retrofit client for AnnotX Detection API
│       │   │   └── KiranIPC.kt          # Citizen AI schema & data contracts
│       │   ├── map/                     # 3D Digital Twin Viewer & GPS integration
│       │   │   ├── DigitalTwinScreen.kt # Dynamic scene loader & georeferenced overlay
│       │   │   └── StreamViewer.kt      # Hardware-accelerated WebView streaming bridge
│       │   ├── home/MainScaffold.kt     # Bottom Navigation Bar (Scanner, Petitions, Map)
│       │   └── nav/NavGraph.kt          # Compose Navigation Routes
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
├── server.py                            # Root FastAPI gateway for multimodal inference
├── stream_server.py                     # Headless Blender 3D rendering & camera stream server
├── create_urban_scene.py                # Open3D point cloud procedural alignment script
└── pothole_journey.html                 # Interactive visual walkthrough of the 8-step pipeline
```

---

## 6. How to Run & Verify

### 6.1 Starting the AnnotX Fast API & Web Studio
```bash
cd Annotx/code/webui
pip install fastapi uvicorn ultralytics opencv-python pillow google-genai aiofiles
python -m uvicorn server:app --host 0.0.0.0 --port 8000 --reload
```
- Open `http://localhost:8000/` in browser for AnnotX Studio Pro.
- Endpoint for low-latency detection: `POST /api/annotate` with multipart image form data.

### 6.2 Running the Headless 3D Streaming Server
```bash
blender -b -P stream_server.py
```
- Starts the headless rendering engine on port 8000. Responds to navigation endpoints (`/camera?action=left|right|up|down|zoom_in|zoom_out`).

### 6.3 Building & Running the Android App
1. Open `UrbanSetu/` in Android Studio.
2. Build and launch `app` on an Android device or emulator (API 26+).
3. Access the **Scanner** tab to verify live camera defect scanning and the **Digital Twin** tab to interact with the 3D model.

---

## 7. Customer Demonstration Guidelines (For Tarun)

1. **Instant Edge Defect Detection**: Upload an image with potholes or cracks in AnnotX Studio. The bounding boxes and polygon masks appear in under 90ms.
2. **Zero-Shot Dynamic Custom Prompts**: Demonstrate typing arbitrary new municipal labels (e.g., *"broken streetlight, illegal billboard, overflowing dustbin"*) to prove zero retraining is needed.
3. **From Video to Walkable 3D Digital Twin**: Showcase the transition from consumer smartphone video to high-fidelity 3D models embedded directly into the city map.

---

## 8. Recommendations & Future Roadmap

1. **Volumetric Pothole Severity Estimation**: Combine monocular depth (Depth-Anything-V2) with segmentation masks to compute depth $\times$ area for automated asphalt repair cost estimation.
2. **Native Mobile 3D Gaussian Splatting**: Transition from streaming to native Google Filament / Vulkan rasterization of 3D Gaussian Splatting (`.ply`).
3. **Automated GPS Trajectory Reconciliation**: Ingest smartphone EXIF trajectory data to register DUSt3R coordinate frames to EPSG:4326 automatically.

---

## 9. Technical Clearance & Sign-Off

By signing below, the undersigned confirm that all project findings, benchmark records, implementation code, and documentation have been thoroughly transferred.

| Role | Name | Signature / Status | Date |
|---|---|---|---|
| **AI / ML Engineering Intern** | Pavitra Yaligar | *Submitted & Verified* | October 14, 2026 |
| **Project Lead & Manager** | Yashas Udupa | ________________________ | __________________ |
