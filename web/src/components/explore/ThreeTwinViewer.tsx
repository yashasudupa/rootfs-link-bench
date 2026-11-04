import React, { useEffect, useRef, useState } from 'react';
import * as THREE from 'three';
import { GLTFLoader } from 'three/examples/jsm/loaders/GLTFLoader.js';
import {
  RotateCw,
  ZoomIn,
  ZoomOut,
  Maximize2,
  Minimize2,
  Sparkles,
  RefreshCw,
  MapPin,
  Palette,
  Camera,
  Layers,
  Sliders,
  Check,
  X,
  ExternalLink,
  ShieldCheck,
  AlertTriangle,
} from 'lucide-react';

export type ModelType = 'street_scene_v3' | 'corridor_model' | 'option_a_25d_twin';
export type TwinCameraView = 'TOP_DOWN' | 'ISOMETRIC' | 'STREET';

export interface SurveyObservation {
  surveyId: string;
  date: string;
  surveyType: string;
  status: string;
  details: string;
  evidenceConfidence: string;
  surveyorBadge: string;
}

export interface Detected3DObject {
  id: string;
  code: string;
  name: string;
  category: 'defect' | 'utility' | 'environment' | 'road' | 'structure';
  icon: string;
  color: string;
  pos: [number, number, number];
  location: string;
  dimensions: string;
  annotxConfidence: string;
  details: string;
  stats: Record<string, string>;
  defectStatus: string;
  aiSuggestion: string;
  firstObservedDate: string;
  lastSurveyDate: string;
  remediationPriority: string;
  surveyHistory: SurveyObservation[];
  groundEvidence?: string;
}

// ---------------------------------------------------------------------------
// 3 STITCHED BENGALURU LOCATIONS (From Sir's Real Images)
// ---------------------------------------------------------------------------
export interface StitchedLocationData {
  id: string;
  name: string;
  corridor: string;
  coords: string;
  lat: number;
  lng: number;
  ward: string;
  streetImage: string;
  groundEvidence: string;
  assets: Detected3DObject[];
}

export const STITCHED_LOCATIONS: StitchedLocationData[] = [
  {
    id: 'bannerghatta',
    name: 'Bannerghatta Road, Bengaluru',
    corridor: 'Bannerghatta Arterial Corridor (Near Metro Pier 142)',
    coords: '12.8984° N, 77.5996° E',
    lat: 12.8984,
    lng: 77.5996,
    ward: 'Ward 193 (Arakere / Bannerghatta)',
    streetImage: '/assets/civic_issues/bannerghatta_street_annotated.png',
    groundEvidence: '/assets/civic_issues/pothole_waterlogged_ground.png',
    assets: [
      {
        id: 'POTHOLE',
        code: '#PT-BG-101',
        name: 'Road Surface Cavity #PT-BG-101',
        category: 'defect',
        icon: '🕳️',
        color: '#EF4444',
        pos: [-0.35, 0.086, 0.5],
        location: 'Bannerghatta Road (12.8984° N, 77.5996° E)',
        dimensions: '6.4 cm Depth • 0.85 m² Waterlogged Cavity',
        annotxConfidence: '96.8% (SAM + YOLOv8-seg)',
        details: 'Severe depression on main carriageway near metro pillar. Stagnant rainwater accumulation posing high skid risk for two-wheelers and auto-rickshaws.',
        stats: {
          'Asset ID': 'US-ROAD-BG01',
          'Corridor': 'Bannerghatta Rd, Bengaluru',
          'Cavity Depth': '6.4 cm (Critical)',
          'Surface Area': '0.85 m²',
          'BBMP Priority': 'P1 - Immediate Remediation',
          'Est. Material': '0.042 m³ Cold-Mix Bitumen',
          'Survey Count': '2 Surveys Verified',
        },
        defectStatus: 'Requires Verification (2 Surveys)',
        aiSuggestion: 'Severe road surface cavity under metro corridor. Recommend cold-mix patch within 24h before monsoon traffic deepens cavity.',
        firstObservedDate: '26 Oct 2026',
        lastSurveyDate: '28 Oct 2026',
        remediationPriority: 'P1 - Critical',
        groundEvidence: '/assets/civic_issues/pothole_waterlogged_ground.png',
        surveyHistory: [
          {
            surveyId: 'SRV-BG-2026-01',
            date: '26 Oct 2026, 09:15 AM',
            surveyType: 'Dashcam Video Stream',
            status: 'Initial Detection',
            details: 'AI flagged depression cavity with 96% confidence.',
            evidenceConfidence: '96.4%',
            surveyorBadge: 'Citizen Auto-Survey #402',
          },
          {
            surveyId: 'SRV-BG-2026-02',
            date: '28 Oct 2026, 08:30 AM',
            surveyType: 'Citizen Ground Photo Verification',
            status: 'Verified by Citizen',
            details: 'Citizen confirmed waterlogged depression expanding across lane.',
            evidenceConfidence: '98.5%',
            surveyorBadge: 'Citizen Verifier Kiran',
          },
        ],
      },
      {
        id: 'MANHOLE',
        code: '#MH-BG-042',
        name: 'Footpath Utility Manhole #MH-BG-042',
        category: 'utility',
        icon: '⚙️',
        color: '#8B5CF6',
        pos: [0.45, 0.104, 0.2],
        location: 'Bannerghatta Road Sidewalk (12.8983° N, 77.5995° E)',
        dimensions: '0.48m Dia • +2.5cm Rim Offset on Sidewalk',
        annotxConfidence: '97.2% (LiDAR Elevation Profile)',
        details: 'Cast-iron utility manhole on paved pedestrian walkway. Raised rim causes trip hazard for pedestrians.',
        stats: {
          'Asset ID': 'US-UTIL-BG42',
          'Lid Diameter': '0.48 m Cast-Iron Cover',
          'Offset': '+2.5 cm Rim Offset',
          'Agency Owner': 'BWSSB Sewerage & Drainage',
          'Survey Count': '2 Repeat Observations',
        },
        defectStatus: 'Collar Leveling Scheduled',
        aiSuggestion: 'Manhole rim protruding 2.5cm above pavers. Schedule BWSSB flush re-bedding with polymer mortar.',
        firstObservedDate: '25 Oct 2026',
        lastSurveyDate: '28 Oct 2026',
        remediationPriority: 'P2 - Grade Recalibration',
        groundEvidence: '/assets/civic_issues/manhole_overflow_ground.jpg',
        surveyHistory: [],
      },
      {
        id: 'PATCH_WORK',
        code: '#PW-BG-088',
        name: 'Road Patch Work #PW-BG-088',
        category: 'road',
        icon: '🔧',
        color: '#10B981',
        pos: [-0.60, 0.086, -1.0],
        location: 'Bannerghatta Road (12.8985° N, 77.5997° E)',
        dimensions: '3.2m × 1.1m Utility Cut Restoration',
        annotxConfidence: '95.8% (Planar Mesh Profiling)',
        details: 'Utility trench restoration patch with visible seam settlement along vehicle carriageway.',
        stats: {
          'Asset ID': 'US-PATCH-BG88',
          'Patch Area': '3.2m × 1.1m',
          'Surface Index': 'IRI 4.6 (Settlement Detected)',
          'Defect Liability': 'Active (Telecom OFC Trenching)',
        },
        defectStatus: 'Contractor Rectification Assigned',
        aiSuggestion: 'Settlement depression along utility cut. Mandate infrared seam re-milling under guarantee.',
        firstObservedDate: '24 Oct 2026',
        lastSurveyDate: '28 Oct 2026',
        remediationPriority: 'P3 - Contractor Rectification',
        groundEvidence: '/assets/civic_issues/pothole_cavity_closeup.jpg',
        surveyHistory: [],
      },
    ],
  },
  {
    id: 'jayanagar',
    name: 'Jayanagar 4th Block, Bengaluru',
    corridor: 'Jayanagar 4th Block Residential Corridor',
    coords: '12.9288° N, 77.5830° E',
    lat: 12.9288,
    lng: 77.5830,
    ward: 'Ward 153 (Jayanagar 4th T Block)',
    streetImage: '/assets/civic_issues/jayanagar_street_annotated.png',
    groundEvidence: '/assets/civic_issues/garbage_dump_ground.jpg',
    assets: [
      {
        id: 'GARBAGE_DUMP',
        code: '#GB-JN-209',
        name: 'Roadside Garbage Dump #GB-JN-209',
        category: 'environment',
        icon: '🗑️',
        color: '#EF4444',
        pos: [0.55, 0.104, 0.4],
        location: 'Jayanagar 4th Block Footpath (12.9288° N, 77.5830° E)',
        dimensions: '~1.8 m³ Solid Waste Clump',
        annotxConfidence: '97.4% (YOLOv8-Seg)',
        details: 'Solid waste accumulation along footpath boundary and residential gate. Blocking pedestrian access.',
        stats: {
          'Asset ID': 'US-SAN-JN09',
          'Location': 'Jayanagar 4th Block',
          'Est. Volume': '~1.8 m³ Mixed Waste',
          'Clearance': 'Dispatched Auto-Tipper #WO-8821',
          'Agency Owner': 'BBMP Solid Waste Management (SWM)',
        },
        defectStatus: 'Pending Sanitation Clearance',
        aiSuggestion: 'Illegal garbage dumping obstructing walkway. Auto-dispatching BBMP Ward 153 sanitary team.',
        firstObservedDate: '27 Oct 2026',
        lastSurveyDate: '28 Oct 2026',
        remediationPriority: 'P1 - Sanitary Remediation',
        groundEvidence: '/assets/civic_issues/garbage_dump_ground.jpg',
        surveyHistory: [],
      },
      {
        id: 'MANHOLE',
        code: '#MH-JN-014',
        name: 'Carriageway Manhole #MH-JN-014',
        category: 'utility',
        icon: '⚙️',
        color: '#EAB308',
        pos: [-0.25, 0.086, -0.6],
        location: 'Jayanagar 4th Block Main Road (12.9289° N, 77.5831° E)',
        dimensions: '0.52m Dia Cast-Iron Cover',
        annotxConfidence: '99.1% (Circular Hough Transform)',
        details: 'Cast-iron inspection chamber situated in right carriageway lane. Surface level alignment required.',
        stats: {
          'Asset ID': 'US-UTIL-JN14',
          'Diameter': '0.52 m',
          'Agency Owner': 'BWSSB Maintenance',
          'Survey Count': '1 Repeat Observation',
        },
        defectStatus: 'Requires Verification (1 Survey)',
        aiSuggestion: 'Manhole seated securely. Monitor for monsoon settlement depression.',
        firstObservedDate: '27 Oct 2026',
        lastSurveyDate: '28 Oct 2026',
        remediationPriority: 'P3 - Monitoring',
        groundEvidence: '/assets/civic_issues/manhole_overflow_ground.jpg',
        surveyHistory: [],
      },
    ],
  },
  {
    id: 'koramangala',
    name: '11th Main Road, Koramangala, Bengaluru',
    corridor: 'Koramangala 11th Main Commercial Corridor',
    coords: '12.9344° N, 77.6253° E',
    lat: 12.9344,
    lng: 77.6253,
    ward: 'Ward 151 (Koramangala 4th / 5th Block)',
    streetImage: '/assets/civic_issues/koramangala_street_annotated.png',
    groundEvidence: '/assets/civic_issues/manhole_overflow_ground.jpg',
    assets: [
      {
        id: 'GARBAGE_DUMP',
        code: '#GB-KM-301',
        name: 'Footpath Garbage Dump #GB-KM-301',
        category: 'environment',
        icon: '🗑️',
        color: '#EF4444',
        pos: [0.55, 0.104, 0.6],
        location: '11th Main Rd Footpath (12.9344° N, 77.6253° E)',
        dimensions: '2.1 m³ Commercial Waste & Plastic Debris',
        annotxConfidence: '96.9%',
        details: 'Solid waste accumulation along footpath boundary and tree roots near commercial shop fronts.',
        stats: {
          'Asset ID': 'US-SAN-KM01',
          'Volume': '2.1 m³ Mixed Debris',
          'Agency Owner': 'BBMP SWM Subdivision',
          'Severity': 'High P1 Sanitary',
        },
        defectStatus: 'Requires Verification (1 Survey)',
        aiSuggestion: 'High-density commercial debris. Auto-dispatching BBMP Koramangala sanitary squad.',
        firstObservedDate: '28 Oct 2026',
        lastSurveyDate: '28 Oct 2026',
        remediationPriority: 'P1 - Critical SWM',
        groundEvidence: '/assets/civic_issues/garbage_dump_ground.jpg',
        surveyHistory: [],
      },
      {
        id: 'POTHOLE',
        code: '#PT-KM-205',
        name: 'Road Surface Depression #PT-KM-205',
        category: 'defect',
        icon: '⚠️',
        color: '#EAB308',
        pos: [-0.35, 0.086, 0.25],
        location: '11th Main Rd Carriageway (12.9345° N, 77.6254° E)',
        dimensions: '5.1 cm Depth • 0.62 m² Cavity',
        annotxConfidence: '98.5% (SAM + Stereo Profiling)',
        details: 'Cracked asphalt depression in center driving lane. Deep cavity causing severe vehicular jolts.',
        stats: {
          'Asset ID': 'US-ROAD-KM05',
          'Depth': '5.1 cm Cavity',
          'Area': '0.62 m²',
          'Survey Count': '3 Repeat Observations',
        },
        defectStatus: 'Emergency Cold-Mix Dispatched',
        aiSuggestion: 'Center lane cavity expanding with vehicle traffic. Cold-mix patch crew assigned.',
        firstObservedDate: '27 Oct 2026',
        lastSurveyDate: '28 Oct 2026',
        remediationPriority: 'P1 - High Hazard',
        groundEvidence: '/assets/civic_issues/pothole_cavity_closeup.jpg',
        surveyHistory: [],
      },
      {
        id: 'PATCH_WORK',
        code: '#PW-KM-108',
        name: 'Road Patch Work #PW-KM-108',
        category: 'road',
        icon: '🔧',
        color: '#06B6D4',
        pos: [-0.60, 0.086, -0.8],
        location: '11th Main Rd (12.9346° N, 77.6255° E)',
        dimensions: '2.8m × 1.2m OFC Trenching Patch',
        annotxConfidence: '94.8%',
        details: 'Utility trench restoration patch across vehicular driving lane with rough seam transition.',
        stats: {
          'Asset ID': 'US-PATCH-KM08',
          'Dimensions': '2.8m × 1.2m',
          'Liability': 'Active (Telecom OFC)',
        },
        defectStatus: 'Contractor Penalty Notice Served',
        aiSuggestion: 'Substandard restoration quality. Penalty notice served to trenching agency.',
        firstObservedDate: '26 Oct 2026',
        lastSurveyDate: '28 Oct 2026',
        remediationPriority: 'P3 - Inspection Required',
        groundEvidence: '/assets/civic_issues/pothole_cavity_closeup.jpg',
        surveyHistory: [],
      },
      {
        id: 'MANHOLE',
        code: '#MH-KM-088',
        name: 'Overflowing Sewer Manhole #MH-KM-088',
        category: 'utility',
        icon: '⚙️',
        color: '#8B5CF6',
        pos: [0.45, 0.104, -1.8],
        location: '11th Main Rd Near Drain Junction (12.9343° N, 77.6252° E)',
        dimensions: '0.48m Dia • Overflowing Chamber',
        annotxConfidence: '98.8%',
        details: 'Exposed rusted manhole chamber with stagnant runoff and wastewater backflow.',
        stats: {
          'Asset ID': 'US-UTIL-KM88',
          'Status': 'Active Sewer Overflow',
          'Agency': 'BWSSB Emergency Sluice',
        },
        defectStatus: 'Emergency Suction Dispatched',
        aiSuggestion: 'Sewer chamber overflow. Desilting suction truck dispatched by BWSSB sub-division.',
        firstObservedDate: '28 Oct 2026',
        lastSurveyDate: '28 Oct 2026',
        remediationPriority: 'P1 - Health Hazard',
        groundEvidence: '/assets/civic_issues/manhole_overflow_ground.jpg',
        surveyHistory: [],
      },
    ],
  },
];

