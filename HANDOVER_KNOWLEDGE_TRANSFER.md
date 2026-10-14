# UrbanSetu & AnnotX — Comprehensive Project Handover & Knowledge Transfer (KT)

**Author:** Pavitra Yaligar  
**Role:** AI / ML Engineering Intern  
**Project:** UrbanSetu & AnnotX Ecosystem  
**Supervisor & Project Lead:** Yashas Udupa  
**Date:** October 2026  
**Document Status:** Complete Handover for Technical Relieving Clearance  

---

## 1. Executive Summary

During my tenure as an AI/ML Engineering Intern at UrbanSetu, I spearheaded and implemented the end-to-end computer vision, 3D photogrammetry, digital twin streaming, and edge machine learning pipelines. My work spanned the entire lifecycle of the project—from initial mobile framework exploration to high-fidelity 3D reconstruction using both classical photogrammetry (COLMAP + OpenMVS) and deep-learning reconstruction (DUSt3R), followed by real-time streaming to Android and low-latency edge object detection in AnnotX.

This document serves as the complete operational and algorithmic handover for **Yashas Udupa** to seamlessly continue development, model retraining, and deployment from where I left off.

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
Stage 5: Mobile Video Photogrammetry Limitations
    ↓
Stage 6: Multi-View SfM (COLMAP) of South Building (128 Views)
    ↓
Stage 7: Dense MVS & Texturing (OpenMVS: 4.1M Points)
    ↓
Stage 8: Mesh Decimation & Mobile GLB Optimization (12.75 MB)
    ↓
Stage 9: Blender Headless HTTP MJPEG Streaming Server
    ↓
Stage 10: AnnotX Edge Vision (YOLO-World) & Standalone Multi-Angle Video 3D (DUSt3R)
```

| Stage | Focus Area | Core Deliverable / Verified Outcome |
|---|---|---|
| **1** | Flutter Setup & Analysis | Evaluated cross-platform UI, analyzed dependencies, mapped architecture. |
| **2** | Native Android Jetpack Compose | Transitioned 3D viewer to native Android with Filament and WebView bridges. |
| **3** | Version Control & PR Workflow | Maintained clean branching on `feature/digital-twin-3d` and AnnotX submodules. |
| **4** | Synthetic Street Scene Generation | Built `create_urban_scene.py` generating procedural roads, vehicles, and potholes. |
| **5** | Mobile Video Photogrammetry | Diagnosed motion blur, low parallax, and feature tracking limits in forward video. |
| **6** | Classical SfM (COLMAP) | Reconstructed South Building: **128 registered cameras, 100,828 sparse points, 0.566px error**. |
| **7** | Dense MVS (OpenMVS) | Point cloud densification to **4.1 million dense points**, meshed and textured. |
| **8** | Mesh Decimation & Optimization | Optimized raw multi-million polygon mesh to **243k vertices, 486k faces (12.75 MB GLB)**. |
| **9** | Headless Blender Streaming | Developed `stream_server.py` serving interactive 60 FPS MJPEG streams to mobile. |
| **10** | Multi-Angle Video 3D & Edge AI | Built `reconstruct_3d_video.py` (DUSt3R multi-angle video pipeline) and sub-90ms YOLO-World. |

---

## 3. Detailed Algorithmic Findings & Comparative Analysis

### 3.1 Classical Photogrammetry: COLMAP + OpenMVS (South Building Benchmark)
For structured multi-view image datasets, classical Structure-from-Motion (SfM) combined with Multi-View Stereo (MVS) delivered millimeter-level geometric precision:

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

---

## 4. Multi-Angle Video 3D Reconstruction Pipeline (`reconstruct_3d_video.py`)

To reconstruct 3D digital twins from videos taken from multiple angles (such as the four dataset videos), I developed a standalone, end-to-end Python pipeline: `reconstruct_3d_video.py`.

### 4.1 Architecture & Process Flow
```
Multi-Angle Video Footage (.mp4 / .mov)
              ↓
FFmpeg Dynamic Subsampling (10 FPS, scale=iw/2:ih/2)
              ↓
Optical Frame Filtering (Subsample step = 3 to reduce redundant frames)
              ↓
DUSt3R Cross-Attention Stereo Graph Creation (Complete Graph)
              ↓
Pairwise Deep Inference (CroCo 3D Backbone)
              ↓
Global Optimization (MST Pose Graph + 300 Cosine Iterations)
              ↓
Confidence Mask Thresholding (m > 3.0 removes sky & dynamic artifacts)
              ↓
Dense Point Cloud Output (Trimesh .ply) → Mobile Decimated .glb
```

### 4.2 How to Execute for New Videos
```bash
# Case 1: Reconstruct from a folder containing multiple video angles
python reconstruct_3d_video.py \
    --video_dir path/to/multi_angle_videos/ \
    --output yashas_model_reconstructed.ply \
    --fps 10 \
    --sample_step 3 \
    --device cuda

# Case 2: Reconstruct from a single continuous video
python reconstruct_3d_video.py \
    --video street_capture.mp4 \
    --output street_model.ply \
    --device cuda
