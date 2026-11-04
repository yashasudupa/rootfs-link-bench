import { CivicHazardPin, CivicIndexZone } from '../types';

export const getCivicIndexColor = (score: number): string => {
  if (score >= 80) return '#10B981'; // Exemplary Green
  if (score >= 60) return '#F59E0B'; // Moderate Amber
  if (score >= 40) return '#F97316'; // Elevated Concern Orange
  return '#EF4444'; // Critical Red
};

export const getCivicRating = (score: number): CivicIndexZone['rating'] => {
  if (score >= 80) return 'EXEMPLARY';
  if (score >= 60) return 'MODERATE';
  if (score >= 40) return 'ELEVATED';
  return 'CRITICAL';
};

const BASE_ZONES: Omit<CivicIndexZone, 'score' | 'rating' | 'color' | 'issueCount'>[] = [
  {
    id: 'zone-indiranagar-100ft',
    name: '100ft Road Corridor',
    wardNumber: 'Ward 112 (Indiranagar)',
    lat: 12.9788,
    lng: 77.6412,
    radius: 380,
    breakdown: {
      potholes: 4,
      garbage: 2,
      drainage: 1,
      lighting: 1,
    },
    trend: 'Worsened by 12% following recent monsoon downpour',
    recommendation: 'Immediate cold-mix asphalt patch scheduled under BBMP Rapid Action Ward 112.',
  },
  {
    id: 'zone-12th-main-commercial',
    name: '12th Main Commercial Hub',
    wardNumber: 'Ward 112 (Indiranagar)',
    lat: 12.9725,
    lng: 77.6435,
    radius: 320,
    breakdown: {
      potholes: 1,
      garbage: 2,
      drainage: 0,
      lighting: 1,
    },
    trend: 'Stable - Night commercial garbage collection active',
    recommendation: 'Routine sanitation sweep and LED luminaire repair in progress.',
  },
  {
    id: 'zone-domlur-junction',
    name: 'Domlur Inner Ring Junction',
    wardNumber: 'Ward 113 (Domlur)',
    lat: 12.9640,
    lng: 77.6385,
    radius: 390,
    breakdown: {
      potholes: 1,
      garbage: 1,
      drainage: 0,
      lighting: 0,
    },
    trend: 'Improved by 18% after drainage desilting',
    recommendation: 'Corridor in good health; maintain routine patrol inspection.',
  },
  {
    id: 'zone-defense-colony',
    name: 'Defense Colony Residential',
    wardNumber: 'Ward 111 (HAL 2nd Stage)',
    lat: 12.9750,
    lng: 77.6330,
    radius: 360,
    breakdown: {
      potholes: 0,
      garbage: 0,
      drainage: 0,
      lighting: 1,
    },
    trend: 'Ranked Top 5% cleanest corridors in East Bengaluru',
    recommendation: 'Exemplary civic index. Citizen maintenance partnership model active.',
  },
  {
    id: 'zone-ulsoor-promenade',
    name: 'Ulsoor Lake Promenade',
    wardNumber: 'Ward 90 (Ulsoor)',
    lat: 12.9835,
    lng: 77.6255,
    radius: 440,
    breakdown: {
      potholes: 0,
      garbage: 1,
      drainage: 0,
      lighting: 0,
    },
    trend: 'High footfall leisure zone - 92% civic compliance',
    recommendation: 'Waste segregation bins operational and regularly emptied.',
  },
];

/**
 * Calculates dynamic cumulative civic sense score for each zone
 * by factoring in base defect breakdowns, active pins, and newly logged survey tickets.
 */
export const getCumulativeCivicZones = (
  _pins: CivicHazardPin[] = [],
  surveyIssues: any[] = []
): CivicIndexZone[] => {
  return BASE_ZONES.map((zone) => {
    // Dynamic weight deduction:
    // Potholes: 12 pts each, Drainage: 10 pts each, Garbage: 6 pts each, Lighting: 4 pts each
    const potholePenalty = zone.breakdown.potholes * 12;
    const drainagePenalty = zone.breakdown.drainage * 10;
    const garbagePenalty = zone.breakdown.garbage * 6;
    const lightingPenalty = zone.breakdown.lighting * 4;

    // Check if new citizen survey issues exist in this ward
    const extraCitizenDefects = surveyIssues.filter(
      (iss) => iss.locationName && iss.locationName.toLowerCase().includes(zone.name.toLowerCase().split(' ')[0])
    ).length;

    const totalDeduction = potholePenalty + drainagePenalty + garbagePenalty + lightingPenalty + (extraCitizenDefects * 8);
    const calculatedScore = Math.max(15, Math.min(98, 100 - totalDeduction));
    const totalIssues = zone.breakdown.potholes + zone.breakdown.drainage + zone.breakdown.garbage + zone.breakdown.lighting + extraCitizenDefects;

    return {
      ...zone,
      score: calculatedScore,
      rating: getCivicRating(calculatedScore),
      color: getCivicIndexColor(calculatedScore),
      issueCount: totalIssues,
    };
  });
};

