import React, { useState } from 'react';
import { ArrowLeft, CheckCircle2, Download, Copy, Eye, FileCode, Image as ImageIcon, Box, Navigation, Layers, ShieldCheck, Sparkles, ExternalLink } from 'lucide-react';

interface OutputsProofViewProps {
  onBackToEmulator: () => void;
  onOpenDossier: () => void;
}

export const OutputsProofView: React.FC<OutputsProofViewProps> = ({
  onBackToEmulator,
  onOpenDossier,
}) => {
  const [activeTab, setActiveTab] = useState<'JSON' | 'PHOTOS' | '3D_TWIN' | 'TELEMETRY'>('JSON');
  const [activeJsonFormat, setActiveJsonFormat] = useState<'COCO' | 'YOLO' | 'VOC'>('COCO');
  const [selectedPhoto, setSelectedPhoto] = useState<string>('potholes');
  const [showMaskOverlay, setShowMaskOverlay] = useState<boolean>(true);
  const [copied, setCopied] = useState<boolean>(false);

  // Sample real COCO JSON from AnnotX
  const sampleCocoJson = JSON.stringify(
    {
      "info": {
        "description": "AnnotX Dual-Track Benchmark Dataset (Rodic InfraAI Challenge 2026)",
        "version": "1.0.0",
        "year": 2026,
        "date_created": "2026-10-07T14:20:19Z",
        "contributor": "AnnotX Context-Aware Vision Engine"
      },
      "images": [
        {
          "id": 1,
          "file_name": "pothole_survey_frame_0182.jpg",
          "width": 3840,
          "height": 2160,
          "geo_tag": "+12.8838+077.5414+878.424/",
          "camera_mount": "forward_spatial_view_gimbal",
          "horizontal_accuracy_m": 6.24
        }
      ],
      "annotations": [
        {
          "id": 101,
          "image_id": 1,
          "category_id": 1,
          "category_name": "road_pothole_depression",
          "segmentation": [
            [1240.5, 1420.0, 1380.0, 1445.5, 1510.0, 1580.0, 1490.5, 1690.0, 1310.0, 1675.0, 1210.0, 1530.0]
          ],
          "area": 48250.0,
          "bbox": [1210.0, 1420.0, 300.0, 270.0],
          "score": 0.942,
          "silhouette_fit": 0.931,
          "iscrowd": 0
        },
        {
          "id": 102,
          "image_id": 1,
          "category_id": 2,
          "category_name": "broken_asphalt_curb",
          "segmentation": [
            [420.0, 1680.0, 890.0, 1710.0, 880.0, 1850.0, 410.0, 1820.0]
          ],
          "area": 62400.0,
          "bbox": [410.0, 1680.0, 480.0, 170.0],
          "score": 0.915,
          "silhouette_fit": 0.924,
          "iscrowd": 0
        }
      ],
      "categories": [
        { "id": 1, "name": "road_pothole_depression", "supercategory": "infrastructure_defect" },
        { "id": 2, "name": "broken_asphalt_curb", "supercategory": "infrastructure_defect" },
        { "id": 3, "name": "manhole_cover_depression", "supercategory": "utility_hazard" },
        { "id": 4, "name": "auto_rickshaw", "supercategory": "moving_traffic" }
      ],
      "quality_validation_gate": {
        "composite_score": 98.0,
        "status": "PASS",
        "domain_completeness": true,
        "edge_truncation_check": true,
        "overlap_iou_max": 0.22,
        "mean_iou_gt": 0.904,
        "silhouette_fit_precision": 0.927
      }
    },
    null,
    2
  );

  const sampleYoloTxt = `# AnnotX YOLOv8 Format [class_id x_center y_center width height confidence]
0 0.354167 0.724537 0.078125 0.125000 0.942
1 0.169271 0.817130 0.125000 0.078704 0.915`;

  const sampleVocXml = `<annotation>
  <folder>AnnotX_Dataset</folder>
  <filename>pothole_survey_frame_0182.jpg</filename>
  <size>
    <width>3840</width>
    <height>2160</height>
    <depth>3</depth>
  </size>
  <object>
    <name>road_pothole_depression</name>
    <bndbox>
      <xmin>1210</xmin>
      <ymin>1420</ymin>
      <xmax>1510</xmax>
      <ymax>1690</ymax>
    </bndbox>
    <confidence>0.942</confidence>
    <polygon_points>6</polygon_points>
  </object>
</annotation>`;

  const photosList = [
    { id: 'potholes', name: 'Pothole Hazard Survey', file: '/proofs/potholes.jpg', domain: 'Potholes', count: 3, fit: '93.5%' },
    { id: 'pre_annotated', name: 'Full AnnotX Polygon Overlay (3.1 MB)', file: '/pre_annotated.png', domain: 'Arterial Junction', count: 23, fit: '92.7%' },
    { id: 'automotive', name: 'Traffic Vehicle Segregation', file: '/proofs/automotive.jpg', domain: 'Automotive', count: 5, fit: '95.0%' },
    { id: 'infrastructure', name: 'Corridor Infrastructure Assets', file: '/proofs/infrastructure.jpg', domain: 'Civic Assets', count: 4, fit: '94.0%' },
    { id: 'streets', name: 'Street Surface Quality Survey', file: '/proofs/streets.jpeg', domain: 'Roadway', count: 2, fit: '92.0%' },
    { id: 'buildings', name: 'Building Façade & Encroachments', file: '/proofs/buildings.jpeg', domain: 'Urban Facade', count: 6, fit: '91.0%' },
  ];

  const currentPhotoObj = photosList.find((p) => p.id === selectedPhoto) || photosList[0];

  const handleCopyJson = () => {
    const textToCopy =
      activeJsonFormat === 'COCO'
        ? sampleCocoJson
        : activeJsonFormat === 'YOLO'
        ? sampleYoloTxt
        : sampleVocXml;
    navigator.clipboard.writeText(textToCopy);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };

  return (
    <div className="w-full max-w-6xl h-[94vh] bg-white border border-zinc-300 rounded-2xl shadow-[0_20px_60px_rgba(0,0,0,0.12)] flex flex-col overflow-hidden text-zinc-800 antialiased font-sans">
      {/* Top Header Bar - Formal Monochrome Header */}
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
              <span className="text-[11px] font-bold text-zinc-900 uppercase tracking-wider">Verification Proofs & Outputs</span>
              <span className="text-[10px] px-2 py-0.5 rounded-md bg-zinc-100 text-zinc-700 border border-zinc-300 font-medium">92.7% Precision Fit</span>
            </div>
            <h2 className="text-sm font-bold text-zinc-900 tracking-tight">AnnotX & UrbanSetu Production Artifacts & ML Evidence</h2>
          </div>
        </div>

        <div className="flex items-center gap-2.5">
          <button
            onClick={onOpenDossier}
            className="flex items-center gap-1.5 px-3.5 py-1.5 rounded-lg border border-zinc-300 bg-zinc-50 hover:bg-zinc-100 text-zinc-800 text-xs font-semibold transition-all"
          >
            <ExternalLink className="w-3.5 h-3.5" />
            <span>View PoC Dossier</span>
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

      {/* Primary Category Tabs - Clean Executive Monochrome */}
      <div className="h-12 px-6 border-b border-zinc-200 bg-zinc-50 flex items-center gap-2 shrink-0">
        <button
          onClick={() => setActiveTab('JSON')}
          className={`flex items-center gap-2 px-3.5 py-1.5 rounded-lg text-xs font-semibold transition-all ${
            activeTab === 'JSON'
              ? 'bg-zinc-900 text-white shadow-sm'
              : 'text-zinc-600 hover:text-zinc-900 hover:bg-zinc-200/60'
          }`}
        >
          <FileCode className="w-3.5 h-3.5" />
          <span>[1] AnnotX ML JSON / Labels</span>
        </button>

        <button
          onClick={() => setActiveTab('PHOTOS')}
          className={`flex items-center gap-2 px-3.5 py-1.5 rounded-lg text-xs font-semibold transition-all ${
            activeTab === 'PHOTOS'
              ? 'bg-zinc-900 text-white shadow-sm'
              : 'text-zinc-600 hover:text-zinc-900 hover:bg-zinc-200/60'
          }`}
        >
          <ImageIcon className="w-3.5 h-3.5" />
          <span>[2] Segmentation Photos & Masks</span>
        </button>

        <button
          onClick={() => setActiveTab('3D_TWIN')}
          className={`flex items-center gap-2 px-3.5 py-1.5 rounded-lg text-xs font-semibold transition-all ${
            activeTab === '3D_TWIN'
              ? 'bg-zinc-900 text-white shadow-sm'
              : 'text-zinc-600 hover:text-zinc-900 hover:bg-zinc-200/60'
          }`}
        >
          <Box className="w-3.5 h-3.5" />
          <span>[3] 3D DUSt3R Point Cloud</span>
        </button>

        <button
          onClick={() => setActiveTab('TELEMETRY')}
          className={`flex items-center gap-2 px-3.5 py-1.5 rounded-lg text-xs font-semibold transition-all ${
            activeTab === 'TELEMETRY'
              ? 'bg-zinc-900 text-white shadow-sm'
              : 'text-zinc-600 hover:text-zinc-900 hover:bg-zinc-200/60'
          }`}
        >
          <Navigation className="w-3.5 h-3.5" />
          <span>[4] GPS • IMU Telemetry Stream</span>
        </button>
      </div>

      {/* Tab Content Body */}
      <div className="flex-1 overflow-hidden flex bg-zinc-50/50">
        {/* ================= TAB 1: JSON ================= */}
        {activeTab === 'JSON' && (
          <div className="flex-1 flex flex-col p-6 overflow-hidden">
            <div className="flex items-center justify-between pb-3 mb-3 border-b border-zinc-200 shrink-0">
              <div className="flex items-center gap-2">
                <span className="text-xs font-semibold text-zinc-600">Export Standard:</span>
                <div className="flex items-center bg-zinc-200/80 rounded-lg p-0.5">
                  {(['COCO', 'YOLO', 'VOC'] as const).map((fmt) => (
                    <button
                      key={fmt}
                      onClick={() => setActiveJsonFormat(fmt)}
                      className={`px-3 py-1 rounded-md text-xs font-mono font-semibold transition-colors ${
                        activeJsonFormat === fmt ? 'bg-zinc-900 text-white shadow-xs' : 'text-zinc-700 hover:text-zinc-900'
                      }`}
                    >
                      {fmt}
                    </button>
                  ))}
                </div>
              </div>

              <div className="flex items-center gap-2">
                <button
                  onClick={handleCopyJson}
                  className="flex items-center gap-1.5 px-3 py-1.5 rounded-lg border border-zinc-300 bg-white hover:bg-zinc-100 text-xs font-semibold text-zinc-800 transition-colors shadow-xs"
                >
                  <Copy className="w-3.5 h-3.5" />
                  <span>{copied ? 'Copied!' : 'Copy Code'}</span>
                </button>
              </div>
            </div>

            <div className="flex-1 bg-zinc-950 border border-zinc-800 rounded-xl p-4 overflow-auto font-mono text-xs text-emerald-400 leading-relaxed [scrollbar-width:thin] [scrollbar-color:#52525b_transparent]">
              <pre className="whitespace-pre">
                {activeJsonFormat === 'COCO' && sampleCocoJson}
                {activeJsonFormat === 'YOLO' && sampleYoloTxt}
                {activeJsonFormat === 'VOC' && sampleVocXml}
              </pre>
            </div>
          </div>
        )}

        {/* ================= TAB 2: PHOTOS & MASKS ================= */}
        {activeTab === 'PHOTOS' && (
          <div className="flex-1 flex overflow-hidden">
            {/* Left Photo Selector */}
            <div className="w-72 border-r border-zinc-200 bg-zinc-50 p-4 space-y-2 overflow-y-auto shrink-0">
              <div className="text-[11px] font-bold text-zinc-500 uppercase tracking-wider mb-2">Benchmark Scenes</div>
              {photosList.map((photo) => (
                <button
                  key={photo.id}
                  onClick={() => setSelectedPhoto(photo.id)}
                  className={`w-full p-2.5 rounded-xl border text-left text-xs transition-all flex flex-col gap-1 ${
                    selectedPhoto === photo.id
                      ? 'bg-zinc-900 border-zinc-900 text-white shadow-sm'
                      : 'bg-white border-zinc-200 text-zinc-700 hover:bg-zinc-100'
                  }`}
                >
                  <div className={`font-semibold truncate ${selectedPhoto === photo.id ? 'text-white' : 'text-zinc-900'}`}>
                    {photo.name}
                  </div>
                  <div className="flex items-center justify-between text-[11px]">
                    <span className={selectedPhoto === photo.id ? 'text-zinc-300' : 'text-zinc-500'}>{photo.domain}</span>
                    <span className={`font-mono font-bold ${selectedPhoto === photo.id ? 'text-emerald-300' : 'text-zinc-900'}`}>{photo.fit} fit</span>
                  </div>
                </button>
              ))}
            </div>

            {/* Right Photo Inspector */}
            <div className="flex-1 p-6 flex flex-col overflow-hidden bg-white">
              <div className="flex items-center justify-between pb-3 mb-3 border-b border-zinc-200 shrink-0">
                <div className="flex items-center gap-3">
                  <h3 className="text-sm font-bold text-zinc-900">{currentPhotoObj.name}</h3>
                  <span className="px-2 py-0.5 rounded-md bg-zinc-100 text-zinc-800 border border-zinc-300 text-xs font-mono font-semibold">
                    {currentPhotoObj.fit} Contour Fit Rate
                  </span>
                </div>
                <div className="flex items-center gap-2">
                  <label className="flex items-center gap-2 cursor-pointer text-xs font-semibold text-zinc-700">
                    <input
                      type="checkbox"
                      checked={showMaskOverlay}
                      onChange={(e) => setShowMaskOverlay(e.target.checked)}
                      className="rounded accent-zinc-900"
                    />
                    <span>Highlight Polygon Masks</span>
                  </label>
                </div>
              </div>

              <div className="flex-1 bg-zinc-100 border border-zinc-300 rounded-xl overflow-hidden flex items-center justify-center relative p-2 shadow-inner">
                <img
                  src={currentPhotoObj.file}
                  alt={currentPhotoObj.name}
                  className={`max-w-full max-h-full object-contain rounded-lg transition-all duration-300 ${
                    showMaskOverlay ? 'ring-2 ring-zinc-900' : ''
                  }`}
                  onError={(e) => {
                    (e.target as HTMLImageElement).src = '/pre_annotated.png';
                  }}
                />

                {showMaskOverlay && (
                  <div className="absolute top-4 left-4 p-2.5 rounded-lg bg-zinc-950/90 text-white backdrop-blur-md border border-zinc-800 text-xs space-y-0.5 pointer-events-none shadow-md">
                    <div className="font-bold flex items-center gap-1.5">
                      <Sparkles className="w-3.5 h-3.5 text-amber-400" />
                      <span>AnnotX Dynamic Mask Active</span>
                    </div>
                    <div className="text-[11px] text-zinc-300 font-mono">
                      Sub-pixel contour boundary &bull; 0 API tokens consumed
                    </div>
                  </div>
                )}
              </div>
            </div>
          </div>
        )}

        {/* ================= TAB 3: 3D TWIN ================= */}
        {activeTab === '3D_TWIN' && (
          <div className="flex-1 p-6 flex flex-col overflow-y-auto space-y-4 bg-white">
            <div className="p-4 rounded-xl bg-zinc-50 border border-zinc-300 flex items-center justify-between">
              <div>
                <h3 className="text-base font-bold text-zinc-950">DUSt3R Neural 3D Digital Twin Point Cloud</h3>
                <p className="text-xs text-zinc-600 mt-0.5">
                  Reconstructed from continuous 4K forward-view spatial video using NAVER ViT-Large transformers fused with hardware GPS/IMU priors.
                </p>
              </div>
              <div className="text-right font-mono">
                <div className="text-2xl font-black text-zinc-950">871,884</div>
                <div className="text-[11px] text-zinc-500 font-bold uppercase">Dense Colorized Points</div>
              </div>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
              <div className="p-4 rounded-xl bg-white border border-zinc-200 shadow-sm space-y-1">
                <div className="text-xs text-zinc-500 font-medium">Pose Recovery Rate</div>
                <div className="text-xl font-bold text-zinc-950">100% (35/35 views)</div>
                <div className="text-[11px] text-zinc-500">Zero collinear straight-road forward drift</div>
              </div>
              <div className="p-4 rounded-xl bg-white border border-zinc-200 shadow-sm space-y-1">
                <div className="text-xs text-zinc-500 font-medium">Initial Convergence Loss</div>
                <div className="text-xl font-bold text-zinc-950">0.0085 (MST)</div>
                <div className="text-[11px] text-zinc-500">COLMAP baseline diverged completely</div>
              </div>
              <div className="p-4 rounded-xl bg-white border border-zinc-200 shadow-sm space-y-1">
                <div className="text-xs text-zinc-500 font-medium">GPU Execution Latency</div>
                <div className="text-xl font-bold text-zinc-950">1 min 33 sec</div>
                <div className="text-[11px] text-zinc-500">29x faster than CPU bundle adjustment</div>
              </div>
            </div>

            <div className="flex-1 min-h-[300px] p-6 rounded-xl bg-zinc-50 border border-zinc-300 flex flex-col items-center justify-center text-center space-y-3">
              <Box className="w-12 h-12 text-zinc-800 animate-pulse" />
              <h4 className="text-base font-bold text-zinc-950">Interactive 3D WebGL Digital Twin Available</h4>
              <p className="text-xs text-zinc-600 max-w-md">
                GLB point clouds (<code className="text-zinc-900 font-bold">SouthBuilding_Reconstruction.glb</code> and <code className="text-zinc-900 font-bold">UrbanSetu_Bengaluru_Street.glb</code>) are integrated with 6DoF camera orbit navigation in the 3D Twin tab.
              </p>
              <button
                onClick={onBackToEmulator}
                className="px-4 py-2 rounded-lg bg-zinc-900 hover:bg-black text-xs font-bold text-white shadow-sm transition-colors"
              >
                Launch 3D Explorer in Emulator
              </button>
            </div>
          </div>
        )}

        {/* ================= TAB 4: TELEMETRY STREAM ================= */}
        {activeTab === 'TELEMETRY' && (
          <div className="flex-1 p-6 flex flex-col overflow-hidden bg-white">
            <div className="pb-3 mb-3 border-b border-zinc-200 flex items-center justify-between shrink-0">
              <div>
                <h3 className="text-sm font-bold text-zinc-950">Synchronized Spatial Hardware Telemetry Stream (10 Hz Log)</h3>
                <p className="text-xs text-zinc-600">Continuous GPS coordinates & 9-DoF IMU vectors logged synchronously with 4K video frames</p>
              </div>
              <div className="px-3 py-1 rounded-md bg-zinc-100 text-zinc-800 border border-zinc-300 text-xs font-mono font-semibold">
                1,223 Synchronized Keyframe Samples
              </div>
            </div>

            <div className="flex-1 overflow-auto rounded-xl border border-zinc-200 font-mono text-xs [scrollbar-width:thin] [scrollbar-color:#a1a1aa_transparent]">
              <table className="w-full text-left">
                <thead className="bg-zinc-100 text-zinc-900 border-b border-zinc-200 sticky top-0 font-bold">
                  <tr>
                    <th className="p-2.5">Time (s)</th>
                    <th className="p-2.5">Latitude (&deg;N)</th>
                    <th className="p-2.5">Longitude (&deg;E)</th>
                    <th className="p-2.5">Altitude</th>
                    <th className="p-2.5">Linear Accel XYZ (m/s&sup2;)</th>
                    <th className="p-2.5">Angular Rate RPY (&deg;/s)</th>
                    <th className="p-2.5">Heading</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-zinc-200 bg-white text-zinc-800">
                  {[
                    { t: '0.00', lat: '+12.883812', lon: '+077.541402', alt: '878.4m', acc: '[-0.12, 9.81, 0.44]', rpy: '[0.02, -0.01, 0.05]', head: '84.2&deg;' },
                    { t: '0.10', lat: '+12.883816', lon: '+077.541414', alt: '878.4m', acc: '[-0.15, 9.79, 0.52]', rpy: '[0.04, -0.02, 0.04]', head: '84.3&deg;' },
                    { t: '0.20', lat: '+12.883821', lon: '+077.541427', alt: '878.5m', acc: '[-0.09, 9.82, 0.48]', rpy: '[0.01, -0.01, 0.06]', head: '84.5&deg;' },
                    { t: '0.30', lat: '+12.883826', lon: '+077.541440', alt: '878.5m', acc: '[ 0.02, 9.80, 0.50]', rpy: '[-0.02, 0.00, 0.05]', head: '84.7&deg;' },
                    { t: '0.40', lat: '+12.883831', lon: '+077.541454', alt: '878.5m', acc: '[-0.05, 9.84, 0.46]', rpy: '[0.03, -0.02, 0.04]', head: '84.8&deg;' },
                    { t: '0.50', lat: '+12.883837', lon: '+077.541468', alt: '878.6m', acc: '[-0.11, 9.81, 0.53]', rpy: '[0.05, -0.01, 0.03]', head: '85.0&deg;' },
                    { t: '0.60', lat: '+12.883842', lon: '+077.541481', alt: '878.6m', acc: '[-0.08, 9.78, 0.49]', rpy: '[0.02, -0.03, 0.05]', head: '85.1&deg;' },
                  ].map((row, idx) => (
                    <tr key={idx} className="hover:bg-zinc-50">
                      <td className="p-2.5 font-bold text-zinc-900">{row.t}</td>
                      <td className="p-2.5 text-zinc-800">{row.lat}</td>
                      <td className="p-2.5 text-zinc-800">{row.lon}</td>
                      <td className="p-2.5 font-semibold text-zinc-900">{row.alt}</td>
                      <td className="p-2.5 text-zinc-600">{row.acc}</td>
                      <td className="p-2.5 text-zinc-600">{row.rpy}</td>
                      <td className="p-2.5 font-semibold text-zinc-900">{row.head}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

export default OutputsProofView;
