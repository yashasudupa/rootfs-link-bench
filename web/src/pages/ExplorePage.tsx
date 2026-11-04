import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Map as MapIcon,
  Box as CubeIcon,
  ChevronLeft,
  MoreVertical,
  Upload,
  ArrowRight,
  MapPin,
  Check,
  CheckCircle2,
  X,
  Sparkles,
  Zap,
  Camera,
  Layers,
  UserCheck
} from 'lucide-react';
import { HomeMap } from '../components/home/HomeMap';
import {
  ThreeTwinViewer,
  ModelType,
  TwinCameraView,
  Detected3DObject,
  DETECTED_CIVIC_ASSETS,
  STITCHED_LOCATIONS,
} from '../components/explore/ThreeTwinViewer';
import { CivicIssueImageVisualizer } from '../components/explore/CivicIssueImageVisualizer';
import { useWallet } from '../context/WalletContext';
import { useLanguage } from '../context/LanguageContext';
import { getTechnicalTerm } from '../utils/technicalTranslations';
import { CivicFloatingToast } from '../components/common/CivicFloatingToast';
import { useFlagSync } from '../context/FlagSyncContext';
import { visionApi } from '../api/visionApi';
import { ImageAnalysisResult, CivicHazardPin } from '../types';

export const ExplorePage: React.FC = () => {
  const navigate = useNavigate();
  const { addPoints } = useWallet();
  const { totalFlags } = useFlagSync();
  const { language } = useLanguage();

  const [portalRole, setPortalRole] = useState<'citizen' | 'admin'>(() => {
    return (localStorage.getItem('urbansetu_portal_role') as 'citizen' | 'admin') || 'citizen';
  });

  // Active view: 'citizen' (User View with Real Images) | '3d' (Admin 3D Twin) | '2d' (2D Map)
  const [activeTab, setActiveTab] = useState<'citizen' | '3d' | '2d'>(() => {
    const role = (localStorage.getItem('urbansetu_portal_role') as 'citizen' | 'admin') || 'citizen';
    return role === 'admin' ? '3d' : 'citizen';
  });

  React.useEffect(() => {
    const handleRoleUpdate = () => {
      const currentRole = (localStorage.getItem('urbansetu_portal_role') as 'citizen' | 'admin') || 'citizen';
      setPortalRole(currentRole);
      if (currentRole === 'citizen') {
        setActiveTab('citizen');
      } else {
        setActiveTab('3d');
      }
    };
    window.addEventListener('storage', handleRoleUpdate);
    window.addEventListener('urbansetu_role_updated', handleRoleUpdate);
    return () => {
      window.removeEventListener('storage', handleRoleUpdate);
      window.removeEventListener('urbansetu_role_updated', handleRoleUpdate);
    };
  }, []);

  // Active 3D model selection
  const [selected3DModel, setSelected3DModel] = useState<ModelType>('street_scene_v3');

  // Active camera view
  const [currentCameraView, setCurrentCameraView] = useState<TwinCameraView>('ISOMETRIC');

  // Active Stitched Location for 3D Twin
  const [selectedLocationId, setSelectedLocationId] = useState<string>('bannerghatta');

  // Selected asset for inspection
  const [selectedAsset, setSelectedAsset] = useState<Detected3DObject | null>(
    STITCHED_LOCATIONS[0].assets[0]
  );

  // Traffic simulation status
  const [trafficStatus, setTrafficStatus] = useState<'FREE_FLOW' | 'MODERATE' | 'CONGESTED'>('CONGESTED');

  // Civic Digital Twin Asset Lifecycle State (synchronized with localStorage)
  const [approvalStatusMap, setApprovalStatusMap] = useState<Record<string, string>>(() => {
    const base = {
      POTHOLE: 'Requires Verification (2 Surveys)',
      DRAIN: 'Desilting Work Order Dispatched',
      MANHOLE: 'Collar Leveling Scheduled',
      PATCH_WORK: 'Contractor Rectification Assigned',
      GARBAGE_DUMP: 'Sanitary Squad Auto-Dispatched',
      TRANSFORMER: 'Verified Compliant',
    };
    try {
      const stored = JSON.parse(localStorage.getItem('urbansetu_verified_assets') || '{}');
      Object.entries(stored).forEach(([k, v]: [string, any]) => {
        if (v?.status) base[k as keyof typeof base] = v.status;
      });
    } catch {}
    return base;
  });

  // Strict role guard: citizens cannot access '3d'
  React.useEffect(() => {
    if (portalRole === 'citizen' && activeTab === '3d') {
      setActiveTab('citizen');
    }
  }, [portalRole, activeTab]);

  // Synchronize asset lifecycle whenever a survey issue is logged or asset is approved
  React.useEffect(() => {
    const handleSync = () => {
      try {
        const stored = JSON.parse(localStorage.getItem('urbansetu_verified_assets') || '{}');
        setApprovalStatusMap((prev) => {
          const next = { ...prev };
          Object.entries(stored).forEach(([k, v]: [string, any]) => {
            if (v?.status) next[k] = v.status;
          });
          return next;
        });
      } catch {}
    };
    window.addEventListener('storage', handleSync);
    window.addEventListener('urbansetu_survey_issue_logged', handleSync);
    window.addEventListener('urbansetu_asset_updated', handleSync);
    return () => {
      window.removeEventListener('storage', handleSync);
      window.removeEventListener('urbansetu_survey_issue_logged', handleSync);
      window.removeEventListener('urbansetu_asset_updated', handleSync);
    };
  }, []);

  const [showSuccessToast, setShowSuccessToast] = useState<string | null>(null);

  // UI states for 2D Map
  const [showMenu, setShowMenu] = useState(false);
  const [analyzing, setAnalyzing] = useState(false);
  const [analysisResult, setAnalysisResult] = useState<ImageAnalysisResult | null>(null);

  // Coordinates: Ward 193 Bannerghatta / Ward 112
  const currentLocation =
    STITCHED_LOCATIONS.find((l) => l.id === selectedLocationId) || STITCHED_LOCATIONS[0];

  const coords = {
    lat: currentLocation.lat,
    lng: currentLocation.lng,
  };

  const CIVIC_MAP_PINS: CivicHazardPin[] = [
    {
      id: '#PT-BG-101',
      title: 'Waterlogged Carriageway Crater',
      category: 'POTHOLES',
      lat: 12.8984,
      lng: 77.5996,
      status: 'BBMP ASSIGNED',
      timeAgo: 'Today, 09:15 AM',
      accentColor: '#EF4444',
      description: 'Deep waterlogged cavity formed under viaduct on Bannerghatta Road (Ward 193).',
    },
    {
      id: '#GD-JY-204',
      title: 'Sidewalk Solid Waste Black-Spot',
      category: 'WASTE',
      lat: 12.9299,
      lng: 77.5833,
      status: 'BBMP ASSIGNED',
      timeAgo: 'Today, 08:30 AM',
      accentColor: '#F97316',
      description: 'Debris obstructing pedestrian walkway on 4th Block, Jayanagar (Ward 168).',
    },
    {
      id: '#MH-KM-309',
      title: 'Overflowing Sewer Chamber',
      category: 'WATER',
      lat: 12.9344,
      lng: 77.6271,
      status: 'BBMP ASSIGNED',
      timeAgo: 'Yesterday, 04:10 PM',
      accentColor: '#8B5CF6',
      description: 'Inspection chamber protruding +2.5cm on 11th Main, Koramangala 4th Block (Ward 151).',
    },
    {
      id: '#PW-KM-412',
      title: 'Carriageway Bitumen Fracture',
      category: 'POTHOLES',
      lat: 12.9351,
      lng: 77.6265,
      status: 'BBMP ASSIGNED',
      timeAgo: 'Yesterday, 11:20 AM',
      accentColor: '#0D9488',
      description: 'Sub-base aggregate erosion with edge fracturing on 11th Main, Koramangala (Ward 151).',
    },
  ];

  const [selected2DPin, setSelected2DPin] = useState<CivicHazardPin>(CIVIC_MAP_PINS[0]);

  const handleApproveFix = (assetId: string) => {
    setApprovalStatusMap((prev) => ({
      ...prev,
      [assetId]: 'Approved for Immediate Remediation (BBMP Work Order Issued)',
    }));
    setShowSuccessToast(`Work order dispatched for ${selectedAsset?.name || 'defect'}`);
    setTimeout(() => {
      setShowSuccessToast(null), 4500;
    });
  };

  const handleCitizenAssetVerified = (assetId: string, updatedStatus: string) => {
    setApprovalStatusMap((prev) => ({
      ...prev,
      [assetId]: updatedStatus,
    }));
  };

  const handleSwitchTo3DFromCitizen = (locId: string) => {
    setSelectedLocationId(locId);
    const loc = STITCHED_LOCATIONS.find((l) => l.id === locId);
    if (loc && loc.assets[0]) {
      setSelectedAsset(loc.assets[0]);
    }
    setActiveTab('3d');
  };

  const handlePhotoSelect = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;

    setAnalyzing(true);
    setAnalysisResult(null);

    try {
      const result = await visionApi.analyzeUpload(file);
      setAnalysisResult(result);
      // Karma (+15) unlocked strictly after admin inspects & verifies issue closure
      setShowSuccessToast('AI classified street defects with millimeter accuracy (⏳ Karma pending admin resolution)');
      setTimeout(() => setShowSuccessToast(null), 4000);
    } catch {
      alert('AI scan failed. Please try a clearer road photo.');
    } finally {
      setAnalyzing(false);
    }
  };

  return (
    <div className="w-full max-w-full bg-urbanSurface flex flex-col pb-44 overflow-x-hidden">
      {/* 1. TOP HEADER & VIEW MODE SELECTOR */}
      <header className="sticky top-0 z-30 bg-[#0B132B] border-b border-white/10 px-3 py-2 shadow-md space-y-2">
        <div className="flex items-center justify-between gap-1.5">
          <div className="flex items-center gap-1.5 min-w-0">
            <button
              onClick={() => navigate('/')}
              className="p-1 rounded-full hover:bg-white/10 text-white transition-all cursor-pointer shrink-0"
            >
              <ChevronLeft className="w-4 h-4" />
            </button>
            <div className="min-w-0">
              <h1 className="text-xs font-bold text-white flex items-center gap-1 leading-tight truncate">
                <span>{portalRole === 'citizen' ? '🛡️' : '🏛️'}</span>
                <span className="truncate">
                  {portalRole === 'citizen' ? getTechnicalTerm('Citizen Hotspots', language) : getTechnicalTerm('Command', language)}
                </span>
              </h1>
              <p className="text-[8.5px] font-bold text-teal-400 uppercase tracking-wider truncate">
                {portalRole === 'citizen' ? getTechnicalTerm('Ward 193 • 2D Hotspots', language) : getTechnicalTerm('3D Digital Twin', language)}
              </p>
            </div>
          </div>

          {portalRole === 'admin' ? (
            <div className="flex items-center gap-1 px-2 py-0.5 rounded-full bg-rose-950/80 border border-rose-500/50 text-[8.5px] font-mono text-rose-300 shadow-sm shrink-0 animate-pulse whitespace-nowrap">
              <span>🚩</span>
              <span>{totalFlags} FLAGS</span>
            </div>
          ) : (
            <div className="flex items-center gap-1 px-2 py-0.5 rounded-full bg-black/40 border border-white/10 text-[8.5px] font-mono text-emerald-400 shrink-0 whitespace-nowrap">
              <span className="w-1.5 h-1.5 rounded-full bg-emerald-400 animate-pulse" />
              <span>{getTechnicalTerm('CITIZEN', language)}</span>
            </div>
          )}
        </div>

        {/* View Switcher: Role-Specific Tab Bar */}
        <div className="w-full bg-[#050B14] p-1 rounded-xl border border-white/10 flex items-center gap-1">
          {portalRole === 'citizen' ? (
            <>
              {/* Citizen Tab 1: Instant Civic Photo Collection */}
              <button
                onClick={() => setActiveTab('citizen')}
                className={`flex-1 py-1.5 rounded-lg text-[10px] font-bold uppercase tracking-wider flex items-center justify-center gap-1 transition-all cursor-pointer whitespace-nowrap ${
                  activeTab === 'citizen'
                    ? 'bg-urbanTeal text-white shadow-sm ring-1 ring-teal-300/40'
                    : 'text-slate-400 hover:text-white'
                }`}
              >
                <Camera className="w-3.5 h-3.5 text-teal-300 shrink-0" />
                <span>{getTechnicalTerm('Photos', language)}</span>
              </button>

              {/* Citizen Tab 2: 2D Geospatial Map */}
              <button
                onClick={() => setActiveTab('2d')}
                className={`flex-1 py-1.5 rounded-lg text-[10px] font-bold uppercase tracking-wider flex items-center justify-center gap-1 transition-all cursor-pointer whitespace-nowrap ${
                  activeTab === '2d'
                    ? 'bg-urbanTeal text-white shadow-sm ring-1 ring-teal-300/40'
                    : 'text-slate-400 hover:text-white'
                }`}
              >
                <MapIcon className="w-3.5 h-3.5 text-emerald-300 shrink-0" />
                <span>{getTechnicalTerm('2D Map', language)}</span>
              </button>
            </>
          ) : (
            <>
              {/* Admin Tab 1: Stitched 3D Digital Twin */}
              <button
                onClick={() => setActiveTab('3d')}
                className={`flex-1 py-1.5 px-1 rounded-lg text-[10px] font-bold uppercase tracking-wider flex items-center justify-center gap-1 transition-all cursor-pointer whitespace-nowrap ${
                  activeTab === '3d'
                    ? 'bg-urbanTeal text-white shadow-sm ring-1 ring-teal-300/40'
                    : 'text-slate-400 hover:text-white'
                }`}
              >
                <CubeIcon className="w-3.5 h-3.5 text-amber-300 shrink-0" />
                <span>{getTechnicalTerm('3D Twin', language)}</span>
              </button>

              {/* Admin Tab 2: Field Issues Ground Photos */}
              <button
                onClick={() => setActiveTab('citizen')}
                className={`flex-1 py-1.5 px-1 rounded-lg text-[10px] font-bold uppercase tracking-wider flex items-center justify-center gap-1 transition-all cursor-pointer whitespace-nowrap ${
                  activeTab === 'citizen'
                    ? 'bg-urbanTeal text-white shadow-sm ring-1 ring-teal-300/40'
                    : 'text-slate-400 hover:text-white'
                }`}
              >
                <Camera className="w-3.5 h-3.5 text-teal-300 shrink-0" />
                <span>{getTechnicalTerm('Photos', language)}</span>
              </button>

              {/* Admin Tab 3: 2D Map */}
              <button
                onClick={() => setActiveTab('2d')}
                className={`flex-1 py-1.5 px-1 rounded-lg text-[10px] font-bold uppercase tracking-wider flex items-center justify-center gap-1 transition-all cursor-pointer whitespace-nowrap ${
                  activeTab === '2d'
                    ? 'bg-urbanTeal text-white shadow-sm'
                    : 'text-slate-400 hover:text-white'
                }`}
              >
                <MapIcon className="w-3.5 h-3.5 shrink-0" />
                <span>{getTechnicalTerm('2D Map', language)}</span>
              </button>

              {/* Admin Tab 4: Ward Survey Studio */}
              <button
                onClick={() => navigate('/survey')}
                className="flex-1 py-1.5 px-1 rounded-lg text-[10px] font-bold uppercase tracking-wider flex items-center justify-center gap-1 transition-all cursor-pointer whitespace-nowrap bg-teal-500/20 text-teal-300 border border-teal-500/40 hover:bg-teal-500/30"
              >
                <Layers className="w-3.5 h-3.5 text-amber-300 shrink-0" />
                <span>Survey</span>
              </button>
            </>
          )}
        </div>
      </header>

      {/* ======================================================== */}
      {/* 2. TAB 1: CITIZEN VIEW (VISUALISE CIVIC ISSUES AS IMAGES)*/}
      {/* ======================================================== */}
      {activeTab === 'citizen' && (
        <div className="p-3 space-y-3 pb-24">
          {/* Civic Issue Image Visualizer with Sir's 3 Real Street Locations & Defect Photos */}
          <CivicIssueImageVisualizer
            onAssetVerified={handleCitizenAssetVerified}
            onSwitchTo3DTwin={portalRole === 'admin' ? handleSwitchTo3DFromCitizen : undefined}
          />
        </div>
      )}

      {/* ======================================================== */}
      {/* 3. TAB 2: ADMIN 3D DIGITAL TWIN (STITCHED & COLOR TUNED) */}
      {/* ======================================================== */}
      {activeTab === '3d' && (
        <div className="p-3 space-y-3 flex-1 pb-10">
          {/* Admin Header with Georeferenced Coordinates */}
          <div className="bg-white rounded-xl shadow-sm border border-slate-200 p-2.5 space-y-1">
            <div className="flex items-center justify-between gap-1">
              <span className="text-[10px] font-bold text-[#0D9488] uppercase tracking-wider flex items-center gap-1 truncate">
                <span>🏛️</span>
                <span>Admin View • Stitched 3D Twin</span>
              </span>
              <span className="text-[9px] font-mono font-bold text-slate-700 bg-slate-100 px-1.5 py-0.5 rounded shrink-0">
                {currentLocation.coords.split(',')[0]}
              </span>
            </div>
            <h2 className="text-xs font-extrabold text-[#0F172A] leading-tight">
              {currentLocation.name}
            </h2>
            <p className="text-[10.5px] text-[#475569] leading-snug line-clamp-2">
              {currentLocation.corridor}. 3D mesh is georeferenced and customizable as per real ground photos.
            </p>
          </div>

          {/* Camera View Selector */}
          <div className="bg-white rounded-xl p-2 border border-slate-200 shadow-sm flex items-center gap-1.5">
            <span className="text-[11px] font-bold text-slate-700 shrink-0">View:</span>
            <div className="grid grid-cols-3 gap-1 flex-1">
              <button
                onClick={() => setCurrentCameraView('TOP_DOWN')}
                className={`py-1 rounded-md text-[9.5px] font-bold flex items-center justify-center gap-1 transition-all cursor-pointer ${
                  currentCameraView === 'TOP_DOWN'
                    ? 'bg-[#0D9488] text-white shadow-xs'
                    : 'bg-slate-100 text-slate-700 border border-slate-200 hover:bg-slate-200'
                }`}
              >
                <span>🗺️</span>
                <span>Top-Down</span>
              </button>
              <button
                onClick={() => setCurrentCameraView('ISOMETRIC')}
                className={`py-1 rounded-md text-[9.5px] font-bold flex items-center justify-center gap-1 transition-all cursor-pointer ${
                  currentCameraView === 'ISOMETRIC'
                    ? 'bg-[#0D9488] text-white shadow-xs'
                    : 'bg-slate-100 text-slate-700 border border-slate-200 hover:bg-slate-200'
                }`}
              >
                <span>🏗️</span>
                <span>Isometric</span>
              </button>
              <button
                onClick={() => setCurrentCameraView('STREET')}
                className={`py-1 rounded-md text-[9.5px] font-bold flex items-center justify-center gap-1 transition-all cursor-pointer ${
                  currentCameraView === 'STREET'
                    ? 'bg-[#0D9488] text-white shadow-xs'
                    : 'bg-slate-100 text-slate-700 border border-slate-200 hover:bg-slate-200'
                }`}
              >
                <span>🚶</span>
                <span>Street</span>
              </button>
            </div>
          </div>

          {/* B. 3D DIGITAL TWIN VIEWPORT (Customizable Colors & Stitched Locations) */}
          <ThreeTwinViewer
            modelType={selected3DModel}
            cameraView={currentCameraView}
            selectedAsset={selectedAsset}
            onSelectAsset={setSelectedAsset}
            trafficStatus={trafficStatus}
            locationId={selectedLocationId}
            onLocationChange={(locId) => setSelectedLocationId(locId)}
          />

          {/* Standard Non-Intrusive Floating Toast */}
          {showSuccessToast && (
            <CivicFloatingToast
              message={showSuccessToast}
              variant="success"
              onClose={() => setShowSuccessToast(null)}
            />
          )}

          {/* C. LOCALIZED CIVIC ASSETS IN STITCHED LOCATION */}
          <div className="space-y-1.5">
            <h3 className="text-sm font-bold text-[#1E293B]">
              Civic Assets at {currentLocation.name.split(',')[0]}
            </h3>
            <p className="text-[11px] text-[#64748B]">
              Select any asset pin to inspect millimeter-level geometry & verification timeline
            </p>

            <div className="flex items-center gap-2 overflow-x-auto scrollbar-none pt-1">
              {currentLocation.assets.map((asset) => {
                const isSelected = selectedAsset?.id === asset.id;
                return (
                  <button
                    key={asset.id}
                    onClick={() => setSelectedAsset(isSelected ? null : asset)}
                    className={`p-2.5 rounded-xl text-left border transition-all cursor-pointer min-w-[190px] shadow-sm ${
                      isSelected
                        ? 'bg-white border-[#0D9488] ring-2 ring-[#0D9488]/30'
                        : 'bg-white border-slate-200 hover:border-slate-300'
                    }`}
                  >
                    <div className="flex items-center gap-2">
                      <span className="text-base">{asset.icon}</span>
                      <div className="truncate">
                        <div className="text-xs font-bold text-[#0F172A] truncate">
                          {asset.name}
                        </div>
                        <div className="text-[10px] text-teal-700 font-semibold truncate">
                          {asset.dimensions}
                        </div>
                      </div>
                    </div>
                  </button>
                );
              })}
            </div>
          </div>

          {/* D. MUNICIPAL CIVIC AUDIT CARD */}
          {selectedAsset && (
            <div className="bg-white rounded-xl shadow-md border border-slate-200/90 p-4 space-y-3 animate-slide-up">
              <div className="px-2.5 py-1 rounded-md bg-teal-50 border border-teal-200/60 flex items-center justify-between text-[10px]">
                <span className="font-extrabold text-[#0D9488] uppercase tracking-wider">
                  MUNICIPAL VERIFICATION PIPELINE
                </span>
                <span className="font-mono font-bold text-slate-800">
                  Code: {selectedAsset.code}
                </span>
              </div>

              <div className="flex items-center justify-between">
                <div className="flex items-center gap-2">
                  <span className="text-lg">{selectedAsset.icon}</span>
                  <div>
                    <h4 className="text-xs font-bold text-[#0F172A] leading-tight">
                      {selectedAsset.name}
                    </h4>
                    <span className="text-[10px] text-slate-500">
                      {selectedAsset.location}
                    </span>
                  </div>
                </div>

                <span
                  className={`text-[9.5px] font-bold px-2.5 py-1 rounded-full uppercase tracking-wider ${
                    approvalStatusMap[selectedAsset.id]?.includes('Citizen Verified') ||
                    approvalStatusMap[selectedAsset.id]?.includes('Verified')
                      ? 'bg-emerald-100 text-emerald-800'
                      : 'bg-amber-100 text-amber-800'
                  }`}
                >
                  {approvalStatusMap[selectedAsset.id] || selectedAsset.defectStatus}
                </span>
              </div>

              {/* Millimeter Specifications Grid */}
              <div className="grid grid-cols-2 gap-2 text-xs">
                {Object.entries(selectedAsset.stats).slice(0, 4).map(([k, v]) => (
                  <div key={k} className="p-2 rounded-lg bg-slate-50 border border-slate-100">
                    <span className="text-[10px] text-slate-500 uppercase font-semibold block">
                      {k}
                    </span>
                    <span className="font-bold text-slate-800 text-[11px] block truncate">
                      {v}
                    </span>
                  </div>
                ))}
              </div>

              {/* Action Buttons */}
              <div className="pt-2 flex items-center gap-2 border-t border-slate-100">
                <button
                  onClick={() => handleApproveFix(selectedAsset.id)}
                  className="flex-1 h-9 rounded-lg bg-urbanTeal hover:bg-teal-700 text-white font-bold text-xs flex items-center justify-center gap-1.5 shadow-sm transition-all cursor-pointer active:scale-98"
                >
                  <Check className="w-3.5 h-3.5" />
                  <span>Issue Municipal Remediation Order</span>
                </button>
              </div>
            </div>
          )}
        </div>
      )}

      {/* ======================================================== */}
      {/* 4. TAB 3: 2D CIVIC GEOSPATIAL MAP                        */}
      {/* ======================================================== */}
      {activeTab === '2d' && (
        <div className="p-3 space-y-3 pb-24">
          {/* Quick Corridor Selection Pills */}
          <div className="flex items-center gap-1.5 overflow-x-auto scrollbar-none pb-0.5">
            {CIVIC_MAP_PINS.map((pin) => {
              const isSelected = selected2DPin.id === pin.id;
              return (
                <button
                  key={pin.id}
                  onClick={() => setSelected2DPin(pin)}
                  className={`px-2.5 py-1 rounded-full text-[10px] font-bold transition-all whitespace-nowrap cursor-pointer border flex items-center gap-1.5 shrink-0 ${
                    isSelected
                      ? 'bg-urbanTeal text-white border-teal-300/40 shadow-xs ring-1 ring-teal-400/40'
                      : 'bg-[#0B1528] text-slate-300 hover:text-white border-white/10'
                  }`}
                >
                  <span className="w-1.5 h-1.5 rounded-full" style={{ backgroundColor: pin.accentColor }} />
                  <span>{pin.title.split(' ')[0]}</span>
                  <span className="font-mono text-[9px] opacity-75">{pin.id}</span>
                </button>
              );
            })}
          </div>

          {/* Interactive Leaflet Map Box */}
          <div className="relative w-full h-[360px] rounded-2xl overflow-hidden border border-white/15 shadow-2xl bg-slate-900">
            <HomeMap
              userLocation={{ lat: selected2DPin.lat, lng: selected2DPin.lng }}
              pins={CIVIC_MAP_PINS}
              selectedPin={selected2DPin}
              onSelectPin={(pin) => {
                if (pin) setSelected2DPin(pin);
              }}
              mapType="roadmap"
              zoom={15}
            />

            {/* Map Type Overlay Pill */}
            <div className="absolute top-2.5 left-2.5 z-10 bg-black/75 backdrop-blur-md px-2 py-0.5 rounded-md text-[9.5px] font-mono text-white flex items-center gap-1.5 border border-white/10">
              <span className="w-1.5 h-1.5 rounded-full bg-emerald-400 animate-pulse" />
              <span>LIVE CIVIC GIS • 4 VERIFIED DEFECTS</span>
            </div>
          </div>

          {/* Selected Defect Information Card */}
          <div className="bg-[#0B1528] rounded-2xl p-3.5 border border-white/15 shadow-xl space-y-2.5 text-white">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2">
                <span
                  className="w-2.5 h-2.5 rounded-full animate-ping"
                  style={{ backgroundColor: selected2DPin.accentColor }}
                />
                <span className="text-xs font-bold text-white font-mono">
                  DEFECT {selected2DPin.id}
                </span>
              </div>
              <span
                className="px-2 py-0.5 rounded-full text-[9.5px] font-bold uppercase tracking-wider text-white"
                style={{ backgroundColor: selected2DPin.accentColor }}
              >
                {selected2DPin.category}
              </span>
            </div>

            <div>
              <h3 className="text-xs font-bold text-white leading-tight">
                {selected2DPin.title}
              </h3>
              <p className="text-[11px] text-slate-300 mt-1 leading-relaxed">
                {selected2DPin.description}
              </p>
            </div>

            <div className="grid grid-cols-2 gap-2 pt-1">
              <button
                onClick={() => {
                  const locationMap: Record<string, string> = {
                    '#PT-BG-101': 'bannerghatta',
                    '#GD-JY-204': 'jayanagar',
                    '#MH-KM-309': 'koramangala',
                    '#PW-KM-412': 'koramangala',
                  };
                  const locId = locationMap[selected2DPin.id] || 'bannerghatta';
                  handleSwitchTo3DFromCitizen(locId);
                }}
                className="h-10 rounded-xl bg-urbanTeal hover:bg-teal-600 text-white font-bold text-xs flex items-center justify-center gap-1.5 shadow-md transition-all active:scale-98 cursor-pointer"
              >
                <CubeIcon className="w-3.5 h-3.5" />
                <span>Inspect in 3D Twin</span>
              </button>

              <button
                onClick={() => setActiveTab('citizen')}
                className="h-10 rounded-xl bg-[#15233D] hover:bg-slate-700 text-teal-300 border border-teal-500/30 font-bold text-xs flex items-center justify-center gap-1.5 shadow-sm transition-all active:scale-98 cursor-pointer"
              >
                <Camera className="w-3.5 h-3.5" />
                <span>Ground Photos</span>
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
