import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  ChevronLeft,
  Store,
  MapPin,
  Tag,
  Sliders,
  Bell,
  Clock,
  ArrowRight,
  Plus,
  ShieldCheck,
  Check
} from 'lucide-react';
import { useLanguage } from '../context/LanguageContext';
import { useWallet } from '../context/WalletContext';
import { useGeolocation, BENGALURU_DEFAULT } from '../hooks/useGeolocation';
import { Brand } from '../types';

// Haversine formula calculation matching BrandsScreen.kt
function calculateDistanceMeters(lat1: number, lon1: number, lat2: number, lon2: number): number {
  const R = 6371000;
  const dLat = ((lat2 - lat1) * Math.PI) / 180;
  const dLon = ((lon2 - lon1) * Math.PI) / 180;
  const a =
    Math.sin(dLat / 2) * Math.sin(dLat / 2) +
    Math.cos((lat1 * Math.PI) / 180) *
      Math.cos((lat2 * Math.PI) / 180) *
      Math.sin(dLon / 2) *
      Math.sin(dLon / 2);
  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
  return Math.round(R * c);
}

const INITIAL_BRANDS: Brand[] = [
  {
    id: 'b1',
    name: 'FreshMart Supermarket',
    category: 'Supermarkets',
    headline: '₹150 cashback on fresh groceries',
    subtext: 'Valid on purchases above ₹999 across all organic produce.',
    validity: 'Valid today',
    isNew: true,
    priority: 90,
    lat: 12.9716,
    lng: 77.5946,
    notifyEnabled: true,
    notifyRadiusMeters: 800,
    notifyMessage: 'Fresh organic harvest arrived near your location!',
  },
  {
    id: 'b2',
    name: 'CafeBrew Artisan',
    category: 'Cafés',
    headline: 'Buy 1 Get 1 Filter Coffee & Latte',
    subtext: 'Available weekdays 4–6 PM with your UrbanSetu badge.',
    validity: 'Valid this week',
    priority: 70,
    lat: 12.973,
    lng: 77.596,
    notifyEnabled: true,
    notifyRadiusMeters: 600,
    notifyMessage: 'Evening coffee happy hours active in Indiranagar!',
  },
  {
    id: 'b3',
    name: 'MedPlus Health & Wellness',
    category: 'Health',
    headline: 'Flat 15% off prescription medicines',
    subtext: 'Free home delivery across Ward 112 with valid doctor script.',
    validity: 'Valid this month',
    priority: 80,
    lat: 12.978,
    lng: 77.641,
    notifyEnabled: false,
    notifyRadiusMeters: 1000,
  },
];