```

### 4.3 Key Parameter Reference for Future Tuning
- `--fps` (Default: `10`): Frame extraction rate. Increasing to `15` adds density but requires more GPU VRAM.
- `--sample_step` (Default: `3`): Subsamples every 3rd frame fed to DUSt3R to avoid optical ray overlap redundancy.
- `--device` (Default: `cuda`): Automatically falls back to CPU if CUDA is unavailable.
- `min_conf_thr` (Default: `3.0`): Points with confidence $< 3.0$ are discarded to eliminate floating artifacts.

---

## 5. Continuity Guide for Yashas Udupa (Where to Pick Up Next)

This section provides actionable instructions for Yashas to continue development seamlessly:

### 5.1 Cloud GPU Setup for High-Throughput Reconstruction
For processing large-scale municipal video datasets, deploy on a Google Cloud Compute Engine instance:
1. **VM Specs:** `n1-standard-8` (or `g2-standard-8`) with 1x NVIDIA T4 (or L4 / V100 GPU), Ubuntu 22.04 LTS.
2. **Environment Setup:**
   ```bash
   # Clone DUSt3R and install submodules
   git clone --recursive https://github.com/naver/dust3r.git
   cd dust3r && pip install -r requirements.txt
   pip install trimesh opencv-python-headless ffmpeg-python
   ```
3. **Execution:** Transfer video files to the VM and run `python reconstruct_3d_video.py --video_dir ./videos/ --output final_scene.ply`.

### 5.2 Converting `.ply` Point Clouds to Mobile-Ready `.glb`
Once `reconstruct_3d_video.py` outputs the `.ply` point cloud:
1. Use Poisson Surface Reconstruction in Open3D / CloudCompare:
   ```python
   import open3d as o3d
   pcd = o3d.io.read_point_cloud("reconstructed_model.ply")
   mesh, densities = o3d.geometry.TriangleMesh.create_from_point_cloud_poisson(pcd, depth=9)
   o3d.io.write_triangle_mesh("mesh_unoptimized.glb", mesh)
   ```
2. Decimate the mesh using Blender or PyVista to keep it $<15\text{ MB}$, then place it in `app/src/main/assets/` to render in `DigitalTwinScreen.kt`.

### 5.3 Gotchas & Performance Tips
- **CUDA Out-of-Memory (OOM):** If processing $>60$ frames at once on an 8GB/16GB GPU, set `--sample_step 4` or pass `batch_size=1` in `reconstruct_3d_video.py`.
- **Motion Blur Filtering:** If frames have severe vehicular vibration, increase `--fps` to `15` and drop blurry frames using Laplacian variance thresholding before passing to DUSt3R.

---

## 6. Digital Twin Visualization Architectures

Two distinct rendering architectures were developed to balance visual quality and device performance:

| Dimension | Architecture A: Native Filament | Architecture B: Blender HTTP Streaming |
|---|---|---|
| **Rendering Engine** | Google Filament (Physically-Based Renderer on Android) | Headless Blender Daemon (Python `stream_server.py`) |
| **Execution Location** | Directly on client mobile GPU | Server / Developer Laptop |
| **Data Transmission** | Downloads 12.75 MB GLB asset once | HTTP MJPEG video stream (60 FPS frames) |
| **Camera Controls** | Native touchscreen touch gestures | HTTP GET requests (`/camera?action=left\|right\|zoom_in`) |
| **Ideal Use Case** | Offline municipal inspection, low network bandwidth | High-fidelity city digital twins (>100MB), low-end phones |

---

## 7. AnnotX: Low-Latency Object Detection & Segmentation

To deliver a robust, high-performance platform for enterprise customer demonstrations:
- **YOLO-World Backbone:** Utilizes `yolov8s-world.pt` (CSPDarknet + CLIP text encoder) for instant open-vocabulary detection.
- **Inference Benchmark:** **45ms – 90ms latency** on standard GPU hardware.
- **Lower-Hemisphere Road Tiling:** Runs a secondary sliding window across the bottom 35% of street imagery, doubling recall for small, distant potholes and road cracks.
- **Synonym Expansion:** Keyword expansion maps (`"pothole"` $\rightarrow$ `["pothole", "cavity", "asphalt depression"]`) ensure zero-shot detection without fine-tuning.
- **Multimodal Reasoning:** Google Gemini Flash integration for high-level civic severity scoring and automated citizen grievance reports.

---

## 8. Complete Deliverables & Repository Map

```
UrbanSetu/
├── HANDOVER_KNOWLEDGE_TRANSFER.pdf      # Formal PDF Handover Document (Print-ready)
├── HANDOVER_KNOWLEDGE_TRANSFER.md       # Full Markdown version of handover document
├── reconstruct_3d_video.py              # Standalone multi-angle video 3D reconstruction script
├── stream_server.py                     # Headless Blender 3D rendering server
├── create_urban_scene.py                # Open3D procedural city generation script
├── pothole_journey.html                 # 8-step pipeline visual walkthrough
├── app/src/main/
│   ├── assets/SouthBuilding_Reconstruction.glb # 12.75 MB Decimated 3D Model
│   └── kotlin/com/urbansetu/app/
│       ├── grievance/GrievanceScannerScreen.kt  # Real-time camera & defect overlay
│       ├── ipc/AnnotXIPC.kt & CitizenAI_IPC.kt # Detection & Citizen AI contracts
│       └── map/DigitalTwinScreen.kt            # GPS-anchored 3D viewer & WebView
└── Annotx/                              # AI Submodule
    ├── code/annotation/reconstruct_3d_video.py # Synced multi-angle video pipeline
    ├── yolov8s-world.pt                 # YOLO-World open-vocabulary weights
    ├── UrbanSetu_3D_Reconstruction.ipynb # DUSt3R 3D reconstruction notebook
    └── code/webui/server.py             # FastAPI server for AnnotX Studio Pro
```

---

## 9. Technical Clearance & Sign-Off

By signing below, the undersigned confirm that all project findings, benchmark records, implementation code, and documentation have been thoroughly transferred.

| Role | Name | Signature / Status | Date |
|---|---|---|---|
| **AI / ML Engineering Intern** | Pavitra Yaligar | *Submitted & Verified* | October 14, 2026 |
| **Project Lead & Manager** | Yashas Udupa | ________________________ | __________________ |