// Fallback compatibility export
export const DETECTED_CIVIC_ASSETS = STITCHED_LOCATIONS[0].assets;

// ---------------------------------------------------------------------------
// ADMIN 3D COLOR PALETTE PRESETS (Indian Road & Building Aesthetic)
// ---------------------------------------------------------------------------
export interface ColorPalette {
  name: string;
  road: string;
  building: string;
  pothole: string;
  curbYellow: string;
  curbBlack: string;
  patch: string;
  roughness: number;
  metallic: number;
}

export const COLOR_PALETTES: Record<string, ColorPalette> = {
  bangalore_weathered: {
    name: 'Bangalore Weathered Corridor',
    road: '#25282F', // Weathered dark asphalt
    building: '#D6D3D1', // Sandstone & warm concrete
    pothole: '#111215', // Deep recessed cavity
    curbYellow: '#EAB308', // Indian median yellow
    curbBlack: '#1E293B', // Indian median charcoal
    patch: '#17191C', // Fresh dark bitumen patch
    roughness: 0.85,
    metallic: 0.05,
  },
  monsoon_wet: {
    name: 'Post-Monsoon Wet Tarmac',
    road: '#15171B', // Dark wet asphalt
    building: '#94A3B8', // Wet concrete grey
    pothole: '#0B0D12', // Water-filled cavity puddle
    curbYellow: '#CA8A04', // Wet curb yellow
    curbBlack: '#0F172A', // Wet curb black
    patch: '#111317', // Wet bitumen patch
    roughness: 0.22,
    metallic: 0.35,
  },
  municipal_audit: {
    name: 'High-Contrast Municipal Audit',
    road: '#1E293B', // Deep navy slate
    building: '#F1F5F9', // Bright white/ivory
    pothole: '#EF4444', // Highlighted red cavity
    curbYellow: '#FACC15', // Bright yellow
    curbBlack: '#020617', // Jet black
    patch: '#06B6D4', // Cyan utility patch
    roughness: 0.70,
    metallic: 0.10,
  },
};

export interface ThreeTwinViewerProps {
  modelType?: ModelType;
  cameraView?: TwinCameraView;
  selectedAsset: Detected3DObject | null;
  onSelectAsset: (asset: Detected3DObject) => void;
  trafficStatus?: 'FREE_FLOW' | 'MODERATE' | 'CONGESTED';
  locationId?: string;
  onLocationChange?: (locId: string) => void;
}

function createPinBillboardSprite(text: string, color: string): THREE.Sprite {
  const canvas = document.createElement('canvas');
  canvas.width = 300;
  canvas.height = 72;
  const ctx = canvas.getContext('2d');
  if (!ctx) return new THREE.Sprite();

  // Dark glass background pill
  ctx.fillStyle = '#0B132B';
  ctx.strokeStyle = color;
  ctx.lineWidth = 3.5;
  ctx.beginPath();
  if (ctx.roundRect) {
    ctx.roundRect(5, 5, 290, 62, 31);
  } else {
    ctx.rect(5, 5, 290, 62);
  }
  ctx.fill();
  ctx.stroke();

  // Color dot indicator
  ctx.fillStyle = color;
  ctx.beginPath();
  ctx.arc(36, 36, 11, 0, Math.PI * 2);
  ctx.fill();

  // Label text
  ctx.fillStyle = '#FFFFFF';
  ctx.font = 'bold 20px system-ui, -apple-system, sans-serif';
  ctx.textAlign = 'left';
  ctx.textBaseline = 'middle';
  ctx.fillText(text, 58, 36);

  const texture = new THREE.CanvasTexture(canvas);
  texture.minFilter = THREE.LinearFilter;
  const material = new THREE.SpriteMaterial({ map: texture, depthTest: false });
  const sprite = new THREE.Sprite(material);
  sprite.scale.set(1.4, 0.34, 1.0);
  return sprite;
}

// ---------------------------------------------------------------------------
// 3D CIVIC DEFECT MESH GENERATORS (Potholes, Manholes, Garbage Dumps)
// Calibrated to realistic physical proportions relative to corridor street model
// Road lane elevation: 0.086, Sidewalk elevation: 0.104
// ---------------------------------------------------------------------------

