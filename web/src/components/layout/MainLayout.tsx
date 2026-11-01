import React, { useState, useEffect } from 'react';
import { Outlet, useLocation, useNavigate } from 'react-router-dom';
import {
  Camera,
  Upload,
  RotateCw,
  Video,
  Maximize2,
  Terminal,
  MoreHorizontal,
  Wifi,
  Smartphone,
  FileText,
  Database,
  ShieldCheck,
  Building2,
} from 'lucide-react';
import { UrbanBottomNav } from './UrbanBottomNav';
import { AppEntryScreen, OnboardingStep } from '../../pages/AppEntryScreen';
import { SubmissionDossierView } from '../dossier/SubmissionDossierView';
import { OutputsProofView } from '../proofs/OutputsProofView';
import { resetDemoStateToDefault } from '../../utils/demoReset';
import { useLanguage } from '../../context/LanguageContext';
import { getTechnicalTerm } from '../../utils/technicalTranslations';

export type WorkspaceViewMode = 'EMULATOR' | 'DOCUMENTS' | 'PROOFS';

export const MainLayout: React.FC = () => {
  const { language } = useLanguage();
  const location = useLocation();
  const navigate = useNavigate();
  const currentPath = location.pathname;

  // Mode switcher: Mobile Emulator vs Full PoC Dossier Document vs Output & Proofs
  const [workspaceMode, setWorkspaceMode] = useState<WorkspaceViewMode>('EMULATOR');

  // Portal Role State: Citizen vs Admin
  const [portalRole, setPortalRole] = useState<'citizen' | 'admin'>(() => {
    return (localStorage.getItem('urbansetu_portal_role') as 'citizen' | 'admin') || 'citizen';
  });

  const togglePortalRole = () => {
    const nextRole = portalRole === 'citizen' ? 'admin' : 'citizen';
    setPortalRole(nextRole);
    localStorage.setItem('urbansetu_portal_role', nextRole);
    window.dispatchEvent(new CustomEvent('urbansetu_role_updated', { detail: nextRole }));
  };

  // On cold start / fresh load, always begin with the onboarding sequence (Splash -> Language -> Portal Selection)
  // Once the user selects their portal role, entryStep transitions to 'MAIN' and stays in memory
  // so that navigating between tabs/routes does not cause rebooting.
  const [entryStep, setEntryStep] = useState<OnboardingStep>('SPLASH');
  const [currentTime, setCurrentTime] = useState('09:32');

  useEffect(() => {
    // Cold boot / App restart detection: automatically reset demo data
    const sessionActive = sessionStorage.getItem('urbansetu_session_active');
    if (!sessionActive) {
      resetDemoStateToDefault();
      sessionStorage.setItem('urbansetu_session_active', 'true');
    }
    localStorage.removeItem('urbansetu_onboarded');

    const updateTime = () => {
      const now = new Date();
      const hours = now.getHours().toString().padStart(2, '0');
      const minutes = now.getMinutes().toString().padStart(2, '0');
      setCurrentTime(`${hours}:${minutes}`);
    };
    updateTime();
    const interval = setInterval(updateTime, 30000);

    const handleRoleSync = () => {
      const role = (localStorage.getItem('urbansetu_portal_role') as 'citizen' | 'admin') || 'citizen';
      setPortalRole(role);
    };
    window.addEventListener('storage', handleRoleSync);
    window.addEventListener('urbansetu_role_updated', handleRoleSync);

    return () => {
      clearInterval(interval);
      window.removeEventListener('storage', handleRoleSync);
      window.removeEventListener('urbansetu_role_updated', handleRoleSync);
    };
  }, []);

  const isFullBleed = currentPath === '/splash' || currentPath === '/language';
  const showBottomNav = !isFullBleed && entryStep === 'MAIN';

  const handleShare = () => {
    if (navigator.share) {
      navigator.share({
        title: 'UrbanSetu Bengaluru - Rodic InfraAI PoC',
        text: 'Live citizen digital twin & grievance platform: https://urbansetu-web.onrender.com/',
        url: 'https://urbansetu-web.onrender.com/',
      }).catch(() => {});
    } else {
      navigator.clipboard.writeText('https://urbansetu-web.onrender.com/');
      alert('UrbanSetu Live URL copied to clipboard: https://urbansetu-web.onrender.com/');
    }
  };

  const handleToggleFullscreen = () => {
    if (!document.fullscreenElement) {
      document.documentElement.requestFullscreen().catch(() => {});
    } else {
      document.exitFullscreen().catch(() => {});
    }
  };

  const isDocOrProof = workspaceMode !== 'EMULATOR';

  return (
    <div
      className={`h-[100dvh] w-screen flex items-center justify-center p-2 antialiased select-none overflow-hidden relative transition-colors duration-300 ${
        isDocOrProof
          ? 'bg-zinc-100 text-zinc-900'
          : 'bg-[#070A11] [background-image:radial-gradient(circle,rgba(255,255,255,0.10)_1.2px,transparent_1.2px)] [background-size:22px_22px] text-urbanTextPrimary'
      }`}
    >

      {/* ============================================================ */}
      {/* 1. DOCUMENT DOSSIER MODE (Clean B&W Executive White Layout)  */}
      {/* ============================================================ */}
      {workspaceMode === 'DOCUMENTS' && (
        <div className="w-full h-full flex items-center justify-center p-2 animate-fadeIn">
          <SubmissionDossierView
            onBackToEmulator={() => setWorkspaceMode('EMULATOR')}
            onOpenProofs={() => setWorkspaceMode('PROOFS')}
          />
        </div>
      )}

      {/* ============================================================ */}
      {/* 2. OUTPUT & PROOFS MODE (Clean B&W Verification Studio)      */}
      {/* ============================================================ */}
      {workspaceMode === 'PROOFS' && (
        <div className="w-full h-full flex items-center justify-center p-2 animate-fadeIn">
          <OutputsProofView
            onBackToEmulator={() => setWorkspaceMode('EMULATOR')}
            onOpenDossier={() => setWorkspaceMode('DOCUMENTS')}
          />
        </div>
      )}

      {/* ============================================================ */}
      {/* 3. ANDROID EMULATOR MODE (Interactive Smartphone Chassis)   */}
      {/* ============================================================ */}
      {workspaceMode === 'EMULATOR' && (
        <div className="flex items-center gap-3.5 relative max-h-full animate-fadeIn pt-10 pb-2">
          {/* Top Role Switcher Pill - Clean GovTech Architecture */}
          {entryStep === 'MAIN' && (
            <div className="absolute top-1 left-1/2 -translate-x-1/2 flex items-center gap-2 z-40">
              <button
                onClick={togglePortalRole}
                className={`px-3 py-1 rounded-full text-xs font-semibold flex items-center gap-2 shadow-lg border transition-all cursor-pointer backdrop-blur-md ${
                  portalRole === 'citizen'
                    ? 'bg-slate-900/95 border-emerald-500/40 text-emerald-300 hover:bg-slate-800'
                    : 'bg-slate-900/95 border-blue-500/40 text-blue-300 hover:bg-slate-800'
                }`}
                title="Click to toggle between Citizen Portal and Admin Command"
              >
                {portalRole === 'citizen' ? (
                  <>
                    <ShieldCheck className="w-3.5 h-3.5 text-emerald-400" />
                    <span>{getTechnicalTerm('Citizen Portal', language)}</span>
                  </>
                ) : (
                  <>
                    <Building2 className="w-3.5 h-3.5 text-blue-400" />
                    <span>{getTechnicalTerm('Municipality Staff', language)}</span>
                  </>
                )}
                <span className="text-[9.5px] text-slate-400 font-mono pl-1.5 border-l border-white/20">{getTechnicalTerm("Switch Role", language)}</span>
              </button>
            </div>
          )}

          {/* Mobile Phone Chassis */}
          <div className="w-[380px] max-w-[380px] h-[812px] max-h-[96vh] bg-urbanSurface flex flex-col relative rounded-[46px] border-[8px] border-[#1C212E] transform shadow-[0_25px_80px_rgba(0,0,0,0.95),0_0_0_1px_rgba(255,255,255,0.06)] ring-1 ring-black/80 overflow-hidden select-none">
            {/* Top Center Punch-Hole Camera */}
            <div className="absolute top-2.5 left-1/2 -translate-x-1/2 w-3.5 h-3.5 rounded-full bg-[#05070a] ring-1 ring-zinc-700/60 shadow-inner z-50 pointer-events-none" />

            {/* Android Top Status Bar */}
            <div className="h-6 w-full flex items-center justify-between px-5 pt-1 text-slate-800 dark:text-slate-200 z-40 select-none bg-transparent">
              {/* Time */}
              <span className="text-[11px] font-semibold tracking-tight">{currentTime}</span>

              {/* Cellular, Wi-Fi, Battery */}
              <div className="flex items-center gap-1.5">
                <div className="flex items-end gap-[1.5px] h-2.5">
                  <div className="w-[2.5px] h-1 bg-slate-700 rounded-sm" />
                  <div className="w-[2.5px] h-1.5 bg-slate-700 rounded-sm" />
                  <div className="w-[2.5px] h-2 bg-slate-700 rounded-sm" />
                  <div className="w-[2.5px] h-2.5 bg-slate-700 rounded-sm" />
                </div>
                <Wifi className="w-3 h-3 text-slate-700" />
                <div className="w-5 h-2.5 rounded-[3px] border border-slate-700 p-[1px] flex items-center relative">
                  <div className="w-full h-full bg-emerald-500 rounded-[1.5px]" />
                  <div className="absolute -right-1 w-[1.5px] h-1 bg-slate-700 rounded-r-sm" />
                  <span className="absolute inset-0 flex items-center justify-center text-[7px] text-white font-black leading-none">
                    ⚡
                  </span>
                </div>
              </div>
            </div>

            {/* Main Viewport */}
            <main
              className={`flex-1 w-full h-full relative flex flex-col bg-urbanSurface [scrollbar-width:none] [-ms-overflow-style:none] [&::-webkit-scrollbar]:hidden ${
                entryStep !== 'MAIN' ? 'overflow-hidden' : 'overflow-y-auto overflow-x-hidden'
              }`}
            >
              {entryStep !== 'MAIN' ? (
                <AppEntryScreen
                  onStepChange={(step) => {
                    setEntryStep(step);
                  }}
                />
              ) : (
                <Outlet />
              )}
            </main>

            {/* Floating Mobile Bottom Nav */}
            {showBottomNav && <UrbanBottomNav />}

            {/* Android 3-Button Navigation Bar */}
            <div className="h-7 w-full bg-slate-950/10 backdrop-blur-sm border-t border-black/5 flex items-center justify-around px-12 z-50 select-none">
              <button
                onClick={() => navigate(-1)}
                className="p-1 text-slate-600 hover:text-slate-900 active:scale-90 transition-transform"
                title="Back"
              >
                <svg width="12" height="12" viewBox="0 0 24 24" fill="currentColor">
                  <polygon points="19 20 9 12 19 4 19 20" />
                </svg>
              </button>

              <button
                onClick={() => navigate('/')}
                className="p-1 text-slate-600 hover:text-slate-900 active:scale-90 transition-transform"
                title="Home"
              >
                <svg width="11" height="11" viewBox="0 0 24 24" fill="currentColor">
                  <circle cx="12" cy="12" r="8" />
                </svg>
              </button>

              <button
                onClick={() => navigate('/explore')}
                className="p-1 text-slate-600 hover:text-slate-900 active:scale-90 transition-transform"
                title="Explore / 3D Twin"
              >
                <svg width="11" height="11" viewBox="0 0 24 24" fill="currentColor">
                  <rect x="5" y="5" width="14" height="14" rx="2" />
                </svg>
              </button>
            </div>
          </div>

          {/* Floating Emulator Quick Toolbar */}
          <aside className="hidden sm:flex flex-col items-center gap-3.5 bg-[#141824]/90 border border-slate-700/60 rounded-2xl p-2 shadow-2xl backdrop-blur-md text-slate-400 select-none">
            <button
              onClick={() => navigate('/report')}
              className="w-8 h-8 rounded-xl flex items-center justify-center text-slate-300 hover:text-white hover:bg-white/10 transition-colors"
              title="Report Civic Hazard / Camera"
            >
              <Camera className="w-4 h-4" />
            </button>

            <button
              onClick={handleShare}
              className="w-8 h-8 rounded-xl flex items-center justify-center text-slate-300 hover:text-white hover:bg-white/10 transition-colors"
              title="Share Live UrbanSetu URL"
            >
              <Upload className="w-4 h-4" />
            </button>

            <button
              onClick={() => {
                resetDemoStateToDefault({ notify: true });
                setEntryStep('SPLASH');
                navigate('/');
              }}
              className="w-8 h-8 rounded-xl flex items-center justify-center text-slate-300 hover:text-white hover:bg-white/10 transition-colors group relative"
              title="Restart App & Reset Demo Data to Clean State"
            >
              <RotateCw className="w-4 h-4 group-hover:rotate-180 transition-transform duration-500 text-teal-400" />
            </button>

            {portalRole === 'admin' && (
              <button
                onClick={() => navigate('/explore')}
                className="w-8 h-8 rounded-xl flex items-center justify-center text-slate-300 hover:text-white hover:bg-white/10 transition-colors"
                title="3D Digital Twin Viewer"
              >
                <Video className="w-4 h-4" />
              </button>
            )}

            <button
              onClick={handleToggleFullscreen}
              className="w-8 h-8 rounded-xl flex items-center justify-center text-slate-300 hover:text-white hover:bg-white/10 transition-colors"
              title="Toggle Fullscreen"
            >
              <Maximize2 className="w-4 h-4" />
            </button>

            <button
              onClick={() => navigate('/chat')}
              className="w-8 h-8 rounded-xl flex items-center justify-center text-slate-300 hover:text-white hover:bg-white/10 transition-colors font-mono font-bold text-xs"
              title="AI Sahayak Chat Terminal"
            >
              <Terminal className="w-4 h-4" />
            </button>

            <button
              onClick={() => navigate('/profile')}
              className="w-8 h-8 rounded-xl flex items-center justify-center text-slate-300 hover:text-white hover:bg-white/10 transition-colors"
              title="Citizen Profile and Settings"
            >
              <MoreHorizontal className="w-4 h-4" />
            </button>
          </aside>
        </div>
      )}

      {/* ============================================================ */}
      {/* FLOATING VIEW SWITCHER (Bottom-Right Dock - Clean B&W)        */}
      {/* Options: Android Emulator | Documents | Output & Proofs      */}
      {/* ============================================================ */}
      <div className="fixed bottom-4 right-4 z-50 flex items-center gap-1.5 p-1.5 rounded-2xl bg-white/95 border border-zinc-300 shadow-[0_12px_36px_rgba(0,0,0,0.18)] backdrop-blur-xl transition-all">
        {/* Option 1: Android Emulator */}
        <button
          onClick={() => setWorkspaceMode('EMULATOR')}
          className={`flex items-center gap-2 px-3 py-2 rounded-xl text-xs font-bold transition-all ${
            workspaceMode === 'EMULATOR'
              ? 'bg-zinc-900 text-white shadow-sm'
              : 'text-zinc-600 hover:text-zinc-900 hover:bg-zinc-100'
          }`}
          title="Switch to Android Mobile Emulator"
        >
          <Smartphone className="w-3.5 h-3.5" />
          <span>Android Emulator</span>
        </button>

        {/* Option 2: Documents (PoC Dossier) */}
        <button
          onClick={() => setWorkspaceMode('DOCUMENTS')}
          className={`flex items-center gap-2 px-3 py-2 rounded-xl text-xs font-bold transition-all ${
            workspaceMode === 'DOCUMENTS'
              ? 'bg-zinc-900 text-white shadow-sm'
              : 'text-zinc-600 hover:text-zinc-900 hover:bg-zinc-100'
          }`}
          title="Open Official PoC Submission Dossier"
        >
          <FileText className="w-3.5 h-3.5" />
          <span>Documents</span>
        </button>

        {/* Option 3: Output & Proofs */}
        <button
          onClick={() => setWorkspaceMode('PROOFS')}
          className={`flex items-center gap-2 px-3 py-2 rounded-xl text-xs font-bold transition-all ${
            workspaceMode === 'PROOFS'
              ? 'bg-zinc-900 text-white shadow-sm'
              : 'text-zinc-600 hover:text-zinc-900 hover:bg-zinc-100'
          }`}
          title="Open Verification Proofs and Benchmark JSON/Images"
        >
          <Database className="w-3.5 h-3.5" />
          <span>Output & Proofs</span>
        </button>
      </div>

    </div>
  );
};

export default MainLayout;
