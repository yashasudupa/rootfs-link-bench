# Urban Intelligence - Implementation Plan

This document outlines the step-by-step execution plan for Pavitra's Urban Intelligence track based on the Rodic Infra AI challenge specification. 

## ✅ What We Have Already Completed
1. **AnnotX Backend Foundation**: Configured `server.py` to handle advanced LLM queries and integrated the Gemini API.
2. **Android IPC Setup**: Created `AnnotXIPC.kt` to allow the Android app to communicate with the backend.
3. **Citizen AI Data Contracts**: Created `KiranIPC.kt` which defines the `GrievanceRequest` schema (combining Location + AI/CV output).
4. **End-to-End PoC UI**: Created the `GrievanceScannerScreen` in Android to simulate the workflow from capturing an image to submitting a grievance.

---

## 🚀 Execution Plan (Next Steps)

### Phase 1: Complete P0 (Location + AI/CV + AnnotX)
1. **Real Location Capture (Android)**
   - Update `GrievanceScannerScreen` to request GPS permissions and capture the device's real `latitude` and `longitude` instead of using hardcoded coordinates.
2. **AI/CV YOLO Integration (Backend)**
   - The specification requires detecting "pothole, garbage, damaged road" etc. 
   - We will update the `server.py` AnnotX backend to utilize the `yolov8s-world.pt` model (which is already in your `weights/` folder) to actually process uploaded images and return real bounding boxes and confidence scores.
3. **Connect Android to Real CV Backend**
   - Replace the simulated delay in `GrievanceScannerScreen` with a real network call to the updated YOLO endpoint in `server.py`.

### Phase 2: Complete P1 (Urban Context API)
1. **Urban Context Enrichment Engine**
   - Build a Python module in the backend (`urban_context.py`) that takes the GPS coordinate and the YOLO output, and enriches it (e.g., checks nearby facilities or attaches a generated street name/context).
2. **Expose Urban Context API**
   - Create `GET /urban/issues?lat=&lon=&radius=` and `GET /urban/environment` in `server.py` as required by the specification, so Kiran's modules can query them.

### Phase 3: Complete P2 (3D Urban Visualization)
1. **3D Scene Registry API**
   - Build the Geospatial Scene Registry in the backend (`GET /scenes/nearby`, etc.).
2. **Map ↔ 3D Interaction**
   - Update the existing Android map/3D screens to query the Scene Registry, load the 3DGS (Gaussian Splatting) assets, and overlay the detected AnnotX issues (like potholes) into the 3D scene using their geospatial coordinates.

---
*Status: Ready to begin Phase 1.*