function create3DPotholeMesh(scale = 1.0): THREE.Group {
  const group = new THREE.Group();
  group.name = 'defect_3d_pothole';

  // 1. Sunken asphalt cavity bowl (crater depression: diameter ~0.24 units, ~0.85m in street scale)
  const cavityGeo = new THREE.CylinderGeometry(0.11 * scale, 0.085 * scale, 0.016 * scale, 24);
  const cavityMat = new THREE.MeshStandardMaterial({
    color: 0x0a0b0e,
    roughness: 0.95,
    metalness: 0.1,
    polygonOffset: true,
    polygonOffsetFactor: -3.0,
    polygonOffsetUnits: -3.0,
  });
  const cavityMesh = new THREE.Mesh(cavityGeo, cavityMat);
  cavityMesh.position.y = 0.008 * scale;
  cavityMesh.renderOrder = 10;
  cavityMesh.receiveShadow = true;
  group.add(cavityMesh);

  // 2. Jagged fractured bitumen rim lip (high contrast broken asphalt ring)
  const rimGeo = new THREE.RingGeometry(0.095 * scale, 0.145 * scale, 24);
  const rimMat = new THREE.MeshStandardMaterial({
    color: 0x272a33,
    roughness: 0.88,
    metalness: 0.20,
    side: THREE.DoubleSide,
    polygonOffset: true,
    polygonOffsetFactor: -4.0,
    polygonOffsetUnits: -4.0,
  });
  const rimMesh = new THREE.Mesh(rimGeo, rimMat);
  rimMesh.rotation.x = -Math.PI / 2;
  rimMesh.position.y = 0.016 * scale;
  rimMesh.renderOrder = 11;
  rimMesh.receiveShadow = true;
  group.add(rimMesh);

  // 3. Stagnant rainwater puddle (Glossy specular reflection matching pothole_waterlogged_ground.png)
  const puddleGeo = new THREE.CircleGeometry(0.088 * scale, 24);
  const puddleMat = new THREE.MeshStandardMaterial({
    color: 0x050912,
    roughness: 0.02,
    metalness: 0.96,
    transparent: true,
    opacity: 0.96,
    side: THREE.DoubleSide,
    polygonOffset: true,
    polygonOffsetFactor: -5.0,
    polygonOffsetUnits: -5.0,
  });
  const puddleMesh = new THREE.Mesh(puddleGeo, puddleMat);
  puddleMesh.rotation.x = -Math.PI / 2;
  puddleMesh.position.y = 0.012 * scale;
  puddleMesh.renderOrder = 12;
  puddleMesh.receiveShadow = true;
  group.add(puddleMesh);

  // 4. Broken asphalt stones / aggregate debris around crater
  const debrisPositions = [
    [0.12, 0.016, 0.06],
    [-0.11, 0.016, -0.07],
    [0.05, 0.016, -0.13],
    [-0.09, 0.016, 0.09],
    [0.13, 0.016, -0.04],
    [-0.04, 0.016, 0.12],
  ];
  const stoneMat = new THREE.MeshStandardMaterial({
    color: 0x3b404a,
    roughness: 0.95,
    polygonOffset: true,
    polygonOffsetFactor: -4.0,
    polygonOffsetUnits: -4.0,
  });
  debrisPositions.forEach(([dx, dy, dz]) => {
    const stoneGeo = new THREE.DodecahedronGeometry(0.010 * scale, 0);
    const stoneMesh = new THREE.Mesh(stoneGeo, stoneMat);
    stoneMesh.position.set(dx * scale, dy * scale, dz * scale);
    stoneMesh.renderOrder = 11;
    stoneMesh.castShadow = true;
    group.add(stoneMesh);
  });

  return group;
}

function create3DManholeMesh(scale = 1.0): THREE.Group {
  const group = new THREE.Group();
  group.name = 'defect_3d_manhole';

  // 1. Cast-Iron Outer Collar Frame (diameter ~0.17 units, ~0.6m in model scale)
  const frameGeo = new THREE.CylinderGeometry(0.082 * scale, 0.088 * scale, 0.014 * scale, 24);
  const frameMat = new THREE.MeshStandardMaterial({
    color: 0x1c1e23,
    metalness: 0.90,
    roughness: 0.32,
    polygonOffset: true,
    polygonOffsetFactor: -3.0,
    polygonOffsetUnits: -3.0,
  });
  const frameMesh = new THREE.Mesh(frameGeo, frameMat);
  frameMesh.position.y = 0.007 * scale;
  frameMesh.renderOrder = 10;
  frameMesh.castShadow = true;
  frameMesh.receiveShadow = true;
  group.add(frameMesh);

  // 2. Raised circular lid with knurled iron texture
  const lidGeo = new THREE.CylinderGeometry(0.074 * scale, 0.074 * scale, 0.016 * scale, 24);
  const lidMat = new THREE.MeshStandardMaterial({
    color: 0x262930,
    metalness: 0.88,
    roughness: 0.38,
    polygonOffset: true,
    polygonOffsetFactor: -4.0,
    polygonOffsetUnits: -4.0,
  });
  const lidMesh = new THREE.Mesh(lidGeo, lidMat);
  lidMesh.position.y = 0.010 * scale;
  lidMesh.renderOrder = 11;
  lidMesh.castShadow = true;
  lidMesh.receiveShadow = true;
  group.add(lidMesh);

  // 3. Concentric ribbed traction rings (anti-skid grooves)
  const ring1Geo = new THREE.TorusGeometry(0.048 * scale, 0.0035 * scale, 4, 20);
  const ring2Geo = new THREE.TorusGeometry(0.026 * scale, 0.0035 * scale, 4, 16);
  const ribMat = new THREE.MeshStandardMaterial({
    color: 0x16181c,
    metalness: 0.92,
    roughness: 0.28,
    polygonOffset: true,
    polygonOffsetFactor: -5.0,
    polygonOffsetUnits: -5.0,
  });

  const ring1Mesh = new THREE.Mesh(ring1Geo, ribMat);
  ring1Mesh.rotation.x = -Math.PI / 2;
  ring1Mesh.position.y = 0.019 * scale;
  ring1Mesh.renderOrder = 12;
  group.add(ring1Mesh);

  const ring2Mesh = new THREE.Mesh(ring2Geo, ribMat);
  ring2Mesh.rotation.x = -Math.PI / 2;
  ring2Mesh.position.y = 0.019 * scale;
  ring2Mesh.renderOrder = 12;
  group.add(ring2Mesh);

  // 4. Center Utility Pick Keyhole Slot
  const slotGeo = new THREE.BoxGeometry(0.016 * scale, 0.006 * scale, 0.008 * scale);
  const slotMat = new THREE.MeshBasicMaterial({ color: 0x08090a });
  const slotMesh = new THREE.Mesh(slotGeo, slotMat);
  slotMesh.position.y = 0.020 * scale;
  slotMesh.renderOrder = 13;
  group.add(slotMesh);

  // 5. Caution Hazard Perimeter Ring (diameter ~0.22 units, bright amber warning collar)
  const hazardGeo = new THREE.RingGeometry(0.088 * scale, 0.116 * scale, 24);
  const hazardMat = new THREE.MeshStandardMaterial({
    color: 0xd97706, // Amber warning collar matching BWSSB ground photo
    roughness: 0.60,
    side: THREE.DoubleSide,
    polygonOffset: true,
    polygonOffsetFactor: -3.5,
    polygonOffsetUnits: -3.5,
  });
  const hazardMesh = new THREE.Mesh(hazardGeo, hazardMat);
  hazardMesh.rotation.x = -Math.PI / 2;
  hazardMesh.position.y = 0.014 * scale;
  hazardMesh.renderOrder = 11;
  group.add(hazardMesh);

  return group;
}

function create3DGarbageDumpMesh(scale = 1.0): THREE.Group {
  const group = new THREE.Group();
  group.name = 'defect_3d_garbage_dump';

  // 1. Organic base refuse mound (diameter ~0.28 units, ~1.0m on sidewalk curb)
  const moundGeo = new THREE.SphereGeometry(0.14 * scale, 10, 6);
  moundGeo.scale(1.3, 0.35, 1.0);
  const moundMat = new THREE.MeshStandardMaterial({
    color: 0x3d362c,
    roughness: 0.95,
    polygonOffset: true,
    polygonOffsetFactor: -3.0,
    polygonOffsetUnits: -3.0,
  });
  const moundMesh = new THREE.Mesh(moundGeo, moundMat);
  moundMesh.position.y = 0.015 * scale;
  moundMesh.renderOrder = 10;
  moundMesh.castShadow = true;
  moundMesh.receiveShadow = true;
  group.add(moundMesh);

  // 2. Stacked municipal refuse sacks
  const bagConfigs = [
    { x: -0.050, y: 0.035, z: 0.02, r: 0.052, color: 0xe2e8f0, sx: 1.15, sy: 0.9, sz: 1.0 }, // White polythene sack
    { x: 0.046, y: 0.038, z: -0.025, r: 0.058, color: 0x1e293b, sx: 1.0, sy: 0.95, sz: 1.2 }, // Black garbage sack
    { x: -0.012, y: 0.058, z: -0.015, r: 0.042, color: 0x166534, sx: 1.1, sy: 0.85, sz: 1.0 }, // Green bio-waste sack
    { x: 0.032, y: 0.030, z: 0.048, r: 0.038, color: 0x0284c7, sx: 0.95, sy: 0.9, sz: 1.05 }, // Blue municipal sack
  ];

  bagConfigs.forEach((cfg) => {
    const bagGeo = new THREE.DodecahedronGeometry(cfg.r * scale, 1);
    bagGeo.scale(cfg.sx, cfg.sy, cfg.sz);
    const bagMat = new THREE.MeshStandardMaterial({
      color: cfg.color,
      roughness: 0.45,
      metalness: 0.12,
      polygonOffset: true,
      polygonOffsetFactor: -3.5,
      polygonOffsetUnits: -3.5,
    });
    const bagMesh = new THREE.Mesh(bagGeo, bagMat);
    bagMesh.position.set(cfg.x * scale, cfg.y * scale, cfg.z * scale);
    bagMesh.rotation.set(Math.random() * 0.4, Math.random() * Math.PI, Math.random() * 0.3);
    bagMesh.renderOrder = 11;
    bagMesh.castShadow = true;
    bagMesh.receiveShadow = true;
    group.add(bagMesh);
  });

  // 3. Discarded cardboard packing carton boxes
  const boxConfigs = [
    { x: -0.080, y: 0.022, z: -0.05, w: 0.070, h: 0.034, d: 0.055, rotY: 0.4 },
    { x: 0.082, y: 0.018, z: 0.035, w: 0.060, h: 0.030, d: 0.045, rotY: -0.6 },
  ];
  const cartonMat = new THREE.MeshStandardMaterial({
    color: 0x92400e,
    roughness: 0.92,
    polygonOffset: true,
    polygonOffsetFactor: -3.5,
    polygonOffsetUnits: -3.5,
  });
  boxConfigs.forEach((box) => {
    const boxGeo = new THREE.BoxGeometry(box.w * scale, box.h * scale, box.d * scale);
    const boxMesh = new THREE.Mesh(boxGeo, cartonMat);
    boxMesh.position.set(box.x * scale, box.y * scale, box.z * scale);
    boxMesh.rotation.y = box.rotY;
    boxMesh.renderOrder = 11;
    boxMesh.castShadow = true;
    group.add(boxMesh);
  });

  return group;
}

