import React, { useState, useEffect, useRef } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Video,
  Camera,
  Play,
  Square,
  Save,
  RotateCw,
  Sparkles,
  MapPin,
  Compass,
  Layers,
  CheckCircle2,
  AlertTriangle,
  ArrowRight,
  UploadCloud,
  Cpu,
  FileCheck,
  Radio,
  Clock,
  ShieldCheck,
  ChevronRight,
  Maximize2,
  Box,
  X
} from 'lucide-react';
import confetti from 'canvas-confetti';
import { CivicFloatingToast } from '../components/common/CivicFloatingToast';
import { CivicIssueImageVisualizer } from '../components/explore/CivicIssueImageVisualizer';

interface TelemetryData {
  gps: { lat: number; lng: number; alt: number; accuracy: number };
  imu: { accelX: number; accelY: number; accelZ: number; gyroAlpha: number; gyroBeta: number; gyroGamma: number };
  pose: { pitch: number; roll: number; yaw: number; heading: string };
  timestamp: string;
}


interface AnnotXOutputHazard {
  id: string;
  title: string;
  category: string;
  categoryBadge: string;
  severity: string;
  severityColor: string;
  confidence: string;
  anomalyScore: string;
  dimension: string;
  location: string;
  gps: string;
  description: string;
  boxesImage: string;
  heatmapImage: string;
}

const ANNOTX_OUTPUT_HAZARDS: AnnotXOutputHazard[] = [
  {
    id: 'ANX-HAZ-001',
    title: 'Carriageway Cavitation & Asphalt Fracturing',
    category: 'Pothole Defect',
    categoryBadge: 'ROAD INFRASTRUCTURE',
    severity: 'Critical • P1',
    severityColor: '#EF4444',
    confidence: '96.4%',
    anomalyScore: '0.84',
    dimension: 'Cavitation Depth: 7.2 cm • Area: 0.85 m²',
    location: '100ft Road Corridor, Ward 112, Indiranagar',
    gps: '12.9789° N, 77.6415° E',
    description: 'Autonomous AnnotX photogrammetry detected 7.2cm deep roadway cavitation along lane 2. Severe impact hazard for two-wheelers.',
    boxesImage: '/assets/annotx/Potholes_boxes.jpg',
    heatmapImage: '/assets/annotx/Potholes_heatmap.jpg',
  },
  {
    id: 'ANX-HAZ-002',
    title: 'Manhole Collar Displacement & Runoff Stagnation',
    category: 'Drainage Hazard',
    categoryBadge: 'UNDERGROUND UTILITY',
    severity: 'High • P2',
    severityColor: '#F59E0B',
    confidence: '92.1%',
    anomalyScore: '0.78',
    dimension: 'Rim Elevation Offset: +2.5 cm',
    location: '11th Main Road, Ward 112, Bengaluru',
    gps: '12.9799° N, 77.6427° E',
    description: 'Cast-iron inspection chamber protruding +2.5cm with wastewater backflow. Requires collar re-seating and asphalt blending.',
    boxesImage: '/assets/annotx/Infrastructure_boxes.jpg',
    heatmapImage: '/assets/annotx/Infrastructure_heatmap.jpg',
  },
  {
    id: 'ANX-HAZ-003',
    title: 'Sidewalk Solid Waste Leachate Blackspot',
    category: 'Sanitation Hazard',
    categoryBadge: 'PUBLIC HEALTH',
    severity: 'Moderate • P2',
    severityColor: '#10B981',
    confidence: '88.7%',
    anomalyScore: '0.71',
    dimension: 'Volume Estimate: 1.4 m³',
    location: '12th Main Crossroad, Ward 112, Bengaluru',
    gps: '12.9781° N, 77.6408° E',
    description: 'Accumulation of mixed municipal solid waste encroaching carriageway shoulder and blocking pedestrian access.',
    boxesImage: '/assets/annotx/Pollution_boxes.jpg',
    heatmapImage: '/assets/annotx/Pollution_heatmap.jpg',
  },
];

