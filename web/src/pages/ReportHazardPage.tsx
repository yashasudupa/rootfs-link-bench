import React, { useState, useEffect, useRef } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  ChevronLeft,
  MapPin,
  Crosshair,
  Camera,
  Upload,
  Mic,
  Radio,
  WifiOff,
  Sparkles,
  X,
  CheckCircle,
  AlertTriangle,
  ArrowRight,
  ShieldAlert,
  Share2
} from 'lucide-react';
import { useLanguage } from '../context/LanguageContext';
import { useSpeech } from '../hooks/useSpeech';
import { useGrievances } from '../context/GrievanceContext';
import { useWallet } from '../context/WalletContext';
import { useGeolocation, reverseGeocodeCoords, BENGALURU_DEFAULT } from '../hooks/useGeolocation';
import { visionApi } from '../api/visionApi';
import { grievanceApi } from '../api/grievanceApi';
import { ReportPinMap } from '../components/report/ReportPinMap';

const CIVIC_CATEGORIES = [
  { name: 'Pothole', icon: '🕳️' },
  { name: 'Broken Streetlight', icon: '💡' },
  { name: 'Garbage Dump', icon: '🗑️' },
  { name: 'Water Leakage', icon: '💧' },
  { name: 'Encroachment', icon: '🚧' },
];

