import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Bell,
  User,
  Crosshair,
  Camera,
  Mic,
  Send,
  X,
  ArrowRight,
  Sparkles,
  Flame,
  Award,
  Store,
  Compass,
  FileSignature,
  HeartHandshake,
  CheckCircle,
  AlertTriangle,
  ChevronRight,
  Building2
} from 'lucide-react';
import { HomeMap } from '../components/home/HomeMap';
import { CivicFloatingToast } from '../components/common/CivicFloatingToast';
import { useLanguage } from '../context/LanguageContext';
import { useUserProfile } from '../context/UserProfileContext';
import { useGrievances } from '../context/GrievanceContext';
import { useFlagSync } from '../context/FlagSyncContext';
import { useGeolocation, BENGALURU_DEFAULT } from '../hooks/useGeolocation';
import { useSpeech } from '../hooks/useSpeech';
import { CivicHazardPin, CivicIndexZone, LanguageCode } from '../types';
import { getCumulativeCivicZones } from '../services/civicIndexService';

const INITIAL_PINS: CivicHazardPin[] = [
  {
    id: '#BBMP-8842',
    title: 'Deep Pothole on 100ft Road',
    category: 'POTHOLES',
    lat: 12.9792,
    lng: 77.6415,
    status: 'BBMP ASSIGNED',
    timeAgo: '15m ago',
    accentColor: '#EF4444',
    description: 'Severe road defect causing traffic slowdown and two-wheeler hazard.',
  },
  {
    id: '#BBMP-8839',
    title: 'Streetlight Failure near 12th Main',
    category: 'LIGHTING',
    lat: 12.9765,
    lng: 77.6438,
    status: 'UNDER REPAIR',
    timeAgo: '40m ago',
    accentColor: '#F59E0B',
    description: 'Blacked out section of street affecting pedestrian safety.',
  },
  {
    id: '#BBMP-8821',
    title: 'BWSSB Water Main Leakage',
    category: 'WATER',
    lat: 12.9805,
    lng: 77.6450,
    status: 'INSPECTING',
    timeAgo: '2h ago',
    accentColor: '#2563EB',
    description: 'Clean water line rupture creating minor flooding.',
  },
  {
    id: '#BBMP-8810',
    title: 'Garbage Blackspot Cleared',
    category: 'WASTE',
    lat: 12.9730,
    lng: 77.6390,
    status: 'RESOLVED',
    timeAgo: '4h ago',
    accentColor: '#10B981',
    description: 'Sanitation team collected and sanitized the waste area.',
  },
];

