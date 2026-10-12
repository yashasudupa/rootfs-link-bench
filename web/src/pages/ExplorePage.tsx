import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Map as MapIcon,
  Box as CubeIcon,
  ChevronLeft,
  MoreVertical,
  Navigation,
  Upload,
  X
} from 'lucide-react';
import { HomeMap } from '../components/home/HomeMap';
import { ThreeTwinViewer } from '../components/explore/ThreeTwinViewer';
import { useWallet } from '../context/WalletContext';
import { visionApi } from '../api/visionApi';
import { ImageAnalysisResult } from '../types';

interface RealDefectAsset {
  id: string;
  title: string;
  category: string;
  status: string;
  desc: string;
  geo: string;
  depth: string;
  area: string;
  priority: string;
  remediation: string;
  icon: string;
  shortMetric: string;
}

// Single real verified asset for georeference
const REAL_DEFECT_ASSET: RealDefectAsset = {
  id: 'PT-104',
  title: '⚠️ Road Pothole Defect #PT-104',
  category: 'Civic Road Defect',
  status: 'Verified Defect • Scheduled for Municipal Action',
  desc: 'Depressed asphalt cavity detected on Outer Ring Road, Silk Board corridor. High accident hazard for two-wheelers and commuters.',
  geo: '12.91724° N, 77.62281° E',
  depth: '4.2 cm (Critical)',
  area: '0.38 m²',
  priority: 'BBMP P1 - IMMEDIATE',
  remediation: 'Rapid cold-mix asphalt repair within 24h. Est: 0.016 m³ bitumen required. Dispatched to Ward 174 maintenance crew.',
  icon: '🕳️',
  shortMetric: '4.2cm Depth'
};

