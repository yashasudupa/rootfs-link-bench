import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  ChevronLeft,
  Share2,
  MessageSquare,
  CheckCircle,
  Clock,
  MapPin,
  Check,
  AlertTriangle,
  ArrowRight,
  ShieldCheck,
  FileQuestion
} from 'lucide-react';
import { useLanguage } from '../context/LanguageContext';
import { useGrievances } from '../context/GrievanceContext';
import { GrievanceRecord } from '../types';

export const TrackingPage: React.FC = () => {
  const navigate = useNavigate();
  const { strings } = useLanguage();
  const { grievances } = useGrievances();

  const [sliderPos, setSliderPos] = useState(50);
  const [selectedCaseId, setSelectedCaseId] = useState<string>(
    grievances[0]?.id || '#BBMP-8842'
  );

  const activeGrievance: GrievanceRecord | undefined =
    grievances.find((g) => g.id === selectedCaseId) || grievances[0];

  const handleShare = () => {
    if (!activeGrievance) return;
    if (navigator.share) {
      navigator.share({
        title: `UrbanSetu Grievance ${activeGrievance.id}`,
        text: `Tracking civic issue: ${activeGrievance.category} at ${activeGrievance.location}`,
        url: window.location.href,
      }).catch(() => {});
    } else {
      navigator.clipboard.writeText(window.location.href);
      alert('Case link copied to clipboard!');
    }
  };

  const handleChatWithOfficer = () => {
    if (!activeGrievance) return;
    navigate('/chat', {
      state: {
        initialPrompt: `I want an update on my complaint ${activeGrievance.id} regarding ${activeGrievance.category} at ${activeGrievance.location}.`,
      },
    });
  };

  return (
    <div className="min-h-full bg-urbanSurface flex flex-col pb-28 max-w-md mx-auto">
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
            <h1 className="text-base font-serif font-bold text-urbanNavy">{strings.trackingTitle}</h1>
            <p className="text-[10px] font-bold text-urbanTeal uppercase tracking-wider font-mono">
              {activeGrievance ? `CASE ${activeGrievance.id}` : strings.noActiveGrievances}
            </p>
          </div>
        </div>

        <button
          onClick={handleShare}
          className="w-9 h-9 rounded-full bg-urbanSurface border border-urbanBorder flex items-center justify-center text-slate-500 hover:text-urbanNavy hover:bg-slate-100 transition-colors"
          title={strings.shareIssue}
        >
          <Share2 className="w-4 h-4" />
        </button>
      </header>

      {/* Case Switcher Tabs if multiple cases exist */}
      {grievances.length > 1 && (
        <div className="bg-white px-3 py-2 border-b border-urbanBorder flex gap-2 overflow-x-auto scrollbar-none">
          {grievances.map((g) => (
            <button
              key={g.id}
              onClick={() => setSelectedCaseId(g.id)}
              className={`px-3 py-1 rounded-full text-xs font-mono font-bold whitespace-nowrap transition-all ${
                selectedCaseId === g.id
                  ? 'bg-urbanNavy text-white shadow-sm'
                  : 'bg-urbanSurface text-slate-600 hover:text-urbanNavy border border-urbanBorder'
              }`}
            >
              {g.id} · {g.category}
            </button>
          ))}
        </div>
      )}

      {/* Body Content */}
      <div className="p-3.5 space-y-3 flex-1">
        {!activeGrievance ? (
          /* Zero State */
          <div className="mt-12 text-center p-6 bg-white rounded-3xl border border-urbanBorder shadow-sm space-y-3">
            <div className="w-16 h-16 rounded-full bg-urbanTealLight flex items-center justify-center text-urbanTealDark mx-auto">
              <FileQuestion className="w-8 h-8" />
            </div>
            <h3 className="text-base font-serif font-bold text-urbanNavy">{strings.noActiveGrievances}</h3>
            <p className="text-xs text-urbanTextSecondary max-w-xs mx-auto">
              {strings.fileGrievancePrompt}
            </p>
            <button
              onClick={() => navigate('/report')}
              className="mt-3 px-6 py-2.5 rounded-full bg-urbanNavy hover:bg-urbanNavySurface text-white text-xs font-semibold shadow-md transition-all"
            >
              Report an Issue Now
            </button>
          </div>
        ) : (
          <>
            {/* Status Header Card */}
            <div className="p-3.5 rounded-2xl bg-white border border-urbanBorder shadow-sm space-y-2.5">
              <div className="flex items-center justify-between gap-1 flex-wrap">
                <span className="px-2.5 py-0.5 rounded-full text-[10px] font-bold uppercase tracking-wider bg-amber-100 text-amber-800 border border-amber-300 shrink-0">
                  {activeGrievance.status}
                </span>
                <span className="text-[11px] text-slate-500 font-medium shrink-0">
                  Est: <b className="text-urbanNavy">{activeGrievance.estimatedCompletion || 'Within 48h'}</b>
                </span>
              </div>

              <div>
                <h2 className="text-sm font-bold text-urbanNavy">{activeGrievance.category}</h2>
                <div className="mt-1 flex items-start gap-1.5 text-xs text-slate-600">
                  <MapPin className="w-3.5 h-3.5 text-urbanTeal shrink-0 mt-0.5" />
                  <span className="text-[11.5px]">{activeGrievance.location}</span>
                </div>
              </div>

              <p className="text-[11.5px] text-slate-600 leading-relaxed bg-urbanSurface p-2.5 rounded-xl border border-urbanBorder">
                "{activeGrievance.description}"
              </p>

              {/* Interactive Draggable "Before vs After" Split-Screen Slider */}
              <div className="rounded-2xl overflow-hidden border border-urbanBorder bg-slate-900 relative shadow-sm">
                <div className="px-3 py-2 bg-slate-900 border-b border-slate-800 flex items-center justify-between text-white">
                  <div className="flex items-center gap-1.5">
                    <span className="w-2 h-2 rounded-full bg-emerald-400 animate-pulse" />
                    <span className="text-[10px] font-bold uppercase tracking-wider font-mono">
                      Interactive Quality Audit Slider
                    </span>
                  </div>
                  <span className="text-[10px] text-slate-400">Drag handle left/right ◄►</span>
                </div>

                <div className="relative w-full h-52 select-none overflow-hidden touch-none">
                  {/* AFTER Image (Background full: Repaired Asphalt) */}
                  <img
                    src="/asphalt_repair_after.jpg"
                    alt="After: BBMP Hot-Mix Road Repair"
                    className="absolute inset-0 w-full h-full object-cover"
                    onError={(e) => {
                      (e.target as HTMLImageElement).src = '/SouthBuilding_preview.png';
                    }}
                  />
                  <div className="absolute top-2 right-2 px-2 py-0.5 rounded bg-emerald-700/90 text-white text-[9px] font-bold uppercase tracking-wider shadow">
                    ✓ AFTER (REPAIRED)
                  </div>

                  {/* BEFORE Image (Clipped overlay: Original Pothole) */}
                  <div
                    className="absolute inset-0 overflow-hidden"
                    style={{ clipPath: `polygon(0 0, ${sliderPos}% 0, ${sliderPos}% 100%, 0 100%)` }}
                  >
                    <img
                      src={activeGrievance.photoUri || '/pothole_evidence.jpg'}
                      alt="Before: Original Pothole Hazard"
                      className="absolute inset-0 w-full h-full object-cover"
                      onError={(e) => {
                        (e.target as HTMLImageElement).src = '/pothole_evidence.jpg';
                      }}
                    />
                    <div className="absolute top-2 left-2 px-2 py-0.5 rounded bg-red-600/90 text-white text-[9px] font-bold uppercase tracking-wider shadow">
                      ⚠ BEFORE (HAZARD)
                    </div>
                  </div>

                  {/* Central Divider Line and Grab Handle */}
                  <div
                    className="absolute top-0 bottom-0 w-1 bg-white cursor-ew-resize shadow-[0_0_10px_rgba(0,0,0,0.5)] z-20 flex items-center justify-center"
                    style={{ left: `${sliderPos}%` }}
                  >
                    <div className="w-7 h-7 rounded-full bg-white text-urbanNavy border-2 border-urbanTeal shadow-lg flex items-center justify-center text-xs font-bold">
                      ↔
                    </div>
                  </div>

                  {/* Transparent Drag Input Overlay */}
                  <input
                    type="range"
                    min="0"
                    max="100"
                    value={sliderPos}
                    onChange={(e) => setSliderPos(Number(e.target.value))}
                    className="absolute inset-0 w-full h-full opacity-0 cursor-ew-resize z-30"
                    title="Slide to compare Before and After"
                  />
                </div>

                <div className="px-3 py-1.5 bg-slate-900 border-t border-slate-800 flex items-center justify-between text-[10px] text-slate-300">
                  <span>Defect: Indiranagar 100ft Road</span>
                  <span className="text-emerald-400 font-bold">BBMP Grade-A Bitumen Applied</span>
                </div>
              </div>

            </div>

            {/* Dynamic Real-Time Resolution Timeline */}
            <div className="p-4 rounded-2xl bg-white border border-urbanBorder shadow-sm space-y-3">
              <h3 className="text-xs font-bold uppercase tracking-wider text-slate-400">
                Official Municipal Audit Timeline
              </h3>

              <div className="space-y-4 pt-1">
                {activeGrievance.logs.map((log, index) => {
                  const isFinished = !log.isPending;
                  const isCurrent = log.isCurrent;

                  return (
                    <div key={index} className="flex gap-3 relative">
                      {/* Vertical line connecting steps */}
                      {index < activeGrievance.logs.length - 1 && (
                        <div
                          className={`absolute left-3.5 top-7 bottom-0 w-0.5 ${
                            isFinished ? 'bg-urbanTeal' : 'bg-slate-200'
                          }`}
                        />
                      )}

                      {/* Icon Bubble */}
                      <div
                        className={`w-7 h-7 rounded-full flex items-center justify-center shrink-0 text-xs font-bold z-10 ${
                          isFinished
                            ? 'bg-urbanTeal text-white shadow-sm'
                            : isCurrent
                            ? 'bg-amber-500 text-white animate-pulse'
                            : 'bg-slate-100 text-slate-400 border border-slate-300'
                        }`}
                      >
                        {isFinished ? <Check className="w-4 h-4 stroke-[3]" /> : index + 1}
                      </div>

                      {/* Log text details */}
                      <div className="flex-1 pb-1">
                        <div className="flex items-center justify-between">
                          <h4 className="text-xs font-bold text-urbanNavy">{log.title}</h4>
                          {log.timestamp && (
                            <span className="text-[10px] text-slate-400 font-mono">{log.timestamp}</span>
                          )}
                        </div>
                        <p className="text-[11px] text-slate-500 mt-0.5">{log.subtitle}</p>
                      </div>
                    </div>
                  );
                })}
              </div>
            </div>

            {/* Verify Resolution Trigger if assigned or completed */}
            <div className="p-4 rounded-2xl bg-emerald-50 border border-emerald-200 flex items-center justify-between gap-3">
              <div className="flex items-center gap-2.5">
                <ShieldCheck className="w-6 h-6 text-emerald-600 shrink-0" />
                <div>
                  <div className="text-xs font-bold text-emerald-900">Field Repair Verified?</div>
                  <div className="text-[10px] text-emerald-700">Audit before/after work to unlock +20 Karma points.</div>
                </div>
              </div>
              <button
                onClick={() => navigate(`/verify-resolution/${activeGrievance.id.replace('#', '')}`)}
                className="px-3 py-1.5 rounded-full bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-semibold shrink-0 transition-colors shadow-sm"
              >
                Audit Work
              </button>
            </div>

            {/* Direct Officer Chat Button in Page Flow */}
            <div className="pt-1">
              <button
                onClick={handleChatWithOfficer}
                className="w-full h-[46px] rounded-2xl bg-white hover:bg-slate-50 text-urbanNavy border border-urbanBorder font-semibold text-xs flex items-center justify-center gap-2 shadow-sm transition-all active:scale-[0.99]"
              >
                <MessageSquare className="w-4 h-4 text-urbanTeal" />
                <span>{strings.chatWithOfficer}</span>
              </button>
            </div>
          </>
        )}
      </div>


    </div>
  );
};
