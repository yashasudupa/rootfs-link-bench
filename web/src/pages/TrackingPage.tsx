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
import { getTechnicalTerm } from '../utils/technicalTranslations';
import { useGrievances } from '../context/GrievanceContext';
import { GrievanceRecord } from '../types';
import { MunicipalGrievanceTriage } from '../components/admin/MunicipalGrievanceTriage';

export const TrackingPage: React.FC = () => {
  const navigate = useNavigate();
  const { strings, language } = useLanguage();
  const { grievances } = useGrievances();

  const [portalRole, setPortalRole] = useState<'citizen' | 'admin'>(() => {
    return (localStorage.getItem('urbansetu_portal_role') as 'citizen' | 'admin') || 'citizen';
  });

  const [surveyIssues, setSurveyIssues] = useState<any[]>(() => {
    try {
      return JSON.parse(localStorage.getItem('urbansetu_survey_issues') || '[]');
    } catch {
      return [];
    }
  });

  React.useEffect(() => {
    const handleRoleUpdate = () => {
      const currentRole = (localStorage.getItem('urbansetu_portal_role') as 'citizen' | 'admin') || 'citizen';
      setPortalRole(currentRole);
      try {
        setSurveyIssues(JSON.parse(localStorage.getItem('urbansetu_survey_issues') || '[]'));
      } catch {}
    };

    const handleSurveyUpdate = () => {
      try {
        setSurveyIssues(JSON.parse(localStorage.getItem('urbansetu_survey_issues') || '[]'));
      } catch {}
    };

    window.addEventListener('storage', handleRoleUpdate);
    window.addEventListener('urbansetu_role_updated', handleRoleUpdate);
    window.addEventListener('urbansetu_survey_issue_logged', handleSurveyUpdate);
    window.addEventListener('urbansetu_issue_escalated', handleSurveyUpdate);
    const handleDemoReset = () => {
      setSurveyIssues([]);
      setSelectedCaseId('#BBMP-8842');
    };
    window.addEventListener('urbansetu_demo_reset', handleDemoReset);

    return () => {
      window.removeEventListener('storage', handleRoleUpdate);
      window.removeEventListener('urbansetu_role_updated', handleRoleUpdate);
      window.removeEventListener('urbansetu_survey_issue_logged', handleSurveyUpdate);
      window.removeEventListener('urbansetu_issue_escalated', handleSurveyUpdate);
      window.removeEventListener('urbansetu_demo_reset', handleDemoReset);
    };
  }, []);

  // Map survey issues to GrievanceRecord shape
  const surveyGrievances: GrievanceRecord[] = surveyIssues.map((iss) => {
    const step = iss.hierarchyStep || 1;
    return {
      id: iss.id.startsWith('#') ? iss.id : `#${iss.id}`,
      category: iss.title || 'Road Defect',
      location: iss.locationName || 'Ward Corridor',
      description: iss.description || iss.notes || 'Citizen survey logged defect.',
      status: iss.status === 'RESOLVED' ? 'Resolved' : iss.status === 'SUBDIVISION_EXECUTION' ? 'In Progress' : 'Under Review',
      reportedAt: iss.timestamp || 'Today',
      estimatedCompletion: iss.status === 'RESOLVED' ? 'Remediated' : 'Within 24h',
      photoUri: iss.imageSrc,
      logs: [
        {
          title: 'Submitted ➔ Citizen-Verified',
          subtitle: 'Ground photo corroboration attached to 3D Digital Twin',
          timestamp: iss.timestamp || 'Today, 09:15 AM',
          isPending: false,
          isCurrent: step === 1,
        },
        {
          title: 'Ward Officer Triage',
          subtitle: step >= 2 ? 'Audited & escalated for budget approval' : 'In review with Municipal Ward Officer',
          timestamp: step >= 2 ? 'Today, 10:30 AM' : '',
          isPending: step < 2,
          isCurrent: step === 2,
        },
        {
          title: 'AEE Budget Sanction',
          subtitle: step >= 3 ? 'Budget approved & work order sanctioned' : 'Assistant Executive Engineer Sanction Pending',
          timestamp: step >= 3 ? 'Today, 11:45 AM' : '',
          isPending: step < 3,
          isCurrent: step === 3,
        },
        {
          title: 'Sub-Division Engineering Execution',
          subtitle: step >= 4 ? 'Remediation completed on site' : 'Sub-Division Engineering Department assigned for execution',
          timestamp: step >= 4 ? 'Today, 02:15 PM' : '',
          isPending: step < 4,
          isCurrent: step === 4,
        },
      ],
    };
  });

  const allGrievances: GrievanceRecord[] = [...surveyGrievances, ...grievances];

  const [selectedCaseId, setSelectedCaseId] = useState<string>(
    allGrievances[0]?.id || '#MUN-PT-8842'
  );

  // Sync selected case if first survey added
  React.useEffect(() => {
    if (surveyGrievances.length > 0 && !allGrievances.some(g => g.id === selectedCaseId)) {
      setSelectedCaseId(surveyGrievances[0].id);
    }
  }, [surveyGrievances.length]);

  if (portalRole === 'admin') {
    return <MunicipalGrievanceTriage />;
  }

  const activeGrievance: GrievanceRecord | undefined =
    allGrievances.find((g) => g.id === selectedCaseId) || allGrievances[0];

  const handleShare = () => {
    if (!activeGrievance) return;
    if (navigator.share) {
      navigator.share({
        title: `UrbanSetu Grievance ${activeGrievance.id}`,
        text: `Tracking civic issue: ${getTechnicalTerm(activeGrievance.category, language)} at ${activeGrievance.location}`,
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
        initialPrompt: `I want an update on my complaint ${activeGrievance.id} regarding ${getTechnicalTerm(activeGrievance.category, language)} at ${activeGrievance.location}.`,
      },
    });
  };

  return (
    <div className="w-full max-w-full min-w-0 min-h-full bg-urbanSurface flex flex-col pb-32 overflow-x-hidden">
      {/* Top Header */}
      {/* Sticky Top Bar (Header + Case Switcher Tabs) */}
      <div className="w-full shrink-0 sticky top-0 z-30 bg-white shadow-xs">
        <header className="w-full px-3.5 py-2.5 flex items-center justify-between border-b border-urbanBorder">
        <div className="flex items-center gap-2.5 min-w-0">
          <button
            onClick={() => navigate('/')}
            className="w-8 h-8 rounded-full bg-urbanSurface border border-urbanBorder flex items-center justify-center text-urbanNavy hover:bg-slate-100 transition-colors shrink-0"
          >
            <ChevronLeft className="w-5 h-5" />
          </button>
          <div>
            <h1 className="text-xs font-bold text-urbanNavy truncate">{strings.trackingTitle}</h1>
            <p className="text-[9.5px] font-bold text-urbanTeal uppercase tracking-wider font-mono truncate">
              {activeGrievance ? `CASE ${activeGrievance.id}` : strings.noActiveGrievances}
            </p>
          </div>
        </div>

        <button
          onClick={handleShare}
          className="w-8 h-8 rounded-full bg-urbanSurface border border-urbanBorder flex items-center justify-center text-slate-600 hover:text-urbanNavy hover:bg-slate-100 transition-colors cursor-pointer shadow-xs shrink-0"
          title={strings.shareIssue}
        >
          <Share2 className="w-4 h-4" />
        </button>
      </header>

      {/* Case Switcher Tabs if multiple cases exist */}
      {allGrievances.length > 1 && (
        <div className="w-full px-3 py-2 border-b border-urbanBorder flex items-center gap-1.5 overflow-x-auto scrollbar-none">
          {allGrievances.map((g) => (
            <button
              key={g.id}
              onClick={() => setSelectedCaseId(g.id)}
              className={`shrink-0 px-2.5 py-1 rounded-full text-[10px] font-mono font-bold whitespace-nowrap transition-all ${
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

      </div>

      {/* Body Content */}
      <div className="p-3 space-y-3 flex-1 w-full min-w-0">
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
              {getTechnicalTerm('Report an Issue Now', language)}
            </button>
          </div>
        ) : (
          <>
            {/* Status Header Card */}
            <div className="p-3.5 rounded-2xl bg-white border border-urbanBorder shadow-sm space-y-2 w-full min-w-0">
              <div className="flex items-center justify-between gap-1">
                <span className="px-2 py-0.5 rounded-full text-[9.5px] font-bold uppercase tracking-wider bg-amber-100 text-amber-800 border border-amber-300 shrink-0">
                  {getTechnicalTerm(activeGrievance.status, language)}
                </span>
                <span className="text-[10px] text-slate-500 font-medium shrink-0">
                  {getTechnicalTerm("Est:", language)} <b className="text-urbanNavy">{getTechnicalTerm(activeGrievance.estimatedCompletion || "Within 48h", language)}</b>
                </span>
              </div>

              <div className="min-w-0">
                <h2 className="text-xs font-bold text-urbanNavy leading-tight break-words">{getTechnicalTerm(activeGrievance.category, language)}</h2>
                <div className="mt-1 flex items-start gap-1.5 text-xs text-slate-600">
                  <MapPin className="w-3.5 h-3.5 text-urbanTeal shrink-0 mt-0.5" />
                  <span className="text-[11px] leading-snug break-words">{activeGrievance.location}</span>
                </div>
              </div>

              <p className="text-[11px] text-slate-600 leading-relaxed bg-urbanSurface p-2.5 rounded-xl border border-urbanBorder break-words">
                "{getTechnicalTerm(activeGrievance.description, language)}"
              </p>
            </div>

            {/* Dynamic Real-Time Resolution Timeline */}
            <div className="p-3.5 rounded-2xl bg-white border border-urbanBorder shadow-sm space-y-3 w-full min-w-0">
              <h3 className="text-[10px] font-bold uppercase tracking-wider text-slate-400">
                {getTechnicalTerm('Official Municipal Audit Timeline', language)}
              </h3>

              <div className="space-y-4 pt-1">
                {activeGrievance.logs.map((log, index) => {
                  const isFinished = !log.isPending && !log.isCurrent;
                  const isCurrent = log.isCurrent;

                  return (
                    <div key={index} className="flex gap-2.5 relative min-w-0">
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
                        className={`w-6 h-6 rounded-full flex items-center justify-center shrink-0 text-[10px] font-bold z-10 ${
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
                      <div className="flex-1 pb-1 min-w-0">
                        <div className="flex items-center justify-between gap-1">
                          <h4 className="text-[11px] font-bold text-urbanNavy truncate">{getTechnicalTerm(log.title, language)}</h4>
                          {log.timestamp && (
                            <span className="text-[9px] text-slate-400 font-mono shrink-0">{log.timestamp}</span>
                          )}
                        </div>
                        <p className="text-[10px] text-slate-500 mt-0.5 leading-snug break-words">{getTechnicalTerm(log.subtitle, language)}</p>
                      </div>
                    </div>
                  );
                })}
              </div>
            </div>

            {/* Karma Resolution Reward Status Banner */}
            {activeGrievance.status === 'Resolved' ? (
              <div className="p-3 rounded-2xl bg-emerald-50 border border-emerald-200 flex items-center justify-between gap-2 w-full min-w-0">
                <div className="flex items-center gap-2 min-w-0 flex-1">
                  <ShieldCheck className="w-5 h-5 text-emerald-600 shrink-0" />
                  <div className="min-w-0">
                    <div className="text-[11px] font-bold text-emerald-900 truncate">{getTechnicalTerm('Civic Resolution Closed & Verified!', language)}</div>
                    <div className="text-[9.5px] text-emerald-700 leading-tight">{getTechnicalTerm('Admin inspected & verified repair. +30 Karma credited.', language)}</div>
                  </div>
                </div>
                <button
                  onClick={() => navigate('/wallet')}
                  className="px-2.5 py-1 rounded-full bg-emerald-600 hover:bg-emerald-700 text-white text-[10.5px] font-bold shrink-0 transition-colors shadow-xs"
                >
                  View Wallet
                </button>
              </div>
            ) : (
              <div className="p-3 rounded-2xl bg-amber-50 border border-amber-200 flex items-center justify-between gap-2 w-full min-w-0">
                <div className="flex items-center gap-2 min-w-0 flex-1">
                  <Clock className="w-5 h-5 text-amber-600 shrink-0" />
                  <div className="min-w-0">
                    <div className="text-[11px] font-bold text-amber-900 truncate">{getTechnicalTerm('⏳ +30 Karma Reward Pending', language)}</div>
                    <div className="text-[9.5px] text-amber-700 leading-tight">{getTechnicalTerm('Unlocked after Municipal Admin inspects, verifies, & closes this issue.', language)}</div>
                  </div>
                </div>
                <span className="text-[10px] font-semibold text-amber-800 bg-amber-100/80 px-2 py-0.5 rounded-full shrink-0">
                  Pending Closure
                </span>
              </div>
            )}

            {/* Direct Officer Chat Button in Page Flow */}
            <div className="pt-1">
              <button
                onClick={handleChatWithOfficer}
                className="w-full h-11 rounded-2xl bg-white hover:bg-slate-50 text-urbanNavy border border-urbanBorder font-semibold text-xs flex items-center justify-center gap-2 shadow-xs transition-all active:scale-[0.99]"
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
