import React, { useState, useRef, useEffect } from 'react';
import {
  MapPin,
  CheckCircle2,
  AlertTriangle,
  Trash2,
  Wrench,
  Award,
  Sparkles,
  Camera,
  Layers,
  ShieldCheck,
  Maximize2,
  X,
  Check,
  Clock,
  Flag,
  ChevronLeft,
  ChevronRight,
  Navigation,
  FileText,
  Send,
  ExternalLink,
  RotateCw
} from 'lucide-react';
import confetti from 'canvas-confetti';
import { CivicFloatingToast } from '../common/CivicFloatingToast';
import { useWallet } from '../../context/WalletContext';
import { useFlagSync } from '../../context/FlagSyncContext';
import { useLanguage } from '../../context/LanguageContext';
import { getTechnicalTerm } from '../../utils/technicalTranslations';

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
  environmentalImpact: string; // Option 2: Human-readable civic/environmental consequence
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
    locationName: '12th Main Road, Bannerghatta Arterial, Bengaluru',
    ward: 'Ward 193 (Arakere Arterial)',
    coordinates: '12.8984° N, 77.5996° E',
    locationId: 'bannerghatta',
    description: 'Deep waterlogged cavity formed under elevated metro viaduct. Causes autos and two-wheelers to swerve into oncoming traffic.',
    environmentalImpact: 'Causes deep water stagnation, mosquito breeding, and severe commuter two-wheeler skidding.',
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
    locationName: '12th Main Road, Jayanagar 4th Block, Bengaluru',
    ward: 'Ward 168 (Jayanagar Commercial)',
    coordinates: '12.9299° N, 77.5833° E',
    locationId: 'jayanagar',
    description: 'Debris and municipal solid waste obstructing pedestrian walkway. Creates health hazard and road constriction.',
    environmentalImpact: 'Causes solid waste leachate soil contamination, pedestrian footpath blockage, and stray animal foraging.',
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
    locationName: '11th Main Road, Koramangala 4th Block, Bengaluru',
    ward: 'Ward 151 (Koramangala Valley)',
    coordinates: '12.9344° N, 77.6271° E',
    locationId: 'koramangala',
    description: 'Cast-iron inspection chamber protruding +2.5cm above road surface with stagnant runoff backflow along carriageway.',
    environmentalImpact: 'Raw sewage overflow onto carriageway, toxic odor dispersion, and severe waterborne infection hazard.',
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
    locationName: '80ft Road, 6th Block Koramangala, Bengaluru',
    ward: 'Ward 151 (Koramangala Central)',
    coordinates: '12.9351° N, 77.6265° E',
    locationId: 'koramangala',
    description: 'Sub-base aggregate erosion with edge fracturing. Cavity widening after recent precipitation.',
    environmentalImpact: 'Asphalt stripping, sub-grade gravel displacement, and high-impact vehicular axle fatigue.',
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
    environmentalImpact: 'Severe arterial traffic bottleneck under metro viaduct with dangerous vehicle lane deflection.',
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
    environmentalImpact: 'Pedestrian promenade obstruction forcing elderly pedestrians onto high-speed vehicular roadway.',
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
    environmentalImpact: 'Monsoon backflow risk with ground water contamination along busy commercial boulevard.',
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
    environmentalImpact: 'Bitumen aggregate detachment creating dangerous projectile stone hazards for following vehicles.',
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
    environmentalImpact: 'Stormwater channel sedimentation causing sudden street inundation and flash ponding during rainfall.',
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


const getCategoryIcon = (category: string) => {
  switch (category) {
    case 'garbage':
      return <Trash2 className="w-5 h-5 text-emerald-400" />;
    case 'manhole':
      return <Layers className="w-5 h-5 text-teal-400" />;
    case 'patch_work':
      return <Wrench className="w-5 h-5 text-amber-400" />;
    case 'pothole':
    default:
      return <AlertTriangle className="w-5 h-5 text-rose-400" />;
  }
};

const getCategoryIconSmall = (category: string) => {
  switch (category) {
    case 'garbage':
      return <Trash2 className="w-3.5 h-3.5 text-emerald-400 shrink-0" />;
    case 'manhole':
      return <Layers className="w-3.5 h-3.5 text-teal-400 shrink-0" />;
    case 'patch_work':
      return <Wrench className="w-3.5 h-3.5 text-amber-400 shrink-0" />;
    case 'pothole':
    default:
      return <AlertTriangle className="w-3.5 h-3.5 text-rose-400 shrink-0" />;
  }
};