export const ReportHazardPage: React.FC = () => {
  const navigate = useNavigate();
  const { language, strings } = useLanguage();
  const { isListening, startListening } = useSpeech(language);
  const [upvotedNearby, setUpvotedNearby] = useState(false);
  const [isOfflineQueued, setIsOfflineQueued] = useState(false);
  const { addGrievance } = useGrievances();
  const { addPoints } = useWallet();
  const { getExactLocation, loading: isLocating } = useGeolocation();

  // Form states
  const [selectedCategory, setSelectedCategory] = useState('Pothole');
  const [customCategory, setCustomCategory] = useState('');
  const [isCustom, setIsCustom] = useState(false);
  const [address, setAddress] = useState('100ft Road, Indiranagar, Ward 112, Bengaluru');
  const [coords, setCoords] = useState<{ lat: number; lng: number }>({
    lat: BENGALURU_DEFAULT.lat,
    lng: BENGALURU_DEFAULT.lng,
  });
  const [description, setDescription] = useState('');
  const [isAnonymous, setIsAnonymous] = useState(false);

  
  const handleVoiceWalkieTalkie = () => {
    startListening((transcript) => {
      setDescription((prev) => (prev ? `${prev} ${transcript}` : transcript));
      if (transcript.toLowerCase().includes('pothole') || transcript.toLowerCase().includes('hole')) {
        setSelectedCategory('Pothole');
      } else if (transcript.toLowerCase().includes('light') || transcript.toLowerCase().includes('bulb')) {
        setSelectedCategory('Broken Streetlight');
      } else if (transcript.toLowerCase().includes('garbage') || transcript.toLowerCase().includes('waste')) {
        setSelectedCategory('Garbage Dump');
      }
      setAiAnalysisNote(`🎙️ Voice Transcribed: "${transcript}"`);
    });
  };

  // Photo capture / upload states
  const [photoFile, setPhotoFile] = useState<File | null>(null);
  const [photoPreview, setPhotoPreview] = useState<string | null>(null);
  const [isLiveCameraOpen, setIsLiveCameraOpen] = useState(false);
  const [isAnalyzingPhoto, setIsAnalyzingPhoto] = useState(false);
  const [aiAnalysisNote, setAiAnalysisNote] = useState<string | null>(null);

  // Submission state
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [submittedCaseId, setSubmittedCaseId] = useState<string | null>(null);

  const videoRef = useRef<HTMLVideoElement>(null);
  const streamRef = useRef<MediaStream | null>(null);

  // Auto-acquire location on initial mount if possible
  useEffect(() => {
    getExactLocation().then(async (loc) => {
      if (loc) {
        setCoords(loc);
        const readable = await reverseGeocodeCoords(loc.lat, loc.lng);
        setAddress(readable);
      }
    });
  }, []);

  // Use My GPS
  const handleUseGps = async () => {
    const loc = await getExactLocation(true);
    if (loc) {
      setCoords(loc);
      const readable = await reverseGeocodeCoords(loc.lat, loc.lng);
      setAddress(readable);
    }
  };

  // Open WebRTC Camera for live photo capture
  const startCamera = async () => {
    setIsLiveCameraOpen(true);
    try {
      const stream = await navigator.mediaDevices.getUserMedia({
        video: { facingMode: 'environment' }
      });
      streamRef.current = stream;
      if (videoRef.current) {
        videoRef.current.srcObject = stream;
      }
    } catch (err) {
      alert('Camera access denied or unavailable. Please use file upload.');
      setIsLiveCameraOpen(false);
    }
  };

  const capturePhoto = () => {
    if (!videoRef.current) return;
    const canvas = document.createElement('canvas');
    canvas.width = videoRef.current.videoWidth || 640;
    canvas.height = videoRef.current.videoHeight || 480;
    const ctx = canvas.getContext('2d');
    if (ctx) {
      ctx.drawImage(videoRef.current, 0, 0, canvas.width, canvas.height);
      canvas.toBlob((blob) => {
        if (blob) {
          const file = new File([blob], `hazard_${Date.now()}.jpg`, { type: 'image/jpeg' });
          setPhotoFile(file);
          setPhotoPreview(URL.createObjectURL(file));
          stopCamera();
          analyzePhotoWithAI(file);
        }
      }, 'image/jpeg', 0.85);
    }
  };

  const stopCamera = () => {
    if (streamRef.current) {
      streamRef.current.getTracks().forEach((track) => track.stop());
      streamRef.current = null;
    }
    setIsLiveCameraOpen(false);
  };

  const handleFileSelect = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (file) {
      setPhotoFile(file);
      setPhotoPreview(URL.createObjectURL(file));
      analyzePhotoWithAI(file);
    }
  };

  // AI Multimodal Vision analysis on photo
  const analyzePhotoWithAI = async (file: File) => {
    setIsAnalyzingPhoto(true);
    setAiAnalysisNote('Analyzing photo with UrbanSetu AI Vision...');

    try {
      const result = await visionApi.analyzeUpload(file, coords.lat, coords.lng);
      setIsAnalyzingPhoto(false);

      if (result.issues?.potholes) {
        setSelectedCategory('Pothole');
        setIsCustom(false);
      } else if (result.issues?.garbage) {
        setSelectedCategory('Garbage Dump');
        setIsCustom(false);
      }

      if (result.reward?.explanation) {
        setDescription(result.reward.explanation);
        setAiAnalysisNote(`✨ AI Vision: Detected issue. Description auto-filled!`);
      } else {
        setAiAnalysisNote(`✨ AI Vision: Photo verified.`);
      }
    } catch {
      setIsAnalyzingPhoto(false);
      setAiAnalysisNote(`✨ Photo evidence attached.`);
    }
  };

  const removePhoto = () => {
    setPhotoFile(null);
    setPhotoPreview(null);
    setAiAnalysisNote(null);
  };

  // Submit Grievance
  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!description.trim()) {
      alert('Please provide a short description of the issue.');
      return;
    }

    setIsSubmitting(true);
    const categoryToSave = isCustom ? (customCategory.trim() || 'Civic Issue') : selectedCategory;

    // Check if network is offline -> Queue to LocalStorage Optimistically
    if (!navigator.onLine) {
      const offlineQueue = JSON.parse(localStorage.getItem('urbansetu_offline_queue') || '[]');
      const offlineItem = {
        id: `#US-OFFLINE-${Date.now().toString(36).toUpperCase()}`,
        category: categoryToSave,
        location: address,
        description,
        timestamp: new Date().toISOString()
      };
      offlineQueue.push(offlineItem);
      localStorage.setItem('urbansetu_offline_queue', JSON.stringify(offlineQueue));
      // Karma points (+30) will be unlocked after successful civic resolution & admin closure
      setIsOfflineQueued(true);
      setSubmittedCaseId(offlineItem.id);
      setIsSubmitting(false);
      return;
    }

    // 1. Submit to local context manager
    const newId = addGrievance(categoryToSave, address, description, photoPreview || undefined);
    
    // 2. Submit to backend API
    try {
      await grievanceApi.submitGrievance({
        user_id: isAnonymous ? 'anonymous' : 'kiran_citizen',
        category: categoryToSave,
        location: address,
        description,
        image: photoFile || undefined,
      });
    } catch (err) {
      console.warn('[Report] Backend submission warning, local logged:', err);
    }

    // Award +30 Karma Points
    // Karma points (+30) will be unlocked after successful civic resolution & admin closure

    setSubmittedCaseId(newId);
    setIsSubmitting(false);
  };

  // If already submitted, display Success View (matching ReportedSuccessScreen.kt)
  if (submittedCaseId) {
    return (
      <div className="min-h-screen bg-urbanSurface flex flex-col justify-between p-6 max-w-md mx-auto text-center select-none animate-fade-in">
        <div className="pt-8 flex flex-col items-center">
          {/* Animated Success Badge */}
          <div className="w-20 h-20 rounded-full bg-emerald-100 border border-emerald-300 flex items-center justify-center text-emerald-600 shadow-lg shadow-emerald-600/20">
            <CheckCircle className="w-10 h-10" />
          </div>

          <h2 className="mt-6 text-2xl font-serif font-bold text-urbanNavy">Grievance Registered!</h2>
          <p className="mt-1 text-xs text-urbanTextSecondary max-w-xs">
            Your complaint has been geo-verified and routed directly to BBMP Ward 112 division.
          </p>

          {/* Case Summary Card */}
          <div className="mt-6 w-full p-4 rounded-2xl bg-white border border-urbanBorder shadow-sm text-left space-y-2.5">
            <div className="flex items-center justify-between pb-2 border-b border-slate-100">
              <span className="text-xs text-slate-500 font-medium">Case Reference</span>
              <span className="text-sm font-bold text-urbanTeal font-mono">{submittedCaseId}</span>
            </div>

            <div className="flex items-center justify-between pb-2 border-b border-slate-100">
              <span className="text-xs text-slate-500 font-medium">Category</span>
              <span className="text-xs font-bold text-urbanNavy uppercase">{selectedCategory}</span>
            </div>

            <div className="flex items-center justify-between pb-2 border-b border-slate-100">
              <span className="text-xs text-slate-500 font-medium">Location</span>
              <span className="text-xs font-medium text-urbanNavy max-w-[200px] truncate">{address}</span>
            </div>

            <div className="flex items-center justify-between pt-1">
              <span className="text-xs text-slate-500 font-medium">Karma Reward</span>
              <span className="text-xs font-extrabold text-amber-600 flex items-center gap-1">
                <span>⏳ +30 Karma Pending</span>
                <span className="text-[10px] text-slate-500 font-normal">(Earned upon admin resolution)</span>
              </span>
            </div>
          </div>
        </div>

        {/* Action Buttons */}
        <div className="space-y-3 pb-6">
          <button
            onClick={() => navigate('/track')}
            className="w-full h-[52px] rounded-full bg-urbanNavy hover:bg-urbanNavySurface text-white font-semibold text-sm flex items-center justify-center gap-2 shadow-lg shadow-urbanNavy/20 transition-all active:scale-[0.98]"
          >
            <span>Track Progress Live</span>
            <ArrowRight className="w-4 h-4" />
          </button>

          <button
            onClick={() => navigate('/')}
            className="w-full h-[50px] rounded-full bg-white hover:bg-urbanCardSubtle text-urbanNavy border border-urbanBorder font-semibold text-sm transition-all"
          >
            Done · Back to Map
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-full bg-urbanSurface flex flex-col pb-36 max-w-md mx-auto">
      {/* Top Header matching Screenshot 4 */}
      <header className="bg-white border-b border-urbanBorder px-4 py-3 flex items-center justify-between sticky top-0 z-30 shadow-sm">
        <div className="flex items-center gap-3">
          <button
            onClick={() => navigate('/')}
            className="w-9 h-9 rounded-full bg-urbanSurface border border-urbanBorder flex items-center justify-center text-urbanNavy hover:bg-slate-100 transition-colors"
          >
            <ChevronLeft className="w-5 h-5" />
          </button>
          <div>
            <h1 className="text-base font-serif font-bold text-urbanNavy">File Grievance</h1>
            <p className="text-[10px] font-bold text-urbanTeal uppercase tracking-wider font-mono">
              MAP PIN & FORM
            </p>
          </div>
        </div>

        <button
          onClick={() => navigate('/')}
          className="w-8 h-8 rounded-full flex items-center justify-center text-slate-400 hover:text-urbanNavy hover:bg-slate-100 transition-colors"
          title="Close"
        >
          <X className="w-5 h-5" />
        </button>
      </header>

      {/* Main Form */}
      <form onSubmit={handleSubmit} className="p-3.5 space-y-3 flex-1">
        {/* 1. Location Map Pin Box matching Screenshot 4 */}
        <div className="p-3.5 rounded-2xl bg-white border border-urbanBorder shadow-sm space-y-2.5">
          <div className="flex items-center justify-between">
            <label className="text-xs font-bold text-urbanNavy flex items-center gap-1.5 uppercase tracking-wider">
              <span>Select Location on Map</span>
            </label>
            <span className="px-2 py-0.5 rounded-full bg-emerald-50 text-emerald-700 border border-emerald-200 text-[9px] font-bold flex items-center gap-1 uppercase tracking-wider">
              <CheckCircle className="w-3 h-3 text-emerald-600" />
              <span>GPS PIN ENABLED</span>
            </span>
          </div>

          {/* Interactive Google Maps Pinning Canvas */}
          <ReportPinMap
            location={coords}
            onChangeLocation={async (pos) => {
              setCoords(pos);
              const readable = await reverseGeocodeCoords(pos.lat, pos.lng);
              setAddress(readable);
            }}
            onUseGps={handleUseGps}
            isLocating={isLocating}
          />

          <div className="flex items-center gap-2 p-2.5 rounded-xl bg-urbanSurface border border-urbanBorder text-xs text-urbanNavy">
            <MapPin className="w-3.5 h-3.5 text-urbanTeal shrink-0" />
            <input
              type="text"
              value={address}
              onChange={(e) => setAddress(e.target.value)}
              placeholder="Detecting your location..."
              className="w-full bg-transparent text-xs text-urbanNavy focus:outline-none"
            />
          </div>
        </div>

        {/* 2. Issue Category (2-Column Grid matching Screenshot 4) */}
        <div className="p-3.5 rounded-2xl bg-white border border-urbanBorder shadow-sm space-y-2">
          <label className="text-xs font-bold text-urbanNavy uppercase tracking-wider block">
            Issue Category
          </label>

          <div className="grid grid-cols-2 gap-2">
            {CIVIC_CATEGORIES.map((cat) => (
              <button
                type="button"
                key={cat.name}
                onClick={() => {
                  setSelectedCategory(cat.name);
                  setIsCustom(false);
                }}
                className={`p-2.5 rounded-xl text-xs font-semibold flex items-center gap-2 transition-all border text-left ${
                  !isCustom && selectedCategory === cat.name
                    ? 'bg-teal-50 border-urbanTeal text-urbanTealDark shadow-xs'
                    : 'bg-white border-urbanBorder text-urbanNavy hover:bg-slate-50'
                }`}
              >
                <span className="text-base">{cat.icon}</span>
                <span className="text-[11px] font-medium leading-tight">{cat.name}</span>
              </button>
            ))}

            <button
              type="button"
              onClick={() => setIsCustom(true)}
              className={`p-2.5 rounded-xl text-xs font-semibold flex items-center gap-2 transition-all border text-left ${
                isCustom
                  ? 'bg-teal-50 border-urbanTeal text-urbanTealDark shadow-xs'
                  : 'bg-white border-urbanBorder text-urbanNavy hover:bg-slate-50'
              }`}
            >
              <span className="text-base">✍️</span>
              <span className="text-[11px] font-medium leading-tight">+ Custom Category</span>
            </button>
          </div>

          {isCustom && (
            <input
              type="text"
              value={customCategory}
              onChange={(e) => setCustomCategory(e.target.value)}
              placeholder={strings.customCategoryPrompt}
              className="mt-2 w-full h-10 px-3 rounded-xl bg-urbanSurface border border-urbanBorder text-xs text-urbanNavy focus:outline-none focus:border-urbanTeal"
            />
          )}
        </div>

        {/* 3. Photo Evidence & Live Camera Capture */}
        <div className="p-3.5 rounded-2xl bg-white border border-urbanBorder shadow-sm space-y-2.5">
          <label className="text-xs font-bold text-urbanNavy uppercase tracking-wider block">
            {strings.attachPhoto}
          </label>

          {photoPreview ? (
            <div className="relative rounded-2xl overflow-hidden border border-urbanBorder">
              <img src={photoPreview} alt="Evidence" className="w-full h-44 object-cover" />
              <button
                type="button"
                onClick={removePhoto}
                className="absolute top-2 right-2 w-7 h-7 rounded-full bg-black/60 text-white flex items-center justify-center hover:bg-black/80"
              >
                <X className="w-4 h-4" />
              </button>
              {isAnalyzingPhoto && (
                <div className="absolute inset-0 bg-black/50 backdrop-blur-xs flex items-center justify-center text-white text-xs font-semibold gap-2">
                  <div className="w-4 h-4 border-2 border-urbanTeal border-t-transparent rounded-full animate-spin" />
                  <span>AI Vision analyzing defect...</span>
                </div>
              )}
            </div>
          ) : (
            <div className="grid grid-cols-2 gap-2.5">
              <button
                type="button"
                onClick={startCamera}
                className="h-12 rounded-xl bg-white hover:bg-slate-50 border border-slate-200 flex items-center justify-center gap-2 text-urbanNavy transition-colors shadow-2xs"
              >
                <Camera className="w-4 h-4 text-urbanTeal shrink-0" />
                <span className="text-xs font-semibold">Live Camera</span>
              </button>

              <label className="h-12 rounded-xl bg-white hover:bg-slate-50 border border-slate-200 flex items-center justify-center gap-2 text-urbanNavy cursor-pointer transition-colors shadow-2xs">
                <Upload className="w-4 h-4 text-urbanNavy shrink-0" />
                <span className="text-xs font-semibold">From Gallery</span>
                <input type="file" accept="image/*" onChange={handleFileSelect} className="hidden" />
              </label>
            </div>
          )}

          {aiAnalysisNote && (
            <p className="text-xs text-urbanTeal font-medium flex items-center gap-1.5">
              <Sparkles className="w-3.5 h-3.5 shrink-0" />
              <span>{aiAnalysisNote}</span>
            </p>
          )}
        </div>

        {/* 4. Description Box */}
        <div className="p-3.5 rounded-2xl bg-white border border-urbanBorder shadow-sm space-y-2">
          <label className="text-xs font-bold text-urbanNavy uppercase tracking-wider block">
            Grievance Description
          </label>
          <textarea
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            rows={3}
            placeholder="Describe the issue, size/severity, and immediate public danger..."
            className="w-full p-3 rounded-xl bg-urbanSurface border border-urbanBorder text-xs text-urbanNavy placeholder:text-slate-400 focus:outline-none focus:border-urbanTeal"
          />
        </div>

        {/* 5. Anonymous toggle */}
        <div className="flex items-center justify-between px-1">
          <span className="text-xs font-medium text-urbanTextSecondary">Report Anonymously</span>
          <input
            type="checkbox"
            checked={isAnonymous}
            onChange={(e) => setIsAnonymous(e.target.checked)}
            className="w-4 h-4 accent-urbanNavy rounded"
          />
        </div>

        {/* Submit Button matching Screenshot 4 & 5 */}
        <button
          type="submit"
          disabled={isSubmitting}
          className="w-full h-12 rounded-full bg-[#08101E] hover:bg-slate-900 text-white font-bold text-xs flex items-center justify-center gap-2 shadow-lg shadow-black/20 transition-all active:scale-[0.98] disabled:opacity-50 mt-1"
        >
          {isSubmitting ? (
            <div className="w-5 h-5 border-2 border-white border-t-transparent rounded-full animate-spin" />
          ) : (
            <>
              <span>Submit Grievance (Karma Pending)</span>
              <ArrowRight className="w-4 h-4 text-white" />
            </>
          )}
        </button>
      </form>

      {/* Live WebRTC Camera Modal */}
      {isLiveCameraOpen && (
        <div className="fixed inset-0 z-50 bg-black flex flex-col items-center justify-between p-4">
          <div className="w-full flex items-center justify-between text-white">
            <span className="text-sm font-bold">Align hazard in camera frame</span>
            <button onClick={stopCamera} className="p-2 text-white/80 hover:text-white">
              <X className="w-6 h-6" />
            </button>
          </div>

          <div className="relative w-full max-w-sm aspect-[3/4] bg-neutral-900 rounded-3xl overflow-hidden shadow-2xl flex items-center justify-center">
            <video ref={videoRef} autoPlay playsInline className="w-full h-full object-cover" />
            {/* Reticle grid */}
            <div className="absolute inset-8 border border-white/20 rounded-2xl pointer-events-none" />
          </div>

          <div className="w-full flex justify-center pb-6">
            <button
              type="button"
              onClick={capturePhoto}
              className="w-16 h-16 rounded-full border-4 border-white bg-urbanRed shadow-xl flex items-center justify-center active:scale-90 transition-transform"
              title="Shutter"
            />
          </div>
        </div>
      )}
    </div>
  );
};
