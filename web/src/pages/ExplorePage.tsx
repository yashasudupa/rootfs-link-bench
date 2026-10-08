
import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Map as MapIcon,
  Box as CubeIcon,
  ChevronLeft,
  MoreVertical,
  Navigation,
  RotateCcw,
  Sparkles,
  Upload,
  Trash2,
  Wind,
  Car
} from 'lucide-react';
import { HomeMap } from '../components/home/HomeMap';
import { ThreeTwinViewer } from '../components/explore/ThreeTwinViewer';
import { useLanguage } from '../context/LanguageContext';
import { useWallet } from '../context/WalletContext';
import { visionApi } from '../api/visionApi';
import { ImageAnalysisResult } from '../types';

export const ExplorePage: React.FC = () => {
  const navigate = useNavigate();
  const { strings } = useLanguage();
  const { addPoints } = useWallet();

  const [activeTab, setActiveTab] = useState<'2d' | '3d'>('2d');
  const [selected3DModel, setSelected3DModel] = useState<'street' | 'south_building' | 'reconstruction'>('street');
  const [showResearchDialog, setShowResearchDialog] = useState<boolean>(false);
  const [trafficStatus, setTrafficStatus] = useState('Traffic: normal');
  const [isNavigating, setIsNavigating] = useState(false);
  const [showMenu, setShowMenu] = useState(false);

  // Photo AI Analysis
  const [analyzing, setAnalyzing] = useState(false);
  const [analysisResult, setAnalysisResult] = useState<ImageAnalysisResult | null>(null);

  // Central Bengaluru Cubbon Park / Vidhana Soudha coordinates from Screenshot 3
  const cubbonCoords = {
    lat: 12.9760,
    lng: 77.5925,
  };

  const handleStartNavigation = () => {
    setIsNavigating(true);
    setTrafficStatus('Simulating 3D Spatial Navigation...');
    setTimeout(() => {
      setActiveTab('3d');
      setIsNavigating(false);
    }, 800);
  };

  const handleClear = () => {
    setTrafficStatus('Traffic: normal');
    setIsNavigating(false);
    setAnalysisResult(null);
  };

  const handlePhotoSelect = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;

    setAnalyzing(true);
    setAnalysisResult(null);

    try {
      const result = await visionApi.analyzeUpload(file, cubbonCoords.lat, cubbonCoords.lng);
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

  return (
    <div className="relative w-full h-full flex flex-col overflow-hidden bg-[#0A101D] text-white select-none">
      {/* Top Header matching Screenshot 3 */}
      <header className="bg-[#0B1528] border-b border-white/10 px-3.5 pt-3 pb-2.5 z-30 shadow-md flex flex-col gap-2.5 shrink-0">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2.5">
            <button
              onClick={() => navigate('/')}
              className="w-9 h-9 rounded-full bg-white/10 hover:bg-white/20 flex items-center justify-center text-white transition-colors"
            >
              <ChevronLeft className="w-5 h-5" />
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

        {/* View Switcher Segmented Control matching Screenshot 3 */}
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
          {/* Full-bleed Google Hybrid Satellite Map matching Screenshot 3 */}
          <div className="absolute inset-0 z-0 w-full h-full">
            <HomeMap
              userLocation={cubbonCoords}
              pins={[]}
              selectedPin={null}
              onSelectPin={() => {}}
              mapType="hybrid"
              zoom={15}
            />
          </div>

          {/* Top Right Floating Three Dots Menu Button matching Screenshot 3 */}
          <div className="absolute top-3 right-3 z-20">
            <button
              onClick={() => setShowMenu(!showMenu)}
              className="w-9 h-9 rounded-full bg-[#0B1528]/90 hover:bg-[#0B1528] text-white border border-white/15 flex items-center justify-center shadow-lg transition-colors"
              title="Map Layers & Analysis"
            >
              <MoreVertical className="w-4 h-4" />
            </button>

            {showMenu && (
              <div className="absolute right-0 mt-2 w-48 bg-[#0B1528] border border-white/15 rounded-xl shadow-2xl p-2 z-30 text-xs space-y-1 animate-fade-in">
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

          {/* Floating Bottom Card matching Screenshot 3 */}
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

              {/* Dark Telemetry Bar matching Screenshot 3 */}
              <div className="bg-[#0B1528] rounded-xl px-3 py-2 text-white flex items-center justify-between text-center shadow-inner">
                {/* Metric 1: AQI */}
                <div className="flex flex-col items-center">
                  <div className="text-[11px] font-extrabold text-emerald-400 leading-tight">
                    AQI 72
                  </div>
                  <div className="text-[7.5px] font-bold text-emerald-300 tracking-wider uppercase">
                    MODERATE
                  </div>
                </div>

                <div className="w-[1px] h-6 bg-white/15" />

                {/* Metric 2: Traffic */}
                <div className="flex flex-col items-center">
                  <div className="text-[10.5px] font-extrabold text-white leading-tight">
                    NORMAL
                  </div>
                  <div className="text-[7.5px] font-bold text-slate-400 tracking-wider uppercase">
                    TRAFFIC FLOW
                  </div>
                </div>

                <div className="w-[1px] h-6 bg-white/15" />

                {/* Metric 3: Streetlights */}
                <div className="flex flex-col items-center">
                  <div className="text-[11px] font-extrabold text-teal-300 leading-tight">
                    98.4%
                  </div>
                  <div className="text-[7.5px] font-bold text-teal-400 tracking-wider uppercase">
                    LIGHTS ACTIVE
                  </div>
                </div>
              </div>
            </div>

            {/* Analysis Result Banner if uploaded */}
            {analysisResult && (
              <div className="p-3 rounded-xl bg-[#0B1528]/95 border border-teal-500/30 text-xs text-white space-y-1.5 shadow-xl animate-fade-in">
                <div className="flex items-center justify-between text-teal-300 font-bold">
                  <span>✨ Street Cleanliness Score</span>
                  <span className="text-emerald-400">+{analysisResult.reward?.points_total || 25} Pts</span>
                </div>
                <div className="flex items-center justify-between text-[11px] text-slate-300">
                  <span>Litter count: {analysisResult.litter_count}</span>
                  <span>Haze: {(analysisResult.haze_score * 100).toFixed(0)}%</span>
                </div>
              </div>
            )}
          </div>
        </div>
      ) : (
        /* 3D Digital Twin View */
        <div className="flex-1 w-full h-full flex flex-col p-3 space-y-2 overflow-hidden pb-20">
          {/* Model Switcher Bar */}
          <div className="flex items-center justify-between p-2 rounded-xl bg-black/40 border border-white/10 shrink-0">
            <span className="text-xs font-semibold text-slate-300 ml-1">Spatial Asset:</span>
            <div className="flex items-center gap-1.5">
              <button
                onClick={() => setSelected3DModel('street')}
                className={`px-3 py-1 rounded-lg text-xs font-semibold transition-all ${
                  selected3DModel === 'street'
                    ? 'bg-urbanTeal text-white'
                    : 'bg-white/5 text-slate-400 hover:text-white'
                }`}
              >
                City Street
              </button>
              <button
                onClick={() => setSelected3DModel('south_building')}
                className={`px-3 py-1 rounded-lg text-xs font-semibold transition-all ${
                  selected3DModel === 'south_building'
                    ? 'bg-urbanTeal text-white'
                    : 'bg-white/5 text-slate-400 hover:text-white'
                }`}
              >
                South Building
              </button>
              <button
                onClick={() => {
                  setSelected3DModel('reconstruction');
                  setShowResearchDialog(true);
                }}
                className={`px-3 py-1 rounded-lg text-xs font-semibold transition-all flex items-center gap-1.5 ${
                  selected3DModel === 'reconstruction'
                    ? 'bg-urbanTeal text-white shadow-sm'
                    : 'bg-white/5 text-slate-400 hover:text-white'
                }`}
              >
                <span>3D Reconstruction</span>
                <span className="text-[9px] px-1 py-0.5 rounded bg-teal-400/20 text-teal-300 font-bold">NEW</span>
              </button>
            </div>
          </div>

          {/* 3D Three.js WebGL Canvas */}
          <div className="flex-1 w-full rounded-2xl overflow-hidden border border-white/10 relative">
            <ThreeTwinViewer modelType={selected3DModel} />
          </div>
        </div>
      )}

      {/* 3D Reconstruction Research Phase Dialog Box as requested by supervisor */}
      {showResearchDialog && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/80 backdrop-blur-sm animate-fade-in">
          <div className="bg-[#0B1528] border border-teal-500/40 rounded-2xl p-6 max-w-sm w-full shadow-2xl space-y-4 text-center">
            <div className="w-14 h-14 mx-auto rounded-full bg-teal-500/15 border border-teal-500/30 flex items-center justify-center text-teal-400 text-2xl shadow-inner">
              🔬
            </div>
            <div className="space-y-2">
              <h3 className="text-base font-bold text-white tracking-wide">
                3D Reconstruction Output
              </h3>
              <p className="text-xs text-slate-200 leading-relaxed font-semibold bg-white/5 p-3 rounded-xl border border-white/10">
                "Under research phase and diverse 3d street data collection is in progress"
              </p>
            </div>
            <div className="bg-white/5 border border-white/10 rounded-xl p-3 text-[11px] text-slate-300 space-y-1.5 text-left">
              <div className="flex justify-between text-teal-300 font-semibold">
                <span>Model Pipeline:</span>
                <span>AnnotX DUSt3R ViT-Large</span>
              </div>
              <div className="flex justify-between">
                <span>Keyframes Dataset:</span>
                <span className="text-white font-medium">124 Poses (Bengaluru Street)</span>
              </div>
              <div className="flex justify-between">
                <span>Surface Resolution:</span>
                <span className="text-emerald-400 font-medium">Dense Photogrammetric Mesh</span>
              </div>
            </div>
            <button
              onClick={() => setShowResearchDialog(false)}
              className="w-full h-10 rounded-xl bg-urbanTeal hover:bg-teal-600 text-white font-bold text-xs transition-transform active:scale-95 shadow-md flex items-center justify-center gap-2"
            >
              <span>Acknowledge & View Output</span>
              <span>&rarr;</span>
            </button>
          </div>
        </div>
      )}
    </div>
  );
};