export const ExplorePage: React.FC = () => {
  const navigate = useNavigate();
  const { addPoints } = useWallet();

  const [activeTab, setActiveTab] = useState<'2d' | '3d'>('2d');
  const [selected3DModel, setSelected3DModel] = useState<'pavitra' | 'pipeline' | 'street'>('pavitra');
  const [trafficStatus, setTrafficStatus] = useState('Traffic: normal');
  const [showMenu, setShowMenu] = useState(false);
  const [isDossierOpen, setIsDossierOpen] = useState(true);
  const [isApproved, setIsApproved] = useState(false);

  // Photo AI Analysis
  const [analyzing, setAnalyzing] = useState(false);
  const [analysisResult, setAnalysisResult] = useState<ImageAnalysisResult | null>(null);

  // Silk Board Bengaluru Corridor Coordinates
  const silkBoardCoords = {
    lat: 12.9172,
    lng: 77.6228,
  };

  const handleStartNavigation = () => {
    setTrafficStatus('Simulating 3D Spatial Navigation...');
    setTimeout(() => {
      setActiveTab('3d');
    }, 400);
  };

  const handleClear = () => {
    setTrafficStatus('Traffic: normal');
    setAnalysisResult(null);
  };

  const handlePhotoSelect = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;

    setAnalyzing(true);
    setAnalysisResult(null);

    try {
      const result = await visionApi.analyzeUpload(file, silkBoardCoords.lat, silkBoardCoords.lng);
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
  };

  return (
    <div className="relative w-full h-full flex flex-col overflow-hidden bg-[#0A101D] text-white select-none">
      {/* Top Header */}
      <header className="bg-[#0B1528] border-b border-white/10 px-3.5 pt-3 pb-2.5 z-30 shadow-md flex flex-col gap-2 shrink-0">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <button
              onClick={() => navigate('/')}
              className="w-8 h-8 rounded-full bg-white/10 hover:bg-white/20 flex items-center justify-center text-white transition-colors"
            >
              <ChevronLeft className="w-4 h-4" />
            </button>
            <div>
              <h1 className="text-sm font-bold text-white flex items-center gap-1.5 leading-tight">
                <span>🌐</span>
                <span>City Spatial Explorer</span>
              </h1>
              <p className="text-[9px] font-bold text-teal-400 uppercase tracking-wider">
                BENGALURU WARD 112 • LIVE SPATIAL TWIN
              </p>
            </div>
          </div>

          <div className="flex items-center gap-1.5 px-2.5 py-1 rounded-full bg-black/40 border border-white/10 text-[8.5px] font-bold uppercase tracking-wider text-white">
            <span className="w-1.5 h-1.5 rounded-full bg-emerald-400 animate-pulse" />
            <span>LIVE TELEMETRY</span>
          </div>
        </div>

        {/* View Switcher Segmented Control */}
        <div className="w-full bg-[#050B14] p-1 rounded-full border border-white/10 flex items-center justify-between">
          <button
            onClick={() => setActiveTab('2d')}
            className={`flex-1 py-1.5 rounded-full text-xs font-bold uppercase tracking-wider flex items-center justify-center gap-1.5 transition-all ${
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
            className={`flex-1 py-1.5 rounded-full text-xs font-bold uppercase tracking-wider flex items-center justify-center gap-1.5 transition-all ${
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

      {/* Main View Area */}
      {activeTab === '2d' ? (
        <div className="relative flex-1 w-full h-full overflow-hidden">
          {/* Floating Silk Board 3D Twin Badge Overlay (NO RODIC) */}
          <div
            onClick={() => setActiveTab('3d')}
            className="absolute top-3 left-1/2 -translate-x-1/2 z-20 flex items-center gap-2 px-3.5 py-1.5 rounded-full bg-[#0F172A]/95 border-2 border-cyan-400 text-white shadow-[0_4px_20px_rgba(6,182,212,0.4)] cursor-pointer hover:scale-105 active:scale-95 transition-all"
          >
            <span className="w-2 h-2 rounded-full bg-emerald-400 animate-pulse" />
            <span className="text-xs font-bold tracking-tight">Silk Board 3D Twin • Geo-Verified Defect</span>
            <span className="bg-cyan-400 text-slate-950 text-[9px] font-extrabold px-1.5 py-0.5 rounded">3D VIEW</span>
          </div>

          {/* Full-bleed Map */}
          <div className="absolute inset-0 z-0 w-full h-full">
            <HomeMap
              userLocation={silkBoardCoords}
              pins={[]}
              selectedPin={null}
              onSelectPin={() => {}}
              mapType="hybrid"
              zoom={16}
            />
          </div>

          {/* Top Right Floating Menu */}
          <div className="absolute top-3 right-3 z-20">
            <button
              onClick={() => setShowMenu(!showMenu)}
              className="w-8 h-8 rounded-full bg-[#0B1528]/90 hover:bg-[#0B1528] text-white border border-white/15 flex items-center justify-center shadow-lg transition-colors"
            >
              <MoreVertical className="w-4 h-4" />
            </button>

            {showMenu && (
              <div className="absolute right-0 mt-2 w-48 bg-[#0B1528] border border-white/15 rounded-xl shadow-2xl p-2 z-30 text-xs space-y-1">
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
                  className="w-full text-left flex items-center gap-2 p-2 hover:bg-white/10 rounded-lg text-xs"
                >
                  <CubeIcon className="w-3.5 h-3.5 text-teal-400" />
                  <span>Open 3D Mesh Twin</span>
                </button>
              </div>
            )}
          </div>

          {/* Floating Bottom Card */}
          <div className="absolute bottom-20 left-3 right-3 z-20 space-y-2">
            <div className="bg-white/95 backdrop-blur-md rounded-2xl p-3 shadow-xl border border-slate-200 text-slate-800 space-y-2.5">
              <p className="text-[11px] font-medium text-slate-600">
                Long press the map to generate a 3D area
              </p>

              {/* Action Buttons */}
              <div className="flex items-center gap-2">
                <button
                  onClick={handleStartNavigation}
                  className="flex-1 h-9 rounded-xl bg-[#0B1528] hover:bg-slate-900 text-white font-bold text-xs flex items-center justify-center gap-1.5 shadow-sm transition-transform active:scale-95"
                >
                  <Navigation className="w-3.5 h-3.5 text-teal-400" />
                  <span>Start 3D Navigation</span>
                </button>

                <button
                  onClick={handleClear}
                  className="h-9 px-4 rounded-xl bg-[#E2E8F0] hover:bg-slate-300 text-slate-700 font-bold text-xs transition-colors"
                >
                  Clear
                </button>
              </div>

              <div className="text-[10px] font-semibold text-slate-500">
                {trafficStatus}
              </div>

              {/* Dark Telemetry Bar */}
              <div className="bg-[#0B1528] rounded-xl px-3 py-2 text-white flex items-center justify-between text-center shadow-inner">
                <div className="flex flex-col items-center">
                  <div className="text-[11px] font-extrabold text-emerald-400 leading-tight">AQI 72</div>
                  <div className="text-[7.5px] font-bold text-emerald-300 tracking-wider uppercase">MODERATE</div>
                </div>

                <div className="w-[1px] h-6 bg-white/15" />

                <div className="flex flex-col items-center">
                  <div className="text-[10.5px] font-extrabold text-white leading-tight">NORMAL</div>
                  <div className="text-[7.5px] font-bold text-slate-400 tracking-wider uppercase">TRAFFIC FLOW</div>
                </div>

                <div className="w-[1px] h-6 bg-white/15" />

                <div className="flex flex-col items-center">
                  <div className="text-[11px] font-extrabold text-teal-300 leading-tight">98.4%</div>
                  <div className="text-[7.5px] font-bold text-teal-400 tracking-wider uppercase">LIGHTS ACTIVE</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      ) : (
        /* 3D Digital Twin View */
        <div className="flex-1 w-full h-full flex flex-col p-2.5 space-y-2 overflow-y-auto pb-20">
          
          {/* Civic Panel Header Card (NO RODIC) */}
          <div className="bg-gradient-to-r from-slate-900 to-[#0F172A] border border-cyan-500/30 rounded-xl p-2.5 flex items-center justify-between shadow-md shrink-0">
            <div>
              <div className="flex items-center gap-1.5">
                <span className="bg-cyan-400 text-slate-950 text-[9px] font-extrabold px-1.5 py-0.5 rounded">CIVIC PANEL</span>
                <span className="text-xs font-bold text-white">3D Digital Twin Evaluation</span>
              </div>
              <span className="text-[10px] text-slate-400">Bengaluru Urban Corridor • Ward 174 (HSR - Silk Board)</span>
            </div>
            <button
              onClick={() => setActiveTab('2d')}
              className="px-2.5 py-1 rounded-full bg-cyan-500/15 border border-cyan-400 text-cyan-300 text-[10px] font-bold flex items-center gap-1 hover:bg-cyan-500/25 transition-all"
            >
              <span>📍 2D</span>
            </button>
          </div>

          {/* Georeferenced Coordinates Origin Card */}
          <div className="bg-[#141B26] border border-white/10 rounded-xl px-3 py-2 flex items-center justify-between shrink-0">
            <div>
              <div className="text-[9px] text-slate-400 font-semibold">📍 Georeferenced Map Origin</div>
              <div className="text-[11px] font-mono font-bold text-white">12.9172° N, 77.6228° E (Silk Board)</div>
            </div>
            <span className="text-[10px] font-bold text-emerald-400 bg-emerald-500/10 border border-emerald-500/30 px-2 py-0.5 rounded-full">
              🟢 1 Geo-Referenced Defect
            </span>
          </div>

          {/* Interactive 3D Viewport Box */}
          <div className="h-[300px] w-full rounded-2xl overflow-hidden border border-white/15 relative shrink-0 bg-[#0A0E17]">
            {/* Top Selector Chips inside 3D Viewport */}
            <div className="absolute top-2.5 left-2.5 right-2.5 z-20 flex items-center justify-between pointer-events-none">
              <div className="flex items-center gap-1 pointer-events-auto">
                <button
                  onClick={() => setSelected3DModel('pavitra')}
                  className={`px-2 py-0.5 rounded text-[10px] font-bold transition-all ${
                    selected3DModel === 'pavitra'
                      ? 'bg-cyan-400 text-slate-950 shadow-sm'
                      : 'bg-black/60 text-slate-300 border border-white/10'
                  }`}
                >
                  Pavitra's Model
                </button>
                <button
                  onClick={() => setSelected3DModel('pipeline')}
                  className={`px-2 py-0.5 rounded text-[10px] font-bold transition-all ${
                    selected3DModel === 'pipeline'
                      ? 'bg-cyan-400 text-slate-950 shadow-sm'
                      : 'bg-black/60 text-slate-300 border border-white/10'
                  }`}
                >
                  Pipeline Twin
                </button>
                <button
                  onClick={() => setSelected3DModel('street')}
                  className={`px-2 py-0.5 rounded text-[10px] font-bold transition-all ${
                    selected3DModel === 'street'
                      ? 'bg-cyan-400 text-slate-950 shadow-sm'
                      : 'bg-black/60 text-slate-300 border border-white/10'
                  }`}
                >
                  Street
                </button>
              </div>

              <span className="text-[9px] text-cyan-400 font-mono font-bold bg-black/60 px-2 py-0.5 rounded border border-cyan-400/30">
                CLARITY MODE
              </span>
            </div>

            {/* Single Real Hotspot Floating Over 3D Scene */}
            <div className="absolute inset-0 pointer-events-none z-15">
              <button
                onClick={() => setIsDossierOpen(true)}
                className="absolute top-[46%] left-[45%] -translate-x-1/2 -translate-y-1/2 pointer-events-auto px-3 py-1.5 rounded-full bg-teal-600/95 border-2 border-cyan-400 text-white text-[11px] font-bold shadow-[0_4px_16px_rgba(6,182,212,0.5)] hover:scale-110 active:scale-95 transition-all flex items-center gap-1.5"
              >
                <span>🕳️</span>
                <span>Pothole #PT-104 (4.2cm)</span>
              </button>
            </div>

            {/* Three.js Canvas */}
            <ThreeTwinViewer modelType={selected3DModel === 'street' ? 'street' : 'reconstruction'} />

            {/* Interactive Real Defect Inspection Dossier Card */}
            {isDossierOpen && (
              <div className="absolute bottom-2 left-2 right-2 bg-white text-slate-900 rounded-xl p-2.5 shadow-2xl border border-slate-200 z-30 space-y-1.5 animate-fade-in">
                <div className="flex items-start justify-between">
                  <div>
                    <h3 className="text-xs font-bold text-slate-900 flex items-center gap-1">
                      {REAL_DEFECT_ASSET.title}
                    </h3>
                    <p className={`text-[9.5px] font-bold ${isApproved ? 'text-emerald-600' : 'text-teal-700'}`}>
                      {isApproved ? '✓ Fix Approved • Work Order Dispatched' : REAL_DEFECT_ASSET.status}
                    </p>
                  </div>
                  <button
                    onClick={() => setIsDossierOpen(false)}
                    className="p-1 text-slate-400 hover:text-slate-600 rounded"
                  >
                    <X className="w-3.5 h-3.5" />
                  </button>
                </div>

                <p className="text-[10px] text-slate-600 leading-tight">
                  {REAL_DEFECT_ASSET.desc}
                </p>

                <div className="grid grid-cols-2 gap-1.5 bg-slate-100 p-1.5 rounded-lg text-[9.5px]">
                  <div>
                    <span className="text-slate-500">Geo Location:</span>{' '}
                    <span className="font-bold text-slate-800">{REAL_DEFECT_ASSET.geo}</span>
                  </div>
                  <div className="text-right">
                    <span className="text-slate-500">Cavity Depth:</span>{' '}
                    <span className="font-bold text-red-600">{REAL_DEFECT_ASSET.depth}</span>
                  </div>
                  <div>
                    <span className="text-slate-500">Surface Area:</span>{' '}
                    <span className="font-bold text-slate-800">{REAL_DEFECT_ASSET.area}</span>
                  </div>
                  <div className="text-right">
                    <span className="text-slate-500">Priority:</span>{' '}
                    <span className="font-bold text-slate-800">{REAL_DEFECT_ASSET.priority}</span>
                  </div>
                </div>

                <div className="flex items-center gap-2 pt-0.5">
                  <button
                    onClick={handleApproveFix}
                    className={`flex-1 py-1.5 rounded-lg text-[10px] font-bold transition-all ${
                      isApproved
                        ? 'bg-emerald-600 text-white'
                        : 'bg-urbanTeal hover:bg-teal-700 text-white'
                    }`}
                  >
                    {isApproved ? '✓ Work Order Dispatched' : 'Approve Fix'}
                  </button>
                  <button
                    onClick={() => setActiveTab('2d')}
                    className="flex-1 py-1.5 rounded-lg border border-slate-300 text-slate-700 hover:bg-slate-50 text-[10px] font-bold transition-all"
                  >
                    Map View
                  </button>
                </div>
              </div>
            )}
          </div>

          {/* Single Real Reference Civic Asset Card */}
          <div className="space-y-1.5 shrink-0">
            <span className="text-xs font-bold text-white">Geo-Referenced Civic Asset in 3D Point Cloud</span>
            <div className="flex items-center gap-2">
              <button
                onClick={() => { setIsDossierOpen(true); setIsApproved(false); }}
                className="w-full p-2.5 rounded-xl text-left border bg-cyan-500/15 border-cyan-400 text-white transition-all flex items-center justify-between"
              >
                <div className="flex items-center gap-2 text-xs font-bold">
                  <span className="text-base">{REAL_DEFECT_ASSET.icon}</span>
                  <div>
                    <div className="text-xs font-bold">{REAL_DEFECT_ASSET.id} · Severe Pothole Cavity</div>
                    <div className="text-[10px] text-slate-300 font-mono">12.91724° N, 77.62281° E</div>
                  </div>
                </div>
                <div className="text-right">
                  <div className="text-[11px] text-red-400 font-bold">{REAL_DEFECT_ASSET.shortMetric}</div>
                  <div className="text-[9px] text-cyan-300 font-semibold">Active Georeference</div>
                </div>
              </button>
            </div>
          </div>

          {/* Municipal Telemetry Audit Card (NO RODIC) */}
          <div className="bg-[#141B26] border border-white/10 rounded-xl p-2.5 space-y-1 shrink-0">
            <div className="flex items-center justify-between">
              <span className="text-[11px] font-bold text-white">Technical & Spatial Telemetry</span>
              <span className="bg-red-500/20 border border-red-500/40 text-red-400 text-[9px] font-extrabold px-1.5 py-0.5 rounded">
                BBMP P1 - IMMEDIATE
              </span>
            </div>
            <p className="text-[10px] text-slate-400 leading-relaxed">
              {REAL_DEFECT_ASSET.remediation}
            </p>
          </div>

        </div>
      )}
    </div>
  );
};