function create3DPatchWorkMesh(scale = 1.0): THREE.Group {
  const group = new THREE.Group();
  group.name = 'defect_3d_patch_work';

  // Rectangular fresh bituminous repair cut (width ~0.38, length ~0.52)
  const patchGeo = new THREE.BoxGeometry(0.38 * scale, 0.012 * scale, 0.52 * scale);
  const patchMat = new THREE.MeshStandardMaterial({
    color: 0x131518,
    roughness: 0.60,
    metalness: 0.20,
    polygonOffset: true,
    polygonOffsetFactor: -3.0,
    polygonOffsetUnits: -3.0,
  });
  const patchMesh = new THREE.Mesh(patchGeo, patchMat);
  patchMesh.position.y = 0.006 * scale;
  patchMesh.renderOrder = 10;
  patchMesh.receiveShadow = true;
  group.add(patchMesh);

  // Bitumen perimeter seam sealant border
  const borderGeo = new THREE.BoxGeometry(0.40 * scale, 0.014 * scale, 0.54 * scale);
  const borderMat = new THREE.MeshStandardMaterial({
    color: 0x08090b,
    roughness: 0.50,
    metalness: 0.30,
    polygonOffset: true,
    polygonOffsetFactor: -2.5,
    polygonOffsetUnits: -2.5,
  });
  const borderMesh = new THREE.Mesh(borderGeo, borderMat);
  borderMesh.position.y = 0.005 * scale;
  borderMesh.renderOrder = 9;
  group.add(borderMesh);

  return group;
}