export const HomePage: React.FC = () => {
  const navigate = useNavigate();
  const { language, setLanguage } = useLanguage();
  const { profile } = useUserProfile();
  const { getLatestGrievance } = useGrievances();
  const { totalFlags } = useFlagSync();
  const { getExactLocation, loading: isLocating, error: locError } = useGeolocation();
  const { isListening, startListening } = useSpeech(language);

  const [portalRole, setPortalRole] = useState<'citizen' | 'admin'>(() => {
    return (localStorage.getItem('urbansetu_portal_role') as 'citizen' | 'admin') || 'citizen';
  });

  useEffect(() => {
    const handleRole = () => {
      setPortalRole((localStorage.getItem('urbansetu_portal_role') as 'citizen' | 'admin') || 'citizen');
    };
    window.addEventListener('storage', handleRole);
    window.addEventListener('urbansetu_role_updated', handleRole);
    return () => {
      window.removeEventListener('storage', handleRole);
      window.removeEventListener('urbansetu_role_updated', handleRole);
    };
  }, []);

  const [selectedFilter, setSelectedFilter] = useState<string>('ALL');
  const [selectedPin, setSelectedPin] = useState<CivicHazardPin | null>(null);
  const [mapViewMode, setMapViewMode] = useState<'pins' | 'civic_index'>('pins');
  const [selectedZone, setSelectedZone] = useState<CivicIndexZone | null>(null);
  const [zones, setZones] = useState<CivicIndexZone[]>([]);
  const [showNotifications, setShowNotifications] = useState(false);
  const [showServices, setShowServices] = useState(false);
  const [messengerText, setMessengerText] = useState('');
  const [userLocation, setUserLocation] = useState<{ lat: number; lng: number }>({
    lat: BENGALURU_DEFAULT.lat,
    lng: BENGALURU_DEFAULT.lng,
  });
  const [toastMsg, setToastMsg] = useState<string | null>(null);
  const [surveyPins, setSurveyPins] = useState<CivicHazardPin[]>([]);

  // Sync Cumulative Civic Sense Index Zones with survey tickets and active pins
  useEffect(() => {
    const updateZones = () => {
      try {
        const surveyIssues = JSON.parse(localStorage.getItem('urbansetu_survey_issues') || '[]');
        setZones(getCumulativeCivicZones(INITIAL_PINS, surveyIssues));
        const dynamicPins: CivicHazardPin[] = surveyIssues
          .filter((iss: any) => iss.lat && iss.lng)
          .map((iss: any) => {
            const cat = iss.category ? iss.category.toUpperCase() : 'POTHOLES';
            const validCat: 'POTHOLES' | 'LIGHTING' | 'WATER' | 'WASTE' =
              cat.includes('POTHOLE') || cat.includes('ROAD') ? 'POTHOLES' :
              cat.includes('LIGHT') ? 'LIGHTING' :
              cat.includes('WATER') || cat.includes('DRAIN') || cat.includes('SEWER') ? 'WATER' : 'WASTE';
            return {
              id: iss.id.startsWith('#') ? iss.id : `#${iss.id}`,
              title: iss.title || 'Civic Defect',
              category: validCat,
              lat: Number(iss.lat),
              lng: Number(iss.lng),
              status: iss.status || 'BBMP ASSIGNED',
              timeAgo: iss.timestamp || 'Survey Detected',
              accentColor: iss.accentColor || (validCat === 'POTHOLES' ? '#EF4444' : validCat === 'WATER' ? '#2563EB' : '#10B981'),
              description: iss.description || 'Defect georeferenced by AnnotX AI camera survey.',
              photoUrl: iss.imageSrc || iss.photoUrl,
              isSurveyDetected: true,
            };
          });
        setSurveyPins(dynamicPins);
      } catch {
        setZones(getCumulativeCivicZones(INITIAL_PINS, []));
        setSurveyPins([]);
      }
    };
    updateZones();
    window.addEventListener('urbansetu_survey_issue_logged', updateZones);
    window.addEventListener('urbansetu_survey_georeferenced', updateZones);
    window.addEventListener('storage', updateZones);
    return () => {
      window.removeEventListener('urbansetu_survey_issue_logged', updateZones);
      window.removeEventListener('urbansetu_survey_georeferenced', updateZones);
      window.removeEventListener('storage', updateZones);
    };
  }, []);

  useEffect(() => {
    getExactLocation().then((pos) => {
      if (pos) {
        setUserLocation(pos);
      }
    });
  }, []);

  const latestGrievance = getLatestGrievance();

  const showToast = (msg: string) => {
    setToastMsg(msg);
    setTimeout(() => setToastMsg(null), 3000);
  };

  const handleRecenterGPS = async () => {
    showToast('Acquiring live GPS fix...');
    const pos = await getExactLocation(true);
    if (pos) {
      setUserLocation(pos);
      showToast('Centered to your exact GPS location!');
    } else if (locError) {
      showToast(locError);
    }
  };

  const handleVoiceInput = () => {
    startListening((text) => {
      setMessengerText(text);
      showToast(`Heard: "${text}"`);
    });
  };

  const handleSendMessage = () => {
    const text = messengerText.trim();
    navigate('/chat', { state: text ? { initialPrompt: text } : undefined });
  };

  const allCombinedPins: CivicHazardPin[] = React.useMemo(() => {
    const map = new Map<string, CivicHazardPin>();
    INITIAL_PINS.forEach((p) => map.set(p.id, p));
    surveyPins.forEach((p) => map.set(p.id, p));
    return Array.from(map.values());
  }, [surveyPins]);

  const filteredPins =
    selectedFilter === 'ALL'
      ? allCombinedPins
      : allCombinedPins.filter((p) => p.category === selectedFilter);

  return (
    <div className="relative w-full h-full flex flex-col overflow-hidden bg-urbanSurface select-none">
      {/* Standard Non-Intrusive Floating Toast */}
      {toastMsg && (
        <CivicFloatingToast
          message={toastMsg}
          variant="info"
          duration={3000}
          onClose={() => setToastMsg(null)}
        />
      )}

      {/* ==================================================== */}
      {/* 1. MAIN INTERACTIVE CIVIC MAP (FILLS BACKGROUND 100%) */}
      {/* ==================================================== */}
      <div className="absolute inset-0 z-0 w-full h-full">
        <HomeMap
          userLocation={userLocation}
          pins={filteredPins}
          selectedPin={selectedPin}
          onSelectPin={setSelectedPin}
          viewMode={mapViewMode}
          zones={zones}
          selectedZone={selectedZone}
          onSelectZone={setSelectedZone}
        />
      </div>

      {/* ==================================================== */}
      {/* 2. TOP FLOATING APP BAR (Brand + Twin Icons + Filters) */}
      {/* ==================================================== */}
      <header className="absolute top-0 left-0 right-0 z-20 bg-white/95 backdrop-blur-md border-b border-urbanBorder px-3.5 pt-3 pb-2 shadow-sm flex flex-col gap-2">
        <div className="flex items-center justify-between">
          {/* Logo + Brand Name + Ward Tag */}
          <div
            onClick={() => navigate('/profile')}
            className="flex items-center gap-2 cursor-pointer select-none"
          >
            <div className="w-8 h-8 rounded-lg bg-white border border-urbanBorder shadow-xs flex items-center justify-center p-0.5">
              <img src="/urbansetu_logo.png" alt="UrbanSetu Logo" className="w-full h-full object-contain" />
            </div>
            <div>
              <div className="text-sm font-bold font-serif text-urbanNavy leading-tight flex items-center gap-1.5">
                <span>{portalRole === 'admin' ? 'BBMP Command' : 'UrbanSetu'}</span>
                <span className={`px-1.5 py-0.2 rounded text-[7.5px] font-mono font-black uppercase tracking-wider ${
                  portalRole === 'admin' ? 'bg-amber-100 text-amber-900 border border-amber-300' : 'bg-teal-100 text-teal-900 border border-teal-300'
                }`}>
                  {portalRole === 'admin' ? 'ADMIN' : 'CITIZEN'}
                </span>
              </div>
              <div className="flex items-center gap-1 text-[8.5px] font-bold text-urbanTealDark uppercase tracking-wider">
                <span className="w-1.5 h-1.5 rounded-full bg-urbanTeal animate-pulse shrink-0" />
                <span>
                  {portalRole === 'admin'
                    ? `WARD 112 • EXEC DESK • ${totalFlags} FLAGS`
                    : 'WARD 112 • CITIZEN PORTAL • LIVE'}
                </span>
              </div>
            </div>
          </div>

          {/* Quick Header Actions: Vernacular + Bell + Profile */}
          <div className="flex items-center gap-1.5 shrink-0">

            {/* Instant 1-Tap Multi-Language Switcher (EN / ಕನ್ನಡ / हिन्दी / தமிழ் / తెలుగు / മലയാളം) */}
            <button
              onClick={() => {
                const order: LanguageCode[] = ['en', 'kn', 'hi', 'ta', 'te', 'ml'];
                const nextIdx = (order.indexOf(language) + 1) % order.length;
                const nextLang = order[nextIdx];
                setLanguage(nextLang);
                const toastLabels: Record<LanguageCode, string> = {
                  en: 'Language: English',
                  kn: 'ಭಾಷೆ: ಕನ್ನಡಕ್ಕೆ ಬದಲಾಯಿಸಲಾಗಿದೆ',
                  hi: 'भाषा: हिन्दी चुनी गई',
                  ta: 'மொழி: தமிழ் தேர்ந்தெடுக்கப்பட்டது',
                  te: 'భాష: తెలుగు ఎంపిక చేయబడింది',
                  ml: 'ഭാഷ: മലയാളം തിരഞ്ഞെടുത്തു'
                };
                showToast(toastLabels[nextLang]);
              }}
              className="px-2 py-0.5 rounded-full bg-emerald-50 border border-emerald-300 text-[9.5px] font-bold text-emerald-800 hover:bg-emerald-100 flex items-center gap-1 shadow-xs transition-all active:scale-95 cursor-pointer"
              title="Tap to cycle languages (English, Kannada, Hindi, Tamil, Telugu, Malayalam)"
            >
              <span className="text-[10px]">🌐</span>
              <span>
                {language === 'kn'
                  ? 'ಕನ್ನಡ'
                  : language === 'hi'
                  ? 'हिन्दी'
                  : language === 'ta'
                  ? 'தமிழ்'
                  : language === 'te'
                  ? 'తెలుగు'
                  : language === 'ml'
                  ? 'മലയാളം'
                  : 'EN'}
              </span>
            </button>

            {/* Notification Bell */}
            <div className="relative">
              <button
                onClick={() => setShowNotifications(true)}
                className="w-8 h-8 rounded-full bg-urbanSurface border border-urbanBorder flex items-center justify-center text-urbanNavy hover:bg-slate-100 transition-colors shadow-sm"
                title="Notifications"
              >
                <Bell className="w-3.5 h-3.5 text-urbanNavy" />
              </button>
              <span className="absolute top-0 right-0 w-2 h-2 rounded-full bg-red-500 border border-white" />
            </div>

            {/* Profile Avatar */}
            <div className="relative">
              <button
                onClick={() => navigate('/profile')}
                className="w-8 h-8 rounded-full bg-urbanSurface border border-urbanBorder flex items-center justify-center text-urbanNavy hover:bg-slate-100 transition-colors shadow-sm"
                title="Profile & Preferences"
              >
                <User className="w-3.5 h-3.5 text-urbanNavy" />
              </button>
            </div>
          </div>
        </div>

        {/* Map View Mode Switcher: Pins vs Cumulative Civic Sense Index */}
        <div className="flex items-center justify-between pt-1 border-t border-slate-100">
          <div className="flex items-center bg-slate-100 p-0.5 rounded-lg border border-slate-200">
            <button
              type="button"
              onClick={() => {
                setMapViewMode('pins');
                setSelectedZone(null);
              }}
              className={`px-2.5 py-1 rounded-md text-[10px] font-bold transition-all flex items-center gap-1 cursor-pointer ${
                mapViewMode === 'pins'
                  ? 'bg-white text-urbanNavy shadow-xs'
                  : 'text-slate-500 hover:text-urbanNavy'
              }`}
            >
              <span>📍</span>
              <span>Hazard Pins</span>
            </button>
            <button
              type="button"
              onClick={() => {
                setMapViewMode('civic_index');
                setSelectedPin(null);
                if (zones.length > 0 && !selectedZone) {
                  setSelectedZone(zones[0]);
                }
              }}
              className={`px-2.5 py-1 rounded-md text-[10px] font-bold transition-all flex items-center gap-1 cursor-pointer ${
                mapViewMode === 'civic_index'
                  ? 'bg-emerald-600 text-white shadow-xs'
                  : 'text-slate-500 hover:text-urbanNavy'
              }`}
            >
              <span>🌡️</span>
              <span>Civic Sense Index</span>
              <span className="w-1.5 h-1.5 rounded-full bg-emerald-400 animate-pulse ml-0.5" />
            </button>
          </div>

          {mapViewMode === 'civic_index' ? (
            <div className="flex items-center gap-1.5 text-[9.5px] font-bold text-slate-600">
              <span className="text-slate-400">Ward Avg:</span>
              <span className="px-1.5 py-0.5 rounded bg-emerald-50 text-emerald-800 border border-emerald-300 font-mono">
                {Math.round(zones.reduce((acc, z) => acc + z.score, 0) / (zones.length || 1))}/100
              </span>
            </div>
          ) : (
            <div className="text-[9.5px] font-medium text-slate-400">
              {filteredPins.length} active alerts
            </div>
          )}
        </div>

        {/* Horizontal Category Filters Row */}
        <div className="flex items-center gap-1.5 overflow-x-auto pb-0.5 scrollbar-none select-none">
          {[
            { id: 'ALL', label: `All Issues (${INITIAL_PINS.length})` },
            { id: 'POTHOLES', label: '🕳️ Potholes' },
            { id: 'LIGHTING', label: '💡 Streetlights' },
            { id: 'WATER', label: '💧 Water' },
            { id: 'WASTE', label: '🗑️ Garbage' },
          ].map((cat) => (
            <button
              key={cat.id}
              onClick={() => setSelectedFilter(cat.id)}
              className={`px-3 py-1 rounded-full text-[9.5px] font-bold uppercase tracking-wider transition-all whitespace-nowrap ${
                selectedFilter === cat.id
                  ? 'bg-urbanNavy text-white shadow-sm'
                  : 'bg-urbanSurface text-urbanTextSecondary hover:text-urbanNavy border border-urbanBorder'
              }`}
            >
              {cat.label}
            </button>
          ))}
        </div>
      </header>

      {/* ==================================================== */}
      {/* 3. FLOATING RECENTER GPS BUTTON                      */}
      {/* ==================================================== */}
      <div className="absolute right-3 bottom-[210px] z-20">
        <button
          onClick={handleRecenterGPS}
          disabled={isLocating}
          className="w-9 h-9 rounded-full bg-white text-urbanNavy border border-urbanBorder shadow-md hover:bg-slate-50 flex items-center justify-center transition-all active:scale-95 disabled:opacity-50 cursor-pointer"
          title="My GPS Location"
        >
          <Crosshair className={`w-4 h-4 text-urbanTealDark ${isLocating ? 'animate-spin' : ''}`} />
        </button>
      </div>

      {/* ==================================================== */}
      {/* 4. UNIFIED RESPONSIVE BOTTOM DOCK (ZERO OVERFLOW)    */}
      {/* ==================================================== */}
      <div className="absolute bottom-[84px] left-2.5 right-2.5 z-30 flex flex-col gap-1.5 pointer-events-auto">
        {/* Civic Sense Heatmap Legend Bar (Visible in civic_index mode) */}
        {mapViewMode === 'civic_index' && (
          <div className="bg-white/95 backdrop-blur-md px-3 py-1.5 rounded-xl border border-urbanBorder shadow-md flex items-center justify-between text-[9.5px] animate-fadeIn select-none">
            <span className="font-bold text-slate-700">Civic Index:</span>
            <div className="flex items-center gap-1.5 font-medium">
              <span className="flex items-center gap-0.5 text-red-600 font-bold"><span className="w-2 h-2 rounded-full bg-red-500 inline-block"/> Critical (&lt;40)</span>
              <span>•</span>
              <span className="flex items-center gap-0.5 text-orange-600 font-bold"><span className="w-2 h-2 rounded-full bg-orange-500 inline-block"/> High Concern</span>
              <span>•</span>
              <span className="flex items-center gap-0.5 text-amber-600 font-bold"><span className="w-2 h-2 rounded-full bg-amber-500 inline-block"/> Moderate</span>
              <span>•</span>
              <span className="flex items-center gap-0.5 text-emerald-600 font-bold"><span className="w-2 h-2 rounded-full bg-emerald-500 inline-block"/> Exemplary (&gt;80)</span>
            </div>
          </div>
        )}

        {/* Selected Zone Information Card (Popup in Civic Index Mode) */}
        {selectedZone && mapViewMode === 'civic_index' && (
          <div className="animate-slide-up select-none">
            <div className="bg-white rounded-2xl border border-urbanBorder shadow-2xl p-3 space-y-2">
              {/* Header */}
              <div className="flex items-center justify-between pb-1.5 border-b border-slate-100">
                <div className="flex items-center gap-2">
                  <div
                    className="w-8 h-8 rounded-xl flex items-center justify-center font-bold text-white shadow-xs text-xs font-mono"
                    style={{ backgroundColor: selectedZone.color }}
                  >
                    {selectedZone.score}
                  </div>
                  <div>
                    <div className="flex items-center gap-1.5">
                      <h4 className="text-xs font-bold text-urbanNavy">{selectedZone.name}</h4>
                      <span
                        className="px-1.5 py-0.2 rounded text-[8px] font-bold uppercase tracking-wider"
                        style={{
                          backgroundColor: `${selectedZone.color}20`,
                          color: selectedZone.color,
                          border: `1px solid ${selectedZone.color}40`,
                        }}
                      >
                        {selectedZone.rating}
                      </span>
                    </div>
                    <p className="text-[10px] text-slate-400 font-medium">{selectedZone.wardNumber}</p>
                  </div>
                </div>
                <button
                  type="button"
                  onClick={() => setSelectedZone(null)}
                  className="w-5 h-5 rounded-full hover:bg-slate-100 flex items-center justify-center text-slate-400 hover:text-slate-700 cursor-pointer"
                >
                  <X className="w-3 h-3" />
                </button>
              </div>

              {/* Issues Breakdown Chips */}
              <div className="grid grid-cols-4 gap-1.5 text-center">
                <div className="p-1.5 rounded-lg bg-slate-50 border border-slate-200/60">
                  <div className="text-[9px] text-slate-400 font-medium">🕳️ Potholes</div>
                  <div className="text-xs font-bold text-slate-800">{selectedZone.breakdown.potholes}</div>
                </div>
                <div className="p-1.5 rounded-lg bg-slate-50 border border-slate-200/60">
                  <div className="text-[9px] text-slate-400 font-medium">🗑️ Waste</div>
                  <div className="text-xs font-bold text-slate-800">{selectedZone.breakdown.garbage}</div>
                </div>
                <div className="p-1.5 rounded-lg bg-slate-50 border border-slate-200/60">
                  <div className="text-[9px] text-slate-400 font-medium">💧 Drainage</div>
                  <div className="text-xs font-bold text-slate-800">{selectedZone.breakdown.drainage}</div>
                </div>
                <div className="p-1.5 rounded-lg bg-slate-50 border border-slate-200/60">
                  <div className="text-[9px] text-slate-400 font-medium">💡 Lights</div>
                  <div className="text-xs font-bold text-slate-800">{selectedZone.breakdown.lighting}</div>
                </div>
              </div>

              {/* Trend & Recommendation */}
              <div className="p-2 rounded-xl bg-urbanSurface border border-urbanBorder space-y-1 text-[10.5px]">
                <div className="flex items-start gap-1">
                  <span className="font-bold text-slate-600 shrink-0">Trend:</span>
                  <span className="text-slate-700">{selectedZone.trend}</span>
                </div>
                <div className="flex items-start gap-1">
                  <span className="font-bold text-teal-700 shrink-0">Action:</span>
                  <span className="text-slate-800">{selectedZone.recommendation}</span>
                </div>
              </div>

              {/* Action Bar */}
              <div className="flex items-center justify-between pt-1">
                <span className="text-[9.5px] text-slate-500 font-medium">
                  {selectedZone.issueCount} total incidents contributing to index
                </span>
                <button
                  type="button"
                  onClick={() => navigate('/explore')}
                  className="px-3 py-1 rounded-full bg-urbanNavy hover:bg-urbanNavySurface text-white text-[10px] font-bold flex items-center gap-1 shadow-xs cursor-pointer"
                >
                  <span>Correlate in 3D Twin</span>
                  <ArrowRight className="w-3 h-3" />
                </button>
              </div>
            </div>
          </div>
        )}

        {/* Selected Pin Information Card (Popup) */}
        {selectedPin && (
          <div className="animate-slide-up">
            <div className="bg-white rounded-2xl border border-urbanBorder shadow-2xl p-2.5">
              <div className="flex items-center justify-between pb-1 border-b border-slate-100">
                <div className="flex items-center gap-1.5">
                  <span
                    className="w-2.5 h-2.5 rounded-full"
                    style={{ backgroundColor: selectedPin.accentColor }}
                  />
                  <span className="text-xs font-bold font-mono" style={{ color: selectedPin.accentColor }}>
                    {selectedPin.id}
                  </span>
                  <span className="text-[10px] text-urbanTextMuted">{selectedPin.timeAgo}</span>
                </div>
                <button
                  onClick={() => setSelectedPin(null)}
                  className="w-5 h-5 rounded-full hover:bg-slate-100 flex items-center justify-center text-slate-400 hover:text-slate-700 cursor-pointer"
                >
                  <X className="w-3 h-3" />
                </button>
              </div>

              <h4 className="mt-1 text-xs font-bold text-urbanNavy">{selectedPin.title}</h4>
              <p className="text-[10.5px] text-urbanTextSecondary mt-0.5 line-clamp-1">{selectedPin.description}</p>

              <div className="mt-1.5 flex items-center justify-between pt-1">
                <span
                  className="px-2 py-0.5 rounded text-[8px] font-bold uppercase tracking-wider"
                  style={{
                    backgroundColor: `${selectedPin.accentColor}18`,
                    color: selectedPin.accentColor,
                  }}
                >
                  {selectedPin.status}
                </span>

                <button
                  onClick={() => navigate('/explore')}
                  className="px-2.5 py-1 rounded-full bg-urbanNavy hover:bg-urbanNavySurface text-white text-[10px] font-semibold flex items-center gap-1 transition-colors shadow-sm cursor-pointer"
                >
                  <span>{portalRole === 'admin' ? 'Inspect 3D Defect' : 'View Issue Details'}</span>
                  <ArrowRight className="w-3 h-3" />
                </button>
              </div>
            </div>
          </div>
        )}

        {portalRole === 'admin' ? (
          /* ==================================================== */
          /* ADMIN MUNICIPAL COMMAND CENTER ACTIONS               */
          /* ==================================================== */
          <div className="flex flex-col gap-1.5 animate-fadeIn">
            {/* Primary Action: Open BBMP Grievance Triage Queue */}
            <div
              onClick={() => navigate('/track')}
              className="w-full rounded-2xl bg-gradient-to-r from-slate-900 via-[#0B1528] to-slate-900 border border-amber-400/50 shadow-xl p-2.5 flex items-center justify-between cursor-pointer hover:border-amber-300 transition-all active:scale-[0.99] select-none text-white"
            >
              <div className="flex items-center gap-2.5">
                <div className="w-8 h-8 rounded-xl bg-amber-500/20 border border-amber-400/50 flex items-center justify-center text-amber-300 font-bold text-xs shrink-0">
                  📋
                </div>
                <div className="text-left">
                  <div className="flex items-center gap-1.5">
                    <span className="text-xs font-black tracking-wide text-amber-300">BBMP GRIEVANCE TRIAGE</span>
                    <span className="px-1.5 py-0.2 rounded bg-rose-600 text-[8px] font-bold text-white uppercase animate-pulse">
                      {totalFlags > 0 ? `${totalFlags} FLAGS LIVE` : 'DISPATCH QUEUE'}
                    </span>
                  </div>
                  <p className="text-[10px] text-slate-300 font-medium leading-tight">
                    Review incoming complaints, assign contractors & issue work orders
                  </p>
                </div>
              </div>
              <div className="flex items-center gap-1 bg-amber-500 text-slate-950 px-2.5 py-1 rounded-full text-[9.5px] font-bold uppercase tracking-wider shrink-0 shadow-sm">
                <span>Triage</span>
                <ArrowRight className="w-3 h-3" />
              </div>
            </div>

            {/* Admin Secondary Quick Strip: 3D Twin Defect Locator + Ward Services */}
            <div className="flex items-center gap-1.5">
              <button
                onClick={() => navigate('/explore')}
                className="flex-1 h-[36px] rounded-xl bg-white/95 backdrop-blur-md border border-urbanBorder shadow-sm px-3 flex items-center justify-center gap-1.5 text-[11px] font-bold text-urbanNavy hover:bg-slate-50 transition-colors cursor-pointer"
              >
                <Building2 className="w-3.5 h-3.5 text-urbanTealDark" />
                <span>Executive 3D Twin Corridors</span>
              </button>
              <button
                onClick={() => setShowServices(true)}
                className="h-[36px] px-3 rounded-xl bg-white/95 backdrop-blur-md border border-urbanBorder shadow-sm text-[9.5px] font-bold text-slate-700 hover:bg-slate-50 uppercase tracking-wider cursor-pointer"
              >
                Ward Tools ▴
              </button>
            </div>
          </div>
        ) : (
          /* ==================================================== */
          /* CITIZEN PORTAL REPORT & SAAHAYAK AI ACTIONS          */
          /* ==================================================== */
          <div className="flex flex-col gap-1.5 animate-fadeIn">
            {/* 1-Tap Report Civic Hazard Bar */}
            <div
              onClick={() => navigate('/report')}
              className="w-full h-[42px] rounded-full bg-urbanNavy border-1.5 border-red-500 shadow-md px-3 flex items-center justify-between cursor-pointer hover:bg-urbanNavySurface transition-all active:scale-[0.98] select-none text-white group"
            >
              <div className="flex items-center gap-2">
                <div className="w-7 h-7 rounded-full bg-red-500 flex items-center justify-center text-white shadow-xs shrink-0 text-xs">
                  🚨
                </div>
                <div className="text-left">
                  <span className="text-[11px] font-bold tracking-tight">1-TAP REPORT CIVIC HAZARD</span>
                  <span className="text-[8.5px] text-urbanTeal ml-2 font-semibold">📸 AI Camera & Auto GPS</span>
                </div>
              </div>
              <ArrowRight className="w-3.5 h-3.5 text-white group-hover:translate-x-0.5 transition-transform" />
            </div>

            {/* Persistent Messenger Action Bar (WhatsApp Style AI Bar) */}
            <div className="w-full h-[40px] rounded-full bg-white border border-urbanBorder px-2 flex items-center gap-1.5 shadow-md">
              {/* Quick Camera Launcher */}
              <button
                onClick={() => navigate('/report')}
                className="w-7 h-7 rounded-full bg-urbanSurface border border-urbanBorder flex items-center justify-center text-urbanTealDark hover:bg-slate-100 transition-colors shrink-0 shadow-xs cursor-pointer"
                title="Take Photo of Hazard"
              >
                <Camera className="w-3.5 h-3.5 text-urbanTealDark" />
              </button>

              {/* Text Input */}
              <div className="flex-1 relative flex items-center">
                <input
                  type="text"
                  value={messengerText}
                  onChange={(e) => setMessengerText(e.target.value)}
                  onKeyDown={(e) => {
                    if (e.key === 'Enter') handleSendMessage();
                  }}
                  placeholder="Tell us what's wrong or ask AI..."
                  className="w-full h-7 pl-2 pr-6 rounded-full bg-transparent text-[11px] text-urbanNavy placeholder:text-slate-400 focus:outline-none"
                />

                {/* Voice Mic Trigger */}
                <button
                  onClick={handleVoiceInput}
                  className={`absolute right-1 w-5 h-5 rounded-full flex items-center justify-center transition-colors cursor-pointer ${
                    isListening ? 'bg-red-500 text-white animate-pulse' : 'text-urbanTeal hover:bg-slate-200'
                  }`}
                  title="Voice Dictation"
                >
                  <Mic className="w-3 h-3" />
                </button>
              </div>

              {/* Send / AI Action Button */}
              <button
                onClick={handleSendMessage}
                className="w-7 h-7 rounded-full bg-urbanNavy hover:bg-urbanNavySurface text-white flex items-center justify-center transition-colors shrink-0 shadow-xs cursor-pointer"
                title="Send to AI Assistant"
              >
                {messengerText.trim() ? (
                  <Send className="w-3 h-3 text-white" />
                ) : (
                  <Sparkles className="w-3 h-3 text-emerald-400" />
                )}
              </button>
            </div>
          </div>
        )}
      </div>

      {/* ==================================================== */}
      {/* 6. EXPANDABLE SERVICES BOTTOM SHEET MODAL             */}
      {/* ==================================================== */}
      {showServices && (
        <div className="absolute inset-0 z-50 bg-black/60 backdrop-blur-sm flex flex-col justify-end animate-fade-in">
          <div className="bg-urbanSurface rounded-t-[28px] max-h-[85vh] overflow-y-auto p-5 space-y-4 shadow-2xl animate-slide-up border-t border-urbanBorder">
            <div className="flex items-center justify-between pb-2 border-b border-urbanBorder">
              <div>
                <h3 className="text-base font-bold font-serif text-urbanNavy">Citizen Services & Rewards</h3>
                <p className="text-xs text-urbanTextSecondary">Ward 112 • Indiranagar Civic Portal</p>
              </div>
              <button
                onClick={() => setShowServices(false)}
                className="w-8 h-8 rounded-full bg-white border border-urbanBorder flex items-center justify-center text-slate-500 hover:text-urbanNavy"
              >
                <X className="w-4 h-4" />
              </button>
            </div>

            <div className="space-y-2">
              {[
                { title: 'Karma Civic Wallet', desc: 'Redeem eco-points for Namma Metro & BESCOM', icon: Award, path: '/wallet', color: 'text-amber-600' },
                { title: 'Verified Citizen Schemes', desc: 'Karnataka Guarantee & National Direct Benefits', icon: HeartHandshake, path: '/welfare', color: 'text-teal-600' },
                portalRole === 'admin'
                  ? { title: '3D Spatial Twin Explorer', desc: 'Inspect photogrammetric street reconstruction', icon: Compass, path: '/explore', color: 'text-blue-600' }
                  : { title: 'Civic Issue Survey & Photos', desc: 'Verify real field photos and ground reports', icon: Camera, path: '/explore', color: 'text-teal-600' },
                { title: 'Local Geo-fenced Brands', desc: 'Discounts from verified Indiranagar merchants', icon: Store, path: '/brands', color: 'text-purple-600' },
                { title: 'Civic Demands & Petitions', desc: 'Community petitions for road & lighting repairs', icon: FileSignature, path: '/petitions', color: 'text-indigo-600' },
                { title: 'Cleanliness Hotspots', desc: 'Telemetry of waste blackspots & cleaning schedules', icon: Flame, path: '/hotspots', color: 'text-rose-600' },
              ].map((service) => {
                const Icon = service.icon;
                return (
                  <div
                    key={service.path}
                    onClick={() => {
                      setShowServices(false);
                      navigate(service.path);
                    }}
                    className="p-3.5 rounded-2xl bg-white border border-urbanBorder shadow-sm flex items-center justify-between cursor-pointer hover:border-urbanTeal transition-colors"
                  >
                    <div className="flex items-center gap-3">
                      <div className="w-10 h-10 rounded-xl bg-urbanSurface border border-urbanBorder flex items-center justify-center">
                        <Icon className={`w-5 h-5 ${service.color}`} />
                      </div>
                      <div>
                        <div className="text-xs font-bold text-urbanNavy">{service.title}</div>
                        <div className="text-[10px] text-urbanTextSecondary">{service.desc}</div>
                      </div>
                    </div>
                    <ChevronRight className="w-4 h-4 text-slate-400" />
                  </div>
                );
              })}
            </div>
          </div>
        </div>
      )}

      {/* ==================================================== */}
      {/* 7. NOTIFICATIONS BOTTOM SHEET MODAL                  */}
      {/* ==================================================== */}
      {showNotifications && (
        <div className="absolute inset-0 z-50 bg-black/60 backdrop-blur-sm flex flex-col justify-end animate-fade-in">
          <div className="bg-urbanSurface rounded-t-[28px] max-h-[80vh] overflow-y-auto p-5 space-y-4 shadow-2xl animate-slide-up border-t border-urbanBorder">
            <div className="flex items-center justify-between pb-2 border-b border-urbanBorder">
              <div>
                <h3 className="text-base font-bold font-serif text-urbanNavy">Ward Alerts & Notices</h3>
                <p className="text-xs text-urbanTextSecondary">BBMP East Zone Command Center</p>
              </div>
              <button
                onClick={() => setShowNotifications(false)}
                className="w-8 h-8 rounded-full bg-white border border-urbanBorder flex items-center justify-center text-slate-500 hover:text-urbanNavy"
              >
                <X className="w-4 h-4" />
              </button>
            </div>

            <div className="space-y-2.5">
              <div className="p-3.5 rounded-2xl bg-white border border-urbanBorder shadow-sm">
                <div className="flex items-center justify-between">
                  <span className="text-[9px] font-bold text-emerald-600 bg-emerald-50 px-2 py-0.5 rounded-full uppercase">
                    Resolution Notice
                  </span>
                  <span className="text-[10px] text-slate-400">20m ago</span>
                </div>
                <div className="text-xs font-bold text-urbanNavy mt-1.5">
                  Garbage Blackspot Cleared at 14th Main
                </div>
                <p className="text-[11px] text-urbanTextSecondary mt-0.5">
                  BBMP sanitation team completed waste evacuation and bleaching. Earn +20 Karma by verifying!
                </p>
                <button
                  onClick={() => {
                    setShowNotifications(false);
                    navigate('/verify-resolution');
                  }}
                  className="mt-2 text-[10px] font-bold text-urbanTeal hover:underline"
                >
                  Verify Resolution & Claim 20 Pts ➔
                </button>
              </div>

              <div className="p-3.5 rounded-2xl bg-white border border-urbanBorder shadow-sm">
                <div className="flex items-center justify-between">
                  <span className="text-[9px] font-bold text-amber-600 bg-amber-50 px-2 py-0.5 rounded-full uppercase">
                    Public Works Advisory
                  </span>
                  <span className="text-[10px] text-slate-400">2h ago</span>
                </div>
                <div className="text-xs font-bold text-urbanNavy mt-1.5">
                  BWSSB Pipeline Maintenance on 100ft Road
                </div>
                <p className="text-[11px] text-urbanTextSecondary mt-0.5">
                  Scheduled water supply interruption between 2:00 PM and 5:00 PM for valve replacement.
                </p>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default HomePage;
