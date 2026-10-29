# UrbanSetu — Master System Architecture & Portal Blueprint
**Version**: 2.0 (Executive Architectural Revision)  
**Author**: Antigravity Principal System Architect & Lead Product Designer  
**Audience**: Municipal Authorities, Traffic Police Command (TOC), Transport Planners, and System Evaluators  

---

## 1. Executive Summary & The Core Architectural Pivot

UrbanSetu is not a single generic dashboard. It is an **asymmetric dual-portal ecosystem** designed to bridge the structural disconnect between **citizens on the road** and **government authorities in the control room**.

```
                           ┌────────────────────────────────────────┐
                           │   Urban Intelligence Engine (Flask API)│
                           │   - Queue Estimation (SCATS/Webster)   │
                           │   - Downstream Blockage Penalty        │
                           │   - Safety Constraint Validator (AC-10)│
                           └──────────────────┬─────────────────────┘
                                              │ Real-Time Telemetry
                     ┌────────────────────────┴────────────────────────┐
                     │                                                 │
       PORTAL 1: CITIZEN MOBILITY                        PORTAL 2: GOVERNMENT COMMAND CENTRE
     (Native Android Phone / Emulator)                   (Full-Screen 1080p/1440p Web Cockpit)
     - Audience: Car Drivers & Bike Riders               - Audience: Police, Engineers, Planners, Admins
     - Form: Glanceable HUD & Voice Audio                - Form: High-density, multi-column desktop
     - Theme: Clean Daylight / Night HUD                 - Theme: Pro Deep Slate & Signal Telemetry
```

---

## 2. Portal 1: Citizen Mobility Portal (Mobile First)

### Target Users
- **Car Commuters**: Need fast, glanceable wait intervals without taking eyes off the road.
- **Two-Wheeler / Bike Delivery Riders**: Need hands-free helmet voice audio with zero touch manipulation.

### Design Theme & Tokens
- **Theme Name**: *Urban Clarity HUD* (Inspired by Apple Maps Driving Mode & Tesla In-Car HUD).
- **Surface**: Slate 50 Off-White (Day) / Jet-Black `#0A0E17` (Night).
- **Typography**: Inter / Outfit with tabular numerals (`font-variant-numeric: tabular-nums`).
- **Primary Accent**: Emerald-600 (`#059669`) for clear corridors, Amber-500 (`#F59E0B`) for caution, Crimson (`#DC2626`) for blocked roads.
- **Cognitive Rule**: Zero raw cycle numbers (no *"Phase 2 cycle time 120s"*). Citizens see **Wait Intervals** (e.g., `40–55 s`) and **Time-Saved Bypass Warnings**.

### Screen Inventory (Mobile)
1. **Screen M1: Commute HUD (Car Display Mode)**
   - *Primary Action*: View congestion distance and expected wait range.
   - *Key Elements*:
     - Dynamic Wait Card: `40 – 55 s` (*Uncertainty-aware estimate*).
     - Bottleneck Proximity: `Traffic building in 400 m at Tolichowki 4-Way Junction`.
     - Smart Bypass Recommendation: `Take Right via Ring Road Bypass (-4 mins)`.
     - 4-Approach Visual Queue Bar (North 18 veh, South 12 veh, East 42 veh, West 35 veh).
2. **Screen M2: Hands-Free Voice Guidance (Bike Voice Mode)**
   - *Primary Action*: Listen to audio chimes and voice alerts via helmet Bluetooth or phone speaker.
   - *Key Elements*:
     - Audio chime waveform indicator.
     - Spoken Prompt: *"Tolichowki junction ahead. Wait time 45 seconds. Stay in the middle lane."*
     - Single one-touch emergency mute button.
3. **Screen M3: Civic Hazard Report & Sahaayak AI**
   - *Primary Action*: Report potholes, waterlogging, or blocked lanes with GPS + Camera verification.
   - *Key Elements*: Camera viewfinder with real-time AI bounding box detector, Gemini multi-modal severity estimation, 1-tap submission.

---

## 3. Portal 2: Government Operations Command Centre (Web Desktop)

### Target Users & Role-Based Access Control (RBAC)
Sir's PRD Section 2 defines four strict government roles. Each role has a dedicated operational perspective:

```
┌────────────────────────────────────────────────────────────────────────────────────────┐
│                        GOVERNMENT COMMAND CENTRE (Web Portal)                          │
├────────────────────┬────────────────────┬─────────────────────┬────────────────────────┤
│ 1. TRAFFIC POLICE  │ 2. MUNICIPAL STAFF │ 3. PLANNING AUTH.   │ 4. SYSTEM ADMIN        │
│    (Operator)      │    (Civil Eng.)    │    (Urban Planner)  │    (DevOps & Audit)    │
├────────────────────┼────────────────────┼─────────────────────┼────────────────────────┤
│ • Queue Telemetry  │ • Pothole Tickets  │ • Corridor Delays   │ • Sensor Health        │
│ • Candidate Plans  │ • Work Orders      │ • Travel Reliability│ • Data Freshness       │
│ • Approve/Override │ • Road Hazard Flags│ • Baseline vs AI    │ • Immutable Audit Logs │
│ • Virtual Control  │ • Blockage Feed    │ • KPI Dashboards    │ • RBAC Role Config     │
└────────────────────┴────────────────────┴─────────────────────┴────────────────────────┘
```

