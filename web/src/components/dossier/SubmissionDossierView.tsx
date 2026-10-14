import React, { useState } from 'react';
import { Download, FileText, CheckCircle2, ShieldCheck, ChevronRight, Eye, Layers, Sparkles, MapPin, Cpu, ArrowLeft, ExternalLink, Printer } from 'lucide-react';

interface SubmissionDossierViewProps {
  onBackToEmulator: () => void;
  onOpenProofs: () => void;
}

export const SubmissionDossierView: React.FC<SubmissionDossierViewProps> = ({
  onBackToEmulator,
  onOpenProofs,
}) => {
  const [activePage, setActivePage] = useState<number>(1);

  const pages = [
    { id: 1, title: 'Page 1: Executive Summary & Pillars', tag: '00' },
    { id: 2, title: 'Page 2: Q7 Architecture & System Access', tag: 'Q7' },
    { id: 3, title: 'Page 3: Q8 Dataset & Spatial Preprocessing', tag: 'Q8' },
    { id: 4, title: 'Page 4: Q9 Vision & DUSt3R 3D Benchmarks', tag: 'Q9' },
    { id: 5, title: 'Page 5: Q9 Calibration & 5-Check Quality Gate', tag: 'Q9' },
    { id: 6, title: 'Page 6: Q10 DPDP Act Compliance & Checklist', tag: 'Q10' },
  ];

  return (
    <div className="w-full max-w-6xl h-[94vh] bg-white border border-zinc-300 rounded-2xl shadow-[0_20px_60px_rgba(0,0,0,0.12)] flex flex-col overflow-hidden text-zinc-800 antialiased font-sans">
      {/* Top Header Bar - Formal Document Header */}
      <header className="h-16 px-6 border-b border-zinc-200 bg-white flex items-center justify-between shrink-0">
        <div className="flex items-center gap-3">
          <button
            onClick={onBackToEmulator}
            className="flex items-center gap-1.5 px-3 py-1.5 rounded-lg border border-zinc-300 bg-white hover:bg-zinc-100 text-xs font-semibold text-zinc-700 transition-colors"
          >
            <ArrowLeft className="w-3.5 h-3.5" />
            <span>Emulator</span>
          </button>
          <div className="h-5 w-[1px] bg-zinc-300" />
          <div className="flex flex-col">
            <div className="flex items-center gap-2">
              <span className="text-[11px] font-bold text-zinc-900 uppercase tracking-wider">Rodic InfraAI Innovation Challenge 2026</span>
              <span className="text-[10px] px-2 py-0.5 rounded-md bg-zinc-100 text-zinc-700 border border-zinc-300 font-medium">Theme 04: Digital Twins</span>
            </div>
            <h2 className="text-sm font-bold text-zinc-900 tracking-tight">UrbanSetu & AnnotX : Official PoC Submission Dossier</h2>
          </div>
        </div>

        <div className="flex items-center gap-2.5">
          <button
            onClick={onOpenProofs}
            className="flex items-center gap-1.5 px-3.5 py-1.5 rounded-lg border border-zinc-300 bg-zinc-50 hover:bg-zinc-100 text-zinc-800 text-xs font-semibold transition-all"
          >
            <Layers className="w-3.5 h-3.5 text-zinc-600" />
            <span>Outputs & Proofs</span>
          </button>
          <a
            href="/UrbanSetu_Rodic_InfraAI_PoC_Submission.pdf"
            download="UrbanSetu_Rodic_InfraAI_PoC_Submission.pdf"
            className="flex items-center gap-1.5 px-4 py-1.5 rounded-lg bg-zinc-900 hover:bg-black text-white text-xs font-bold shadow-sm transition-all active:scale-95"
          >
            <Download className="w-3.5 h-3.5" />
            <span>Download Official PDF</span>
          </a>
        </div>
      </header>

      {/* Main Content Area */}
      <div className="flex-1 flex overflow-hidden">
        {/* Left Sidebar: Page Navigator */}
        <aside className="w-72 border-r border-zinc-200 bg-zinc-50/80 p-4 flex flex-col justify-between shrink-0">
          <div>
            <div className="text-[11px] font-bold text-zinc-500 uppercase tracking-wider px-2 mb-2.5">Dossier Sections</div>
            <div className="space-y-1">
              {pages.map((p) => (
                <button
                  key={p.id}
                  onClick={() => setActivePage(p.id)}
                  className={`w-full flex items-center justify-between px-3 py-2.5 rounded-lg text-left text-xs transition-all ${
                    activePage === p.id
                      ? 'bg-zinc-900 text-white font-semibold shadow-sm'
                      : 'text-zinc-700 hover:text-zinc-900 hover:bg-zinc-200/60 font-medium'
                  }`}
                >
                  <div className="flex items-center gap-2">
                    <span className={`text-[10px] px-1.5 py-0.5 rounded font-mono font-bold ${activePage === p.id ? 'bg-zinc-800 text-zinc-200' : 'bg-zinc-200 text-zinc-700'}`}>
                      {p.tag}
                    </span>
                    <span className="truncate">{p.title.split(':')[1]}</span>
                  </div>
                  <ChevronRight className={`w-3.5 h-3.5 opacity-60 ${activePage === p.id ? 'translate-x-0.5' : ''}`} />
                </button>
              ))}
            </div>
          </div>

          {/* Quick Stats Footprint Card - Clean B&W Executive */}
          <div className="p-3.5 rounded-xl bg-white border border-zinc-200 space-y-2 text-xs shadow-sm">
            <div className="text-[11px] font-bold text-zinc-900 uppercase tracking-wider border-b border-zinc-100 pb-1">Verified Audit Metrics</div>
            <div className="flex items-center justify-between text-zinc-600 text-[11px]">
              <span>Android Client Footprint</span>
              <strong className="text-zinc-950 font-bold">86.6 MB</strong>
            </div>
            <div className="flex items-center justify-between text-zinc-600 text-[11px]">
              <span>Dense 3D Point Cloud</span>
              <strong className="text-zinc-950 font-bold">871,884 pts</strong>
            </div>
            <div className="flex items-center justify-between text-zinc-600 text-[11px]">
              <span>AnnotX Silhouette Fit</span>
              <strong className="text-zinc-950 font-bold">92.7%</strong>
            </div>
            <div className="flex items-center justify-between text-zinc-600 text-[11px]">
              <span>Quality Audit Gate</span>
              <strong className="text-zinc-950 font-bold">98.0 / 100</strong>
            </div>
          </div>
        </aside>

        {/* Right Viewer: Executive Clean Paper Layout */}
        <main className="flex-1 overflow-y-auto p-8 bg-zinc-100/50 [scrollbar-width:thin] [scrollbar-color:#a1a1aa_transparent]">
          <div className="max-w-4xl mx-auto bg-white border border-zinc-300 rounded-xl p-8 shadow-sm space-y-6">

            {/* PAGE 1 */}
            {activePage === 1 && (
              <div className="space-y-6">
                <div className="border-b border-zinc-200 pb-5">
                  <div className="flex flex-wrap gap-2 mb-3">
                    <span className="px-2.5 py-0.5 rounded-md bg-zinc-900 text-white text-[11px] font-bold uppercase tracking-wider">Rodic InfraAI Challenge 2026</span>
                    <span className="px-2.5 py-0.5 rounded-md bg-zinc-100 text-zinc-800 border border-zinc-300 text-[11px] font-semibold">Theme 04: Urban Infrastructure & Digital Twin</span>
                    <span className="px-2.5 py-0.5 rounded-md bg-zinc-100 text-zinc-800 border border-zinc-300 text-[11px] font-semibold">Grant Track: Rs. 30L - 50L</span>
                  </div>
                  <h1 className="text-2xl font-bold text-zinc-950 tracking-tight">UrbanSetu & AnnotX: AI-Powered Infrastructure Digital Twin & Civic Defect Platform</h1>
                  <p className="mt-1 text-xs text-zinc-500">Official Proof of Concept (PoC) Submission Dossier, Technical Architecture & Evaluation Report</p>
                </div>

                {/* Verified Cloud Production PoC Deployment Box */}
                <div className="p-4 rounded-xl bg-zinc-50 border border-zinc-300 text-xs leading-relaxed text-zinc-800">
                  <div className="flex flex-wrap items-center justify-between gap-2 mb-2">
                    <strong className="text-zinc-950 text-sm font-bold">• Verified Cloud Production PoC Deployment</strong>
                    <a
                      href="https://urbansetu-web.onrender.com/"
                      target="_blank"
                      rel="noopener noreferrer"
                      className="px-3 py-1 rounded-lg bg-zinc-900 hover:bg-black text-white font-mono text-[11px] font-bold flex items-center gap-1.5 transition-colors"
                    >
                      <span>https://urbansetu-web.onrender.com/</span>
                      <ExternalLink className="w-3 h-3" />
                    </a>
                  </div>
                  UrbanSetu is fully deployed on cloud infrastructure and operational for evaluation. Core technical deliverables&mdash;DUSt3R 3D neural reconstruction (871,884 points with synchronized GPS/IMU priors), AnnotX dual-track segmentation (92.7% precision), 23-object ground-truth benchmarks (90.4% mIoU), and Android native client (86.6 MB footprint)&mdash;are validated and operational across both low- and high-resolution workflows.
                </div>

                <div className="grid grid-cols-1 md:grid-cols-2 gap-4 text-xs">
                  <div className="p-4 rounded-xl bg-white border border-zinc-200 space-y-1.5 shadow-sm">
                    <h4 className="font-bold text-zinc-950 text-sm border-b border-zinc-100 pb-1">[1] Dense 3D Neural Digital Twin & Spatial Video</h4>
                    <p className="text-zinc-600 leading-relaxed">Transforms continuous 4K forward-view spatial video captured from mobile cameras/dashcams into a metric 3D point cloud (871,884 points) via NAVER DUSt3R ViT-Large transformers. Fuses synchronized hardware GPS & 9-DoF IMU spatial metadata with camera trajectory keyframes.</p>
                  </div>

                  <div className="p-4 rounded-xl bg-white border border-zinc-200 space-y-1.5 shadow-sm">
                    <h4 className="font-bold text-zinc-950 text-sm border-b border-zinc-100 pb-1">[2] AnnotX Computer Vision Backend</h4>
                    <p className="text-zinc-600 leading-relaxed">Proprietary in-house image processing engine. Provides dual-track auto-annotation (SAM/YOLO 92.7% precision vs. Gemini LLM), unsupervised Discovery Mode for detecting uncatalogued defects with zero token cost, and a 5-check quality gate (score 98.0/100).</p>
                  </div>

                  <div className="p-4 rounded-xl bg-white border border-zinc-200 space-y-1.5 shadow-sm">
                    <h4 className="font-bold text-zinc-950 text-sm border-b border-zinc-100 pb-1">[3] Citizen AI & 2-Way Voice Assistant</h4>
                    <p className="text-zinc-600 leading-relaxed">Native Android application (Kotlin/Jetpack Compose) featuring Google Filament PBR 3D rendering and bidirectional voice interaction (STT & TTS in native Indian languages) for conversational civic grievance reporting and scheme navigation.</p>
                  </div>

                  <div className="p-4 rounded-xl bg-white border border-zinc-200 space-y-1.5 shadow-sm">
                    <h4 className="font-bold text-zinc-950 text-sm border-b border-zinc-100 pb-1">[4] Sovereign DPDP Act 2023 Compliance</h4>
                    <p className="text-zinc-600 leading-relaxed">On-device Gaussian blurring of citizen faces and vehicle license plates at edge capture. Zero cross-border telemetry transit with all cloud instances hosted strictly in Google Cloud Mumbai (asia-south1).</p>
                  </div>
                </div>
              </div>
            )}

            {/* PAGE 2 */}
            {activePage === 2 && (
              <div className="space-y-6">
                <div className="flex items-center justify-between pb-3 border-b border-zinc-200">
                  <div>
                    <span className="text-xs font-mono font-bold text-zinc-500 uppercase tracking-wider">Q7 REQUIREMENT</span>
                    <h3 className="text-lg font-bold text-zinc-950">Technical Architecture & System Access for PoC Submission</h3>
                  </div>
                </div>

                <div className="overflow-x-auto rounded-xl border border-zinc-200">
                  <table className="w-full text-left text-xs">
                    <thead className="bg-zinc-100 text-zinc-900 font-bold border-b border-zinc-200">
                      <tr>
                        <th className="p-3">System Component</th>
                        <th className="p-3">Deployment Environment</th>
                        <th className="p-3">Access & Interface Protocol</th>
                        <th className="p-3">Operational Status</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-zinc-200 bg-white">
                      <tr>
                        <td className="p-3 font-semibold text-zinc-900">UrbanSetu Web Platform (Production)</td>
                        <td className="p-3 text-zinc-600">Cloud Production (Render Managed Cloud)</td>
                        <td className="p-3 font-mono">
                          <a href="https://urbansetu-web.onrender.com/" target="_blank" rel="noopener noreferrer" className="text-zinc-950 underline font-bold hover:text-black">
                            https://urbansetu-web.onrender.com/
                          </a>
                        </td>
                        <td className="p-3 font-bold text-zinc-900">Active (Live Production)</td>
                      </tr>
                      <tr>
                        <td className="p-3 font-semibold text-zinc-900">AnnotX (In-House Data Engine)</td>
                        <td className="p-3 text-zinc-600">GCP Compute Engine (asia-south1)</td>
                        <td className="p-3 font-mono text-zinc-700">Operator Studio & Dashboard</td>
                        <td className="p-3 font-semibold text-zinc-800">Dedicated GPU / CPU Fallback</td>
                      </tr>
                      <tr>
                        <td className="p-3 font-semibold text-zinc-900">AnnotX Core Vision REST Microservices</td>
                        <td className="p-3 text-zinc-600">FastAPI Core (High-Speed Engine)</td>
                        <td className="p-3 font-mono text-zinc-700">OpenAPI Specification (/docs)</td>
                        <td className="p-3 font-semibold text-zinc-800">Sub-Second Processing</td>
                      </tr>
                      <tr>
                        <td className="p-3 font-semibold text-zinc-900">UrbanSetu Digital Twin & Spatial Platform</td>
                        <td className="p-3 text-zinc-600">Local & Cloud WebGL (Three.js/Filament)</td>
                        <td className="p-3 font-mono text-zinc-700">Interactive 3D Digital Twin Viewer</td>
                        <td className="p-3 font-semibold text-zinc-800">6DoF Camera Orbit</td>
                      </tr>
                      <tr>
                        <td className="p-3 font-semibold text-zinc-900">UrbanSetu Sahayak (Citizen AI Assistant)</td>
                        <td className="p-3 text-zinc-600">Native Android Package (APK)</td>
                        <td className="p-3 font-mono text-zinc-700">Mobile Client (86.6 MB Footprint)</td>
                        <td className="p-3 font-semibold text-zinc-800">Android 10+ (Multilingual)</td>
                      </tr>
                    </tbody>
                  </table>
                </div>

                <div className="p-4 rounded-xl bg-zinc-50 border border-zinc-200 font-mono text-[11px] leading-relaxed text-zinc-800 whitespace-pre overflow-x-auto">
{`+------------------------------------------------------------------------------------------+
|                        URBANSETU UNIFIED CITIZEN & OPS ECOSYSTEM                         |
+------------------------------------------------------------------------------------------+
            |                                                      |
            v                                                      v
+-----------------------------------------+            +-----------------------------------+
|      UrbanSetu Android Mobile App       |            |    AnnotX Studio Pro WebUI (Ops)  |
|  * Google Filament PBR 3D Digital Twin  |            |  * Interactive Canvas & Masks     |
|  * Bidirectional 2-Way Voice Assistant  |            |  * Anomaly Discovery Mode Scanner |
|  * Geo-Tagged Grievance Photo Capture   |            |  * 5-Check Quality Gate Engine    |
|  * Scheme Navigator & Verified Actions  |            |  * 1-Click COCO/YOLO/VOC Exporter |
+-----------------------------------------+            +-----------------------------------+`}
                </div>
              </div>
            )}

            {/* PAGE 3 */}
            {activePage === 3 && (
              <div className="space-y-6">
                <div className="flex items-center justify-between pb-3 border-b border-zinc-200">
                  <div>
                    <span className="text-xs font-mono font-bold text-zinc-500 uppercase tracking-wider">Q8 REQUIREMENT</span>
                    <h3 className="text-lg font-bold text-zinc-950">Dataset Overview & Data Preprocessing Pipeline</h3>
                  </div>
                </div>

                <div className="p-3.5 rounded-xl bg-zinc-50 border border-zinc-200 text-xs text-zinc-800">
                  <strong className="text-zinc-950 block mb-0.5 font-bold">Data Sources & Inputs:</strong>
                  High-definition street videos paired with camera metadata, synchronized GPS, and IMU sensor data. Physical civic assets, hazards, dynamic masks, and municipal grievance logs are all geolocated and mapped to coordinates. The Android client application maintains a light 86.6 MB footprint, backed by a multi-gigabyte corpus of high-density street footage.
                </div>

                <div className="overflow-x-auto rounded-xl border border-zinc-200">
                  <table className="w-full text-left text-xs">
                    <thead className="bg-zinc-100 text-zinc-900 font-bold border-b border-zinc-200">
                      <tr>
                        <th className="p-3">Dataset Category</th>
                        <th className="p-3">Source & Hardware</th>
                        <th className="p-3">Scale & Volume</th>
                        <th className="p-3">Key Features & Ground Truth</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-zinc-200 bg-white">
                      <tr>
                        <td className="p-3 font-semibold text-zinc-900">Spatial View Street Video (4K)</td>
                        <td className="p-3 text-zinc-600">iPhone 14 / Dashcam (4K @ 30 FPS, Gimbal Mount)</td>
                        <td className="p-3 font-semibold text-zinc-900">122.3 seconds (3,667 frames)</td>
                        <td className="p-3 text-zinc-600">Continuous forward-view spatial survey along urban arterial corridors: asphalt, pothole depressions, curbs, facades.</td>
                      </tr>
                      <tr>
                        <td className="p-3 font-semibold text-zinc-900">Synchronized Spatial Metadata (GPS • IMU)</td>
                        <td className="p-3 text-zinc-600">CoreMedia Hardware Sensor Stream</td>
                        <td className="p-3 font-semibold text-zinc-900">122s trajectory @ 10 Hz log (1,223 samples)</td>
                        <td className="p-3 text-zinc-600">Hardware GPS (+12.8838°N, +077.5414°E, Alt 878.4m, Acc 6.24m) + 9-DoF IMU (accelerometer XYZ, gyro RPY, compass heading).</td>
                      </tr>
                      <tr>
                        <td className="p-3 font-semibold text-zinc-900">AnnotX Ground-Truth Calibration</td>
                        <td className="p-3 text-zinc-600">Bengaluru Arterial Junction</td>
                        <td className="p-3 font-semibold text-zinc-900">23 annotated objects</td>
                        <td className="p-3 text-zinc-600">Pixel-precise manual polygons: Cars, Motorbikes, Pedestrians, Potholes, Curbs, Footpaths.</td>
                      </tr>
                    </tbody>
                  </table>
                </div>
              </div>
            )}

            {/* PAGE 4 */}
            {activePage === 4 && (
              <div className="space-y-6">
                <div className="flex items-center justify-between pb-3 border-b border-zinc-200">
                  <div>
                    <span className="text-xs font-mono font-bold text-zinc-500 uppercase tracking-wider">Q9 REQUIREMENT (PART 1)</span>
                    <h3 className="text-lg font-bold text-zinc-950">3D Digital Twin: Classical SfM vs. Neural DUSt3R with Spatial Video & Sensors</h3>
                  </div>
                </div>

                <div className="overflow-x-auto rounded-xl border border-zinc-200">
                  <table className="w-full text-left text-xs">
                    <thead className="bg-zinc-100 text-zinc-900 font-bold border-b border-zinc-200">
                      <tr>
                        <th className="p-3">Evaluation Metric</th>
                        <th className="p-3 text-zinc-700">Classical COLMAP (SfM + SIFT)</th>
                        <th className="p-3 font-bold text-zinc-950">DUSt3R Neural Regression (CroCo ViT)</th>
                        <th className="p-3">Practical Impact</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-zinc-200 bg-white">
                      <tr>
                        <td className="p-3 font-semibold text-zinc-900">Camera Pose Recovery Rate</td>
                        <td className="p-3 text-zinc-600">Fails / Severe Drift (2-10 of 277 frames)</td>
                        <td className="p-3 font-bold text-zinc-950">100% Success (13/13 & 35/35 viewpoints)</td>
                        <td className="p-3 text-zinc-600">Fusing spatial video with GPS/IMU priors overcomes collinear straight-road forward motion failure.</td>
                      </tr>
                      <tr>
                        <td className="p-3 font-semibold text-zinc-900">Total 3D Points Generated</td>
                        <td className="p-3 text-zinc-600">~1,076 sparse vertices</td>
                        <td className="p-3 font-bold text-zinc-950">871,884 dense colorized points</td>
                        <td className="p-3 text-zinc-600">810x higher density; accurately maps pothole craters and road profiles.</td>
                      </tr>
                      <tr>
                        <td className="p-3 font-semibold text-zinc-900">Processing Time on GPU</td>
                        <td className="p-3 text-zinc-600">&gt; 45 minutes (CPU fallback)</td>
                        <td className="p-3 font-bold text-zinc-950">1 minute 33 seconds (T4 GPU)</td>
                        <td className="p-3 text-zinc-600">29x faster processing speed; viable for municipal daily patrol ingestion.</td>
                      </tr>
                    </tbody>
                  </table>
                </div>
              </div>
            )}

            {/* PAGE 5 */}
            {activePage === 5 && (
              <div className="space-y-6">
                <div className="flex items-center justify-between pb-3 border-b border-zinc-200">
                  <div>
                    <span className="text-xs font-mono font-bold text-zinc-500 uppercase tracking-wider">Q9 REQUIREMENT (PART 2)</span>
                    <h3 className="text-lg font-bold text-zinc-950">Ground-Truth Calibration & Automated 5-Check Quality Gate</h3>
                  </div>
                </div>

                <div className="p-4 rounded-xl bg-zinc-50 border border-zinc-300 text-xs text-zinc-800 space-y-1">
                  <div className="font-bold text-zinc-950 flex items-center gap-1.5">
                    <CheckCircle2 className="w-4 h-4 text-zinc-900" />
                    <span>[PASS] AnnotX 5-Point Quality Validation Engine (Score: 98.0 / 100)</span>
                  </div>
                  <p className="text-zinc-600">
                    1. Domain Completeness: Verified (PASS) • 2. Truncation/Clipping: 0 instances clipped (PASS) • 3. Overlap Check: Max IoU 0.22 &lt; 0.55 (PASS) • 4. Silhouette Contour Fit: 92.7% &gt;= 85% (PASS) • 5. Confidence Gate: 0.91 avg conf (PASS).
                  </p>
                </div>

                <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 text-center">
                  <div className="p-3.5 rounded-xl bg-white border border-zinc-200 shadow-sm">
                    <div className="text-xl font-black text-zinc-950">90.4%</div>
                    <div className="text-[11px] text-zinc-500 font-medium">Mean IoU (mIoU)</div>
                  </div>
                  <div className="p-3.5 rounded-xl bg-white border border-zinc-200 shadow-sm">
                    <div className="text-xl font-black text-zinc-950">92.7%</div>
                    <div className="text-[11px] text-zinc-500 font-medium">Silhouette Precision</div>
                  </div>
                  <div className="p-3.5 rounded-xl bg-white border border-zinc-200 shadow-sm">
                    <div className="text-xl font-black text-zinc-950">3.56 px</div>
                    <div className="text-[11px] text-zinc-500 font-medium">Mean Bounding Box Shift</div>
                  </div>
                  <div className="p-3.5 rounded-xl bg-white border border-zinc-200 shadow-sm">
                    <div className="text-xl font-black text-zinc-950">92.4%</div>
                    <div className="text-[11px] text-zinc-500 font-medium">Defect Detection Recall</div>
                  </div>
                </div>
              </div>
            )}

            {/* PAGE 6 */}
            {activePage === 6 && (
              <div className="space-y-6">
                <div className="flex items-center justify-between pb-3 border-b border-zinc-200">
                  <div>
                    <span className="text-xs font-mono font-bold text-zinc-500 uppercase tracking-wider">Q10 REQUIREMENT & READINESS</span>
                    <h3 className="text-lg font-bold text-zinc-950">Technical Implementation & DPDP Act 2023 Sovereign Compliance</h3>
                  </div>
                </div>

                <div className="space-y-2 text-xs">
                  <div className="p-3 rounded-xl bg-zinc-50 border border-zinc-200 flex items-start gap-2.5">
                    <ShieldCheck className="w-4 h-4 text-zinc-900 shrink-0 mt-0.5" />
                    <div>
                      <strong className="text-zinc-950 block font-bold">Automated On-Device PII Redaction</strong>
                      Permanent Gaussian blurring over citizen faces and vehicle license plates at edge capture before transit.
                    </div>
                  </div>
                  <div className="p-3 rounded-xl bg-zinc-50 border border-zinc-200 flex items-start gap-2.5">
                    <ShieldCheck className="w-4 h-4 text-zinc-900 shrink-0 mt-0.5" />
                    <div>
                      <strong className="text-zinc-950 block font-bold">Sovereign Cloud Data Residency (India Only)</strong>
                      Hosted strictly within Google Cloud Mumbai (<code>asia-south1</code>), with zero foreign telemetry transit.
                    </div>
                  </div>
                  <div className="p-3 rounded-xl bg-zinc-50 border border-zinc-200 flex items-start gap-2.5">
                    <ShieldCheck className="w-4 h-4 text-zinc-900 shrink-0 mt-0.5" />
                    <div>
                      <strong className="text-zinc-950 block font-bold">Zero Token Leakage in Discovery Mode</strong>
                      Novel defect detection and polygon contour extraction execute 100% locally on CPU/GPU without cloud API dependencies.
                    </div>
                  </div>
                </div>

                <div className="p-4 rounded-xl bg-zinc-50 border border-zinc-200 text-xs">
                  <h4 className="font-bold text-zinc-950 mb-2 text-sm">Submission Readiness Summary</h4>
                  <ul className="space-y-1.5 text-zinc-700">
                    <li className="flex items-center gap-2">
                      <CheckCircle2 className="w-3.5 h-3.5 text-zinc-900" />
                      <span><strong>Q7 Architecture:</strong> Live Web Platform (<a href="https://urbansetu-web.onrender.com/" target="_blank" rel="noopener noreferrer" className="underline font-bold text-zinc-950">https://urbansetu-web.onrender.com/</a>), AnnotX Studio Pro, 3D WebGL Twin, Android APK (86.6 MB).</span>
                    </li>
                    <li className="flex items-center gap-2">
                      <CheckCircle2 className="w-3.5 h-3.5 text-zinc-900" />
                      <span><strong>Q8 Datasets:</strong> 4K spatial view street video, continuous 10 Hz GPS/IMU telemetry stream.</span>
                    </li>
                    <li className="flex items-center gap-2">
                      <CheckCircle2 className="w-3.5 h-3.5 text-zinc-900" />
                      <span><strong>Q9 Evaluation:</strong> 871,884 points DUSt3R reconstruction, 92.7% silhouette precision, 98.0 quality score.</span>
                    </li>
                  </ul>
                </div>
              </div>
            )}

          </div>
        </main>
      </div>
    </div>
  );
};

export default SubmissionDossierView;