export const ThreeTwinViewer: React.FC<ThreeTwinViewerProps> = ({
  modelType = 'street_scene_v3',
  cameraView = 'ISOMETRIC',
  selectedAsset,
  onSelectAsset,
  trafficStatus = 'CONGESTED',
  locationId = 'bannerghatta',
  onLocationChange,
}) => {
  const mountRef = useRef<HTMLDivElement>(null);
  const containerRef = useRef<HTMLDivElement>(null);
  const sceneRef = useRef<THREE.Scene | null>(null);
  const cameraRef = useRef<THREE.PerspectiveCamera | null>(null);
  const rendererRef = useRef<THREE.WebGLRenderer | null>(null);
  const groupRef = useRef<THREE.Group | null>(null);
  const pinsGroupRef = useRef<THREE.Group | null>(null);

  // References to customizable mesh materials
  const roadMaterialsRef = useRef<THREE.MeshStandardMaterial[]>([]);
  const buildingMaterialsRef = useRef<THREE.MeshStandardMaterial[]>([]);
  const defectMaterialsRef = useRef<THREE.MeshStandardMaterial[]>([]);

  // Smooth camera zoom animation targets
  const targetCamPosRef = useRef<THREE.Vector3 | null>(null);
  const targetLookAtRef = useRef<THREE.Vector3 | null>(null);
  const currentLookAtRef = useRef<THREE.Vector3>(new THREE.Vector3(0, 1.6, 0));
  const selectedAssetRef = useRef<Detected3DObject | null>(selectedAsset);

  const [loading, setLoading] = useState(true);
  const [isFullscreen, setIsFullscreen] = useState(false);
  const [currentLocationId, setCurrentLocationId] = useState(locationId);

  // Admin Color Palette Tuning State
  const [activePaletteKey, setActivePaletteKey] = useState<string>('bangalore_weathered');
  const [customPalette, setCustomPalette] = useState<ColorPalette>(COLOR_PALETTES.bangalore_weathered);
  const [showColorTuner, setShowColorTuner] = useState(false);
  const [showImageComparison, setShowImageComparison] = useState(false);
  const [showAssetWindow, setShowAssetWindow] = useState(false);
  const [verifiedAssetsMap, setVerifiedAssetsMap] = useState<Record<string, any>>(() => {
    try {
      return JSON.parse(localStorage.getItem('urbansetu_verified_assets') || '{}');
    } catch {
      return {};
    }
  });

  useEffect(() => {
    const handleSync = () => {
      try {
        const stored = JSON.parse(localStorage.getItem('urbansetu_verified_assets') || '{}');
        setVerifiedAssetsMap(stored);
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

  const currentLocation =
    STITCHED_LOCATIONS.find((loc) => loc.id === currentLocationId) || STITCHED_LOCATIONS[0];

  const handleLocationSwitch = (newLocId: string) => {
    setCurrentLocationId(newLocId);
    onLocationChange?.(newLocId);
    const loc = STITCHED_LOCATIONS.find((l) => l.id === newLocId);
    if (loc && loc.assets[0]) {
      onSelectAsset(loc.assets[0]);
    }
  };

  const modelPathMap: Record<ModelType, string> = {
    street_scene_v3: '/assets/street_scene_v3.glb',
    corridor_model: '/assets/corridor_model.glb',
    option_a_25d_twin: '/assets/option_a_25d_twin.glb',
  };

  // -------------------------------------------------------------------------
  // Apply Material Colors to 3D Scene Meshes
  // -------------------------------------------------------------------------
  const applyPaletteColors = (pal: ColorPalette) => {
    roadMaterialsRef.current.forEach((mat) => {
      mat.color.set(pal.road);
      mat.roughness = pal.roughness;
      mat.metalness = pal.metallic;
    });

    buildingMaterialsRef.current.forEach((mat) => {
      mat.color.set(pal.building);
      mat.roughness = 0.75;
      mat.metalness = 0.08;
    });

    defectMaterialsRef.current.forEach((mat) => {
      mat.color.set(pal.pothole);
      mat.roughness = 0.25;
    });
  };

  const handlePaletteSelect = (key: string) => {
    setActivePaletteKey(key);
    const pal = COLOR_PALETTES[key];
    if (pal) {
      setCustomPalette(pal);
      applyPaletteColors(pal);
    }
  };

  const handleColorChange = (key: keyof ColorPalette, value: any) => {
    const updated = { ...customPalette, [key]: value };
    setCustomPalette(updated);
    applyPaletteColors(updated);
  };

  // Camera projection positioning
  const setCameraPerspective = (view: TwinCameraView, smooth = false) => {
    const cam = cameraRef.current;
    const group = groupRef.current;
    if (!cam) return;

    if (group && !smooth) {
      group.rotation.set(0, 0, 0);
      group.position.set(0, 0, 0);
    }

    let targetPos = new THREE.Vector3(8.8, 7.8, 9.8);
    let targetLook = new THREE.Vector3(0, 1.6, 0);

    switch (view) {
      case 'TOP_DOWN':
        targetPos = new THREE.Vector3(0, 14.5, 1.2);
        targetLook = new THREE.Vector3(0, 0, 0);
        break;
      case 'ISOMETRIC':
        targetPos = new THREE.Vector3(8.8, 7.8, 9.8);
        targetLook = new THREE.Vector3(0, 1.6, 0);
        break;
      case 'STREET':
        targetPos = new THREE.Vector3(0, 1.4, 7.0);
        targetLook = new THREE.Vector3(0, 1.5, 0);
        break;
    }

    if (smooth) {
      targetCamPosRef.current = targetPos;
      targetLookAtRef.current = targetLook;
    } else {
      cam.position.copy(targetPos);
      cam.lookAt(targetLook);
      currentLookAtRef.current.copy(targetLook);
      targetCamPosRef.current = null;
      targetLookAtRef.current = null;
    }
  };

  useEffect(() => {
    if (!selectedAsset) {
      setCameraPerspective(cameraView, true);
    }
  }, [cameraView]);

  useEffect(() => {
    selectedAssetRef.current = selectedAsset;
    if (selectedAsset) {
      if (groupRef.current) {
        groupRef.current.rotation.set(0, 0, 0);
      }
      const px = selectedAsset.pos[0];
      const py = selectedAsset.pos[1];
      const pz = selectedAsset.pos[2];

      targetCamPosRef.current = new THREE.Vector3(px + 0.75, py + 0.65, pz + 0.95);
      targetLookAtRef.current = new THREE.Vector3(px, py + 0.04, pz);
    } else {
      setCameraPerspective(cameraView, true);
    }
  }, [selectedAsset]);

  const handleZoomIn = () => {
    const cam = cameraRef.current;
    if (!cam) return;
    if (cam.position.length() > 3.5) {
      cam.position.multiplyScalar(0.82);
    }
  };

  const handleZoomOut = () => {
    const cam = cameraRef.current;
    if (!cam) return;
    if (cam.position.length() < 35) {
      cam.position.multiplyScalar(1.2);
    }
  };

  const handleResetCamera = () => {
    onSelectAsset(null as any);
    setCameraPerspective(cameraView, true);
  };

  const toggleFullscreen = () => {
    if (!containerRef.current) return;
    if (!document.fullscreenElement) {
      containerRef.current.requestFullscreen().then(() => setIsFullscreen(true)).catch(() => {});
    } else {
      document.exitFullscreen().then(() => setIsFullscreen(false)).catch(() => {});
    }
  };

  // -------------------------------------------------------------------------
  // Main Three.js Scene Setup & Model Loading
  // -------------------------------------------------------------------------
  useEffect(() => {
    const container = mountRef.current;
    if (!container) return;

    setLoading(true);
    roadMaterialsRef.current = [];
    buildingMaterialsRef.current = [];
    defectMaterialsRef.current = [];

    const scene = new THREE.Scene();
    scene.background = new THREE.Color(0x0b0f19);
    sceneRef.current = scene;

    const camera = new THREE.PerspectiveCamera(
      45,
      container.clientWidth / container.clientHeight,
      0.1,
      1000
    );
    cameraRef.current = camera;

    const renderer = new THREE.WebGLRenderer({
      antialias: true,
      alpha: true,
      powerPreference: 'high-performance',
    });
    renderer.setSize(container.clientWidth, container.clientHeight);
    renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2));
    renderer.shadowMap.enabled = true;
    renderer.shadowMap.type = THREE.PCFSoftShadowMap;
    renderer.toneMapping = THREE.ACESFilmicToneMapping;
    renderer.toneMappingExposure = 1.25;
    container.innerHTML = '';
    container.appendChild(renderer.domElement);
    rendererRef.current = renderer;

    // Architectural Lighting
    const ambientLight = new THREE.AmbientLight(0xffffff, 1.4);
    scene.add(ambientLight);

    const sunLight = new THREE.DirectionalLight(0xfffdf0, 2.4);
    sunLight.position.set(18, 35, -15);
    sunLight.castShadow = true;
    scene.add(sunLight);

    const fillLight = new THREE.DirectionalLight(0xd8eafe, 1.0);
    fillLight.position.set(-15, 20, 15);
    scene.add(fillLight);

    const twinGroup = new THREE.Group();
    scene.add(twinGroup);
    groupRef.current = twinGroup;

    // Pinpoints Group for all localized defects
    const pinsGroup = new THREE.Group();
    twinGroup.add(pinsGroup);
    pinsGroupRef.current = pinsGroup;

    const animatedPins: {
      ringMesh: THREE.Mesh;
      headMesh: THREE.Mesh;
      labelSprite: THREE.Sprite;
      asset: Detected3DObject;
    }[] = [];

    // Build 3D Pinpoint Markers for Current Location's Assets
    currentLocation.assets.forEach((asset) => {
      const pinObj = new THREE.Group();
      pinObj.name = `pin_${asset.id}`;
      pinObj.userData = { assetId: asset.id, asset };

      // Radar pulse ring on ground (calibrated diameter ~0.24 units)
      const ringGeo = new THREE.RingGeometry(0.08, 0.12, 24);
      const ringMat = new THREE.MeshBasicMaterial({
        color: new THREE.Color(asset.color),
        side: THREE.DoubleSide,
        transparent: true,
        opacity: 0.75,
        polygonOffset: true,
        polygonOffsetFactor: -3.0,
        polygonOffsetUnits: -3.0,
      });
      const ringMesh = new THREE.Mesh(ringGeo, ringMat);
      ringMesh.rotation.x = -Math.PI / 2;
      ringMesh.position.set(asset.pos[0], asset.pos[1] + 0.003, asset.pos[2]);
      ringMesh.renderOrder = 12;
      ringMesh.userData = { assetId: asset.id, asset };

      // Solid inner dot
      const dotGeo = new THREE.CircleGeometry(0.035, 16);
      const dotMat = new THREE.MeshBasicMaterial({
        color: new THREE.Color(asset.color),
        side: THREE.DoubleSide,
        polygonOffset: true,
        polygonOffsetFactor: -4.0,
        polygonOffsetUnits: -4.0,
      });
      const dotMesh = new THREE.Mesh(dotGeo, dotMat);
      dotMesh.rotation.x = -Math.PI / 2;
      dotMesh.position.set(asset.pos[0], asset.pos[1] + 0.004, asset.pos[2]);
      dotMesh.renderOrder = 13;
      dotMesh.userData = { assetId: asset.id, asset };

      // Needle pin stem
      const stemGeo = new THREE.CylinderGeometry(0.006, 0.003, 0.28, 8);
      const stemMat = new THREE.MeshStandardMaterial({
        color: 0xffffff,
        roughness: 0.2,
        metalness: 0.8,
        emissive: new THREE.Color(asset.color),
        emissiveIntensity: 0.35,
      });
      const stemMesh = new THREE.Mesh(stemGeo, stemMat);
      stemMesh.position.set(asset.pos[0], asset.pos[1] + 0.14, asset.pos[2]);
      stemMesh.userData = { assetId: asset.id, asset };

      // Glowing spherical beacon head
      const headGeo = new THREE.SphereGeometry(0.045, 16, 16);
      const headMat = new THREE.MeshStandardMaterial({
        color: new THREE.Color(asset.color),
        roughness: 0.1,
        metalness: 0.25,
        emissive: new THREE.Color(asset.color),
        emissiveIntensity: 0.9,
      });
      const headMesh = new THREE.Mesh(headGeo, headMat);
      headMesh.position.set(asset.pos[0], asset.pos[1] + 0.28, asset.pos[2]);
      headMesh.userData = { assetId: asset.id, asset };

      // Floating Billboard Label
      const labelSprite = createPinBillboardSprite(`${asset.icon} ${asset.code}`, asset.color);
      labelSprite.scale.set(0.65, 0.16, 1.0);
      labelSprite.position.set(asset.pos[0], asset.pos[1] + 0.42, asset.pos[2]);
      labelSprite.userData = { assetId: asset.id, asset };

      // 3D Realistic Defect Model (Potholes, Manholes, Garbage Dump, Patch Work)
      let defectMesh: THREE.Group | null = null;
      if (asset.id === 'POTHOLE' || asset.category === 'defect') {
        defectMesh = create3DPotholeMesh(1.0);
      } else if (asset.id === 'MANHOLE' || asset.category === 'utility') {
        defectMesh = create3DManholeMesh(1.0);
      } else if (asset.id === 'GARBAGE_DUMP' || asset.category === 'environment') {
        defectMesh = create3DGarbageDumpMesh(1.0);
      } else if (asset.id === 'PATCH_WORK' || asset.category === 'road') {
        defectMesh = create3DPatchWorkMesh(1.0);
      }

      if (defectMesh) {
        defectMesh.position.set(asset.pos[0], asset.pos[1], asset.pos[2]);
        defectMesh.userData = { assetId: asset.id, asset };
        pinObj.add(defectMesh);
      }

      pinObj.add(ringMesh);
      pinObj.add(dotMesh);
      pinObj.add(stemMesh);
      pinObj.add(headMesh);
      pinObj.add(labelSprite);

      pinsGroup.add(pinObj);

      animatedPins.push({
        ringMesh,
        headMesh,
        labelSprite,
        asset,
      });
    });

    // -----------------------------------------------------------------------
    // Build Procedural Indian Corridor Elements (Road, Curbs, Buildings, Pothole)
    // -----------------------------------------------------------------------
    const buildProceduralStreet = () => {
      // 1. Road Surface Mesh
      const roadGeo = new THREE.PlaneGeometry(7.2, 18.0);
      const roadMat = new THREE.MeshStandardMaterial({
        color: new THREE.Color(customPalette.road),
        roughness: customPalette.roughness,
        metalness: customPalette.metallic,
      });
      roadMaterialsRef.current.push(roadMat);
      const roadMesh = new THREE.Mesh(roadGeo, roadMat);
      roadMesh.rotation.x = -Math.PI / 2;
      roadMesh.position.y = 0;
      roadMesh.receiveShadow = true;
      twinGroup.add(roadMesh);

      // 2. White Center Dashed Line
      for (let z = -8; z <= 8; z += 2.5) {
        const stripeGeo = new THREE.PlaneGeometry(0.12, 1.2);
        const stripeMat = new THREE.MeshBasicMaterial({ color: 0xffffff });
        const stripeMesh = new THREE.Mesh(stripeGeo, stripeMat);
        stripeMesh.rotation.x = -Math.PI / 2;
        stripeMesh.position.set(0, 0.01, z);
        twinGroup.add(stripeMesh);
      }

      // 3. Indian Alternating Yellow & Black Curbs (Left & Right)
      [-3.6, 3.6].forEach((xOffset) => {
        for (let z = -9; z <= 9; z += 0.8) {
          const isYellow = Math.floor((z + 10) / 0.8) % 2 === 0;
          const curbGeo = new THREE.BoxGeometry(0.25, 0.18, 0.78);
          const curbMat = new THREE.MeshStandardMaterial({
            color: new THREE.Color(isYellow ? customPalette.curbYellow : customPalette.curbBlack),
            roughness: 0.75,
          });
          const curbMesh = new THREE.Mesh(curbGeo, curbMat);
          curbMesh.position.set(xOffset, 0.09, z);
          curbMesh.castShadow = true;
          curbMesh.receiveShadow = true;
          twinGroup.add(curbMesh);
        }
      });

      // 4. Sidewalk Paver Walkways
      [-4.6, 4.6].forEach((xOffset) => {
        const sidewalkGeo = new THREE.BoxGeometry(1.8, 0.16, 18.0);
        const sidewalkMat = new THREE.MeshStandardMaterial({
          color: 0x94a3b8,
          roughness: 0.85,
        });
        const sidewalkMesh = new THREE.Mesh(sidewalkGeo, sidewalkMat);
        sidewalkMesh.position.set(xOffset, 0.08, 0);
        sidewalkMesh.receiveShadow = true;
        twinGroup.add(sidewalkMesh);
      });

      // 5. Buildings along Corridor (with customizable facade colors)
      const buildingConfigs = [
        { x: -6.4, z: -4.5, w: 2.2, h: 5.8, d: 4.0, color: customPalette.building },
        { x: -6.4, z: 2.5, w: 2.2, h: 4.2, d: 5.5, color: '#C5C0B8' },
        { x: 6.4, z: -3.0, w: 2.2, h: 6.5, d: 5.0, color: customPalette.building },
        { x: 6.4, z: 4.5, w: 2.2, h: 4.8, d: 4.2, color: '#CBD5E1' },
      ];

      buildingConfigs.forEach((cfg) => {
        const bldgGeo = new THREE.BoxGeometry(cfg.w, cfg.h, cfg.d);
        const bldgMat = new THREE.MeshStandardMaterial({
          color: new THREE.Color(cfg.color),
          roughness: 0.78,
          metalness: 0.08,
        });
        buildingMaterialsRef.current.push(bldgMat);
        const bldgMesh = new THREE.Mesh(bldgGeo, bldgMat);
        bldgMesh.position.set(cfg.x, cfg.h / 2, cfg.z);
        bldgMesh.castShadow = true;
        bldgMesh.receiveShadow = true;
        twinGroup.add(bldgMesh);
      });

      // 6. Realistic 3D Defects (Potholes, Manholes, Garbage Dump)
      const pMesh = create3DPotholeMesh(1.0);
      pMesh.position.set(-0.35, 0.086, 0.5);
      twinGroup.add(pMesh);

      const mMesh = create3DManholeMesh(1.0);
      mMesh.position.set(0.45, 0.104, 0.2);
      twinGroup.add(mMesh);

      const gMesh = create3DGarbageDumpMesh(1.0);
      gMesh.position.set(0.55, 0.104, 0.6);
      twinGroup.add(gMesh);
    };

    // Load Model or fall back to procedural authentic Indian corridor
    const loader = new GLTFLoader();
    let isCancelled = false;
    let animationFrameId: number;

    const path = modelPathMap[modelType] || modelPathMap.street_scene_v3;

    loader.load(
      path,
      (gltf) => {
        if (isCancelled) return;
        setLoading(false);
        const model = gltf.scene;

        const box = new THREE.Box3().setFromObject(model);
        const size = box.getSize(new THREE.Vector3());
        const maxDim = Math.max(size.x, size.y, size.z);
        const targetScale = maxDim > 0 ? 10.0 / maxDim : 1.0;
        model.scale.set(targetScale, targetScale, targetScale);

        const scaledBox = new THREE.Box3().setFromObject(model);
        const scaledCenter = scaledBox.getCenter(new THREE.Vector3());
        model.position.x = -scaledCenter.x;
        model.position.y = -scaledBox.min.y;
        model.position.z = -scaledCenter.z;

        // Traverse loaded model and customize materials
        model.traverse((child) => {
          if ((child as THREE.Mesh).isMesh) {
            const mesh = child as THREE.Mesh;
            mesh.castShadow = true;
            mesh.receiveShadow = true;

            const name = (mesh.name || '').toLowerCase();
            if (name.includes('road') || name.includes('asphalt') || name.includes('street')) {
              if (mesh.material) {
                const mat = (
                  Array.isArray(mesh.material) ? mesh.material[0] : mesh.material
                ) as THREE.MeshStandardMaterial;
                if (mat) {
                  mat.color.set(customPalette.road);
                  mat.roughness = customPalette.roughness;
                  roadMaterialsRef.current.push(mat);
                }
              }
            } else if (name.includes('building') || name.includes('facade') || name.includes('wall')) {
              if (mesh.material) {
                const mat = (
                  Array.isArray(mesh.material) ? mesh.material[0] : mesh.material
                ) as THREE.MeshStandardMaterial;
                if (mat) {
                  mat.color.set(customPalette.building);
                  buildingMaterialsRef.current.push(mat);
                }
              }
            } else if (name.includes('pothole') || name.includes('cavity')) {
              if (mesh.material) {
                const mat = (
                  Array.isArray(mesh.material) ? mesh.material[0] : mesh.material
                ) as THREE.MeshStandardMaterial;
                if (mat) {
                  mat.color.set(customPalette.pothole);
                  defectMaterialsRef.current.push(mat);
                }
              }
            }
          }
        });

        twinGroup.add(model);
        setCameraPerspective(cameraView, false);
      },
      undefined,
      (err) => {
        console.warn('[ThreeTwinViewer] Loading procedural street:', err);
        buildProceduralStreet();
        setLoading(false);
        setCameraPerspective(cameraView, false);
      }
    );

    // Raycaster for clicking 3D pinpoints
    const raycaster = new THREE.Raycaster();
    const mouse = new THREE.Vector2();

    const handlePointerClick = (clientX: number, clientY: number) => {
      if (!container || !cameraRef.current || !pinsGroupRef.current) return;
      const rect = container.getBoundingClientRect();
      const clickX = clientX - rect.left;
      const clickY = clientY - rect.top;
      mouse.x = (clickX / rect.width) * 2 - 1;
      mouse.y = -(clickY / rect.height) * 2 + 1;

      raycaster.setFromCamera(mouse, cameraRef.current);
      const intersects = raycaster.intersectObjects(pinsGroupRef.current.children, true);
      if (intersects.length > 0) {
        let obj: THREE.Object3D | null = intersects[0].object;
        while (obj && !obj.userData?.asset) {
          obj = obj.parent;
        }
        if (obj?.userData?.asset) {
          onSelectAsset(obj.userData.asset);
          setShowAssetWindow(true);
          return;
        }
      }

      // Proximity selection in screen space (handles clicks near pin beacons & defect meshes)
      let nearestAsset: Detected3DObject | null = null;
      let minDistance = 55; // 55px radius threshold for easy touch & click

      currentLocation.assets.forEach((asset) => {
        const pinPos3D = new THREE.Vector3(asset.pos[0], asset.pos[1] + 0.25, asset.pos[2]);
        if (groupRef.current) pinPos3D.applyMatrix4(groupRef.current.matrixWorld);
        pinPos3D.project(cameraRef.current!);
        const screenX = ((pinPos3D.x + 1) * rect.width) / 2;
        const screenY = ((-pinPos3D.y + 1) * rect.height) / 2;
        const dist = Math.hypot(clickX - screenX, clickY - screenY);
        if (dist < minDistance && pinPos3D.z < 1) {
          minDistance = dist;
          nearestAsset = asset;
        }
      });

      if (nearestAsset) {
        onSelectAsset(nearestAsset);
        setShowAssetWindow(true);
      }
    };

    // Gestures: 1-finger orbit, 2-finger pinch/pan, mouse wheel
    let isDragging = false;
    let dragDist = 0;
    let previousMousePosition = { x: 0, y: 0 };
    let pointerDownTime = 0;

    const handleMouseDown = (e: MouseEvent) => {
      isDragging = true;
      dragDist = 0;
      previousMousePosition = { x: e.clientX, y: e.clientY };
      pointerDownTime = Date.now();
    };

    const handleMouseMove = (e: MouseEvent) => {
      if (!isDragging || !twinGroup) return;
      const deltaX = e.clientX - previousMousePosition.x;
      const deltaY = e.clientY - previousMousePosition.y;
      dragDist += Math.hypot(deltaX, deltaY);

      twinGroup.rotation.y += deltaX * 0.008;
      twinGroup.rotation.x = Math.max(-0.55, Math.min(0.55, twinGroup.rotation.x + deltaY * 0.006));
      previousMousePosition = { x: e.clientX, y: e.clientY };
    };

    const handleMouseUp = (e: MouseEvent) => {
      isDragging = false;
      if (dragDist < 6 && Date.now() - pointerDownTime < 350) {
        handlePointerClick(e.clientX, e.clientY);
      }
    };

    const handleWheel = (e: WheelEvent) => {
      if (isFullscreen || e.ctrlKey || e.metaKey) {
        e.preventDefault();
        if (!cameraRef.current) return;
        const cam = cameraRef.current;
        const factor = e.deltaY > 0 ? 1.07 : 0.93;
        const curDist = cam.position.length();
        const nextDist = curDist * factor;
        if (nextDist >= 3.5 && nextDist <= 35) {
          cam.position.multiplyScalar(factor);
        }
      }
    };

    container.addEventListener('mousedown', handleMouseDown);
    window.addEventListener('mousemove', handleMouseMove);
    window.addEventListener('mouseup', handleMouseUp);
    container.addEventListener('wheel', handleWheel, { passive: false });

    // Touch controls
    let initialTouchDist = 0;
    let touchStartTime = 0;

    const handleTouchStart = (e: TouchEvent) => {
      if (e.touches.length === 1) {
        isDragging = true;
        dragDist = 0;
        previousMousePosition = { x: e.touches[0].clientX, y: e.touches[0].clientY };
        touchStartTime = Date.now();
      } else if (e.touches.length === 2) {
        isDragging = false;
        initialTouchDist = Math.hypot(
          e.touches[0].clientX - e.touches[1].clientX,
          e.touches[0].clientY - e.touches[1].clientY
        );
      }
    };

    const handleTouchMove = (e: TouchEvent) => {
      if (e.touches.length === 1 && isDragging && twinGroup) {
        const deltaX = e.touches[0].clientX - previousMousePosition.x;
        const deltaY = e.touches[0].clientY - previousMousePosition.y;
        dragDist += Math.hypot(deltaX, deltaY);

        twinGroup.rotation.y += deltaX * 0.01;
        twinGroup.rotation.x = Math.max(-0.55, Math.min(0.55, twinGroup.rotation.x + deltaY * 0.008));
        previousMousePosition = { x: e.touches[0].clientX, y: e.touches[0].clientY };
      } else if (e.touches.length === 2 && cameraRef.current) {
        const dist = Math.hypot(
          e.touches[0].clientX - e.touches[1].clientX,
          e.touches[0].clientY - e.touches[1].clientY
        );
        const factor = initialTouchDist / dist;
        initialTouchDist = dist;
        const cam = cameraRef.current;
        const nextDist = cam.position.length() * factor;
        if (nextDist >= 3.5 && nextDist <= 35) {
          cam.position.multiplyScalar(factor);
        }
      }
    };

    const handleTouchEnd = (e: TouchEvent) => {
      isDragging = false;
      if (e.changedTouches.length === 1 && dragDist < 10 && Date.now() - touchStartTime < 350) {
        handlePointerClick(e.changedTouches[0].clientX, e.changedTouches[0].clientY);
      }
    };

    container.addEventListener('touchstart', handleTouchStart, { passive: true });
    container.addEventListener('touchmove', handleTouchMove, { passive: true });
    container.addEventListener('touchend', handleTouchEnd);

    // Animation Loop
    let clock = new THREE.Clock();
    const animate = () => {
      animationFrameId = requestAnimationFrame(animate);
      const time = clock.getElapsedTime();

      // Smooth camera interpolation
      if (targetCamPosRef.current && camera) {
        camera.position.lerp(targetCamPosRef.current, 0.08);
        if (camera.position.distanceTo(targetCamPosRef.current) < 0.03) {
          targetCamPosRef.current = null;
        }
      }

      if (targetLookAtRef.current && camera) {
        currentLookAtRef.current.lerp(targetLookAtRef.current, 0.08);
        camera.lookAt(currentLookAtRef.current);
        if (currentLookAtRef.current.distanceTo(targetLookAtRef.current) < 0.02) {
          targetLookAtRef.current = null;
        }
      }

      // Pulsing radar beacons for 3D pinpoints
      animatedPins.forEach(({ ringMesh, headMesh, labelSprite, asset }) => {
        const isSelected = selectedAssetRef.current?.id === asset.id;
        const pulse = Math.sin(time * 3.5);
        const baseScale = isSelected ? 1.45 : 1.0;
        const currentPulse = 1.0 + (isSelected ? 0.35 : 0.16) * pulse;
        ringMesh.scale.set(baseScale * currentPulse, baseScale * currentPulse, 1);
        (ringMesh.material as THREE.MeshBasicMaterial).opacity = isSelected ? 0.95 : 0.65 + 0.2 * pulse;

        if (isSelected) {
          (headMesh.material as THREE.MeshStandardMaterial).emissiveIntensity = 1.4 + 0.4 * pulse;
          labelSprite.scale.set(1.6, 0.39, 1.0);
        } else {
          (headMesh.material as THREE.MeshStandardMaterial).emissiveIntensity = 0.9;
          labelSprite.scale.set(1.3, 0.32, 1.0);
        }
      });

      renderer.render(scene, camera);
    };
    animate();

    const handleResize = () => {
      if (!container || !renderer || !camera) return;
      camera.aspect = container.clientWidth / container.clientHeight;
      camera.updateProjectionMatrix();
      renderer.setSize(container.clientWidth, container.clientHeight);
    };
    window.addEventListener('resize', handleResize);

    return () => {
      isCancelled = true;
      cancelAnimationFrame(animationFrameId);
      window.removeEventListener('resize', handleResize);
      container.removeEventListener('mousedown', handleMouseDown);
      window.removeEventListener('mousemove', handleMouseMove);
      window.removeEventListener('mouseup', handleMouseUp);
      container.removeEventListener('wheel', handleWheel);
      container.removeEventListener('touchstart', handleTouchStart);
      container.removeEventListener('touchend', handleTouchEnd);
      container.removeEventListener('touchmove', handleTouchMove);
      renderer.dispose();
    };
  }, [modelType, currentLocationId]);

  return (
    <div
      ref={containerRef}
      className={`relative w-full rounded-2xl overflow-hidden border border-[#334155]/60 bg-[#0B0F19] select-none ${
        isFullscreen ? 'fixed inset-0 z-50 rounded-none h-full' : 'h-[370px]'
      }`}
    >
      {/* Three.js Canvas Container */}
      <div ref={mountRef} className="w-full h-full cursor-grab active:cursor-grabbing select-none" />

      {/* Loading Skeleton */}
      {loading && (
        <div className="absolute inset-0 z-30 bg-slate-950/85 backdrop-blur-md flex flex-col items-center justify-center p-4 text-center">
          <div className="w-9 h-9 rounded-full border-3 border-teal-400 border-t-transparent animate-spin mb-2" />
          <h4 className="text-xs font-bold text-white tracking-wide">
            Rendering Stitched 3D Digital Twin...
          </h4>
          <p className="text-[10px] text-teal-400 mt-0.5 font-mono">
            {currentLocation.name}
          </p>
        </div>
      )}

      {/* 1. TOP-LEFT: STITCHED LOCATION SELECTOR (Admin View) */}
      <div className="absolute top-2 left-2 z-20 pointer-events-auto flex items-center gap-1 bg-[#0B1528]/90 backdrop-blur-md px-2 py-1 rounded-lg border border-white/20 shadow-lg max-w-[155px]">
        <MapPin className="w-3 h-3 text-rose-500 fill-rose-500 shrink-0" />
        <select
          value={currentLocationId}
          onChange={(e) => handleLocationSwitch(e.target.value)}
          className="bg-transparent text-[10px] font-bold text-white outline-none cursor-pointer pr-1 truncate max-w-[120px]"
        >
          {STITCHED_LOCATIONS.map((loc) => (
            <option key={loc.id} value={loc.id} className="bg-[#0B1528] text-white">
              {loc.name.split(',')[0]}
            </option>
          ))}
        </select>
      </div>

      {/* 2. TOP-RIGHT CONTROLS: COLOR TUNER, IMAGE PIP & FULLSCREEN */}
      <div className="absolute top-2 right-2 z-20 flex items-center gap-1 pointer-events-auto">
        {/* Toggle Real Street Image Overlay (PIP) */}
        <button
          onClick={() => setShowImageComparison(!showImageComparison)}
          title="Toggle Real Street Camera Anchor"
          className={`h-7 px-2 rounded-lg text-[9.5px] font-bold flex items-center gap-1 backdrop-blur-md border shadow-md transition-all cursor-pointer ${
            showImageComparison
              ? 'bg-urbanTeal text-white border-teal-300'
              : 'bg-black/75 text-slate-300 border-white/20 hover:text-white'
          }`}
        >
          <Camera className="w-3 h-3 text-teal-300" />
          <span>Photo</span>
        </button>

        {/* Tune 3D Colors (Buildings, Road, Pothole) */}
        <button
          onClick={() => setShowColorTuner(!showColorTuner)}
          title="Customize 3D Colors (Road, Buildings, Defect)"
          className={`h-7 px-2 rounded-lg text-[9.5px] font-bold flex items-center gap-1 backdrop-blur-md border shadow-md transition-all cursor-pointer ${
            showColorTuner
              ? 'bg-amber-600 text-white border-amber-300'
              : 'bg-black/75 text-amber-300 border-white/20 hover:bg-black/90'
          }`}
        >
          <Palette className="w-3 h-3 text-amber-300" />
          <span>Tuner</span>
        </button>

        {/* Fullscreen */}
        <button
          onClick={toggleFullscreen}
          title={isFullscreen ? 'Exit Fullscreen' : 'Fullscreen'}
          className="w-7 h-7 rounded-lg bg-black/75 backdrop-blur-md border border-white/20 text-white flex items-center justify-center shadow-md hover:bg-black/90 transition-all cursor-pointer"
        >
          {isFullscreen ? <Minimize2 className="w-3 h-3" /> : <Maximize2 className="w-3 h-3" />}
        </button>
      </div>

      {/* 3. REAL IMAGE PICTURE-IN-PICTURE (PIP) ANCHOR OVERLAY */}
      {showImageComparison && (
        <div className="absolute top-12 left-2.5 z-30 max-w-[280px] sm:max-w-xs bg-[#0B1528]/95 backdrop-blur-md rounded-xl border border-teal-500/50 shadow-2xl p-2 animate-fade-in pointer-events-auto">
          <div className="flex items-center justify-between pb-1.5 mb-1.5 border-b border-white/10 text-white">
            <div className="flex items-center gap-1.5">
              <Camera className="w-3.5 h-3.5 text-teal-400" />
              <span className="text-[10.5px] font-bold truncate">
                Stitched Real Ground Photo:
              </span>
            </div>
            <button
              onClick={() => setShowImageComparison(false)}
              className="p-0.5 hover:bg-white/20 rounded text-slate-400 hover:text-white"
            >
              <X className="w-3 h-3" />
            </button>
          </div>

          <div className="relative rounded-lg overflow-hidden aspect-[16/10] bg-black">
            <img
              src={currentLocation.streetImage}
              alt={currentLocation.name}
              className="w-full h-full object-cover"
            />
            <div className="absolute bottom-1 left-1 right-1 bg-black/80 px-2 py-0.5 rounded text-[9px] text-slate-300 font-mono truncate">
              {currentLocation.name}
            </div>
          </div>
        </div>
      )}

      {/* 4. ADMIN COLOR TUNER DRAWER (Road, Buildings, Pothole) */}
      {showColorTuner && (
        <div className="absolute top-12 right-2.5 z-30 w-72 bg-[#0B1528]/95 backdrop-blur-md rounded-2xl border border-amber-500/40 shadow-2xl p-3.5 text-white animate-fade-in pointer-events-auto space-y-3">
          <div className="flex items-center justify-between border-b border-white/10 pb-2">
            <div className="flex items-center gap-1.5">
              <Palette className="w-4 h-4 text-amber-400" />
              <h4 className="text-xs font-bold text-white">3D Color & Material Tuner</h4>
            </div>
            <button
              onClick={() => setShowColorTuner(false)}
              className="p-0.5 hover:bg-white/20 rounded text-slate-400 hover:text-white"
            >
              <X className="w-3.5 h-3.5" />
            </button>
          </div>

          {/* Preset Buttons */}
          <div>
            <span className="text-[10px] uppercase font-bold text-slate-400 tracking-wider block mb-1">
              Color Style Presets:
            </span>
            <div className="grid grid-cols-1 gap-1">
              {Object.entries(COLOR_PALETTES).map(([key, pal]) => (
                <button
                  key={key}
                  onClick={() => handlePaletteSelect(key)}
                  className={`px-2 py-1.5 rounded-lg text-left text-[10.5px] font-bold flex items-center justify-between border transition-all cursor-pointer ${
                    activePaletteKey === key
                      ? 'bg-amber-600/30 text-amber-300 border-amber-400 shadow-sm'
                      : 'bg-white/5 text-slate-300 border-white/10 hover:bg-white/10'
                  }`}
                >
                  <span>{pal.name}</span>
                  {activePaletteKey === key && <Check className="w-3 h-3 text-amber-300" />}
                </button>
              ))}
            </div>
          </div>

          {/* Color Swatch Controls */}
          <div className="space-y-2 pt-1 border-t border-white/10 text-xs">
            <div className="flex items-center justify-between">
              <span className="text-[11px] text-slate-300">Road Asphalt Color</span>
              <div className="flex items-center gap-2">
                <input
                  type="color"
                  value={customPalette.road}
                  onChange={(e) => handleColorChange('road', e.target.value)}
                  className="w-6 h-6 rounded cursor-pointer border border-white/30 bg-transparent"
                />
                <span className="text-[10px] font-mono text-slate-400">{customPalette.road}</span>
              </div>
            </div>

            <div className="flex items-center justify-between">
              <span className="text-[11px] text-slate-300">Building Facade Color</span>
              <div className="flex items-center gap-2">
                <input
                  type="color"
                  value={customPalette.building}
                  onChange={(e) => handleColorChange('building', e.target.value)}
                  className="w-6 h-6 rounded cursor-pointer border border-white/30 bg-transparent"
                />
                <span className="text-[10px] font-mono text-slate-400">{customPalette.building}</span>
              </div>
            </div>

            <div className="flex items-center justify-between">
              <span className="text-[11px] text-slate-300">Pothole Depression Cavity</span>
              <div className="flex items-center gap-2">
                <input
                  type="color"
                  value={customPalette.pothole}
                  onChange={(e) => handleColorChange('pothole', e.target.value)}
                  className="w-6 h-6 rounded cursor-pointer border border-white/30 bg-transparent"
                />
                <span className="text-[10px] font-mono text-slate-400">{customPalette.pothole}</span>
              </div>
            </div>
          </div>

          <p className="text-[9.5px] text-slate-400 pt-1 leading-tight">
            Changes live PBR surface shaders across road tarmac, concrete facades, and cavity depths as requested by Sir.
          </p>
        </div>
      )}

      {/* Right-Side Floating Zoom Navigation Rail */}
      <div className="absolute right-2.5 top-12 z-20 flex flex-col gap-1.5 pointer-events-auto">
        <button
          onClick={handleZoomIn}
          title="Zoom In (+)"
          className="w-7 h-7 rounded-lg bg-black/60 backdrop-blur-md border border-white/15 text-white flex items-center justify-center shadow-md hover:bg-teal-600/40 transition-all active:scale-90 cursor-pointer"
        >
          <ZoomIn className="w-3.5 h-3.5 text-teal-300" />
        </button>
        <button
          onClick={handleZoomOut}
          title="Zoom Out (-)"
          className="w-7 h-7 rounded-lg bg-black/60 backdrop-blur-md border border-white/15 text-white flex items-center justify-center shadow-md hover:bg-teal-600/40 transition-all active:scale-90 cursor-pointer"
        >
          <ZoomOut className="w-3.5 h-3.5 text-teal-300" />
        </button>
        <button
          onClick={handleResetCamera}
          title="Reset View Orientation"
          className="w-7 h-7 rounded-lg bg-black/60 backdrop-blur-md border border-white/15 text-white flex items-center justify-center shadow-md hover:bg-teal-600/40 transition-all active:scale-90 cursor-pointer"
        >
          <RotateCw className="w-3.5 h-3.5 text-teal-300" />
        </button>
      </div>

      {/* Pinpoint Zoom-In Callout Overlay */}
      {selectedAsset && (
        <div className="absolute top-12 left-2.5 right-2.5 z-20 pointer-events-auto animate-slide-down">
          <div className="bg-[#0B1528]/95 backdrop-blur-md rounded-xl p-2.5 border border-teal-500/50 shadow-2xl flex items-center justify-between gap-2.5 text-white">
            <div className="flex items-center gap-2 truncate">
              <div
                className="w-7 h-7 rounded-full flex items-center justify-center shrink-0 text-sm shadow-md"
                style={{
                  backgroundColor: `${selectedAsset.color}25`,
                  border: `1.5px solid ${selectedAsset.color}`,
                }}
              >
                {selectedAsset.icon}
              </div>
              <div className="truncate">
                <div className="flex items-center gap-1.5">
                  <span className="text-xs font-bold text-white font-mono">{selectedAsset.code}</span>
                  <span
                    className="text-[8.5px] px-1.5 py-0.2 rounded-full font-bold uppercase"
                    style={{ backgroundColor: `${selectedAsset.color}30`, color: selectedAsset.color }}
                  >
                    {selectedAsset.defectStatus || 'Pinpoint Inspected'}
                  </span>
                </div>
                <p className="text-[9.5px] text-teal-300 font-medium truncate mt-0.5">
                  {selectedAsset.dimensions} • {selectedAsset.location.split(' (')[0]}
                </p>
              </div>
            </div>
            <div className="flex items-center gap-1.5 shrink-0">
              <button
                onClick={() => setShowAssetWindow(true)}
                className="px-2.5 py-1 rounded-lg bg-urbanTeal hover:bg-teal-600 text-white text-[10px] font-bold flex items-center gap-1 transition-all cursor-pointer shadow-sm"
                title="Open Full Asset Window"
              >
                <ExternalLink className="w-3 h-3" />
                <span>Inspect Asset</span>
              </button>
              <button
                onClick={() => onSelectAsset(null as any)}
                className="px-2 py-1 rounded-lg bg-white/10 hover:bg-white/20 text-slate-200 hover:text-white text-[10px] font-bold flex items-center gap-1 shrink-0 transition-all cursor-pointer shadow-sm border border-white/10"
                title="Zoom Out to Full Corridor"
              >
                <RotateCw className="w-3 h-3 text-teal-300" />
                <span>Zoom Out</span>
              </button>
            </div>
          </div>
        </div>
      )}

      {/* EXECUTIVE ASSET INSPECTION WINDOW (ADMIN PORTAL) */}
      {showAssetWindow && selectedAsset && (
        <div className="fixed inset-0 z-[70] bg-black/85 backdrop-blur-md flex items-center justify-center p-3 pb-24 sm:pb-4 animate-fade-in pointer-events-auto">
          <div className="relative max-w-lg w-full bg-[#0B1528] rounded-2xl border border-teal-500/40 overflow-hidden shadow-2xl flex flex-col max-h-[calc(100%-80px)]">
            {/* Header */}
            <div className="flex items-center justify-between p-3.5 border-b border-white/10 bg-[#15233D]">
              <div className="flex items-center gap-2">
                <div
                  className="w-8 h-8 rounded-xl flex items-center justify-center text-base shadow-sm"
                  style={{
                    backgroundColor: `${selectedAsset.color}25`,
                    border: `1.5px solid ${selectedAsset.color}`,
                  }}
                >
                  {selectedAsset.icon}
                </div>
                <div>
                  <div className="flex items-center gap-2">
                    <h3 className="text-xs font-bold text-white font-mono">
                      {selectedAsset.code}
                    </h3>
                    <span
                      className="text-[9px] font-bold px-1.5 py-0.2 rounded-full uppercase"
                      style={{
                        backgroundColor: verifiedAssetsMap[selectedAsset.id]
                          ? '#10B98125'
                          : `${selectedAsset.color}20`,
                        color: verifiedAssetsMap[selectedAsset.id]
                          ? '#10B981'
                          : selectedAsset.color,
                        border: `1px solid ${
                          verifiedAssetsMap[selectedAsset.id] ? '#10B981' : selectedAsset.color
                        }`,
                      }}
                    >
                      {verifiedAssetsMap[selectedAsset.id]?.status || selectedAsset.defectStatus}
                    </span>
                  </div>
                  <p className="text-[10px] text-slate-400 truncate">
                    {selectedAsset.name}
                  </p>
                </div>
              </div>
              <button
                onClick={() => setShowAssetWindow(false)}
                className="w-7 h-7 rounded-full bg-white/10 hover:bg-white/20 flex items-center justify-center text-white cursor-pointer"
              >
                <X className="w-4 h-4" />
              </button>
            </div>

            {/* Body */}
            <div className="p-4 space-y-3.5 overflow-y-auto">
              {/* Evidence Photo */}
              <div className="relative aspect-[16/9] w-full rounded-xl overflow-hidden border border-white/10 bg-black">
                <img
                  src={selectedAsset.groundEvidence || currentLocation.streetImage}
                  alt={selectedAsset.name}
                  className="w-full h-full object-cover"
                />
                <div className="absolute top-2 left-2 bg-black/75 px-2 py-0.5 rounded-full text-[9px] text-teal-300 font-mono flex items-center gap-1 border border-white/15">
                  <MapPin className="w-3 h-3 text-rose-400" />
                  <span>{currentLocation.name.split(',')[0]}</span>
                </div>
                <div className="absolute bottom-2 right-2 bg-black/75 px-2 py-0.5 rounded text-[9px] font-bold text-white font-mono border border-white/20">
                  {selectedAsset.dimensions}
                </div>
              </div>

              {/* Status Banner */}
              <div
                className={`p-2.5 rounded-xl border text-xs flex items-center gap-2 ${
                  verifiedAssetsMap[selectedAsset.id]
                    ? 'bg-emerald-950/60 border-emerald-500/50 text-emerald-300'
                    : 'bg-amber-950/60 border-amber-500/50 text-amber-300'
                }`}
              >
                <ShieldCheck className="w-4 h-4 shrink-0" />
                <div className="flex-1">
                  <div className="font-bold text-[11px]">
                    {verifiedAssetsMap[selectedAsset.id]
                      ? 'Review Status: Citizen-Verified • High Priority Triage'
                      : 'Review Status: AI-Detected (Awaiting Citizen Verification)'}
                  </div>
                  <div className="text-[10px] opacity-80">
                    {verifiedAssetsMap[selectedAsset.id]
                      ? `Verified via Survey Ticket #${verifiedAssetsMap[selectedAsset.id].surveyIssueId || 'SRV-8821'} • Synchronized to Digital Twin`
                      : 'Awaiting ground route verification to authorize municipality maintenance order'}
                  </div>
                </div>
              </div>

              {/* Citizen-Corroborated Details (Option 2) */}
              {verifiedAssetsMap[selectedAsset.id] && (
                <div className="p-3 rounded-xl bg-[#15233D] border border-teal-500/40 space-y-2 text-xs">
                  <div className="flex items-center gap-1.5 text-teal-300 font-bold text-[11px]">
                    <Sparkles className="w-3.5 h-3.5 text-amber-300" />
                    <span>Citizen Corroborated Evidence & Refined Description</span>
                  </div>
                  <p className="text-slate-200 text-[11.5px] leading-relaxed italic bg-black/30 p-2 rounded-lg border border-white/5">
                    "{verifiedAssetsMap[selectedAsset.id].userDescription || selectedAsset.details}"
                  </p>
                  {verifiedAssetsMap[selectedAsset.id].environmentalImpact && (
                    <div className="flex items-start gap-1.5 pt-1 text-[11px] text-amber-300">
                      <AlertTriangle className="w-3.5 h-3.5 shrink-0 mt-0.5" />
                      <span>{verifiedAssetsMap[selectedAsset.id].environmentalImpact}</span>
                    </div>
                  )}
                </div>
              )}

              {/* Specs Grid */}
              <div className="grid grid-cols-2 gap-2 text-xs">
                {Object.entries(selectedAsset.stats).map(([k, v]) => (
                  <div key={k} className="p-2 rounded-lg bg-[#15233D] border border-white/5">
                    <span className="text-[9.5px] text-slate-400 block uppercase font-medium">
                      {k}
                    </span>
                    <span className="font-bold text-white text-[11px] mt-0.5 block truncate">
                      {v}
                    </span>
                  </div>
                ))}
              </div>

              {/* AI Details */}
              <div className="p-2.5 rounded-xl bg-[#15233D] border border-white/5 space-y-1">
                <span className="text-[9.5px] uppercase font-bold text-slate-400 block">
                  AI Geometric Classification
                </span>
                <p className="text-xs text-slate-300 leading-relaxed">
                  {selectedAsset.details}
                </p>
                <div className="text-[10px] text-teal-400 font-mono pt-1">
                  Model: {selectedAsset.annotxConfidence}
                </div>
              </div>
            </div>

            {/* Footer Actions */}
            <div className="p-3.5 border-t border-white/10 bg-[#15233D] flex items-center gap-2.5">
              <button
                onClick={() => setShowAssetWindow(false)}
                className="px-3.5 py-2 rounded-xl border border-white/10 text-slate-300 hover:text-white text-xs font-bold transition-all cursor-pointer"
              >
                Close Window
              </button>
              <button
                onClick={() => {
                  const updated = {
                    ...verifiedAssetsMap,
                    [selectedAsset.id]: {
                      status: 'Approved for Immediate Remediation (BBMP Work Order Issued)',
                      verifiedAt: new Date().toISOString(),
                    },
                  };
                  localStorage.setItem('urbansetu_verified_assets', JSON.stringify(updated));
                  setVerifiedAssetsMap(updated);
                  window.dispatchEvent(
                    new CustomEvent('urbansetu_asset_updated', {
                      detail: {
                        assetId: selectedAsset.id,
                        status: 'Approved for Immediate Remediation (BBMP Work Order Issued)',
                      },
                    })
                  );
                  setShowAssetWindow(false);
                }}
                className="flex-1 py-2 rounded-xl bg-urbanTeal hover:bg-teal-600 text-white font-bold text-xs flex items-center justify-center gap-1.5 shadow-md transition-all cursor-pointer"
              >
                <Check className="w-3.5 h-3.5" />
                <span>Issue Remediation Order</span>
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Bottom Floating Defect Badges for Current Location */}
      <div className="absolute bottom-0 left-0 right-0 z-20 pointer-events-auto">
        <div className="bg-gradient-to-t from-black/85 via-black/50 to-transparent pt-6 pb-2.5 px-2.5 flex items-center gap-1.5 overflow-x-auto scrollbar-none">
          {currentLocation.assets.map((asset) => {
            const isSelected = selectedAsset?.id === asset.id;
            return (
              <button
                key={asset.id}
                onClick={() => onSelectAsset(isSelected ? (null as any) : asset)}
                className={`px-2.5 py-1 rounded-full text-[10.5px] font-bold flex items-center gap-1.5 border transition-all cursor-pointer whitespace-nowrap shadow-md ${
                  isSelected
                    ? 'bg-teal-500/35 border-teal-400 text-white ring-1 ring-teal-400/50 shadow-teal-500/20 scale-105'
                    : 'bg-black/60 border-white/15 text-slate-300 hover:text-white hover:bg-black/80'
                }`}
              >
                <span>{asset.icon}</span>
                <span>{asset.code}</span>
                <span className="text-[9.5px] text-slate-400 font-normal">
                  ({asset.dimensions.split(' • ')[0]})
                </span>
              </button>
            );
          })}
        </div>
      </div>
    </div>
  );
};

export default ThreeTwinViewer;
