import React, { useState, useRef, useEffect } from 'react';
import {
  MapPin,
  CheckCircle2,
  AlertTriangle,
  Award,
  Sparkles,
  Camera,
  Layers,
  ShieldCheck,
  Maximize2,
  X,
  Check,
  Flag,
  ChevronLeft,
  ChevronRight,
  Navigation,
  FileText,
  Send,
  ExternalLink
} from 'lucide-react';
import confetti from 'canvas-confetti';
import { useWallet } from '../../context/WalletContext';
import { useFlagSync } from '../../context/FlagSyncContext';

export interface InstantCivicPhoto {
  id: string;
  assetId: string;
  title: string;
  category: 'pothole' | 'garbage' | 'manhole' | 'patch_work';
  categoryLabel: string;
  iconEmoji: string;
  imageSrc: string;
  captureTime: string;
  locationName: string;
  ward: string;
  coordinates: string;
  locationId: string;
  description: string;
  dimensions: string;
  severity: string;
  severityColor: string;
  agencyOwner: string;
  verificationLevel: number; // 1: AI Logged, 2: Citizen Verified, 3: Municipal Dispatch
  initialStatus: string;
  verifiedStatus: string;
  aiConfidence: string;
}

export const INSTANT_CIVIC_COLLECTION: InstantCivicPhoto[] = [
  {
    id: 'instant-pothole-waterlogged',
    assetId: 'POTHOLE',
    title: 'Waterlogged Carriageway Crater',
    category: 'pothole',
    categoryLabel: 'Pothole Defect',
    iconEmoji: '⚠️',
    imageSrc: '/assets/civic_issues/pothole_waterlogged_ground.png',
    captureTime: 'Today, 09:15 AM',
    locationName: 'Bannerghatta Road, Bengaluru',
    ward: 'Ward 193 (Arakere Arterial)',
    coordinates: '12.8984° N, 77.5996° E',
    locationId: 'bannerghatta',
    description: 'Deep waterlogged cavity formed under elevated metro viaduct. Causes autos and two-wheelers to swerve into oncoming traffic.',
    dimensions: 'Depth: 6.4 cm • Area: 0.85 m²',
    severity: 'Critical • P1',
    severityColor: '#EF4444',
    agencyOwner: 'BBMP Road Infrastructure Cell',
    verificationLevel: 1,
    initialStatus: 'Level 1: Captured by Camera (Awaiting Citizen Verification)',
    verifiedStatus: 'Level 2: Citizen Verified • Forwarded to BBMP Batch C (Work Order #WO-4912)',
    aiConfidence: '96.4%',
  },
  {
    id: 'instant-garbage-dump',
    assetId: 'GARBAGE_DUMP',
    title: 'Sidewalk Solid Waste Black-Spot',
    category: 'garbage',
    categoryLabel: 'Garbage Dump',
    iconEmoji: '🗑️',
    imageSrc: '/assets/civic_issues/garbage_dump_ground.jpg',
    captureTime: 'Today, 08:30 AM',
    locationName: '4th Block, Jayanagar, Bengaluru',
    ward: 'Ward 168 (Jayanagar Commercial)',
    coordinates: '12.9299° N, 77.5833° E',
    locationId: 'jayanagar',
    description: 'Debris and municipal solid waste obstructing pedestrian walkway. Creates health hazard and road constriction.',
    dimensions: 'Volume: ~2.1 m³ • Length: 3.4m',
    severity: 'High • P1 Sanitary',
    severityColor: '#F97316',
    agencyOwner: 'BBMP Solid Waste Management (SWM)',
    verificationLevel: 1,
    initialStatus: 'Level 1: Captured by Camera (Awaiting Verification)',
    verifiedStatus: 'Level 2: Citizen Verified • Auto-Tipper Crew Dispatched',
    aiConfidence: '97.6%',
  },
  {
    id: 'instant-manhole-overflow',
    assetId: 'MANHOLE',
    title: 'Overflowing Sewer Chamber',
    category: 'manhole',
    categoryLabel: 'Manhole Cover',
    iconEmoji: '⚙️',
    imageSrc: '/assets/civic_issues/manhole_overflow_ground.jpg',
    captureTime: 'Yesterday, 04:10 PM',
    locationName: '11th Main Road, Koramangala 4th Block',
    ward: 'Ward 151 (Koramangala Valley)',
    coordinates: '12.9344° N, 77.6271° E',
    locationId: 'koramangala',
    description: 'Cast-iron inspection chamber protruding +2.5cm above road surface with stagnant runoff backflow along carriageway.',
    dimensions: 'Dia: 0.48m • Rim Offset: +2.5cm',
    severity: 'Severe • P2',
    severityColor: '#8B5CF6',
    agencyOwner: 'BWSSB Sewerage Division',
    verificationLevel: 1,
    initialStatus: 'Level 1: Logged in Spatial Twin (Awaiting Verification)',
    verifiedStatus: 'Level 2: Citizen Verified • Suction & Leveling Order Queued',
    aiConfidence: '98.8%',
  },
  {
    id: 'instant-pothole-crack',
    assetId: 'PATCH_WORK',
    title: 'Carriageway Bitumen Fracture',
    category: 'patch_work',
    categoryLabel: 'Patch Work',
    iconEmoji: '🛣️',
    imageSrc: '/assets/civic_issues/pothole_cavity_closeup.jpg',
    captureTime: 'Yesterday, 11:20 AM',
    locationName: '11th Main Road, Koramangala, Bengaluru',
    ward: 'Ward 151 (Koramangala Central)',
    coordinates: '12.9351° N, 77.6265° E',
    locationId: 'koramangala',
    description: 'Sub-base aggregate erosion with edge fracturing. Cavity widening after recent precipitation.',
    dimensions: 'Depth: 5.2 cm • Aggregate Loss: 82%',
    severity: 'Moderate • P3',
    severityColor: '#0D9488',
    agencyOwner: 'BBMP Engineering Division',
    verificationLevel: 1,
    initialStatus: 'Level 1: Detected by Optical Profiling',
    verifiedStatus: 'Level 2: Citizen Verified • Cold-Mix Patch Milling Scheduled',
    aiConfidence: '95.2%',
  },
  {
    id: 'instant-bannerghatta-corridor',
    assetId: 'POTHOLE',
    title: 'Bannerghatta Metro Arterial Survey',
    category: 'pothole',
    categoryLabel: 'Pothole Defect',
    iconEmoji: '🚇',
    imageSrc: '/assets/civic_issues/bannerghatta_street_annotated.png',
    captureTime: 'Today, 10:45 AM',
    locationName: 'Bannerghatta Road Corridor (Ward 193)',
    ward: 'Ward 193 (Arakere - Hulimavu Corridor)',
    coordinates: '12.8980° N, 77.5991° E',
    locationId: 'bannerghatta',
    description: 'Arterial transit segment with clustered carriageway cratering directly along high-frequency BMTC bus lanes.',
    dimensions: 'Corridor Span: 1.2 km • 14 Defects Tagged',
    severity: 'Critical • P1',
    severityColor: '#EF4444',
    agencyOwner: 'BBMP Road Infrastructure & BMRCL',
    verificationLevel: 1,
    initialStatus: 'Level 1: Orthomosaic Camera Stitched',
    verifiedStatus: 'Level 2: Citizen Verified • Rapid Pothole Jetpatcher Order #JP-8812',
    aiConfidence: '98.1%',
  },
  {
    id: 'instant-jayanagar-grid',
    assetId: 'GARBAGE_DUMP',
    title: 'Jayanagar 4th Block Corridor Survey',
    category: 'garbage',
    categoryLabel: 'Garbage Dump',
    iconEmoji: '🏢',
    imageSrc: '/assets/civic_issues/jayanagar_street_annotated.png',
    captureTime: 'Today, 07:50 AM',
    locationName: 'Jayanagar 4th Block Commercial Grid',
    ward: 'Ward 153 (Jayanagar 4th T Block)',
    coordinates: '12.9288° N, 77.5830° E',
    locationId: 'jayanagar',
    description: 'Pedestrian sidewalk encroachment and recurring waste accumulation along mixed commercial promenade.',
    dimensions: 'Footpath Stretch: 850m • Pedestrian Clearance 42%',
    severity: 'High • P1 Sanitary',
    severityColor: '#F97316',
    agencyOwner: 'BBMP Solid Waste Management (SWM)',
    verificationLevel: 1,
    initialStatus: 'Level 1: Street View Survey Stitched',
    verifiedStatus: 'Level 2: Citizen Verified • Marshals Assigned for Spot-Fine & Clearance',
    aiConfidence: '97.2%',
  },
  {
    id: 'instant-koramangala-drainage',
    assetId: 'MANHOLE',
    title: 'Koramangala 11th Main Sewer Offset',
    category: 'manhole',
    categoryLabel: 'Manhole Cover',
    iconEmoji: '🌊',
    imageSrc: '/assets/civic_issues/koramangala_street_annotated.png',
    captureTime: 'Yesterday, 03:30 PM',
    locationName: '11th Main Road, Koramangala',
    ward: 'Ward 151 (Koramangala Commercial)',
    coordinates: '12.9344° N, 77.6253° E',
    locationId: 'koramangala',
    description: 'Sub-surface storm runoff junction with protruding chamber collars causing monsoon road flooding risks.',
    dimensions: 'Corridor Stretch: 600m • 3 Sluice Inundation Points',
    severity: 'Severe • P2',
    severityColor: '#8B5CF6',
    agencyOwner: 'BWSSB & SWD Engineering Cell',
    verificationLevel: 1,
    initialStatus: 'Level 1: Corridor Telemetry Stitched',
    verifiedStatus: 'Level 2: Citizen Verified • Heavy Desilting Machine Dispatched',
    aiConfidence: '96.8%',
  },
  {
    id: 'instant-roadway-degradation',
    assetId: 'POTHOLE',
    title: 'Arterial Bitumen Aggregate Breakdown',
    category: 'pothole',
    categoryLabel: 'Pothole Defect',
    iconEmoji: '🚧',
    imageSrc: '/assets/civic_issues/roadway_degradation_survey.jpg',
    captureTime: 'Today, 11:05 AM',
    locationName: 'Outer Ring Road, Bellandur Corridor',
    ward: 'Ward 150 (Bellandur Arterial)',
    coordinates: '12.9312° N, 77.6845° E',
    locationId: 'bannerghatta',
    description: 'High-speed carriageway asphalt surface peeling under heavy axle commercial vehicle movement. Sub-grade exposure.',
    dimensions: 'Depth: 4.8 cm • Surface Stripping: 3.2m',
    severity: 'Critical • P1',
    severityColor: '#EF4444',
    agencyOwner: 'BBMP Major Roads Division',
    verificationLevel: 1,
    initialStatus: 'Level 1: High-Speed Profilometer Captured',
    verifiedStatus: 'Level 2: Citizen Verified • Milling & Hot-Mix Resurfacing Queued',
    aiConfidence: '98.7%',
  },
  {
    id: 'instant-street-drainage',
    assetId: 'MANHOLE',
    title: 'Stormwater Conduit & Curb Breakdown',
    category: 'manhole',
    categoryLabel: 'Manhole Cover',
    iconEmoji: '🌧️',
    imageSrc: '/assets/civic_issues/street_drainage_survey.jpeg',
    captureTime: 'Yesterday, 05:40 PM',
    locationName: '100ft Road, Indiranagar, Bengaluru',
    ward: 'Ward 112 (Domlur - Indiranagar)',
    coordinates: '12.9719° N, 77.6412° E',
    locationId: 'koramangala',
    description: 'Collapsed curb stone channel with sediment siltation blocking direct surface runoff into primary stormwater conduit.',
    dimensions: 'Curb Collapse: 4.5m • Silt Blockage: 12cm',
    severity: 'High • P2 Drainage',
    severityColor: '#0EA5E9',
    agencyOwner: 'BBMP Stormwater Drains (SWD)',
    verificationLevel: 1,
    initialStatus: 'Level 1: Monsoon Preparedness Survey Logged',
    verifiedStatus: 'Level 2: Citizen Verified • Conduit Reconstruction Dispatched',
    aiConfidence: '97.9%',
  },
];