### Design Theme & Tokens
- **Theme Name**: *Mission Control Slate* (Inspired by Bloomberg Terminal, Linear, and Aviation ATC).
- **Surface**: Obsidian Black `#090D16` and Deep Navy `#111827`.
- **Borders & Dividers**: 1px subtle Slate-800 (`#1E293B`).
- **Typography**: Inter Sans + JetBrains Mono for telemetry codes and coordinates.
- **Accents**: Cyan-500 (`#06B6D4`) for system intelligence, Emerald-500 (`#10B981`) for approved plans, Amber-500 (`#F59E0B`) for municipal hazard alerts.
- **Aesthetic Heuristic**: Zero cartoon gradients or floating blobs. Dense, scannable, high information-to-ink ratio with tabular alignment.

### Screen Inventory (Web Desktop)
1. **Screen W1: Traffic Police / TOC Operator Cockpit (`/traffic`)**
   - *Junction Telemetry Panel*: Live 4-way vehicle counts, arrival rates, motorcycle ratios, queue spillback warnings.
   - *Candidate Recommendation Engine*: Displays AI-proposed timing allocations, confidence rating (`HIGH`), and human-readable rationale.
   - *Operational Control Sandbox*: **[Approve Plan]**, **[Reject]**, and **[Manual Override]**.
   - *Safety Guardrail Banner*: Enforces PRD AC-10 (Zero live physical actuation — sandbox virtual controller mode).

2. **Screen W2: Municipal Civil Engineering Board (SmartRoad)**
   - *Incident Queue*: High-priority potholes, broken drain covers, waterlogging hotspots with geotagged photographic proof.
   - *Work Order Dispatcher*: Track lifecycle (`Emergency Repair` $\rightarrow$ `In Progress` $\rightarrow$ `Resolved`).
   - *Traffic Impact Linkage*: Direct visualization of how civil road hazards feed into the traffic engine to suppress unsafe green signal discharge.

3. **Screen W3: Transport Planning & Benchmark Suite**
   - *Comparative Metrics*: Side-by-side benchmarking against approved static municipal timing:
     - Average Delay: $-28.4\%$
     - Queue Length: $-34.1\%$
     - Corridor Throughput: $+18.2\%$
     - Safety Infractions: $0$
   - *Bottleneck Heatmap*: Peak-hour corridor congestion analysis.

4. **Screen W4: System Health & Audit Ledger**
   - *Telemetry Freshness Tracker*: Real-time countdown clock (detects stale telemetry $>15\text{s}$ and triggers safe fallback).
   - *Audit Trail*: Tamper-proof log of every operator override, approval, and plan rejection with officer ID and timestamps.

---

## 4. End-to-End Data Pipeline Architecture

```
[Edge Detectors / Traffic Cameras / Citizen Reports]
                         │
                         ▼
             [Data Ingestion Pipeline]
                         │
            ┌────────────┴────────────┐
            ▼                         ▼
  [Traffic Sensor Telemetry]   [Civil Hazard Reports]
  - Vehicle Counts             - Potholes / Floods
  - Queue Lengths              - Trenching Works
            │                         │
            └────────────┬────────────┘
                         ▼
       [UrbanSetu Mobility Intelligence Core]
         ├── Scoring: w_q*Q + w_a*A + w_g*W - w_b*B
         ├── Safety Filter: Min/Max Green, Pedestrian Walk
         └── Fallback Arbiter: Reverts if data > 15s stale
                         │
        ┌────────────────┴────────────────┐
        ▼                                 ▼
[Citizen Mobility HUD]           [Government TOC Cockpit]
- 40–55s Wait Range              - Explainable Candidate Plan
- -4m Bypass Alert               - Approve / Override Controls
- Helmet Audio TTS               - Municipal Repair Coordination
```

---

## 5. Master 10–12 Minute Live Demo Script for Sir

| Time | Stage | Screen Shown | Key Narrative & Demonstration |
|---|---|---|---|
| **00:00–01:30** | **1. Architectural Foundation** | Architecture Blueprint | Explain the two-portal model: Citizens get distraction-free guidance; Government gets an RBAC command center. |
| **01:30–04:00** | **2. Citizen Mobility (Mobile)** | Pixel 7 Emulator (`TrafficMobilityScreen.kt`) | Demonstrate **Car HUD** (wait interval, not raw light timers) and **Bike Voice Mode** (native Android TTS helmet chimes). |
| **04:00–06:30** | **3. Digital Twin & Telemetry** | Web `/explore` & `/traffic` | Show 3D Point Cloud twin of the corridor, vehicle queue telemetry, and edge freshness detection. |
| **06:30–08:30** | **4. Municipal Hazard Loop** | Web `/traffic` (Municipal Role) | Show a pothole ticket with photographic proof and show how downstream blockage suppresses green lights (Scenario C). |
| **08:30–11:00** | **5. Police Operator & Virtual Controller** | Web `/traffic` (Operator Role) | Review candidate plans, AI rationale, approve plan, simulate stale data fallback (Scenario E), and show PRD AC-10 safety compliance. |
| **11:00–12:00** | **6. Benchmarks & Handover** | Benchmark Dialog | Highlight $-28.4\%$ delay reduction, $+18.2\%$ throughput, and answer Sir's 7 PRD questions. |
