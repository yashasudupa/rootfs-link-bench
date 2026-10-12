import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { ChevronLeft, Flame, AlertCircle, MapPin, ArrowRight, ShieldAlert } from 'lucide-react';

interface Hotspot {
  id: string;
  name: string;
  ward: string;
  severity: number; // 0.0 - 1.0
  reportsCount: number;
  lastCleaned: string;
  lat: number;
  lng: number;
}

const HOTSPOTS_DATA: Hotspot[] = [
  {
    id: 'hs-1',
    name: '100ft Road Commercial Junction',
    ward: 'Ward 112 · Indiranagar',
    severity: 0.9,
    reportsCount: 42,
    lastCleaned: '3 days ago',
    lat: 12.9716,
    lng: 77.5946,
  },
  {
    id: 'hs-2',
    name: '80ft Road Koramangala 4th Block',
    ward: 'Ward 151 · Koramangala',
    severity: 0.7,
    reportsCount: 28,
    lastCleaned: '1 day ago',
    lat: 12.9352,
    lng: 77.6100,
  },
  {
    id: 'hs-3',
    name: 'Sampige Road Market Corner',
    ward: 'Ward 45 · Malleshwaram',
    severity: 0.5,
    reportsCount: 16,
    lastCleaned: '5 hours ago',
    lat: 12.9985,
    lng: 77.5800,
  },
  {
    id: 'hs-4',
    name: 'Outer Ring Road Bellandur Flyover',
    ward: 'Ward 150 · Bellandur',
    severity: 0.85,
    reportsCount: 39,
    lastCleaned: '2 days ago',
    lat: 12.9304,
    lng: 77.6784,
  },
];

export const HotspotsPage: React.FC = () => {
  const navigate = useNavigate();
  const [filterSeverity, setFilterSeverity] = useState<'ALL' | 'CRITICAL' | 'HIGH'>('ALL');

  const filtered = HOTSPOTS_DATA.filter((h) => {
    if (filterSeverity === 'CRITICAL') return h.severity >= 0.8;
    if (filterSeverity === 'HIGH') return h.severity >= 0.6 && h.severity < 0.8;
    return true;
  });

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
            <h1 className="text-base font-serif font-bold text-urbanNavy">Litter & Defect Hotspots</h1>
            <p className="text-[10px] font-bold text-rose-600 uppercase tracking-wider">
              BBMP GeoJSON Telemetry
            </p>
          </div>
        </div>
      </header>

      {/* Filter Bar */}
      <div className="p-3 bg-white border-b border-urbanBorder flex items-center gap-2">
        <button
          onClick={() => setFilterSeverity('ALL')}
          className={`px-3 py-1 rounded-full text-xs font-bold uppercase transition-all ${
            filterSeverity === 'ALL'
              ? 'bg-urbanNavy text-white shadow-sm'
              : 'bg-urbanSurface text-slate-600 hover:text-urbanNavy border border-urbanBorder'
          }`}
        >
          All Hotspots
        </button>
        <button
          onClick={() => setFilterSeverity('CRITICAL')}
          className={`px-3 py-1 rounded-full text-xs font-bold uppercase transition-all ${
            filterSeverity === 'CRITICAL'
              ? 'bg-rose-600 text-white shadow-sm'
              : 'bg-urbanSurface text-slate-600 hover:text-urbanNavy border border-urbanBorder'
          }`}
        >
          Critical (80%+)
        </button>
        <button
          onClick={() => setFilterSeverity('HIGH')}
          className={`px-3 py-1 rounded-full text-xs font-bold uppercase transition-all ${
            filterSeverity === 'HIGH'
              ? 'bg-amber-500 text-white shadow-sm'
              : 'bg-urbanSurface text-slate-600 hover:text-urbanNavy border border-urbanBorder'
          }`}
        >
          Moderate
        </button>
      </div>

      {/* List */}
      <div className="p-4 space-y-3 flex-1">
        {filtered.map((item) => (
          <div
            key={item.id}
            className="p-4 rounded-2xl bg-white border border-urbanBorder shadow-sm space-y-2.5 hover:border-slate-300 transition-colors"
          >
            <div className="flex items-center justify-between">
              <span className="text-xs font-bold text-urbanNavy">{item.name}</span>
              <span
                className={`px-2 py-0.5 rounded text-[10px] font-extrabold uppercase ${
                  item.severity >= 0.8
                    ? 'bg-rose-100 text-rose-800'
                    : 'bg-amber-100 text-amber-800'
                }`}
              >
                Severity {(item.severity * 100).toFixed(0)}%
              </span>
            </div>

            <div className="flex items-center gap-1.5 text-xs text-slate-500">
              <MapPin className="w-3.5 h-3.5 text-urbanTeal shrink-0" />
              <span>{item.ward}</span>
            </div>

            <div className="pt-2 border-t border-slate-100 flex items-center justify-between text-xs text-slate-600">
              <span>{item.reportsCount} Citizen Reports</span>
              <span className="text-[11px] text-slate-400">Cleaned: {item.lastCleaned}</span>
            </div>

            <button
              onClick={() => navigate('/report')}
              className="w-full mt-1 py-2 rounded-xl bg-urbanSurface hover:bg-slate-100 text-urbanTealDark font-semibold text-xs flex items-center justify-center gap-1.5 transition-colors border border-urbanBorder"
            >
              <span>Submit Ground Inspection</span>
              <ArrowRight className="w-3.5 h-3.5" />
            </button>
          </div>
        ))}
      </div>
    </div>
  );
};