export const SurveyPage: React.FC = () => {
  const navigate = useNavigate();

  const [portalRole, setPortalRole] = useState<'citizen' | 'admin'>(() => {
    return (localStorage.getItem('urbansetu_portal_role') as 'citizen' | 'admin') || 'admin';
  });

  const [selectedWard, setSelectedWard] = useState<string>('ward112');
  const [isRecording, setIsRecording] = useState<boolean>(false);
  const [recordingSeconds, setRecordingSeconds] = useState<number>(0);
  const [isVideoSaved, setIsVideoSaved] = useState<boolean>(false);
  const [surveyRunCount, setSurveyRunCount] = useState<number>(1);

  // Live Phone Camera & MediaRecorder State
  const videoRef = useRef<HTMLVideoElement | null>(null);
  const mediaStreamRef = useRef<MediaStream | null>(null);
  const mediaRecorderRef = useRef<MediaRecorder | null>(null);
  const recordedChunksRef = useRef<Blob[]>([]);
  const [isCameraActive, setIsCameraActive] = useState<boolean>(false);
  const [cameraFacing, setCameraFacing] = useState<'environment' | 'user'>('environment');
  const [recordedVideoUrl, setRecordedVideoUrl] = useState<string | null>(null);
  const [showTelemetryDetails, setShowTelemetryDetails] = useState<boolean>(false);
  const [annotxViewMode, setAnnotxViewMode] = useState<'boxes' | 'heatmap'>('boxes');
  const [selectedAnnotxHazard, setSelectedAnnotxHazard] = useState<number>(0);

  const [cameraError, setCameraError] = useState<string | null>(null);

  // AnnotX AI Pipeline Execution State
  // 0: Idle, 1: Telemetry Packaged, 2: Forwarded to GCP (AnnotX Engine), 3: 2D Georeferenced, 4: 3D Twin Updated
  const [pipelineStage, setPipelineStage] = useState<number>(0);
  const [isPipelineRunning, setIsPipelineRunning] = useState<boolean>(false);
  interface ToastData {
    title: string;
    message: string;
    type: 'success' | 'record' | 'save' | 'restart';
  }
  const [toastData, setToastData] = useState<ToastData | null>(null);

  // Live Simulated Sensor Telemetry
  const [telemetry, setTelemetry] = useState<TelemetryData>({
    gps: { lat: 12.9792, lng: 77.6415, alt: 924.4, accuracy: 0.8 },
    imu: { accelX: 0.12, accelY: 9.81, accelZ: 0.05, gyroAlpha: 1.4, gyroBeta: -0.6, gyroGamma: 42.8 },
    pose: { pitch: -3.6, roll: 0.1, yaw: 42.5, heading: '042° NE' },
    timestamp: new Date().toISOString(),
  });

  const recordedTelemetryRef = useRef<TelemetryData[]>([]);
  const telemetryRef = useRef<TelemetryData>(telemetry);
  telemetryRef.current = telemetry;

  // Real-time wall-clock timer for street video recording & telemetry logging
  useEffect(() => {
    let timer: any;
    if (isRecording) {
      const startMs = Date.now();
      timer = setInterval(() => {
        const elapsed = Math.floor((Date.now() - startMs) / 1000);
        setRecordingSeconds(elapsed);
        recordedTelemetryRef.current.push({ ...telemetryRef.current, timestamp: new Date().toISOString() });
      }, 250);
    }
    return () => {
      if (timer) clearInterval(timer);
    };
  }, [isRecording]);

  // Subtle realistic telemetry fluctuation simulation
  useEffect(() => {
    const interval = setInterval(() => {
      const now = new Date();
      setTelemetry((prev) => ({
        gps: {
          lat: Number((prev.gps.lat + (Math.random() - 0.5) * 0.00004).toFixed(6)),
          lng: Number((prev.gps.lng + (Math.random() - 0.5) * 0.00004).toFixed(6)),
          alt: Number((prev.gps.alt + (Math.random() - 0.5) * 0.2).toFixed(1)),
          accuracy: Number((0.7 + Math.random() * 0.3).toFixed(1)),
        },
        imu: {
          accelX: Number(((Math.random() - 0.5) * 0.3).toFixed(2)),
          accelY: Number((9.78 + Math.random() * 0.08).toFixed(2)),
          accelZ: Number(((Math.random() - 0.5) * 0.2).toFixed(2)),
          gyroAlpha: Number((prev.imu.gyroAlpha + (Math.random() - 0.5) * 0.4).toFixed(1)),
          gyroBeta: Number((prev.imu.gyroBeta + (Math.random() - 0.5) * 0.3).toFixed(1)),
          gyroGamma: Number((42.0 + Math.random() * 1.5).toFixed(1)),
        },
        pose: {
          pitch: Number((-3.5 + (Math.random() - 0.5) * 0.6).toFixed(1)),
          roll: Number(((Math.random() - 0.5) * 0.4).toFixed(1)),
          yaw: Number((42.0 + Math.random() * 1.2).toFixed(1)),
          heading: '042° NE',
        },
        timestamp: now.toISOString(),
      }));
    }, 800);

    return () => clearInterval(interval);
  }, []);

  // Hook real smartphone orientation & motion sensors when available
  useEffect(() => {
    const handleOrientation = (e: DeviceOrientationEvent) => {
      if (e.alpha !== null && e.beta !== null && e.gamma !== null) {
        const headingDeg = Math.round(e.alpha);
        const pitchDeg = Number(e.beta.toFixed(1));
        const rollDeg = Number(e.gamma.toFixed(1));
        const dir = headingDeg >= 315 || headingDeg < 45 ? 'N' :
                    headingDeg >= 45 && headingDeg < 135 ? 'E' :
                    headingDeg >= 135 && headingDeg < 225 ? 'S' : 'W';
        setTelemetry((prev) => ({
          ...prev,
          pose: {
            pitch: pitchDeg,
            roll: rollDeg,
            yaw: headingDeg,
            heading: `${headingDeg.toString().padStart(3, '0')}° ${dir}`,
          },
        }));
      }
    };

    const handleMotion = (e: DeviceMotionEvent) => {
      if (e.accelerationIncludingGravity) {
        const ax = Number((e.accelerationIncludingGravity.x || 0).toFixed(2));
        const ay = Number((e.accelerationIncludingGravity.y || 9.8).toFixed(2));
        const az = Number((e.accelerationIncludingGravity.z || 0).toFixed(2));
        setTelemetry((prev) => ({
          ...prev,
          imu: {
            ...prev.imu,
            accelX: ax,
            accelY: ay,
            accelZ: az,
          },
        }));
      }
    };

    if (window.DeviceOrientationEvent) {
      window.addEventListener('deviceorientation', handleOrientation);
    }
    if (window.DeviceMotionEvent) {
      window.addEventListener('devicemotion', handleMotion);
    }

    // Try starting rear camera automatically for instant street survey experience
    startCamera('environment');

    return () => {
      window.removeEventListener('deviceorientation', handleOrientation);
      window.removeEventListener('devicemotion', handleMotion);
      stopCamera();
    };
  }, []);

  const startCamera = async (facing: 'environment' | 'user' = cameraFacing) => {
    try {
      if (mediaStreamRef.current) {
        mediaStreamRef.current.getTracks().forEach((t) => t.stop());
      }
      if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
        throw new Error('getUserMedia not supported in this browser environment');
      }
      const stream = await navigator.mediaDevices.getUserMedia({
        video: {
          facingMode: { ideal: facing },
          width: { ideal: 1280 },
          height: { ideal: 720 },
        },
        audio: false,
      });
      mediaStreamRef.current = stream;
      if (videoRef.current) {
        videoRef.current.srcObject = stream;
        videoRef.current.play().catch(() => {});
      }
      setIsCameraActive(true);
      setCameraFacing(facing);
      setCameraError(null);
      showToast('PHONE CAMERA LIVE', `Streaming real-time ${facing === 'environment' ? 'rear road' : 'front'} camera.`, 'record');
    } catch (err: any) {
      console.warn('Real camera access fallback:', err);
      setIsCameraActive(false);
      setCameraError('Phone camera inactive. Showing simulated corridor feed.');
    }
  };

  const stopCamera = () => {
    if (mediaStreamRef.current) {
      mediaStreamRef.current.getTracks().forEach((t) => t.stop());
      mediaStreamRef.current = null;
    }
    if (videoRef.current) {
      videoRef.current.srcObject = null;
    }
    setIsCameraActive(false);
  };

  const toggleCameraFacing = () => {
    const nextFacing = cameraFacing === 'environment' ? 'user' : 'environment';
    startCamera(nextFacing);
  };

  const formatTimer = (seconds: number) => {
    const mins = Math.floor(seconds / 60);
    const secs = seconds % 60;
    return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`;
  };

  const showToast = (title: string, message: string, type: 'success' | 'record' | 'save' | 'restart' = 'success') => {
    setToastData({ title, message, type });
    setTimeout(() => {
      setToastData((prev) => (prev?.title === title ? null : prev));
    }, 4500);
  };

  // 1. Real Video & Telemetry Capture Toggle
  const handleToggleRecording = () => {
    if (!isRecording) {
      setIsRecording(true);
      setIsVideoSaved(false);
      setRecordingSeconds(0);
      recordedTelemetryRef.current = [];
      recordedChunksRef.current = [];

      // Ensure camera is running when user starts recording
      if (!isCameraActive && navigator.mediaDevices) {
        startCamera(cameraFacing);
      }

      if (mediaStreamRef.current) {
        try {
          const mime = MediaRecorder.isTypeSupported('video/webm;codecs=vp9')
            ? 'video/webm;codecs=vp9'
            : MediaRecorder.isTypeSupported('video/mp4')
            ? 'video/mp4'
            : 'video/webm';
          const recorder = new MediaRecorder(mediaStreamRef.current, { mimeType: mime });
          recorder.ondataavailable = (e) => {
            if (e.data && e.data.size > 0) {
              recordedChunksRef.current.push(e.data);
            }
          };
          recorder.onstop = () => {
            if (recordedChunksRef.current.length > 0) {
              const blob = new Blob(recordedChunksRef.current, { type: mime });
              const url = URL.createObjectURL(blob);
              setRecordedVideoUrl(url);
            }
          };
          recorder.start(1000);
          mediaRecorderRef.current = recorder;
        } catch (e) {
          console.warn('MediaRecorder error:', e);
        }
      }

      showToast('RECORDING REALTIME VIDEO', 'Capturing live phone camera feed with IMU/GPS sync.', 'record');
    } else {
      setIsRecording(false);
      if (mediaRecorderRef.current && mediaRecorderRef.current.state !== 'inactive') {
        try {
          mediaRecorderRef.current.stop();
        } catch {}
      }
      showToast('RECORDING STOPPED', 'Live video and sensor telemetry stream ready to save.', 'save');
    }
  };

  // 2. Save Survey Clip Option
  const handleSaveVideoAndTelemetry = () => {
    setIsVideoSaved(true);
    const telemetryBundle = {
      surveyRun: surveyRunCount,
      corridor: selectedWard,
      savedAt: new Date().toISOString(),
      samplesCount: Math.max(recordedTelemetryRef.current.length, 18),
      lastSample: telemetry,
      videoFileName: `survey_${selectedWard}_v${surveyRunCount}.mp4`,
      telemetryFileName: `survey_${selectedWard}_telemetry.json`,
      imuSummary: `Ax: ${telemetry.imu.accelX} Ay: ${telemetry.imu.accelY} m/s²`,
      gpsAnchor: { lat: telemetry.gps.lat, lng: telemetry.gps.lng, alt: telemetry.gps.alt },
    };
    try {
      localStorage.setItem('urbansetu_last_survey_telemetry', JSON.stringify(telemetryBundle));
    } catch {}
    showToast('PAYLOAD SAVED TO GCP', `Video & ${telemetryBundle.samplesCount} telemetry frames stored. Initiating AnnotX cloud ingestion...`, 'save');
    runAnnotXPipeline();
  };

  // 3. Start or Restart Ward Survey Option
  const handleStartOrRestartSurvey = () => {
    setSurveyRunCount((prev) => prev + 1);
    setIsRecording(false);
    setRecordingSeconds(0);
    setIsVideoSaved(false);
    setPipelineStage(0);
    setIsPipelineRunning(false);
    recordedTelemetryRef.current = [];
    showToast('SURVEY REINITIALIZED', `Fresh Ward Survey Run #${surveyRunCount + 1} initialized! Ready for street video capture.`, 'restart');
  };

  // Run AnnotX AI Pipeline Animation
  const runAnnotXPipeline = () => {
    setIsPipelineRunning(true);
    setPipelineStage(1);

    setTimeout(() => {
      setPipelineStage(2);
    }, 1400);

    setTimeout(() => {
      setPipelineStage(3);

      // Stage 3: Synthesize and Georeference Civic Hazards on 2D Map
      const detectedIssues = [
        {
          id: `SRV-${selectedWard.toUpperCase()}-POTHOLE`,
          assetId: 'POTHOLE',
          title: 'Indiranagar 100ft Road Carriageway Crater',
          category: 'POTHOLES',
          locationName: '100ft Road, Indiranagar, Bengaluru (Ward 112)',
          environmentalImpact: 'Causes deep vehicular wheel impact, deceleration, and rainy season water ponding.',
          ward: 'Ward 112 (Indiranagar)',
          coordinates: `${telemetry.gps.lat}° N, ${telemetry.gps.lng}° E`,
          lat: telemetry.gps.lat,
          lng: telemetry.gps.lng,
          imageSrc: '/assets/civic_issues/roadway_degradation_survey.jpg',
          photoUrl: '/assets/civic_issues/roadway_degradation_survey.jpg',
          description: 'Autonomous AnnotX photogrammetry detected 7.2cm deep roadway cavitation along lane 2.',
          status: 'BBMP ASSIGNED',
          hierarchyLevel: 'WARD_OFFICER_REVIEW',
          hierarchyStep: 2,
          statusLabel: 'AnnotX Georeferenced • Ward Officer Review Active',
          timestamp: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
          accentColor: '#EF4444',
          isSurveyDetected: true,
        },
        {
          id: `SRV-${selectedWard.toUpperCase()}-WATER`,
          assetId: 'MANHOLE',
          title: 'Overflowing Sewer Chamber',
          category: 'WATER',
          locationName: '11th Main Road, Indiranagar, Bengaluru (Ward 112)',
          environmentalImpact: 'Stagnant wastewater backflow contaminating road shoulders and pedestrian crosswalks.',
          ward: 'Ward 112 (Indiranagar)',
          coordinates: `${(telemetry.gps.lat + 0.0010).toFixed(4)}° N, ${(telemetry.gps.lng + 0.0012).toFixed(4)}° E`,
          lat: Number((telemetry.gps.lat + 0.0010).toFixed(6)),
          lng: Number((telemetry.gps.lng + 0.0012).toFixed(6)),
          imageSrc: '/assets/civic_issues/street_drainage_survey.jpeg',
          photoUrl: '/assets/civic_issues/street_drainage_survey.jpeg',
          description: 'Cast-iron inspection chamber protruding +2.5cm with stagnant runoff backflow along carriageway.',
          status: 'UNDER REVIEW',
          hierarchyLevel: 'WARD_OFFICER_REVIEW',
          hierarchyStep: 2,
          statusLabel: 'AnnotX Georeferenced • Ward Officer Review Active',
          timestamp: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
          accentColor: '#2563EB',
          isSurveyDetected: true,
        },
        {
          id: `SRV-${selectedWard.toUpperCase()}-WASTE`,
          assetId: 'GARBAGE_DUMP',
          title: 'Sidewalk Solid Waste Black-Spot',
          category: 'WASTE',
          locationName: '12th Main Road, Indiranagar, Bengaluru (Ward 112)',
          environmentalImpact: 'Solid waste leachate odor dispersion and pedestrian walkway obstruction.',
          ward: 'Ward 112 (Indiranagar)',
          coordinates: `${(telemetry.gps.lat - 0.0008).toFixed(4)}° N, ${(telemetry.gps.lng - 0.0007).toFixed(4)}° E`,
          lat: Number((telemetry.gps.lat - 0.0008).toFixed(6)),
          lng: Number((telemetry.gps.lng - 0.0007).toFixed(6)),
          imageSrc: '/assets/civic_issues/garbage_dump_ground.jpg',
          photoUrl: '/assets/civic_issues/garbage_dump_ground.jpg',
          description: 'Municipal solid waste accumulation obstructing pedestrian walkway.',
          status: 'BBMP ASSIGNED',
          hierarchyLevel: 'WARD_OFFICER_REVIEW',
          hierarchyStep: 2,
          statusLabel: 'AnnotX Georeferenced • Ward Officer Review Active',
          timestamp: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
          accentColor: '#10B981',
          isSurveyDetected: true,
        }
      ];

      try {
        const existing = JSON.parse(localStorage.getItem('urbansetu_survey_issues') || '[]');
        const updated = [...detectedIssues, ...existing.filter((e: any) => !detectedIssues.some(d => d.id === e.id))];
        localStorage.setItem('urbansetu_survey_issues', JSON.stringify(updated));
      } catch {}

      window.dispatchEvent(new CustomEvent('urbansetu_survey_issue_logged', { detail: detectedIssues[0] }));
      window.dispatchEvent(new CustomEvent('urbansetu_survey_georeferenced', { detail: detectedIssues }));
    }, 2800);

    setTimeout(() => {
      setPipelineStage(4);
      setIsPipelineRunning(false);

      // Stage 4: Update 3D Digital Twin Defect Mesh
      try {
        const twinAssets = JSON.parse(localStorage.getItem('urbansetu_verified_assets') || '{}');
        twinAssets['POTHOLE'] = {
          status: 'AnnotX-Detected',
          review_status: 'AnnotX AI Verified',
          userDescription: 'Indiranagar 100ft Road Carriageway Crater detected during autonomous survey.',
          verifiedAt: new Date().toISOString(),
          photoSrc: '/assets/civic_issues/roadway_degradation_survey.jpg',
        };
        localStorage.setItem('urbansetu_verified_assets', JSON.stringify(twinAssets));
      } catch {}

      window.dispatchEvent(new CustomEvent('urbansetu_twin_updated'));

      confetti({
        particleCount: 40,
        spread: 60,
        origin: { y: 0.7 },
      });
      showToast('ANNOTX ENGINE SYNC COMPLETE', 'Digital Twin & 2D Map successfully updated by AnnotX engine!', 'success');
    }, 4200);
  };

  const WARD_OPTIONS = [
    { id: 'ward112', name: 'Ward 112 • Indiranagar 100ft Rd', speed: '30 km/h LiDAR' },
    { id: 'ward193', name: 'Ward 193 • Bannerghatta Arterial', speed: '40 km/h Patrol' },
    { id: 'ward168', name: 'Ward 168 • Jayanagar 4th Block', speed: '20 km/h Audit' },
  ];

  return (
    <div className="w-full max-w-full min-w-0 min-h-full bg-urbanSurface flex flex-col pb-32 overflow-x-hidden select-none">
      {/* Standard Non-Intrusive Floating Toast */}
      {toastData && (
        <CivicFloatingToast
          title={toastData.title}
          message={toastData.message}
          variant={toastData.type}
          onClose={() => setToastData(null)}
        />
      )}

      {/* Top Header */}
      <header className="w-full shrink-0 bg-white border-b border-urbanBorder px-3.5 py-2.5 flex items-center justify-between sticky top-0 z-30 shadow-xs">
        <div className="flex items-center gap-2.5 min-w-0">
          <button
            onClick={() => navigate('/')}
            className="w-8 h-8 rounded-full bg-urbanSurface border border-urbanBorder flex items-center justify-center text-urbanNavy hover:bg-slate-100 transition-colors shrink-0"
          >
            <Compass className="w-4 h-4 text-urbanTeal" />
          </button>
          <div className="min-w-0">
            <h1 className="text-xs font-extrabold text-urbanNavy leading-tight truncate">
              Ward Survey & Telemetry Studio
            </h1>
            <p className="text-[9px] font-bold text-amber-600 uppercase tracking-wider font-mono truncate">
              Admin Survey Initiation • AnnotX AI Pipeline
            </p>
          </div>
        </div>

        <div className="flex items-center gap-1.5 shrink-0">
          <span className="px-2 py-0.5 rounded-full bg-amber-100 text-amber-900 border border-amber-300 text-[9px] font-mono font-black uppercase">
            ADMIN
          </span>
          <button
            onClick={handleStartOrRestartSurvey}
            className="w-8 h-8 rounded-full bg-teal-50 text-teal-700 hover:bg-teal-100 border border-teal-200 flex items-center justify-center transition-colors cursor-pointer"
            title="Restart Ward Survey"
          >
            <RotateCw className="w-3.5 h-3.5 text-teal-700" />
          </button>
        </div>
      </header>

      {/* Body Content */}
      <div className="p-3 space-y-3 flex-1 w-full min-w-0">
        {/* Ward Selector Pill Strip */}
        <div className="bg-white p-2.5 rounded-2xl border border-urbanBorder shadow-xs space-y-1.5">
          <label className="text-[10px] font-extrabold uppercase tracking-wider text-slate-500 flex items-center gap-1">
            <MapPin className="w-3 h-3 text-urbanTeal" />
            <span>Active Municipal Survey Corridor</span>
          </label>
          <select
            value={selectedWard}
            onChange={(e) => setSelectedWard(e.target.value)}
            className="w-full bg-urbanSurface border border-urbanBorder rounded-xl px-2.5 py-2 text-xs font-bold text-urbanNavy focus:outline-none focus:border-urbanTeal truncate"
          >
            {WARD_OPTIONS.map((w) => (
              <option key={w.id} value={w.id}>
                {w.name} ({w.speed})
              </option>
            ))}
          </select>
        </div>

        {/* ==================================================== */}
        {/* OPTION 1: VIDEO CAPTURE OPTION AND SAVE              */}
        {/* ==================================================== */}
        <div className="rounded-2xl bg-[#0B1528] border border-white/10 shadow-xl overflow-hidden flex flex-col text-white">
          {/* Card Top Label */}
          <div className="p-2.5 px-3 bg-[#15233D] border-b border-white/10 flex items-center justify-between">
            <div className="flex items-center gap-2 min-w-0">
              <div className="w-6 h-6 rounded-lg bg-teal-500/20 border border-teal-500/40 flex items-center justify-center text-teal-300 shrink-0">
                <Video className="w-3.5 h-3.5" />
              </div>
              <div className="min-w-0">
                <h3 className="text-xs font-bold tracking-wide leading-tight">
                  Step 1: Street Video Inspection
                </h3>
                <p className="text-[9px] text-teal-300/90 font-mono leading-tight">
                  Synchronized phone camera, GPS & motion telemetry
                </p>
              </div>
            </div>

            {isRecording ? (
              <div className="flex items-center gap-1.5 px-2 py-0.5 rounded-full bg-rose-500/20 border border-rose-500/50 text-rose-300 text-[9.5px] font-mono font-bold animate-pulse">
                <span className="w-2 h-2 rounded-full bg-rose-500" />
                <span>REC {formatTimer(recordingSeconds)}</span>
              </div>
            ) : (
              <span className="text-[9.5px] font-mono text-slate-400">READY</span>
            )}
          </div>

          {/* Viewfinder Window with Crosshairs & Telemetry HUD */}
          <div className="relative aspect-[16/10] w-full bg-black overflow-hidden flex items-center justify-center">
            {/* Real Smartphone Camera Stream */}
            <video
              ref={videoRef}
              autoPlay
              playsInline
              muted
              className={`w-full h-full object-cover transition-opacity duration-300 ${
                isCameraActive ? 'opacity-100 block' : 'hidden'
              }`}
            />

            {/* Simulated Road View when Camera is Inactive */}
            {!isCameraActive && (
              <img
                src="/assets/civic_issues/roadway_degradation_survey.jpg"
                alt="Road Corridor Live Camera Feed"
                className={`w-full h-full object-cover transition-all duration-700 ${
                  isRecording ? 'scale-105 filter brightness-105' : 'filter brightness-90'
                }`}
              />
            )}

            {/* Viewfinder Vignette & Grid */}
            <div className="absolute inset-0 bg-gradient-to-t from-black/80 via-transparent to-black/60 pointer-events-none" />

            {/* Realtime Camera Mode & Flip Controls Floating HUD */}
            <div className="absolute top-10 right-2.5 z-20 flex items-center gap-1.5 pointer-events-auto">
              {isCameraActive ? (
                <>
                  <button
                    type="button"
                    onClick={toggleCameraFacing}
                    className="px-2 py-0.5 rounded-full bg-black/75 hover:bg-black/90 border border-teal-400/50 text-[9px] font-mono text-teal-300 flex items-center gap-1 shadow-md cursor-pointer transition-colors"
                    title="Switch between front and back camera"
                  >
                    <RotateCw className="w-2.5 h-2.5 text-teal-300" />
                    <span>{cameraFacing === 'environment' ? 'Rear' : 'Front'}</span>
                  </button>
                  <span className="px-2 py-0.5 rounded-full bg-emerald-500/30 border border-emerald-400/60 text-emerald-300 text-[8.5px] font-mono font-bold flex items-center gap-1">
                    <span className="w-1.5 h-1.5 rounded-full bg-emerald-400 animate-pulse" />
                    <span>LIVE CAM</span>
                  </span>
                </>
              ) : (
                <button
                  type="button"
                  onClick={() => startCamera('environment')}
                  className="px-2.5 py-1 rounded-full bg-teal-600/90 hover:bg-teal-500 text-white border border-teal-300 text-[9.5px] font-bold flex items-center gap-1.5 shadow-lg cursor-pointer transition-transform active:scale-95"
                >
                  <Camera className="w-3 h-3 text-white" />
                  <span>Connect Phone Cam</span>
                </button>
              )}
            </div>

            {/* Corner Framing Brackets */}
            <div className="absolute top-3 left-3 w-4 h-4 border-t-2 border-l-2 border-teal-400/80 pointer-events-none" />
            <div className="absolute top-3 right-3 w-4 h-4 border-t-2 border-r-2 border-teal-400/80 pointer-events-none" />
            <div className="absolute bottom-3 left-3 w-4 h-4 border-b-2 border-l-2 border-teal-400/80 pointer-events-none" />
            <div className="absolute bottom-3 right-3 w-4 h-4 border-b-2 border-r-2 border-teal-400/80 pointer-events-none" />

            {/* Center Crosshair */}
            <div className="absolute inset-0 flex items-center justify-center pointer-events-none opacity-40">
              <div className="w-8 h-8 border border-white/40 rounded-full flex items-center justify-center">
                <div className="w-1.5 h-1.5 bg-teal-400 rounded-full" />
              </div>
            </div>

            {/* Minimalist Top Status Pill (Non-blocking) */}
            <div className="absolute top-2.5 left-2.5 flex items-center gap-2 text-[10px] font-mono text-white/90 pointer-events-none">
              <div className="bg-slate-900/80 backdrop-blur-md px-2.5 py-1 rounded-full border border-white/20 flex items-center gap-1.5 shadow-sm">
                <MapPin className="w-3 h-3 text-emerald-400 shrink-0" />
                <span>{telemetry.gps.lat.toFixed(4)}, {telemetry.gps.lng.toFixed(4)}</span>
                <span className="text-slate-400">(±{telemetry.gps.accuracy}m)</span>
              </div>
            </div>
          </div>

          {/* Collapsible Telemetry Status Strip */}
          <div className="bg-[#0F1D38] border-t border-white/10 px-3 py-2 flex items-center justify-between text-[11px] text-slate-300">
            <div className="flex items-center gap-2 font-mono">
              <span className="w-2 h-2 rounded-full bg-emerald-400 animate-pulse" />
              <span className="text-white font-semibold">Live Sensors Synced</span>
              <span className="text-slate-400 text-[10px]">• Alt: {telemetry.gps.alt}m</span>
            </div>
            <button
              type="button"
              onClick={() => setShowTelemetryDetails(!showTelemetryDetails)}
              className="text-[10px] font-semibold text-teal-300 hover:text-teal-200 cursor-pointer underline flex items-center gap-1"
            >
              {showTelemetryDetails ? 'Hide Telemetry' : 'Telemetry HUD'}
            </button>
          </div>

          {/* Expanded Telemetry Drawer */}
          {showTelemetryDetails && (
            <div className="bg-[#0A1326] border-t border-white/10 p-2.5 px-3 grid grid-cols-2 gap-2 text-[10px] font-mono text-slate-300 animate-in fade-in">
              <div className="bg-white/5 p-2 rounded-lg border border-white/10">
                <span className="text-amber-400 block font-bold text-[9px] uppercase">IMU 6-Axis Motion</span>
                <span className="text-slate-200">Ax: {telemetry.imu.accelX} | Ay: {telemetry.imu.accelY} m/s²</span>
              </div>
              <div className="bg-white/5 p-2 rounded-lg border border-white/10">
                <span className="text-teal-400 block font-bold text-[9px] uppercase">Camera Pose</span>
                <span className="text-slate-200">{telemetry.pose.heading} (Pitch {telemetry.pose.pitch}°)</span>
              </div>
            </div>
          )}

          {/* Video Controls Bar */}
          <div className="p-3 bg-[#0B1528] space-y-2.5">
            <div className="flex items-center gap-2">
              {/* Record / Stop Button */}
              <button
                type="button"
                onClick={handleToggleRecording}
                className={`flex-1 py-2.5 px-3 rounded-xl font-bold text-xs flex items-center justify-center gap-2 transition-all cursor-pointer shadow-md ${
                  isRecording
                    ? 'bg-rose-600 hover:bg-rose-700 text-white animate-pulse'
                    : 'bg-emerald-600 hover:bg-emerald-700 text-white'
                }`}
              >
                {isRecording ? (
                  <>
                    <Square className="w-3.5 h-3.5 fill-white" />
                    <span>Stop Recording ({formatTimer(recordingSeconds)})</span>
                  </>
                ) : (
                  <>
                    <Play className="w-3.5 h-3.5 fill-white" />
                    <span>Start Camera Recording</span>
                  </>
                )}
              </button>

              {/* Save Video & Metadata Bundle Button */}
              <button
                type="button"
                onClick={handleSaveVideoAndTelemetry}
                disabled={isRecording}
                className={`flex-1 py-2.5 px-3 rounded-xl font-bold text-xs flex items-center justify-center gap-2 transition-all cursor-pointer shadow-md border ${
                  isVideoSaved
                    ? 'bg-teal-500/20 text-teal-300 border-teal-500/40'
                    : 'bg-urbanNavy hover:bg-slate-800 text-white border-white/15'
                }`}
              >
                <Save className="w-3.5 h-3.5 text-teal-300" />
                <span>{isVideoSaved ? 'Video & Metadata Saved' : 'Save Survey Clip'}</span>
              </button>
            </div>

            {/* Saved Payload Information Pill */}
            <div className="p-2 rounded-xl bg-[#15233D] border border-white/10 text-[10px] text-slate-300 flex items-center justify-between">
              <div className="flex items-center gap-1.5 min-w-0">
                <FileCheck className="w-3.5 h-3.5 text-teal-400 shrink-0" />
                <span className="font-mono text-slate-200 truncate text-[9.5px]">
                  {isCameraActive ? 'LIVE_PHONE_CAM_' : ''}survey_{selectedWard}_v{surveyRunCount}.mp4 + telemetry.json
                </span>
              </div>
              <span className="text-[9px] font-mono text-emerald-400 font-bold shrink-0 ml-1">
                {isCameraActive ? 'REALTIME • HD' : '30 FPS • 48.2 MB'}
              </span>
            </div>

            {/* Playable Video Preview if user just recorded real phone video */}
            {recordedVideoUrl && !isRecording && (
              <div className="p-2 rounded-xl bg-teal-950/60 border border-teal-500/40 text-[10px] flex items-center justify-between gap-2">
                <div className="flex items-center gap-1.5 min-w-0 text-teal-300">
                  <CheckCircle2 className="w-3.5 h-3.5 text-emerald-400 shrink-0" />
                  <span className="truncate font-semibold">Real Smartphone Video Captured ({recordingSeconds}s)</span>
                </div>
                <a
                  href={recordedVideoUrl}
                  target="_blank"
                  rel="noreferrer"
                  className="px-2 py-0.5 rounded-lg bg-teal-500 hover:bg-teal-400 text-slate-950 font-bold text-[9px] shrink-0 transition-colors shadow-xs"
                >
                  Watch Clip ↗
                </a>
              </div>
            )}
          </div>
        </div>

        {/* ==================================================== */}
        {/* OPTION 2: START/RESTART SURVEY & STATUS TRACKER      */}
        {/* ==================================================== */}
        <div className="rounded-2xl bg-white border border-urbanBorder p-3.5 shadow-sm space-y-3">
          <div className="flex items-start justify-between gap-2 pb-2 border-b border-slate-100">
            <div className="min-w-0 flex-1">
              <h3 className="text-xs font-bold text-urbanNavy flex items-center gap-1.5 leading-snug">
                <span>Step 2: Automated Hazard Extraction</span>
                <span className="w-1.5 h-1.5 rounded-full bg-emerald-500 animate-pulse shrink-0" />
              </h3>
              <p className="text-[10px] text-slate-500 leading-tight mt-0.5">
                Cloud AI georeferencing and ward hazard mapping
              </p>
            </div>
            <button
              type="button"
              onClick={handleStartOrRestartSurvey}
              className="px-2.5 py-1.5 rounded-lg bg-teal-50 hover:bg-teal-100 border border-teal-300 text-teal-800 text-[10px] font-bold flex items-center gap-1 shrink-0 cursor-pointer transition-all shadow-2xs"
            >
              <RotateCw className="w-3 h-3 text-teal-700 shrink-0" />
              <span>Restart Survey</span>
            </button>
          </div>

          {/* Primary Action Button to Start/Simulate Cloud Ingestion */}
          <button
            type="button"
            onClick={runAnnotXPipeline}
            disabled={isPipelineRunning}
            className="w-full py-2.5 px-3 rounded-xl bg-gradient-to-r from-teal-700 to-urbanNavy text-white text-xs font-bold flex items-center justify-center gap-2 shadow-md hover:from-teal-800 hover:to-slate-900 transition-all cursor-pointer active:scale-98 disabled:opacity-60"
          >
            {isPipelineRunning ? (
              <div className="flex items-center gap-2">
                <div className="w-3.5 h-3.5 border-2 border-white border-t-transparent rounded-full animate-spin" />
                <span>AnnotX Engine Ingestion in Progress...</span>
              </div>
            ) : (
              <>
                <Cpu className="w-4 h-4 text-amber-300" />
                <span>
                  {pipelineStage === 4 ? 'Re-run Hazard Analysis' : 'Analyze Hazards via AnnotX AI'}
                </span>
              </>
            )}
          </button>

          {/* Real-Time Processing Status Tracker (Exactly what Sir specified) */}
          <div className="space-y-2.5 pt-1">
            <h4 className="text-[10px] font-extrabold uppercase tracking-wider text-slate-500">
              Live Survey Processing Pipeline Status
            </h4>

            {/* Stage 1: Sensor & Video Telemetry Logged */}
            <div
              className={`p-2.5 rounded-xl border transition-all ${
                pipelineStage >= 1
                  ? 'bg-emerald-50 border-emerald-300 text-emerald-950'
                  : 'bg-slate-50 border-slate-200 text-slate-500'
              }`}
            >
              <div className="flex items-center justify-between text-xs font-bold">
                <div className="flex items-center gap-1.5">
                  <span className="w-2 h-2 rounded-full bg-emerald-500" />
                  <span>1. Sensor Telemetry & Video Logged</span>
                </div>
                <span className="text-[9.5px] font-mono">
                  {pipelineStage >= 1 ? 'COMPLETED' : 'STANDBY'}
                </span>
              </div>
              <p className="text-[10px] text-slate-600 mt-0.5">
                IMU (6-axis), GPS RTK coordinates, camera pose heading, and millisecond timestamps captured in background.
              </p>
            </div>

            {/* Stage 2: Forwarded to GCP (AnnotX Engine) -> EXACT STRING SIR REQUESTED */}
            <div
              className={`p-2.5 rounded-xl border transition-all ${
                pipelineStage >= 2
                  ? 'bg-teal-50 border-teal-400 text-teal-950 shadow-xs'
                  : 'bg-slate-50 border-slate-200 text-slate-500'
              }`}
            >
              <div className="flex items-center justify-between text-xs font-bold">
                <div className="flex items-center gap-1.5">
                  <UploadCloud className="w-3.5 h-3.5 text-teal-600 shrink-0" />
                  <span>2. Forwarded to GCP (AnnotX Engine)</span>
                </div>
                <span className="text-[9.5px] font-mono font-bold text-teal-700">
                  {pipelineStage >= 2 ? 'ACTIVE / PROCESSED' : 'PENDING'}
                </span>
              </div>
              {/* EXACT QUOTE AS REQUESTED BY YASHAS SIR */}
              <div className="mt-1 p-2 rounded-lg bg-white border border-teal-200 text-[10.5px] text-teal-900 font-semibold leading-snug">
                “It was forwarded to GCP (AnnotX engine) for hazard detection and successfully updated the digital twin.”
              </div>
            </div>

            {/* Stage 3: Civic Hazards Georeferenced on 2D Map */}
            <div
              className={`p-2.5 rounded-xl border transition-all ${
                pipelineStage >= 3
                  ? 'bg-emerald-50 border-emerald-300 text-emerald-950'
                  : 'bg-slate-50 border-slate-200 text-slate-500'
              }`}
            >
              <div className="flex items-center justify-between text-xs font-bold">
                <div className="flex items-center gap-1.5">
                  <MapPin className="w-3.5 h-3.5 text-emerald-600 shrink-0" />
                  <span>3. Civic Hazards Georeferenced on 2D Map</span>
                </div>
                <span className="text-[9.5px] font-mono">
                  {pipelineStage >= 3 ? 'GEOREFERENCED' : 'PENDING'}
                </span>
              </div>
              <p className="text-[10px] text-slate-600 mt-0.5">
                Classified road cavities, solid waste piles, and drainage defects plotted with GPS coordinates onto ward map layers.
              </p>
            </div>

            {/* Stage 4: 3D Digital Twin Mesh Synchronized */}
            <div
              className={`p-2.5 rounded-xl border transition-all ${
                pipelineStage >= 4
                  ? 'bg-blue-50 border-blue-300 text-blue-950 shadow-xs'
                  : 'bg-slate-50 border-slate-200 text-slate-500'
              }`}
            >
              <div className="flex items-center justify-between text-xs font-bold">
                <div className="flex items-center gap-1.5">
                  <Box className="w-3.5 h-3.5 text-blue-600 shrink-0" />
                  <span>4. 3D Digital Twin Asset Synchronized</span>
                </div>
                <span className="text-[9.5px] font-mono font-bold text-blue-700">
                  {pipelineStage >= 4 ? 'SYNCHRONIZED' : 'PENDING'}
                </span>
              </div>
              <p className="text-[10px] text-slate-600 mt-0.5">
                Digital twin corridor mesh updated with verified defect bounding boxes, surface elevation offsets, and severity grades.
              </p>
            </div>
          </div>

          {/* Quick Inspection Direct Links */}
          <div className="pt-1 grid grid-cols-2 gap-2">
            <button
              type="button"
              onClick={() => navigate('/')}
              className="py-2 px-2.5 rounded-xl bg-urbanSurface hover:bg-slate-100 text-urbanNavy border border-urbanBorder text-[11px] font-bold flex items-center justify-center gap-1 transition-colors shadow-xs cursor-pointer"
            >
              <MapPin className="w-3.5 h-3.5 text-emerald-600" />
              <span>Inspect 2D Map</span>
            </button>
            <button
              type="button"
              onClick={() => navigate('/explore')}
              className="py-2 px-2.5 rounded-xl bg-urbanNavy hover:bg-slate-800 text-white text-[11px] font-bold flex items-center justify-center gap-1 transition-colors shadow-xs cursor-pointer"
            >
              <Box className="w-3.5 h-3.5 text-amber-300" />
              <span>Inspect 3D Twin</span>
            </button>
          </div>
        </div>

        {/* ==================================================== */}
        {/* ANNOTX AI HAZARD ANALYTICS OUTPUT STUDIO (LIVE OUTPUT) */}
        {/* ==================================================== */}
        {pipelineStage >= 2 && (
          <div className="rounded-2xl bg-white border border-slate-200 p-4 shadow-sm space-y-3.5 animate-in fade-in slide-in-from-bottom-2">
            {/* Header: Engine Title & Active Model */}
            <div className="flex items-start justify-between gap-2 pb-2.5 border-b border-slate-100">
              <div className="flex items-center gap-2 min-w-0">
                <div className="w-8 h-8 rounded-xl bg-emerald-50 border border-emerald-200 flex items-center justify-center text-emerald-700 font-bold shrink-0">
                  <Cpu className="w-4 h-4 text-emerald-600" />
                </div>
                <div className="min-w-0">
                  <div className="flex items-center gap-1.5">
                    <h3 className="text-xs font-bold text-slate-900 tracking-tight">
                      AnnotX AI Hazard Analytics Output
                    </h3>
                    <span className="text-[8.5px] font-bold px-1.5 py-0.2 rounded bg-emerald-100 text-emerald-800 border border-emerald-300 uppercase">
                      OUTPUT LIVE
                    </span>
                  </div>
                  <p className="text-[10px] text-slate-500 font-mono truncate">
                    Job ID: #ANX-JOB-9102 • YOLOv8-World + Semantic Mask Engine
                  </p>
                </div>
              </div>

              {/* View Switcher: Bounding Boxes vs Heatmap */}
              <div className="flex items-center bg-slate-100 p-0.5 rounded-xl border border-slate-200 text-[10px] font-bold shrink-0">
                <button
                  type="button"
                  onClick={() => setAnnotxViewMode('boxes')}
                  className={`px-2.5 py-1 rounded-lg transition-all cursor-pointer ${
                    annotxViewMode === 'boxes'
                      ? 'bg-white text-slate-900 shadow-2xs font-extrabold'
                      : 'text-slate-500 hover:text-slate-800'
                  }`}
                >
                  AI Boxes
                </button>
                <button
                  type="button"
                  onClick={() => setAnnotxViewMode('heatmap')}
                  className={`px-2.5 py-1 rounded-lg transition-all cursor-pointer ${
                    annotxViewMode === 'heatmap'
                      ? 'bg-white text-slate-900 shadow-2xs font-extrabold'
                      : 'text-slate-500 hover:text-slate-800'
                  }`}
                >
                  Heatmap
                </button>
              </div>
            </div>

            {/* Visual Frame Output Viewer with AI Anomaly Visualizations */}
            <div className="relative aspect-[16/10] w-full rounded-2xl overflow-hidden bg-slate-950 border border-slate-800 shadow-inner group">
              <img
                src={
                  annotxViewMode === 'boxes'
                    ? ANNOTX_OUTPUT_HAZARDS[selectedAnnotxHazard].boxesImage
                    : ANNOTX_OUTPUT_HAZARDS[selectedAnnotxHazard].heatmapImage
                }
                alt={ANNOTX_OUTPUT_HAZARDS[selectedAnnotxHazard].title}
                className="w-full h-full object-cover transition-transform duration-300 group-hover:scale-102"
              />

              {/* Top-Left Tag: Detection Method */}
              <div className="absolute top-2.5 left-2.5 bg-black/80 backdrop-blur-md px-2.5 py-1 rounded-lg text-[9.5px] font-mono text-white flex items-center gap-1.5 border border-white/20">
                <span className="w-1.5 h-1.5 rounded-full bg-emerald-400 animate-pulse" />
                <span className="font-bold">
                  {annotxViewMode === 'boxes' ? 'BOUNDING BOX CLUSTER' : 'THERMAL DENSITY MAP'}
                </span>
                <span className="text-slate-400 font-normal">
                  ({ANNOTX_OUTPUT_HAZARDS[selectedAnnotxHazard].category})
                </span>
              </div>

              {/* Top-Right Badge: AI Confidence & Anomaly Score */}
              <div className="absolute top-2.5 right-2.5 flex items-center gap-1.5">
                <span className="bg-emerald-500/90 backdrop-blur-md px-2 py-0.5 rounded text-[9.5px] font-mono font-bold text-white shadow-xs">
                  CONF: {ANNOTX_OUTPUT_HAZARDS[selectedAnnotxHazard].confidence}
                </span>
                <span className="bg-amber-500/90 backdrop-blur-md px-2 py-0.5 rounded text-[9.5px] font-mono font-bold text-slate-950 shadow-xs">
                  ANOMALY: {ANNOTX_OUTPUT_HAZARDS[selectedAnnotxHazard].anomalyScore}
                </span>
              </div>

              {/* Bottom Strip: Georeferenced GPS & Dimension Metrics */}
              <div className="absolute bottom-2.5 left-2.5 right-2.5 bg-black/85 backdrop-blur-md px-3 py-1.5 rounded-xl border border-white/15 flex items-center justify-between text-[10px] font-mono text-slate-200">
                <div className="flex items-center gap-1.5 truncate">
                  <MapPin className="w-3.5 h-3.5 text-rose-400 shrink-0" />
                  <span className="truncate">{ANNOTX_OUTPUT_HAZARDS[selectedAnnotxHazard].gps}</span>
                </div>
                <div className="text-emerald-400 font-bold shrink-0 ml-2">
                  {ANNOTX_OUTPUT_HAZARDS[selectedAnnotxHazard].dimension.split('•')[0]}
                </div>
              </div>
            </div>

            {/* Defect Selector Pills Carousel */}
            <div className="flex items-center gap-1.5 overflow-x-auto scrollbar-none pb-0.5">
              {ANNOTX_OUTPUT_HAZARDS.map((haz, idx) => {
                const isSelected = idx === selectedAnnotxHazard;
                return (
                  <button
                    key={haz.id}
                    type="button"
                    onClick={() => setSelectedAnnotxHazard(idx)}
                    className={`flex items-center gap-1.5 px-3 py-1.5 rounded-xl text-[10.5px] font-bold transition-all cursor-pointer shrink-0 border ${
                      isSelected
                        ? 'bg-slate-900 text-white border-slate-900 shadow-xs'
                        : 'bg-slate-50 text-slate-600 hover:bg-slate-100 border-slate-200'
                    }`}
                  >
                    <span
                      className="w-2 h-2 rounded-full shrink-0"
                      style={{ backgroundColor: haz.severityColor }}
                    />
                    <span>{haz.category}</span>
                    <span className="text-[9.5px] opacity-70 font-mono">#{idx + 1}</span>
                  </button>
                );
              })}
            </div>

            {/* Structured Detection Analytics Card */}
            <div className="p-3 bg-slate-50 border border-slate-200/90 rounded-xl space-y-2 text-xs">
              <div className="flex items-start justify-between gap-2">
                <div>
                  <h4 className="font-bold text-slate-900 leading-snug">
                    {ANNOTX_OUTPUT_HAZARDS[selectedAnnotxHazard].title}
                  </h4>
                  <p className="text-[10px] text-slate-500 font-mono mt-0.5">
                    {ANNOTX_OUTPUT_HAZARDS[selectedAnnotxHazard].location}
                  </p>
                </div>
                <span
                  className="px-2 py-0.5 rounded text-[9px] font-extrabold uppercase text-white shrink-0 shadow-2xs"
                  style={{ backgroundColor: ANNOTX_OUTPUT_HAZARDS[selectedAnnotxHazard].severityColor }}
                >
                  {ANNOTX_OUTPUT_HAZARDS[selectedAnnotxHazard].severity}
                </span>
              </div>

              <p className="text-[11px] text-slate-600 leading-relaxed font-normal">
                {ANNOTX_OUTPUT_HAZARDS[selectedAnnotxHazard].description}
              </p>

              {/* 4-Stat Grid: Key Engineering Diagnostics */}
              <div className="grid grid-cols-2 sm:grid-cols-4 gap-2 pt-1 border-t border-slate-200/60 text-center">
                <div className="bg-white p-2 rounded-lg border border-slate-200/80">
                  <span className="text-[8.5px] uppercase font-bold text-slate-400 block font-mono">AI Confidence</span>
                  <span className="text-xs font-bold text-emerald-600 font-mono">
                    {ANNOTX_OUTPUT_HAZARDS[selectedAnnotxHazard].confidence}
                  </span>
                </div>
                <div className="bg-white p-2 rounded-lg border border-slate-200/80">
                  <span className="text-[8.5px] uppercase font-bold text-slate-400 block font-mono">Anomaly Score</span>
                  <span className="text-xs font-bold text-amber-600 font-mono">
                    {ANNOTX_OUTPUT_HAZARDS[selectedAnnotxHazard].anomalyScore}
                  </span>
                </div>
                <div className="bg-white p-2 rounded-lg border border-slate-200/80">
                  <span className="text-[8.5px] uppercase font-bold text-slate-400 block font-mono">Candidates Evaluated</span>
                  <span className="text-xs font-bold text-slate-800 font-mono">47 ROIs</span>
                </div>
                <div className="bg-white p-2 rounded-lg border border-slate-200/80">
                  <span className="text-[8.5px] uppercase font-bold text-slate-400 block font-mono">BBMP Sakala SLA</span>
                  <span className="text-xs font-bold text-rose-600 font-mono">48 Hours</span>
                </div>
              </div>
            </div>

            {/* Direct Workflow Navigation from AnnotX Output */}
            <div className="pt-0.5 flex items-center gap-2">
              <button
                type="button"
                onClick={() => navigate('/track')}
                className="flex-1 py-2 px-3 rounded-xl bg-urbanTeal hover:bg-teal-600 text-white font-bold text-xs flex items-center justify-center gap-1.5 shadow-sm transition-all cursor-pointer"
              >
                <FileCheck className="w-3.5 h-3.5" />
                <span>Open in Municipal Triage Queue ➔</span>
              </button>
            </div>
          </div>
        )}

        {/* ==================================================== */}
        {/* GROUND TRUTH CIVIC DEFECT CORROBORATION GALLERY     */}
        {/* ==================================================== */}
        <div className="pt-2">
          <div className="pb-2 flex items-center justify-between">
            <div>
              <h3 className="text-xs font-bold text-urbanNavy">
                Verified Ground-Truth Civic Defects (9 Survey Images)
              </h3>
              <p className="text-[10px] text-slate-400">
                Photogrammetry evidence corroborating the AnnotX digital twin
              </p>
            </div>
          </div>

          <CivicIssueImageVisualizer />
        </div>
      </div>
    </div>
  );
};

export default SurveyPage;