export const CivicIssueImageVisualizer: React.FC<CivicIssueImageVisualizerProps> = ({
  onAssetVerified,
  onSwitchTo3DTwin,
}) => {
  const { addPoints } = useWallet();
  const { flagDefect, unflagDefect, getFlagCount, isFlaggedByMe } = useFlagSync();
  const { language } = useLanguage();
  const carouselRef = useRef<HTMLDivElement>(null);

  const [activeIndex, setActiveIndex] = useState(0);
  const [verifiedMap, setVerifiedMap] = useState<Record<string, boolean>>({});
  const [verifyingId, setVerifyingId] = useState<string | null>(null);
  const portalRole = (typeof window !== 'undefined' && localStorage.getItem('urbansetu_portal_role') as 'citizen' | 'admin') || 'citizen';
  const [surveyModalPhoto, setSurveyModalPhoto] = useState<InstantCivicPhoto | null>(null);
  const [surveyNotes, setSurveyNotes] = useState('');
  const [refinedDescription, setRefinedDescription] = useState('');
  const [isSubmittingSurvey, setIsSubmittingSurvey] = useState(false);

  // Helper to fetch any previously logged municipal ticket for this photo or asset
  const getExistingIssueForPhoto = (photo: InstantCivicPhoto | null) => {
    if (!photo) return null;
    try {
      const stored = localStorage.getItem('urbansetu_survey_issues');
      if (stored) {
        const issues = JSON.parse(stored);
        return issues.find((iss: any) => iss.photoId === photo.id || iss.assetId === photo.assetId) || null;
      }
    } catch {}
    return null;
  };

  // When opening modal, initialize refined description
  const openSurveyModal = (photo: InstantCivicPhoto) => {
    const existing = getExistingIssueForPhoto(photo);
    setSurveyModalPhoto(photo);
    setRefinedDescription(existing?.description || photo.description);
    setSurveyNotes(existing?.notes || '');
  };

  // Initialize verified map from localStorage and dynamically sync on demo resets
  useEffect(() => {
    const syncVerifiedState = () => {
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
          setVerifiedMap(map);
        } else {
          setVerifiedMap({});
        }
      } catch {
        setVerifiedMap({});
      }
    };

    syncVerifiedState();
    window.addEventListener('urbansetu_demo_reset', syncVerifiedState);
    window.addEventListener('storage', syncVerifiedState);
    return () => {
      window.removeEventListener('urbansetu_demo_reset', syncVerifiedState);
      window.removeEventListener('storage', syncVerifiedState);
    };
  }, []);

  // Unlock single issue to test re-reporting
  const handleResetSingleIssue = (photo: InstantCivicPhoto) => {
    try {
      const stored = localStorage.getItem('urbansetu_survey_issues');
      if (stored) {
        const issues = JSON.parse(stored);
        const filtered = issues.filter((iss: any) => iss.photoId !== photo.id && iss.assetId !== photo.assetId);
        localStorage.setItem('urbansetu_survey_issues', JSON.stringify(filtered));
      }
      const twinAssets = JSON.parse(localStorage.getItem('urbansetu_verified_assets') || '{}');
      if (twinAssets[photo.assetId]) {
        delete twinAssets[photo.assetId];
        localStorage.setItem('urbansetu_verified_assets', JSON.stringify(twinAssets));
      }
      setVerifiedMap((prev) => {
        const next = { ...prev };
        delete next[photo.id];
        return next;
      });
      window.dispatchEvent(new CustomEvent('urbansetu_survey_issue_logged'));
      window.dispatchEvent(new CustomEvent('storage'));
    } catch {}
  };

  const handleCreateSurveyIssue = (photo: InstantCivicPhoto) => {
    setIsSubmittingSurvey(true);
    setTimeout(() => {
      const issueId = `SRV-${Date.now().toString().slice(-4)}`;
      const finalDescription = refinedDescription.trim() || photo.description;
      const newIssue = {
        id: issueId,
        photoId: photo.id,
        assetId: photo.assetId,
        title: photo.title,
        category: photo.category,
        locationName: photo.locationName,
        environmentalImpact: photo.environmentalImpact,
        ward: photo.ward,
        coordinates: photo.coordinates,
        imageSrc: photo.imageSrc,
        description: finalDescription,
        status: 'SUBMITTED', // Initial status
        hierarchyLevel: 'WARD_OFFICER_REVIEW',
        hierarchyStep: 1, // 1: Submitted / Ward Officer, 2: AEE Budget Sanction, 3: Sub-Division Execution, 4: Remediated
        statusLabel: 'Submitted ➔ Verified (Forwarded to Ward Officer)',
        timestamp: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
        notes: surveyNotes || 'Confirmed ground defect during citizen route survey.',
        karmaAwarded: 0,
        karmaPending: 15,
        karmaStatus: 'Pending Admin Resolution',
      };

      // 1. Store survey issue in localStorage
      try {
        const existing = JSON.parse(localStorage.getItem('urbansetu_survey_issues') || '[]');
        existing.unshift(newIssue);
        localStorage.setItem('urbansetu_survey_issues', JSON.stringify(existing));
      } catch {}

      // 2. Update linked Digital Twin asset record in localStorage
      // Record instantly updated with:
      // (a) The user's updated description
      // (b) The newly associated user image as additional corroborating evidence
      // (c) An updated review_status (transitioning from AI-Detected to Citizen-Verified)
      try {
        const twinAssets = JSON.parse(localStorage.getItem('urbansetu_verified_assets') || '{}');
        twinAssets[photo.assetId] = {
          status: 'Citizen-Verified',
          review_status: 'Citizen-Verified',
          userDescription: finalDescription,
          environmentalImpact: photo.environmentalImpact,
          verifiedAt: new Date().toISOString(),
          surveyIssueId: issueId,
          surveyCount: (twinAssets[photo.assetId]?.surveyCount || 1) + 1,
          photoSrc: photo.imageSrc,
          corroboratingImages: [
            ...(twinAssets[photo.assetId]?.corroboratingImages || []),
            photo.imageSrc,
          ],
        };
        localStorage.setItem('urbansetu_verified_assets', JSON.stringify(twinAssets));
      } catch {}

      // 3. Karma points (+15) unlocked strictly after municipal admin inspects, verifies, & closes issue
      // addPoints(15);

      // 4. Increment municipal flag count & mark verified locally
      try {
        flagDefect(photo.assetId);
      } catch (err) {
        console.warn('Flag sync error:', err);
      }
      setVerifiedMap((prev) => ({ ...prev, [photo.id]: true }));

      // 5. Notify parent & broadcast to 3D Digital Twin and Admin portal
      onAssetVerified?.(photo.assetId, 'Citizen-Verified');
      window.dispatchEvent(
        new CustomEvent('urbansetu_survey_issue_logged', { detail: newIssue })
      );
      window.dispatchEvent(
        new CustomEvent('urbansetu_asset_updated', {
          detail: {
            assetId: photo.assetId,
            status: 'Citizen-Verified',
            surveyIssueId: issueId,
            description: finalDescription,
            imageSrc: photo.imageSrc,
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
        `🎉 Survey Issue #${issueId} created! 3D Twin Asset synchronized with BBMP dispatch (⏳ Karma pending admin resolution)`
      );
      setTimeout(() => setToastMessage(null), 5000);
    }, 600);
  };

  const [inspectModalPhoto, setInspectModalPhoto] = useState<InstantCivicPhoto | null>(null);
  const [toastMessage, setToastMessage] = useState<string | null>(null);

  // Restart Survey functionality: resets active survey verification states and begins a fresh session
  const handleRestartSurvey = () => {
    setVerifiedMap({});
    setActiveIndex(0);
    scrollToIndex(0);
    setToastMessage('Survey session restarted. All 9 civic defect cards reset for inspection.');
    setTimeout(() => setToastMessage(null), 4000);
  };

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

      // Karma (+25) unlocked after admin inspection & ticket closure
      // addPoints(25);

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

      setToastMessage(`Field evidence corroborated for ${getTechnicalTerm(photo.title, language)} (Karma pending admin closure)`);
      setTimeout(() => setToastMessage(null), 4500);
    }, 600);
  };

  return (
    <div className="space-y-3">
      {/* 1. TOP HEADER & PAGER BAR */}
      <div className="bg-[#0B1528] rounded-2xl p-2.5 px-3 border border-white/10 shadow-lg flex items-center justify-between gap-1.5">
        <div className="flex items-center gap-2 min-w-0 flex-1">
          <div className="w-7 h-7 rounded-lg bg-teal-500/20 border border-teal-500/40 flex items-center justify-center text-teal-400 shrink-0">
            <Camera className="w-3.5 h-3.5" />
          </div>
          <div className="min-w-0 flex-1">
            <div className="flex items-center gap-1.5">
              <h2 className="text-[11px] font-bold text-white tracking-wide truncate">
                {getTechnicalTerm('Instant Civic Defects', language)}
              </h2>
              <span className="w-1.5 h-1.5 rounded-full bg-emerald-400 animate-pulse shrink-0" />
            </div>
            <p className="text-[9.5px] text-slate-400 truncate">
              {getTechnicalTerm('Ground truth inspection photos', language)}
            </p>
          </div>
        </div>

        {/* Navigation Arrows, Counter & Restart Survey */}
        <div className="flex items-center gap-1 shrink-0">
          <button
            type="button"
            onClick={handleRestartSurvey}
            className="w-6 h-6 rounded-lg bg-teal-500/20 hover:bg-teal-500/30 text-teal-300 hover:text-white border border-teal-500/40 flex items-center justify-center transition-all cursor-pointer shadow-xs"
            title="Restart Survey"
          >
            <RotateCw className="w-3 h-3 text-teal-300" />
          </button>

          <button
            type="button"
            onClick={handlePrev}
            disabled={activeIndex === 0}
            className="w-6 h-6 rounded-lg bg-[#15233D] hover:bg-slate-700 disabled:opacity-30 text-white flex items-center justify-center transition-all cursor-pointer border border-white/10"
            title="Previous Defect"
          >
            <ChevronLeft className="w-3.5 h-3.5" />
          </button>

          <span className="px-1.5 py-0.5 rounded bg-teal-500/15 border border-teal-500/30 text-teal-300 font-mono text-[9px] font-bold shrink-0">
            {activeIndex + 1}/{INSTANT_CIVIC_COLLECTION.length}
          </span>

          <button
            type="button"
            onClick={handleNext}
            disabled={activeIndex === INSTANT_CIVIC_COLLECTION.length - 1}
            className="w-6 h-6 rounded-lg bg-[#15233D] hover:bg-slate-700 disabled:opacity-30 text-white flex items-center justify-center transition-all cursor-pointer border border-white/10"
            title="Next Defect"
          >
            <ChevronRight className="w-3.5 h-3.5" />
          </button>
        </div>
      </div>

      {/* Standard Non-Intrusive Floating Toast */}
      {toastMessage && (
        <CivicFloatingToast
          message={toastMessage}
          variant="success"
          onClose={() => setToastMessage(null)}
        />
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
              {getCategoryIconSmall(photo.category)}
              <span>{getTechnicalTerm(photo.categoryLabel, language)}</span>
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
                onClick={() => openSurveyModal(photo)}

              >
                <img
                  src={photo.imageSrc}
                  alt={getTechnicalTerm(photo.title, language)}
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
                      <span>{getTechnicalTerm('SURVEY LOGGED', language)}</span>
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
                    <span>Tap to Open Survey Form</span>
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
                  {getTechnicalTerm(photo.severity, language)}
                </div>
              </div>

              {/* --- OPTION 2: CLEAN & IMPACT-FOCUSED CARD DETAILS --- */}
              <div className="p-4 space-y-3 bg-[#0B1528]">
                {/* Title and Category */}
                <div className="flex items-start justify-between gap-2">
                  <div className="flex items-center gap-2.5">
                    <div
                      className="w-9 h-9 rounded-xl flex items-center justify-center text-lg shrink-0 shadow-md"
                      style={{
                        backgroundColor: `${photo.severityColor}22`,
                        border: `1.5px solid ${photo.severityColor}`,
                      }}
                    >
                      {getCategoryIcon(photo.category)}
                    </div>
                    <div>
                      <h3 className="text-sm font-bold text-white leading-tight">
                        {getTechnicalTerm(photo.title, language)}
                      </h3>
                      <span
                        className="text-[9px] font-extrabold uppercase px-1.5 py-0.2 rounded text-white inline-block mt-0.5"
                        style={{ backgroundColor: photo.severityColor }}
                      >
                        {photo.categoryLabel}
                      </span>
                    </div>
                  </div>

                  {isVerified ? (
                    <span className="px-2 py-0.5 rounded-full text-[9px] font-bold bg-emerald-500/20 text-emerald-300 border border-emerald-500/40 flex items-center gap-1">
                      <Check className="w-2.5 h-2.5" />
                      {getExistingIssueForPhoto(photo) ? `✓ Logged #${getExistingIssueForPhoto(photo)?.id}` : getTechnicalTerm('Citizen-Verified', language)}
                    </span>
                  ) : (
                    <span className="px-2 py-0.5 rounded-full text-[9px] font-bold bg-amber-500/20 text-amber-300 border border-amber-500/40">
                      {getTechnicalTerm('AI-Detected', language)}
                    </span>
                  )}
                </div>

                {/* EXACT OPTION 2 TWO-LINE SPECIFICATION */}
                <div className="space-y-2 p-3 rounded-xl bg-[#15233D] border border-white/10 text-xs">
                  {/* Line 1: Location */}
                  <div className="flex items-start gap-2">
                    <MapPin className="w-4 h-4 text-rose-400 shrink-0 mt-0.5" />
                    <div>
                      <span className="text-[10px] uppercase font-bold text-slate-400 block tracking-wider">
                        Location
                      </span>
                      <p className="text-[12px] font-semibold text-teal-200 leading-snug">
                        {photo.locationName}
                      </p>
                    </div>
                  </div>

                  {/* Line 2: Civic & Environmental Consequence */}
                  <div className="flex items-start gap-2 pt-2 border-t border-white/5">
                    <AlertTriangle className="w-4 h-4 text-amber-400 shrink-0 mt-0.5" />
                    <div>
                      <span className="text-[10px] uppercase font-bold text-amber-400 block tracking-wider">
                        Environmental Impact
                      </span>
                      <p className="text-[12px] text-slate-200 leading-relaxed font-medium">
                        {getTechnicalTerm(photo.environmentalImpact, language)}
                      </p>
                    </div>
                  </div>
                </div>

                <div className="pt-1">
                  <button
                    onClick={() => openSurveyModal(photo)}
                    className={`w-full h-11 rounded-xl font-bold text-xs flex items-center justify-center gap-2 shadow-lg transition-all active:scale-98 cursor-pointer ${
                      isVerified
                        ? 'bg-emerald-600/30 text-emerald-300 border border-emerald-500/50 hover:bg-emerald-600/40'
                        : 'bg-urbanTeal hover:bg-teal-600 text-white shadow-teal-900/40'
                    }`}
                  >
                    <FileText className="w-4 h-4 text-amber-300" />
                    <span>
                      {isVerified
                        ? getTechnicalTerm('View Citizen Survey Record & Twin Status', language)
                        : `${getTechnicalTerm('Tap to Open Survey Window & Refine Flag', language)} (${getTechnicalTerm('Karma Pending', language)})`}
                    </span>
                  </button>
                </div>
              </div>
            </div>
          );
        })}
      </div>

      {/* 4. CAROUSEL DOTS & SWIPE HINT */}
      <div className="flex flex-col items-center gap-1.5 pt-1">
        <div className="flex items-center gap-2 min-w-0 flex-1">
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
        <div className="fixed inset-0 z-[70] bg-black/85 backdrop-blur-md flex items-center justify-center p-3 pb-24 sm:pb-4 animate-fade-in">
          <div className="relative max-w-lg w-full bg-[#0B1528] rounded-2xl border border-teal-500/40 overflow-hidden shadow-2xl flex flex-col max-h-[calc(100%-80px)]">
            {/* Modal Header */}
            <div className="flex items-center justify-between p-3.5 border-b border-white/10 bg-[#15233D]">
              <div className="flex items-center gap-2 min-w-0 flex-1">
                <div className="w-8 h-8 rounded-xl bg-teal-500/20 border border-teal-500/40 flex items-center justify-center text-teal-400">
                  <FileText className="w-4 h-4" />
                </div>
                <div>
                  {getExistingIssueForPhoto(surveyModalPhoto) ? (
                    <>
                      <h3 className="text-xs font-bold text-white leading-tight flex items-center gap-1.5">
                        <span>Civic Survey • #{getExistingIssueForPhoto(surveyModalPhoto)?.id}</span>
                        <span className="px-2 py-0.5 rounded-full bg-emerald-500/20 text-emerald-300 border border-emerald-500/40 text-[9px]">
                          ✓ Submitted & Synced
                        </span>
                      </h3>
                      <p className="text-[10px] text-teal-300 font-mono">
                        Under Municipal Triage • Step {getExistingIssueForPhoto(surveyModalPhoto)?.hierarchyStep || 1}/4
                      </p>
                    </>
                  ) : (
                    <>
                      <h3 className="text-xs font-bold text-white leading-tight">
                        Civic Survey Window • Digital Twin Sync
                      </h3>
                      <p className="text-[10px] text-teal-300 font-mono">
                        Citizen Verification & Escalation Pipeline • (+15 Karma)
                      </p>
                    </>
                  )}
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

              {/* Clean Option 2 Format: Location & Civic & Environmental Consequence */}
              <div className="space-y-2 p-3 rounded-xl bg-[#15233D] border border-white/10 text-xs">
                {/* Location */}
                <div className="flex items-start gap-2">
                  <MapPin className="w-4 h-4 text-rose-400 shrink-0 mt-0.5" />
                  <div>
                    <span className="text-[10px] uppercase font-bold text-slate-400 block tracking-wider">
                      Location
                    </span>
                    <p className="text-[12px] font-semibold text-teal-200 leading-snug">
                      {surveyModalPhoto.locationName}
                    </p>
                  </div>
                </div>

                {/* Civic & Environmental Consequence */}
                <div className="flex items-start gap-2 pt-2 border-t border-white/5">
                  <AlertTriangle className="w-4 h-4 text-amber-400 shrink-0 mt-0.5" />
                  <div>
                    <span className="text-[10px] uppercase font-bold text-amber-400 block tracking-wider">
                      Civic & Environmental Consequence
                    </span>
                    <p className="text-[12px] text-slate-200 leading-relaxed font-medium">
                      {getTechnicalTerm(surveyModalPhoto.environmentalImpact, language)}
                    </p>
                  </div>
                </div>
              </div>

              {/* User Action: Add or Refine Description */}
              <div className="space-y-1.5">
                <div className="flex items-center justify-between">
                  <label className="text-[11px] font-bold text-slate-200 flex items-center gap-1">
                    <span>{getTechnicalTerm('Citizen Hazard Description', language)}</span>
                    <span className="text-[10px] text-teal-400 font-normal">({getTechnicalTerm('Add or refine details', language)})</span>
                  </label>
                  <span className="text-[9.5px] text-slate-400 font-mono">{getTechnicalTerm('Syncs to 3D Twin', language)}</span>
                </div>
                <textarea
                  value={refinedDescription}
                  onChange={(e) => setRefinedDescription(e.target.value)}
                  placeholder="Describe civic hazard details, traffic obstruction, or urgency..."
                  rows={3}
                  className="w-full bg-[#15233D] border border-white/15 rounded-xl p-2.5 text-xs text-white placeholder-slate-500 focus:outline-none focus:border-teal-400 resize-none font-sans leading-relaxed"
                />
              </div>

              {/* Additional Observation Note */}
              <div className="space-y-1">
                <label className="text-[11px] font-bold text-slate-300 block">
                  Field Remediation Note / Suggested Action (Optional):
                </label>
                <input
                  type="text"
                  value={surveyNotes}
                  onChange={(e) => setSurveyNotes(e.target.value)}
                  placeholder="e.g., Needs immediate cold-mix patch before evening rush hour"
                  className="w-full bg-[#15233D] border border-white/10 rounded-xl px-3 py-2 text-xs text-white placeholder-slate-500 focus:outline-none focus:border-teal-400"
                />
              </div>

              {/* Digital Twin Asset Synchronization Notice */}
              <div className="p-3 rounded-xl bg-teal-950/60 border border-teal-500/40 text-teal-200 text-[11px] space-y-1">
                <div className="flex items-center gap-1.5 font-bold text-teal-300">
                  <Sparkles className="w-4 h-4 text-amber-300 shrink-0" />
                  <span>Digital Twin Asset Synchronization</span>
                </div>
                <p className="text-[10px] text-slate-300 leading-relaxed">
                  Upon submission, maps coordinates to the persistent asset in the digital twin:
                  attaches your image as corroborating evidence, updates status to <b>{getTechnicalTerm('Citizen-Verified', language)}</b>,
                  and dispatches live triage notification to <b>Municipality Staff</b>.
                </p>
              </div>

              {/* Karma Reward Notice */}
              <div className="p-2.5 rounded-xl bg-amber-950/40 border border-amber-500/30 text-amber-200 text-[10.5px] flex items-center gap-2">
                <Clock className="w-4 h-4 text-amber-400 shrink-0" />
                <span><b>Karma Reward:</b> +15 Karma points unlocked after Municipal Admin inspects, verifies, & closes this issue.</span>
              </div>
            </div>

            {/* Modal Footer CTA */}
            <div className="p-3 border-t border-white/10 bg-[#15233D] flex items-center gap-2 shrink-0">
              <button
                onClick={() => setSurveyModalPhoto(null)}
                className="px-3.5 py-2.5 rounded-xl border border-white/10 text-slate-300 hover:text-white text-xs font-bold transition-all cursor-pointer"
              >
                {getExistingIssueForPhoto(surveyModalPhoto) ? 'Close' : 'Cancel'}
              </button>
              {getExistingIssueForPhoto(surveyModalPhoto) ? (
                <>
                  <button
                    onClick={() => handleResetSingleIssue(surveyModalPhoto)}
                    className="px-3 py-2.5 rounded-xl bg-amber-500/20 text-amber-300 border border-amber-400/40 text-xs font-bold flex items-center gap-1.5 hover:bg-amber-500/30 active:scale-95 transition-all cursor-pointer shadow-sm"
                    title="Unlock this issue to test re-reporting"
                  >
                    <RotateCw className="w-3.5 h-3.5 text-amber-400" />
                    <span className="whitespace-nowrap">{getTechnicalTerm('Reset & Report Again', language)}</span>
                  </button>
                  <button
                    onClick={() => {
                      setSurveyModalPhoto(null);
                      window.location.href = '/track';
                    }}
                    className="flex-1 py-2.5 rounded-xl bg-urbanTeal hover:bg-teal-600 text-white font-bold text-xs flex items-center justify-center gap-1.5 shadow-lg shadow-teal-950/50 transition-all cursor-pointer truncate"
                  >
                    <ExternalLink className="w-3.5 h-3.5 shrink-0" />
                    <span className="truncate">{getTechnicalTerm('Open in Municipal Triage Queue ➔', language)}</span>
                  </button>
                </>
              ) : (
                <button
                  onClick={() => handleCreateSurveyIssue(surveyModalPhoto)}
                  disabled={isSubmittingSurvey}
                  className="flex-1 py-2.5 rounded-xl bg-urbanTeal hover:bg-teal-600 disabled:opacity-50 text-white font-bold text-xs flex items-center justify-center gap-2 shadow-lg shadow-teal-950/50 transition-all cursor-pointer active:scale-98"
                >
                  {isSubmittingSurvey ? (
                    <div className="flex items-center gap-2 min-w-0 flex-1">
                      <div className="w-3.5 h-3.5 border-2 border-white border-t-transparent rounded-full animate-spin" />
                      <span>Synchronizing Digital Twin Asset...</span>
                    </div>
                  ) : (
                    <div className="flex items-center gap-2 min-w-0 flex-1">
                      <Send className="w-3.5 h-3.5" />
                      <span>{getTechnicalTerm('Submit Survey Flag & Sync Twin', language)} ({getTechnicalTerm('Karma Pending', language)})</span>
                    </div>
                  )}
                </button>
              )}
            </div>
          </div>
        </div>
      )}

      {/* FULL-RES PROOF INSPECTION MODAL */}
      {inspectModalPhoto && (
        <div className="fixed inset-0 z-[70] bg-black/90 backdrop-blur-md flex items-center justify-center p-3 pb-24 sm:pb-4 animate-fade-in">
          <div className="relative max-w-2xl w-full bg-[#0B1528] rounded-2xl border border-white/20 overflow-hidden shadow-2xl">
            <div className="flex items-center justify-between p-3.5 border-b border-white/10 bg-[#15233D]">
              <div className="flex items-center gap-2 min-w-0 flex-1">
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
              <div className="flex items-center gap-1 shrink-0">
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
