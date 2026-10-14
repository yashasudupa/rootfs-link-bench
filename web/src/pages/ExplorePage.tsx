import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Map as MapIcon,
  Box as CubeIcon,
  ChevronLeft,
  MoreVertical,
  Upload,
  X,
  Check,
  Compass,
  Eye,
  ShieldAlert,
  Sparkles,
  Layers,
  ArrowRight,
  Info
} from 'lucide-react';
import { HomeMap } from '../components/home/HomeMap';
import { ThreeTwinViewer } from '../components/explore/ThreeTwinViewer';
import { useWallet } from '../context/WalletContext';
import { visionApi } from '../api/visionApi';
import { ImageAnalysisResult, CivicHazardPin } from '../types';

interface RealDefectAsset {
  id: string;
  title: string;
  category: string;
  status: string;
  desc: string;
  location: string;
  geo: string;
  depth: string;
  area: string;
  priority: string;
  remediation: string;
}

// Single verified defect asset synchronized with Ward 112 Indiranagar
const REAL_DEFECT_ASSET: RealDefectAsset = {
  id: 'PT-104',
  title: 'Severe Pothole Cavity #PT-104',
  category: 'Road Infrastructure Defect',
  status: 'Verified by AI Vision • Queued for BBMP Repair',
  desc: 'Depressed asphalt cavity detected on 100ft Road corridor. High hazard for two-wheelers and traffic flow.',
  location: '100ft Road, Indiranagar, Ward 112',
  geo: '12.9792° N, 77.6415° E',
  depth: '4.2 cm (Critical)',
  area: '0.38 m²',
  priority: 'BBMP P1 - IMMEDIATE',
  remediation: 'Hot-mix asphalt patch within 24h. Est: 0.018 m³ bitumen required.',
};