export const BrandsPage: React.FC = () => {
  const navigate = useNavigate();
  const { strings } = useLanguage();
  const { addPoints } = useWallet();
  const { latitude, longitude } = useGeolocation();

  const [brands, setBrands] = useState<Brand[]>(INITIAL_BRANDS);
  const [selectedCat, setSelectedCat] = useState('ALL');
  const [adminBrand, setAdminBrand] = useState<Brand | null>(null);

  // Compute live GPS distances
  useEffect(() => {
    const userLat = latitude || BENGALURU_DEFAULT.latitude;
    const userLng = longitude || BENGALURU_DEFAULT.longitude;

    setBrands((prev) =>
      prev.map((b) => ({
        ...b,
        distanceMeters: b.lat && b.lng ? calculateDistanceMeters(userLat, userLng, b.lat, b.lng) : 450,
      }))
    );
  }, [latitude, longitude]);

  const filteredBrands = brands.filter(
    (b) => selectedCat === 'ALL' || b.category.toLowerCase() === selectedCat.toLowerCase()
  );

  return (
    <div className="min-h-screen bg-urbanSurface flex flex-col pb-24 max-w-lg mx-auto">
      {/* Top Header */}
      <header className="bg-white border-b border-urbanBorder px-4 py-3 flex items-center justify-between sticky top-0 z-30 shadow-sm">
        <div className="flex items-center gap-3">
          <button
            onClick={() => navigate('/')}
            className="w-9 h-9 rounded-full bg-urbanSurface border border-urbanBorder flex items-center justify-center text-urbanNavy hover:bg-slate-100 transition-colors"
          >
            <ChevronLeft className="w-5 h-5" />
          </button>
          <div>
            <h1 className="text-base font-serif font-bold text-urbanNavy">Local Partner Brands</h1>
            <p className="text-[10px] font-bold text-urbanTeal uppercase tracking-wider">
              Geo-Fenced Citizen Perks
            </p>
          </div>
        </div>

        <button
          onClick={() => setAdminBrand(brands[0])}
          className="text-xs text-slate-500 font-semibold hover:text-urbanNavy flex items-center gap-1"
        >
          <Sliders className="w-3.5 h-3.5" />
          <span>Geofence</span>
        </button>
      </header>

      {/* Category Pills */}
      <div className="p-3 bg-white border-b border-urbanBorder flex items-center gap-2 overflow-x-auto scrollbar-none">
        {['ALL', 'Supermarkets', 'Cafés', 'Health'].map((cat) => (
          <button
            key={cat}
            onClick={() => setSelectedCat(cat)}
            className={`px-3 py-1 rounded-full text-xs font-bold uppercase transition-all whitespace-nowrap ${
              selectedCat === cat
                ? 'bg-urbanNavy text-white shadow-sm'
                : 'bg-urbanSurface text-slate-600 hover:text-urbanNavy border border-urbanBorder'
            }`}
          >
            {cat}
          </button>
        ))}
      </div>

      {/* Brands List */}
      <div className="p-4 space-y-3.5 flex-1">
        {filteredBrands.map((brand) => (
          <div
            key={brand.id}
            className="p-4 rounded-2xl bg-white border border-urbanBorder shadow-sm space-y-3 hover:border-slate-300 transition-colors"
          >
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2">
                <div className="w-10 h-10 rounded-xl bg-urbanTealLight flex items-center justify-center text-urbanTealDark font-bold text-sm">
                  <Store className="w-5 h-5" />
                </div>
                <div>
                  <h3 className="text-sm font-bold text-urbanNavy">{brand.name}</h3>
                  <span className="text-[10px] font-semibold text-slate-400 uppercase tracking-wider">
                    {brand.category}
                  </span>
                </div>
              </div>

              {brand.distanceMeters && (
                <span className="px-2.5 py-1 rounded-full bg-slate-100 text-slate-700 text-[10px] font-bold flex items-center gap-1">
                  <MapPin className="w-3 h-3 text-urbanTeal" />
                  <span>{brand.distanceMeters}m away</span>
                </span>
              )}
            </div>

            <div className="p-3 rounded-xl bg-urbanSurface border border-urbanBorder space-y-0.5">
              <div className="text-xs font-bold text-urbanNavy">{brand.headline}</div>
              <div className="text-[11px] text-slate-500">{brand.subtext}</div>
            </div>

            <div className="flex items-center justify-between text-xs pt-1">
              <span className="text-[10px] text-slate-400 font-semibold uppercase flex items-center gap-1">
                <Clock className="w-3 h-3" />
                {brand.validity}
              </span>

              <button
                onClick={() => {
                  addPoints(10);
                  alert(`Coupon for ${brand.name} activated! +10 Karma points added.`);
                }}
                className="px-4 py-1.5 rounded-full bg-urbanNavy hover:bg-urbanNavySurface text-white text-xs font-semibold shadow-sm transition-colors"
              >
                Claim Offer
              </button>
            </div>
          </div>
        ))}
      </div>

      {/* Brand Admin / Geofence Proximity Modal */}
      {adminBrand && (
        <div className="fixed inset-0 z-50 bg-black/60 backdrop-blur-sm flex items-center justify-center p-4 animate-fade-in">
          <div className="w-full max-w-sm bg-white rounded-3xl p-5 shadow-2xl border border-urbanBorder space-y-4">
            <div className="flex justify-between items-center pb-2 border-b border-slate-100">
              <h3 className="font-bold text-sm text-urbanNavy">Geofence Proximity Alert</h3>
              <button onClick={() => setAdminBrand(null)} className="text-slate-400 hover:text-slate-700">
                ✕
              </button>
            </div>

            <p className="text-xs text-slate-600">
              Configure GPS proximity push notifications when citizens walk near {adminBrand.name}.
            </p>

            <div className="space-y-3 text-xs">
              <div className="flex items-center justify-between">
                <span className="font-semibold text-urbanNavy">Proximity Alerts Enabled</span>
                <input
                  type="checkbox"
                  checked={adminBrand.notifyEnabled}
                  onChange={(e) => setAdminBrand({ ...adminBrand, notifyEnabled: e.target.checked })}
                  className="w-4 h-4 accent-urbanNavy"
                />
              </div>

              <div>
                <div className="flex justify-between font-semibold text-slate-700 mb-1">
                  <span>Geofence Radius:</span>
                  <span className="font-mono text-urbanTeal font-bold">{adminBrand.notifyRadiusMeters} meters</span>
                </div>
                <input
                  type="range"
                  min="200"
                  max="3000"
                  step="100"
                  value={adminBrand.notifyRadiusMeters || 800}
                  onChange={(e) =>
                    setAdminBrand({ ...adminBrand, notifyRadiusMeters: parseInt(e.target.value, 10) })
                  }
                  className="w-full accent-urbanTeal"
                />
              </div>

              <div>
                <label className="font-semibold text-slate-700 block mb-1">Citizen Push Alert Message</label>
                <input
                  type="text"
                  value={adminBrand.notifyMessage || ''}
                  onChange={(e) => setAdminBrand({ ...adminBrand, notifyMessage: e.target.value })}
                  className="w-full h-9 px-3 rounded-xl border border-urbanBorder text-xs text-urbanNavy"
                />
              </div>
            </div>

            <button
              onClick={() => {
                alert(`Geofence settings saved for ${adminBrand.name}!`);
                setAdminBrand(null);
              }}
              className="w-full h-10 rounded-full bg-urbanNavy text-white font-semibold text-xs shadow-sm"
            >
              Save Geofence Settings
            </button>
          </div>
        </div>
      )}
    </div>
  );
};
