export type LanguageCode = 'en' | 'kn' | 'hi' | 'ta' | 'te' | 'ml';

export interface UserProfile {
  name: string;
  phone: string;
  email: string;
  ward: string;
  citizenId: string;
  karmaPoints: number;
  tier: string;
  resolvedCount: number;
  activeCount: number;
  upvotesCount: number;
}

export interface CivicHazardPin {
  id: string;
  title: string;
  category: 'POTHOLES' | 'LIGHTING' | 'WATER' | 'WASTE' | 'OTHER';
  lat: number;
  lng: number;
  status: string;
  timeAgo: string;
  accentColor: string;
  description?: string;
}

export interface CivicIndexZone {
  id: string;
  name: string;
  wardNumber: string;
  lat: number;
  lng: number;
  radius: number;
  score: number;
  rating: 'CRITICAL' | 'ELEVATED' | 'MODERATE' | 'EXEMPLARY';
  color: string;
  issueCount: number;
  breakdown: {
    potholes: number;
    garbage: number;
    drainage: number;
    lighting: number;
  };
  trend: string;
  recommendation: string;
}

export interface GrievanceActivityLog {
  title: string;
  subtitle: string;
  timestamp: string | null;
  isPending: boolean;
  isCurrent: boolean;
}

export interface GrievanceRecord {
  id: string;
  category: string;
  location: string;
  description: string;
  status: string;
  reportedAt: string;
  estimatedCompletion: string;
  photoUri?: string | null;
  logs: GrievanceActivityLog[];
}

export interface SchemeItem {
  id: string;
  title: string;
  subtitle: string;
  tagCategory: string;
  sourceLabel: string;
  benefitLabel: string;
  benefitValue: string;
  requiredDocs: string[];
  eligibilitySummary: string;
  howToApply: string;
  accentColor: string;
}

export interface PartnerOffer {
  id: string;
  brandName: string;
  offerTitle: string;
  costPoints: number;
  iconName: string;
  isRedeemed?: boolean;
}

export interface Coupon {
  id: string;
  code: string;
  title: string;
  terms: string;
}

export interface BrandItem {
  id: string;
  brandId: string;
  title: string;
  subtitle?: string;
  price?: string;
  discountText?: string;
}

export interface Brand {
  id: string;
  name: string;
  category: string;
  headline: string;
  subtext: string;
  validity: string;
  isNew?: boolean;
  priority?: number;
  lat?: number;
  lng?: number;
  notifyEnabled?: boolean;
  notifyRadiusMeters?: number;
  notifyMessage?: string;
  items?: BrandItem[];
  distanceMeters?: number;
}

export interface ChatMessage {
  id: string;
  sender: 'user' | 'assistant';
  text: string;
  intent?: string;
  timestamp: string;
  quickActionTitle?: string;
  quickActionPayload?: string;
  photoUrl?: string;
  audioB64?: string;
  detections?: Array<{ icon: string; label: string }>;
  isStreaming?: boolean;
  fullText?: string;
}

export interface ImageAnalysisResult {
  litter_count: number;
  litter_area_ratio: number;
  haze_score: number;
  vehicles: Record<string, number>;
  issues?: {
    potholes?: number;
    garbage?: number;
    encroachment?: number;
  };
  reward?: {
    points_total: number;
    breakdown: Array<{ name: string; points: number; reason: string }>;
    confidence: number;
    explanation: string;
  };
  annotatedImageUrl?: string | null;
  annotatedImageB64?: string | null;
}