export const ExplorePage: React.FC = () => {
  const navigate = useNavigate();
  const { addPoints } = useWallet();

  // Active view: 2D Map or 3D Digital Twin
  const [activeTab, setActiveTab] = useState<'2d' | '3d'>('2d');
  
  // Active 3D model selection
  const [selected3DModel, setSelected3DModel] = useState<
    'pothole' | 'pipeline' | 'pavitra' | 'yashas' | 'street' | 'reconstruction' | 'south_building'
  >('pothole');
  
  // UI states
  const [showMenu, setShowMenu] = useState(false);
  const [isDossierOpen, setIsDossierOpen] = useState(true);
  const [showTelemetry, setShowTelemetry] = useState(false);
  const [isApproved, setIsApproved] = useState(false);

  // Photo AI Analysis
  const [analyzing, setAnalyzing] = useState(false);
  const [analysisResult, setAnalysisResult] = useState<ImageAnalysisResult | null>(null);

  // Unified Coordinates: Ward 112 Indiranagar
  const indiranagarCoords = {
    lat: 12.9792,
    lng: 77.6415,
  };

  const defectPin: CivicHazardPin = {
    id: '#PT-104',
    title: 'Pothole Defect #PT-104',
    category: 'POTHOLES',
    lat: 12.9792,
    lng: 77.6415,
    status: 'BBMP ASSIGNED',
    timeAgo: '15m ago',
    accentColor: '#EF4444',
    description: 'Depressed asphalt cavity on 100ft Road. 4.2cm depth.',
  };

  const handlePhotoSelect = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;

    setAnalyzing(true);
    setAnalysisResult(null);

    try {
      const result = await visionApi.analyzeUpload(file, indiranagarCoords.lat, indiranagarCoords.lng);
      setAnalysisResult(result);
      if (result.reward?.points_total) {
        addPoints(result.reward.points_total);
      }
    } catch (err) {
      console.error('[Explore] Analysis error:', err);
    } finally {
      setAnalyzing(false);
    }
  };

  const handleApproveFix = () => {
    setIsApproved(true);
    addPoints(20);
  };

  return (
    <div className="relative w-full h-full flex flex-col overflow-hidden bg-[#0A101D] text-white select-none">
      
      {/* ======================================================== */}
      {/* 1. TOP HEADER: UNIFIED TITLE & CLEAR 2D / 3D SWITCHER     */}
      {/* ======================================================== */}
      <header className="bg-[#0B1528] border-b border-white/10 px-3.5 pt-3 pb-2.5 z-30 shadow-md flex flex-col gap-2">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <button
              onClick={() => navigate('/')}
              className="w-8 h-8 rounded-full bg-white/10 hover:bg-white/20 flex items-center justify-center transition-all cursor-pointer"
              title="Return to Home Dashboard"
            >
              <ChevronLeft className="w-4 h-4" />
            </button>
            <div>
              <h1 className="text-sm font-bold text-white flex items-center gap-1.5 leading-tight">
                <span>🌐</span>
                <span>City Spatial Explorer</span>
              </h1>
              <p className="text-[9.5px] font-bold text-teal-400 uppercase tracking-wider">
                WARD 112 • INDIRANAGAR DIGITAL TWIN
              </p>
            </div>
          </div>

          <div className="flex items-center gap-1.5 px-2.5 py-1 rounded-full bg-black/40 border border-white/10 text-[9px] font-mono text-slate-300">
            <span className="w-1.5 h-1.5 rounded-full bg-emerald-400 animate-pulse" />
            <span>LIVE TELEMETRY</span>
          </div>
        </div>

        {/* View Switcher: Clear Segmented Control */}
        <div className="w-full bg-[#050B14] p-1 rounded-full border border-white/10 flex items-center">
          <button
            onClick={() => setActiveTab('2d')}
            className={`flex-1 py-1.5 rounded-full text-xs font-bold uppercase tracking-wider flex items-center justify-center gap-1.5 transition-all cursor-pointer ${
              activeTab === '2d'
                ? 'bg-urbanTeal text-white shadow-sm'
                : 'text-slate-400 hover:text-white'
            }`}
          >
            <MapIcon className="w-3.5 h-3.5" />
            <span>2D Map View</span>
          </button>

          <button
            onClick={() => setActiveTab('3d')}
            className={`flex-1 py-1.5 rounded-full text-xs font-bold uppercase tracking-wider flex items-center justify-center gap-1.5 transition-all cursor-pointer ${
              activeTab === '3d'
                ? 'bg-urbanTeal text-white shadow-sm'
                : 'text-slate-400 hover:text-white'
            }`}
          >
            <CubeIcon className="w-3.5 h-3.5" />
            <span>3D Digital Twin</span>
          </button>
        </div>
      </header>

      {/* ======================================================== */}
      {/* 2. TAB CONTENT: 2D MAP VIEW (CLEAN, ZERO CLUTTER)        */}
      {/* ======================================================== */}
      {activeTab === '2d' ? (
        <div className="relative flex-1 w-full h-full overflow-hidden">
          
          {/* Full-bleed Interactive Map */}
          <div className="absolute inset-0 z-0 w-full h-full">
            <HomeMap
              userLocation={indiranagarCoords}
              pins={[defectPin]}
              selectedPin={defectPin}
              onSelectPin={() => setActiveTab('3d')}
              mapType="hybrid"
              zoom={16}
            />
          </div>

          {/* Top Right Floating Menu */}
          <div className="absolute top-3 right-3 z-20">
            <button
              onClick={() => setShowMenu(!showMenu)}
              className="w-8 h-8 rounded-full bg-[#0B1528]/90 hover:bg-[#0B1528] text-white border border-white/15 flex items-center justify-center shadow-lg transition-all cursor-pointer"
            >
              <MoreVertical className="w-4 h-4" />
            </button>

            {showMenu && (
              <div className="absolute right-0 mt-2 w-48 bg-[#0B1528] border border-white/15 rounded-xl shadow-2xl p-1 z-30 text-xs">
                <label className="flex items-center gap-2 p-2 hover:bg-white/10 rounded-lg cursor-pointer">
                  <Upload className="w-3.5 h-3.5 text-teal-400" />
                  <span>Analyze Street Photo</span>
                  <input type="file" accept="image/*" onChange={handlePhotoSelect} className="hidden" />
                </label>
                <button
                  onClick={() => {
                    setActiveTab('3d');
                    setShowMenu(false);
                  }}
                  className="w-full text-left flex items-center gap-2 p-2 hover:bg-white/10 rounded-lg cursor-pointer"
                >
                  <CubeIcon className="w-3.5 h-3.5 text-teal-400" />
                  <span>Open 3D Mesh Twin</span>
                </button>
              </div>
            )}
          </div>

          {/* Clean Floating Inspection Card at Bottom (Positioned above bottom nav) */}
          <div className="absolute bottom-20 left-3 right-3 z-20">
            <div className="bg-[#0B1528]/95 backdrop-blur-md rounded-2xl p-3.5 shadow-2xl border border-white/15 space-y-2.5">
              
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-2">
                  <span className="w-2.5 h-2.5 rounded-full bg-red-500 animate-ping" />
                  <span className="text-xs font-bold text-white font-mono">
                    DEFECT #{defectPin.id}
                  </span>
                </div>
                <span className="px-2 py-0.5 rounded-full bg-red-500/20 text-red-400 text-[10px] font-bold uppercase tracking-wider">
                  Critical • 4.2cm Depth
                </span>
              </div>

              <div>
                <h3 className="text-xs font-bold text-white leading-tight">
                  100ft Road Indiranagar Pothole Cavity
                </h3>
                <p className="text-[11px] text-slate-300 mt-0.5">
                  High-resolution 3D photogrammetric reconstruction ready for inspection.
                </p>
              </div>

              {/* Single Clear Primary Action Button */}
              <button
                onClick={() => setActiveTab('3d')}
                className="w-full h-10 rounded-xl bg-urbanTeal hover:bg-teal-600 text-white font-bold text-xs flex items-center justify-center gap-2 shadow-md transition-all active:scale-98 cursor-pointer"
              >
                <CubeIcon className="w-4 h-4" />
                <span>Inspect in 3D Digital Twin</span>
                <ArrowRight className="w-3.5 h-3.5 ml-1" />
              </button>
            </div>
          </div>
        </div>
      ) : (
        /* ======================================================== */
        /* 3. TAB CONTENT: 3D DIGITAL TWIN (FULL-SCREEN VIEWPORT)    */
        /* ======================================================== */
        <div className="relative flex-1 w-full h-full overflow-hidden bg-[#0A101D]">
          
          {/* Full-Screen Three.js Canvas taking 100% of the viewport */}
          <div className="absolute inset-0 z-0 w-full h-full">
            <ThreeTwinViewer modelType={selected3DModel} />
          </div>

          {/* Floating Model Switcher Pills (Top Center) */}
          <div className="absolute top-3 left-3 right-3 z-20 flex items-center justify-between gap-1 pointer-events-auto">
            <div className="flex items-center gap-1.5 overflow-x-auto scrollbar-none bg-[#0B1528]/85 backdrop-blur-md p-1 rounded-xl border border-white/10">
              <button
                onClick={() => setSelected3DModel('pothole')}
                className={`px-2.5 py-1 rounded-lg text-[10.5px] font-bold transition-all cursor-pointer whitespace-nowrap ${
                  selected3DModel === 'pothole'
                    ? 'bg-urbanTeal text-white shadow-sm'
                    : 'text-slate-300 hover:text-white'
                }`}
              >
                🕳️ Pothole #PT-104
              </button>
              <button
                onClick={() => setSelected3DModel('pipeline')}
                className={`px-2.5 py-1 rounded-lg text-[10.5px] font-bold transition-all cursor-pointer whitespace-nowrap ${
                  selected3DModel === 'pipeline'
                    ? 'bg-urbanTeal text-white shadow-sm'
                    : 'text-slate-300 hover:text-white'
                }`}
              >
                🛣️ Corridor (19MB)
              </button>
              <button
                onClick={() => setSelected3DModel('pavitra')}
                className={`px-2.5 py-1 rounded-lg text-[10.5px] font-bold transition-all cursor-pointer whitespace-nowrap ${
                  selected3DModel === 'pavitra'
                    ? 'bg-urbanTeal text-white shadow-sm'
                    : 'text-slate-300 hover:text-white'
                }`}
              >
                🏢 South Building (37MB)
              </button>
            </div>

            <button
              onClick={() => setShowTelemetry(!showTelemetry)}
              className="w-8 h-8 rounded-xl bg-[#0B1528]/85 backdrop-blur-md border border-white/10 text-slate-300 hover:text-white flex items-center justify-center shrink-0 cursor-pointer shadow-sm"
              title="Toggle GIS Coordinates Telemetry"
            >
              <Info className="w-4 h-4 text-teal-400" />
            </button>
          </div>

          {/* Optional Telemetry Accordion Pill */}
          {showTelemetry && (
            <div className="absolute top-14 left-3 right-3 z-20 bg-black/80 backdrop-blur-md border border-teal-500/30 rounded-xl p-2.5 text-[10px] font-mono text-teal-300 space-y-1">
              <div className="flex justify-between">
                <span>Spatial Coordinate Origin:</span>
                <span className="font-bold text-white">{REAL_DEFECT_ASSET.geo}</span>
              </div>
              <div className="flex justify-between">
                <span>Projection System:</span>
                <span>EPSG:4326 (WGS 84)</span>
              </div>
              <div className="flex justify-between">
                <span>Corridor Elevation:</span>
                <span>+920.4m MSL (Indiranagar)</span>
              </div>
            </div>
          )}

          {/* Floating Defect Inspection Drawer at Bottom (Above Bottom Nav) */}
          {isDossierOpen && (
            <div className="absolute bottom-20 left-3 right-3 z-20 animate-slide-up">
              <div className="bg-[#0B1528]/95 backdrop-blur-md rounded-2xl p-3.5 shadow-2xl border border-white/15 text-white space-y-2.5">
                
                <div className="flex items-start justify-between">
                  <div>
                    <div className="flex items-center gap-1.5">
                      <span className="px-2 py-0.5 rounded-full bg-red-500/20 text-red-400 text-[9px] font-bold uppercase tracking-wider">
                        {REAL_DEFECT_ASSET.priority}
                      </span>
                      <span className="text-[10px] text-teal-400 font-mono">
                        {REAL_DEFECT_ASSET.location}
                      </span>
                    </div>
                    <h3 className="text-xs font-bold text-white mt-1">
                      {REAL_DEFECT_ASSET.title}
                    </h3>
                  </div>

                  <button
                    onClick={() => setIsDossierOpen(false)}
                    className="p-1 text-slate-400 hover:text-white rounded cursor-pointer"
                    title="Minimize Drawer"
                  >
                    <X className="w-3.5 h-3.5" />
                  </button>
                </div>

                {/* 3-Column Clean Key Metrics Grid */}
                <div className="grid grid-cols-3 gap-2 bg-black/40 border border-white/10 p-2 rounded-xl text-center">
                  <div>
                    <div className="text-[8.5px] text-slate-400 uppercase font-semibold">Cavity Depth</div>
                    <div className="text-xs font-bold text-red-400 font-mono">{REAL_DEFECT_ASSET.depth}</div>
                  </div>
                  <div>
                    <div className="text-[8.5px] text-slate-400 uppercase font-semibold">Surface Area</div>
                    <div className="text-xs font-bold text-white font-mono">{REAL_DEFECT_ASSET.area}</div>
                  </div>
                  <div>
                    <div className="text-[8.5px] text-slate-400 uppercase font-semibold">Repair SLA</div>
                    <div className="text-xs font-bold text-emerald-400 font-mono">Under 24h</div>
                  </div>
                </div>

                {/* Actions Row */}
                <div className="flex items-center gap-2 pt-0.5">
                  <button
                    onClick={handleApproveFix}
                    disabled={isApproved}
                    className={`flex-1 h-9 rounded-xl text-xs font-bold flex items-center justify-center gap-1.5 transition-all cursor-pointer ${
                      isApproved
                        ? 'bg-emerald-600 text-white'
                        : 'bg-urbanTeal hover:bg-teal-600 text-white shadow-md'
                    }`}
                  >
                    <Check className="w-3.5 h-3.5" />
                    <span>{isApproved ? 'Work Order Dispatched ✓' : 'Approve BBMP Repair'}</span>
                  </button>

                  <button
                    onClick={() => setActiveTab('2d')}
                    className="h-9 px-3 rounded-xl bg-white/10 hover:bg-white/20 text-white text-xs font-bold flex items-center justify-center gap-1 transition-all cursor-pointer"
                  >
                    <MapIcon className="w-3.5 h-3.5 text-teal-400" />
                    <span>2D Map</span>
                  </button>
                </div>
              </div>
            </div>
          )}

          {/* Re-open Dossier Pill if minimized */}
          {!isDossierOpen && (
            <div className="absolute bottom-20 left-1/2 -translate-x-1/2 z-20">
              <button
                onClick={() => setIsDossierOpen(true)}
                className="px-4 py-2 rounded-full bg-[#0B1528]/95 border border-teal-500/40 text-teal-300 text-xs font-bold shadow-xl flex items-center gap-1.5 cursor-pointer hover:bg-[#0B1528]"
              >
                <Eye className="w-3.5 h-3.5" />
                <span>Show Defect Dossier #PT-104</span>
              </button>
            </div>
          )}
        </div>
      )}
    </div>
  );
};

export default ExplorePage;