interface CivicIssueImageVisualizerProps {
  onAssetVerified?: (assetId: string, updatedStatus: string) => void;
  onSwitchTo3DTwin?: (locationId: string) => void;
}

export const CivicIssueImageVisualizer: React.FC<CivicIssueImageVisualizerProps> = ({
  onAssetVerified,
  onSwitchTo3DTwin,
}) => {
  const { addPoints } = useWallet();
  const { flagDefect, unflagDefect, getFlagCount, isFlaggedByMe } = useFlagSync();
  const carouselRef = useRef<HTMLDivElement>(null);

  const [activeIndex, setActiveIndex] = useState(0);
  const [verifiedMap, setVerifiedMap] = useState<Record<string, boolean>>({});
  const [verifyingId, setVerifyingId] = useState<string | null>(null);
  const portalRole = (typeof window !== 'undefined' && localStorage.getItem('urbansetu_portal_role') as 'citizen' | 'admin') || 'citizen';
  const [surveyModalPhoto, setSurveyModalPhoto] = useState<InstantCivicPhoto | null>(null);
  const [surveyNotes, setSurveyNotes] = useState('');
  const [isSubmittingSurvey, setIsSubmittingSurvey] = useState(false);

  // Initialize verified map from localStorage if previously verified
  useEffect(() => {
    try {
      const stored = localStorage.getItem('urbansetu_survey_issues');
      if (stored) {
        const issues = JSON.parse(stored);
        const map: Record<string, boolean> = {};
        issues.forEach((iss: any) => {
          if (iss.photoId) map[iss.photoId] = true;
          if (iss.assetId) {
            INSTANT_CIVIC_COLLECTION.forEach((p) => {
              if (p.assetId === iss.assetId) map[p.id] = true;
            });
          }
        });
        setVerifiedMap((prev) => ({ ...prev, ...map }));
      }
    } catch {}
  }, []);

  const handleCreateSurveyIssue = (photo: InstantCivicPhoto) => {
    setIsSubmittingSurvey(true);
    setTimeout(() => {
      const issueId = `SRV-${Date.now().toString().slice(-4)}`;
      const newIssue = {
        id: issueId,
        photoId: photo.id,
        assetId: photo.assetId,
        title: photo.title,
        category: photo.category,
        locationName: photo.locationName,
        ward: photo.ward,
        coordinates: photo.coordinates,
        imageSrc: photo.imageSrc,
        status: 'CITIZEN_SURVEY_VERIFIED',
        statusLabel: 'Citizen Survey Verified • Work Order Dispatched',
        timestamp: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
        notes: surveyNotes || 'Confirmed ground defect during citizen route survey.',
        karmaAwarded: 15,
      };

      // 1. Store survey issue in localStorage
      try {
        const existing = JSON.parse(localStorage.getItem('urbansetu_survey_issues') || '[]');
        existing.unshift(newIssue);
        localStorage.setItem('urbansetu_survey_issues', JSON.stringify(existing));
      } catch {}

      // 2. Update linked Digital Twin asset status in localStorage
      try {
        const twinAssets = JSON.parse(localStorage.getItem('urbansetu_verified_assets') || '{}');
        twinAssets[photo.assetId] = {
          status: 'Citizen Survey Verified • Work Order Dispatched',
          verifiedAt: new Date().toISOString(),
          surveyIssueId: issueId,
          surveyCount: (twinAssets[photo.assetId]?.surveyCount || 1) + 1,
          photoSrc: photo.imageSrc,
        };
        localStorage.setItem('urbansetu_verified_assets', JSON.stringify(twinAssets));
      } catch {}

      // 3. Award +15 Karma points
      addPoints(15);

      // 4. Mark verified locally
      setVerifiedMap((prev) => ({ ...prev, [photo.id]: true }));

      // 5. Notify parent & broadcast to 3D Digital Twin and Admin portal
      onAssetVerified?.(photo.assetId, 'Citizen Survey Verified • Work Order Dispatched');
      window.dispatchEvent(
        new CustomEvent('urbansetu_survey_issue_logged', { detail: newIssue })
      );
      window.dispatchEvent(
        new CustomEvent('urbansetu_asset_updated', {
          detail: {
            assetId: photo.assetId,
            status: 'Citizen Survey Verified • Work Order Dispatched',
            surveyIssueId: issueId,
          },
        })
      );

      // 6. Confetti
      try {
        confetti({
          particleCount: 90,
          spread: 80,
          origin: { y: 0.5 },
          colors: ['#0D9488', '#F59E0B', '#10B981', '#3B82F6'],
        });
      } catch {}

      setIsSubmittingSurvey(false);
      setSurveyModalPhoto(null);
      setSurveyNotes('');
      setToastMessage(
        `🎉 Survey Issue #${issueId} created! 3D Twin Asset synchronized with BBMP dispatch (+15 Karma)`
      );
      setTimeout(() => setToastMessage(null), 5000);
    }, 600);
  };

  const [inspectModalPhoto, setInspectModalPhoto] = useState<InstantCivicPhoto | null>(null);
  const [toastMessage, setToastMessage] = useState<string | null>(null);

  const scrollToIndex = (index: number) => {
    if (!carouselRef.current) return;
    const container = carouselRef.current;
    const child = container.children[index] as HTMLElement;
    if (child) {
      const targetLeft = child.offsetLeft - container.offsetLeft;
      container.scrollTo({ left: targetLeft, behavior: 'smooth' });
      setActiveIndex(index);
    }
  };

  const handleScroll = () => {
    if (!carouselRef.current) return;
    const container = carouselRef.current;
    const scrollPosition = container.scrollLeft;

    let closestIndex = 0;
    let minDiff = Infinity;
    for (let i = 0; i < container.children.length; i++) {
      const child = container.children[i] as HTMLElement;
      const diff = Math.abs((child.offsetLeft - container.offsetLeft) - scrollPosition);
      if (diff < minDiff) {
        minDiff = diff;
        closestIndex = i;
      }
    }
    if (closestIndex !== activeIndex) {
      setActiveIndex(closestIndex);
    }
  };

  const handlePrev = () => {
    const prev = Math.max(0, activeIndex - 1);
    scrollToIndex(prev);
  };

  const handleNext = () => {
    const next = Math.min(INSTANT_CIVIC_COLLECTION.length - 1, activeIndex + 1);
    scrollToIndex(next);
  };

  const handleVerify = (photo: InstantCivicPhoto) => {
    if (verifiedMap[photo.id] || verifyingId) return;

    setVerifyingId(photo.id);

    setTimeout(() => {
      setVerifiedMap((prev) => ({ ...prev, [photo.id]: true }));
      setVerifyingId(null);

      // Award 25 Karma points
      addPoints(25);

      // Celebration Confetti
      try {
        confetti({
          particleCount: 80,
          spread: 70,
          origin: { y: 0.6 },
          colors: ['#10B981', '#0EA5E9', '#F59E0B'],
        });
      } catch {}

      // Notify parent to update asset in 3D digital twin
      onAssetVerified?.(photo.assetId, photo.verifiedStatus);

      setToastMessage(`🎉 Level 2 Verified! +25 Karma awarded for ${photo.title}`);
      setTimeout(() => setToastMessage(null), 4500);
    }, 600);
  };

  return (
    <div className="space-y-3">
      {/* 1. TOP HEADER & PAGER BAR */}
      <div className="bg-[#0B1528] rounded-2xl p-2.5 px-3 border border-white/10 shadow-lg flex items-center justify-between">
        <div className="flex items-center gap-2">
          <div className="w-7 h-7 rounded-lg bg-teal-500/20 border border-teal-500/40 flex items-center justify-center text-teal-400">
            <Camera className="w-3.5 h-3.5" />
          </div>
          <div>
            <div className="flex items-center gap-1.5">
              <h2 className="text-xs font-bold text-white tracking-wide">
                INSTANT CIVIC DEFECTS
              </h2>
              <span className="w-1.5 h-1.5 rounded-full bg-emerald-400 animate-pulse" />
            </div>
            <p className="text-[10px] text-slate-400">
              Raw ground photos • Swipe sideways to inspect
            </p>
          </div>
        </div>

        {/* Navigation Arrows & Counter */}
        <div className="flex items-center gap-1.5">
          <button
            onClick={handlePrev}
            disabled={activeIndex === 0}
            className="w-7 h-7 rounded-lg bg-[#15233D] hover:bg-slate-700 disabled:opacity-40 disabled:hover:bg-[#15233D] text-white flex items-center justify-center transition-all cursor-pointer border border-white/10"
            title="Previous Defect"
          >
            <ChevronLeft className="w-4 h-4" />
          </button>

          <span className="px-2 py-0.5 rounded-md bg-teal-500/15 border border-teal-500/30 text-teal-300 font-mono text-[10px] font-bold whitespace-nowrap">
            {activeIndex + 1} / {INSTANT_CIVIC_COLLECTION.length}
          </span>

          <button
            onClick={handleNext}
            disabled={activeIndex === INSTANT_CIVIC_COLLECTION.length - 1}
            className="w-7 h-7 rounded-lg bg-[#15233D] hover:bg-slate-700 disabled:opacity-40 disabled:hover:bg-[#15233D] text-white flex items-center justify-center transition-all cursor-pointer border border-white/10"
            title="Next Defect"
          >
            <ChevronRight className="w-4 h-4" />
          </button>
        </div>
      </div>

      {/* Toast Alert */}
      {toastMessage && (
        <div className="p-2.5 rounded-xl bg-gradient-to-r from-emerald-600 to-teal-600 text-white text-xs font-bold flex items-center justify-between shadow-xl animate-bounce">
          <div className="flex items-center gap-2">
            <Sparkles className="w-4 h-4 text-amber-300" />
            <span>{toastMessage}</span>
          </div>
          <button onClick={() => setToastMessage(null)} className="p-0.5 hover:bg-white/20 rounded">
            <X className="w-3.5 h-3.5" />
          </button>
        </div>
      )}

      {/* 2. HORIZONTAL STORY / CATEGORY PILLS BAR */}
      <div className="flex items-center gap-1.5 overflow-x-auto scrollbar-none pb-0.5">
        {INSTANT_CIVIC_COLLECTION.map((photo, idx) => {
          const isActive = idx === activeIndex;
          const isVerified = !!verifiedMap[photo.id];
          return (
            <button
              key={photo.id}
              onClick={() => scrollToIndex(idx)}
              className={`flex items-center gap-1.5 px-2.5 py-1 rounded-full text-[10.5px] font-bold transition-all cursor-pointer shrink-0 border ${
                isActive
                  ? 'bg-urbanTeal text-white border-teal-300/40 shadow-sm ring-1 ring-teal-400/40'
                  : 'bg-[#0B1528] text-slate-300 hover:text-white border-white/10 hover:border-white/20'
              }`}
            >
              <span>{photo.iconEmoji}</span>
              <span>{photo.categoryLabel}</span>
              {isVerified && <Check className="w-2.5 h-2.5 text-emerald-300 stroke-[3]" />}
            </button>
          );
        })}
      </div>

      {/* 3. HORIZONTAL SWIPING CAROUSEL (Full cards side-by-side: Photo on top, little details down below) */}
      <div
        ref={carouselRef}
        onScroll={handleScroll}
        className="flex gap-3 overflow-x-auto snap-x snap-mandatory scrollbar-none scroll-smooth pb-1 -mx-0.5 px-0.5"
        style={{ scrollSnapType: 'x mandatory' }}
      >
        {INSTANT_CIVIC_COLLECTION.map((photo, idx) => {
          const isVerified = !!verifiedMap[photo.id];
          const isVerifying = verifyingId === photo.id;
          const flagCount = getFlagCount(photo.assetId);
          const flaggedByMe = isFlaggedByMe(photo.assetId);

          return (
            <div
              key={photo.id}
              className="w-[92%] sm:w-[94%] shrink-0 snap-center rounded-2xl overflow-hidden bg-[#0B1528] border border-white/15 shadow-2xl flex flex-col text-white transition-transform"
            >
              {/* --- PHOTO ON TOP --- */}
              <div
                className="relative aspect-[16/10] w-full bg-black overflow-hidden group cursor-pointer"
                onClick={() => setSurveyModalPhoto(photo)}
                title="Click image to log this issue into Civic Survey"
              >
                <img
                  src={photo.imageSrc}
                  alt={photo.title}
                  className="w-full h-full object-cover transition-transform duration-500 group-hover:scale-105"
                />

                {/* Photo Top Gradient */}
                <div className="absolute inset-0 bg-gradient-to-b from-black/60 via-transparent to-black/80 pointer-events-none" />

                {/* Top-Left: Live Capture Badge */}
                <div className="absolute top-2.5 left-2.5 bg-black/75 backdrop-blur-md px-2 py-0.5 rounded-full text-[9.5px] font-mono text-white flex items-center gap-1.5 border border-white/10">
                  <span className="w-1.5 h-1.5 rounded-full bg-emerald-400 animate-pulse" />
                  <span className="font-bold">LIVE CAPTURE</span>
                  <span className="text-slate-400">({photo.captureTime})</span>
                </div>

                {/* Top-Right: Fullscreen & Verification Status */}
                <div className="absolute top-2.5 right-2.5 flex items-center gap-1.5">
                  {isVerified && (
                    <div className="bg-emerald-600/90 backdrop-blur-md text-white px-2 py-0.5 rounded-full text-[9px] font-bold flex items-center gap-1 border border-emerald-400/40 shadow-sm">
                      <Check className="w-2.5 h-2.5 stroke-[3]" />
                      <span>SURVEY LOGGED</span>
                    </div>
                  )}

                  <button
                    onClick={(e) => {
                      e.stopPropagation();
                      setInspectModalPhoto(photo);
                    }}
                    className="w-7 h-7 rounded-full bg-black/60 hover:bg-black/80 backdrop-blur-md border border-white/20 flex items-center justify-center text-white transition-all cursor-pointer"
                    title="Fullscreen Ground Photo"
                  >
                    <Maximize2 className="w-3.5 h-3.5" />
                  </button>
                </div>

                {/* Center Click Hint Pill */}
                <div className="absolute inset-0 flex items-center justify-center pointer-events-none opacity-0 group-hover:opacity-100 transition-opacity">
                  <div className="bg-teal-900/90 backdrop-blur-md border border-teal-400/60 px-3 py-1.5 rounded-full text-white text-[11px] font-bold flex items-center gap-1.5 shadow-xl animate-pulse">
                    <FileText className="w-3.5 h-3.5 text-teal-300" />
                    <span>Click to Log in Survey (+15 Karma)</span>
                  </div>
                </div>

                {/* Bottom-Left: Coordinates Pin */}
                <div className="absolute bottom-2.5 left-2.5 bg-black/75 backdrop-blur-md px-2 py-1 rounded-md text-[10px] text-slate-200 flex items-center gap-1.5 border border-white/10">
                  <MapPin className="w-3 h-3 text-rose-400 shrink-0" />
                  <span className="font-mono">{photo.coordinates}</span>
                </div>

                {/* Bottom-Right: Severity Badge */}
                <div
                  className="absolute bottom-2.5 right-2.5 text-[9.5px] font-black uppercase px-2 py-0.5 rounded-md text-white shadow-md border border-white/20"
                  style={{ backgroundColor: photo.severityColor }}
                >
                  {photo.severity}
                </div>
              </div>

              {/* --- DOWN: LITTLE DETAILS OF IT --- */}
              <div className="p-3.5 space-y-2.5 bg-[#0B1528]">
                {/* Title and Category Header */}
                <div className="flex items-start justify-between gap-2">
                  <div className="flex items-start gap-2.5">
                    <div
                      className="w-9 h-9 rounded-xl flex items-center justify-center text-lg shrink-0 shadow-md mt-0.5"
                      style={{
                        backgroundColor: `${photo.severityColor}22`,
                        border: `1.5px solid ${photo.severityColor}`,
                      }}
                    >
                      {photo.iconEmoji}
                    </div>

                    <div>
                      <div className="flex items-center gap-1.5 flex-wrap">
                        <h3 className="text-sm font-bold text-white leading-tight">
                          {photo.title}
                        </h3>
                        <span
                          className="text-[9px] font-extrabold uppercase px-1.5 py-0.2 rounded text-white"
                          style={{ backgroundColor: photo.severityColor }}
                        >
                          {photo.categoryLabel}
                        </span>
                      </div>

                      <div className="flex items-center gap-1 text-[11px] text-teal-300 font-medium mt-0.5 flex-wrap">
                        <span className="flex items-center gap-1">
                          <MapPin className="w-3 h-3 text-rose-400 shrink-0" />
                          <span>{photo.locationName}</span>
                        </span>
                        <span className="text-slate-500">•</span>
                        <span className="text-slate-400 text-[10px]">{photo.ward}</span>
                      </div>
                    </div>
                  </div>
                </div>

                {/* Technical Description */}
                <p className="text-xs text-slate-300 bg-[#15233D] p-2.5 rounded-xl border border-white/5 leading-relaxed">
                  {photo.description}
                </p>

                {/* Compact Spec Chips */}
                <div className="grid grid-cols-2 gap-2 text-xs">
                  <div className="bg-[#15233D] p-2 rounded-lg border border-white/5">
                    <span className="text-[9.5px] text-slate-400 uppercase font-semibold block">
                      Dimensions / Extent
                    </span>
                    <span className="font-bold text-slate-200 text-[11px] mt-0.5 block truncate">
                      {photo.dimensions}
                    </span>
                  </div>

                  <div className="bg-[#15233D] p-2 rounded-lg border border-white/5">
                    <span className="text-[9.5px] text-slate-400 uppercase font-semibold block">
                      Agency Responsible
                    </span>
                    <span className="font-bold text-slate-200 text-[11px] mt-0.5 block truncate">
                      {photo.agencyOwner}
                    </span>
                  </div>
                </div>

                {/* Verification Pipeline Stepper Strip */}
                <div className="p-2.5 rounded-xl bg-[#15233D] border border-white/10 space-y-1.5">
                  <div className="flex items-center justify-between text-xs">
                    <span className="text-[9.5px] text-slate-400 uppercase font-bold tracking-wider">
                      Verification Status
                    </span>
                    <span className="text-[10.5px] font-bold text-teal-400 flex items-center gap-1">
                      <ShieldCheck className="w-3.5 h-3.5" />
                      AI Match: {photo.aiConfidence}
                    </span>
                  </div>

                  <div className="grid grid-cols-3 gap-1 pt-0.5">
                    <div className="bg-emerald-600/30 border border-emerald-500/50 p-1 rounded text-center">
                      <div className="text-[9px] font-bold text-emerald-400">Level 1</div>
                      <div className="text-[8px] text-slate-300">Ground Logged</div>
                    </div>

                    <div
                      className={`p-1 rounded text-center border transition-all ${
                        isVerified
                          ? 'bg-emerald-600/30 border-emerald-500/50 text-emerald-400'
                          : 'bg-amber-500/20 border-amber-500/40 text-amber-300'
                      }`}
                    >
                      <div className="text-[9px] font-bold">Level 2</div>
                      <div className="text-[8px] text-slate-300">
                        {isVerified ? 'Citizen Verified' : 'Awaiting Citizen'}
                      </div>
                    </div>

                    <div
                      className={`p-1 rounded text-center border transition-all ${
                        isVerified
                          ? 'bg-blue-600/30 border-blue-500/50 text-blue-300'
                          : 'bg-slate-800/40 border-white/5 text-slate-500'
                      }`}
                    >
                      <div className="text-[9px] font-bold">Level 3</div>
                      <div className="text-[8px] text-slate-400">
                        {isVerified ? 'Work Order Issued' : 'Municipal Action'}
                      </div>
                    </div>
                  </div>

                  <div
                    className={`text-[10.5px] font-bold pt-0.5 ${
                      isVerified ? 'text-emerald-400' : 'text-amber-400'
                    }`}
                  >
                    {isVerified ? photo.verifiedStatus : photo.initialStatus}
                  </div>
                </div>

                {/* Action Buttons Row */}
                <div className="space-y-2 pt-1">
                  <div className="grid grid-cols-2 gap-2">
                    {/* 1. Flag / Unflag Defect Button */}
                    <button
                      onClick={() => {
                        if (flaggedByMe) {
                          unflagDefect(photo.assetId);
                          setToastMessage(`🏳️ Defect unflagged. Flag removed from BBMP triage.`);
                        } else {
                          flagDefect(photo.assetId);
                          addPoints(10);
                          setToastMessage(`🚩 Defect marked! Flag count updated live for BBMP audit (+10 Karma)`);
                        }
                        setTimeout(() => setToastMessage(null), 4000);
                      }}
                      className={`h-10 rounded-xl font-bold text-[11px] flex items-center justify-center gap-1.5 border transition-all active:scale-95 cursor-pointer ${
                        flaggedByMe
                          ? 'bg-rose-950/80 border-rose-500 text-rose-300 hover:bg-rose-900/80 shadow-inner'
                          : 'bg-rose-600 hover:bg-rose-500 border-rose-400 text-white shadow-md shadow-rose-950/40'
                      }`}
                      title={flaggedByMe ? 'Click to unflag this defect' : 'Click to flag this defect'}
                    >
                      <Flag className="w-3.5 h-3.5 fill-current shrink-0" />
                      <span className="truncate">
                        {flaggedByMe
                          ? `🚩 Flagged (${flagCount}) • Unflag`
                          : `🚩 Flag Defect (${flagCount})`}
                      </span>
                    </button>

                    {/* 2. Admin 3D Twin View or Citizen Survey Action */}
                    {portalRole === 'admin' && onSwitchTo3DTwin ? (
                      <button
                        onClick={() => onSwitchTo3DTwin(photo.locationId)}
                        className="h-10 rounded-xl font-bold text-[11px] flex items-center justify-center gap-1.5 bg-[#1E293B] hover:bg-slate-700 text-teal-300 border border-teal-500/30 transition-all active:scale-95 cursor-pointer shadow-sm truncate px-2"
                        title="Open in Executive 3D Twin"
                      >
                        <Layers className="w-3.5 h-3.5 shrink-0" />
                        <span>View in 3D Twin</span>
                      </button>
                    ) : (
                      <button
                        onClick={() => setSurveyModalPhoto(photo)}
                        className="h-10 rounded-xl font-bold text-[11px] flex items-center justify-center gap-1.5 bg-teal-950/70 hover:bg-teal-900/80 text-teal-300 border border-teal-500/40 transition-all active:scale-95 cursor-pointer shadow-sm truncate px-2"
                        title="Click image to create a survey issue"
                      >
                        <FileText className="w-3.5 h-3.5 shrink-0 text-amber-300" />
                        <span>Create Survey Issue</span>
                      </button>
                    )}
                  </div>

                  {/* 3. Level 2 Citizen Verification Button */}
                  <button
                    onClick={() => setSurveyModalPhoto(photo)}
                    disabled={isVerifying || isVerified}
                    className={`w-full h-10 rounded-xl font-bold text-xs flex items-center justify-center gap-2 shadow-lg transition-all active:scale-98 cursor-pointer ${
                      isVerified
                        ? 'bg-emerald-600/70 text-white cursor-default'
                        : 'bg-urbanTeal hover:bg-teal-600 text-white shadow-teal-900/40 hover:shadow-teal-900/70'
                    }`}
                  >
                    {isVerifying ? (
                      <div className="flex items-center gap-2">
                        <div className="w-3.5 h-3.5 border-2 border-white border-t-transparent rounded-full animate-spin" />
                        <span>Logging Survey Issue...</span>
                      </div>
                    ) : isVerified ? (
                      <div className="flex items-center gap-2">
                        <CheckCircle2 className="w-4 h-4 text-white" />
                        <span>Survey Logged & Twin Updated (+15 Karma)</span>
                      </div>
                    ) : (
                      <div className="flex items-center gap-2">
                        <Award className="w-4 h-4 text-amber-300" />
                        <span>Log Defect in Survey (+15 Karma)</span>
                      </div>
                    )}
                  </button>
                </div>
              </div>
            </div>
          );
        })}
      </div>

      {/* 4. CAROUSEL DOTS & SWIPE HINT */}
      <div className="flex flex-col items-center gap-1.5 pt-1">
        <div className="flex items-center gap-2">
          {INSTANT_CIVIC_COLLECTION.map((_, idx) => (
            <button
              key={idx}
              onClick={() => scrollToIndex(idx)}
              className={`h-2 rounded-full transition-all duration-300 cursor-pointer ${
                idx === activeIndex
                  ? 'w-6 bg-teal-400'
                  : 'w-2 bg-slate-600 hover:bg-slate-400'
              }`}
              title={`Jump to Defect ${idx + 1}`}
            />
          ))}
        </div>
        <p className="text-[10px] text-slate-400 text-center font-mono">
          👈 Swipe sideways or tap image to log directly in survey 👉
        </p>
      </div>

      {/* CITIZEN SURVEY ISSUE CREATION MODAL */}
      {surveyModalPhoto && (
        <div className="fixed inset-0 z-50 bg-black/85 backdrop-blur-md flex items-end sm:items-center justify-center p-3 animate-fade-in">
          <div className="relative max-w-lg w-full bg-[#0B1528] rounded-2xl border border-teal-500/40 overflow-hidden shadow-2xl flex flex-col max-h-[90vh]">
            {/* Modal Header */}
            <div className="flex items-center justify-between p-3.5 border-b border-white/10 bg-[#15233D]">
              <div className="flex items-center gap-2">
                <div className="w-8 h-8 rounded-xl bg-teal-500/20 border border-teal-500/40 flex items-center justify-center text-teal-400">
                  <FileText className="w-4 h-4" />
                </div>
                <div>
                  <h3 className="text-xs font-bold text-white leading-tight">
                    Log Issue in Civic Survey
                  </h3>
                  <p className="text-[10px] text-teal-300 font-mono">
                    Ward Route Survey Verification • (+15 Karma)
                  </p>
                </div>
              </div>
              <button
                onClick={() => setSurveyModalPhoto(null)}
                className="w-7 h-7 rounded-full bg-white/10 hover:bg-white/20 flex items-center justify-center text-white cursor-pointer"
              >
                <X className="w-4 h-4" />
              </button>
            </div>

            {/* Modal Scrollable Body */}
            <div className="p-4 space-y-3.5 overflow-y-auto">
              {/* Photo Preview Thumbnail */}
              <div className="relative aspect-[16/9] w-full rounded-xl overflow-hidden border border-white/10 bg-black">
                <img
                  src={surveyModalPhoto.imageSrc}
                  alt={surveyModalPhoto.title}
                  className="w-full h-full object-cover"
                />
                <div className="absolute top-2 left-2 bg-black/75 px-2 py-0.5 rounded-full text-[9px] text-white font-mono flex items-center gap-1 border border-white/15">
                  <span className="w-1.5 h-1.5 rounded-full bg-emerald-400 animate-pulse" />
                  <span>{surveyModalPhoto.categoryLabel}</span>
                </div>
                <div
                  className="absolute bottom-2 right-2 px-2 py-0.5 rounded text-[9px] font-bold text-white border border-white/20"
                  style={{ backgroundColor: surveyModalPhoto.severityColor }}
                >
                  {surveyModalPhoto.severity}
                </div>
              </div>

              {/* Defect Context */}
              <div className="space-y-1">
                <h4 className="text-sm font-bold text-white">
                  {surveyModalPhoto.title}
                </h4>
                <div className="flex items-center gap-1.5 text-xs text-teal-300">
                  <MapPin className="w-3.5 h-3.5 text-rose-400 shrink-0" />
                  <span>{surveyModalPhoto.locationName}</span>
                </div>
                <p className="text-[11px] text-slate-300 mt-1 bg-[#15233D] p-2.5 rounded-xl border border-white/5 leading-relaxed">
                  {surveyModalPhoto.description}
                </p>
              </div>

              {/* Telemetry specs */}
              <div className="grid grid-cols-2 gap-2 text-xs">
                <div className="p-2 rounded-lg bg-[#15233D] border border-white/5">
                  <span className="text-[9.5px] text-slate-400 block uppercase">Geometry</span>
                  <span className="font-bold text-white text-[11px] mt-0.5 block truncate">
                    {surveyModalPhoto.dimensions}
                  </span>
                </div>
                <div className="p-2 rounded-lg bg-[#15233D] border border-white/5">
                  <span className="text-[9.5px] text-slate-400 block uppercase">Coordinates</span>
                  <span className="font-mono font-bold text-teal-300 text-[11px] mt-0.5 block truncate">
                    {surveyModalPhoto.coordinates}
                  </span>
                </div>
              </div>

              {/* Survey Note / Citizen observation */}
              <div className="space-y-1">
                <label className="text-[11px] font-bold text-slate-300 block">
                  Citizen Field Observation Notes (Optional):
                </label>
                <textarea
                  value={surveyNotes}
                  onChange={(e) => setSurveyNotes(e.target.value)}
                  placeholder="e.g., Waterlogging observed, vehicle traffic slowing down on center lane..."
                  rows={2}
                  className="w-full bg-[#15233D] border border-white/10 rounded-xl p-2.5 text-xs text-white placeholder-slate-500 focus:outline-none focus:border-teal-400 resize-none"
                />
              </div>

              {/* Digital Twin Synchronization Notice */}
              <div className="p-2.5 rounded-xl bg-teal-950/60 border border-teal-500/30 text-teal-300 text-[11px] flex items-center gap-2">
                <Sparkles className="w-4 h-4 text-amber-300 shrink-0" />
                <span>
                  Logging this issue immediately updates the BBMP 3D Digital Twin and dispatches a verification ticket.
                </span>
              </div>
            </div>

            {/* Modal Footer CTA */}
            <div className="p-3.5 border-t border-white/10 bg-[#15233D] flex items-center gap-2.5">
              <button
                onClick={() => setSurveyModalPhoto(null)}
                className="px-3.5 py-2.5 rounded-xl border border-white/10 text-slate-300 hover:text-white text-xs font-bold transition-all cursor-pointer"
              >
                Cancel
              </button>
              <button
                onClick={() => handleCreateSurveyIssue(surveyModalPhoto)}
                disabled={isSubmittingSurvey}
                className="flex-1 py-2.5 rounded-xl bg-urbanTeal hover:bg-teal-600 disabled:opacity-50 text-white font-bold text-xs flex items-center justify-center gap-2 shadow-lg shadow-teal-950/50 transition-all cursor-pointer active:scale-98"
              >
                {isSubmittingSurvey ? (
                  <div className="flex items-center gap-2">
                    <div className="w-3.5 h-3.5 border-2 border-white border-t-transparent rounded-full animate-spin" />
                    <span>Synchronizing 3D Twin...</span>
                  </div>
                ) : (
                  <div className="flex items-center gap-2">
                    <Send className="w-3.5 h-3.5" />
                    <span>Create Survey Issue (+15 Karma)</span>
                  </div>
                )}
              </button>
            </div>
          </div>
        </div>
      )}

      {/* FULL-RES PROOF INSPECTION MODAL */}
      {inspectModalPhoto && (
        <div className="fixed inset-0 z-50 bg-black/90 backdrop-blur-md flex items-center justify-center p-4 animate-fade-in">
          <div className="relative max-w-2xl w-full bg-[#0B1528] rounded-2xl border border-white/20 overflow-hidden shadow-2xl">
            <div className="flex items-center justify-between p-3.5 border-b border-white/10 bg-[#15233D]">
              <div className="flex items-center gap-2">
                <Camera className="w-4 h-4 text-teal-400" />
                <h4 className="text-xs font-bold text-white">
                  Ground Truth Photo: {inspectModalPhoto.title}
                </h4>
              </div>
              <button
                onClick={() => setInspectModalPhoto(null)}
                className="w-7 h-7 rounded-full bg-white/10 hover:bg-white/20 flex items-center justify-center text-white cursor-pointer"
              >
                <X className="w-4 h-4" />
              </button>
            </div>

            <div className="p-2 bg-black flex items-center justify-center">
              <img
                src={inspectModalPhoto.imageSrc}
                alt={inspectModalPhoto.title}
                className="w-full max-h-[70vh] object-contain rounded-lg"
              />
            </div>

            <div className="p-3 bg-[#0B1528] text-xs text-slate-300 flex items-center justify-between border-t border-white/10">
              <div className="flex items-center gap-1.5">
                <span className="w-2 h-2 rounded-full bg-emerald-400 animate-pulse" />
                <span>Raw Unedited Ground Capture • {inspectModalPhoto.captureTime}</span>
              </div>
              <span className="font-mono text-teal-400">{inspectModalPhoto.coordinates}</span>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
