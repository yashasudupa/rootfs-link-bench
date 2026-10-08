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
} from 'lucide-react';
import { UrbanBottomNav } from './UrbanBottomNav';
import { AppEntryScreen, OnboardingStep } from '../../pages/AppEntryScreen';
import { SubmissionDossierView } from '../dossier/SubmissionDossierView';
import { OutputsProofView } from '../proofs/OutputsProofView';

export type WorkspaceViewMode = 'EMULATOR' | 'DOCUMENTS' | 'PROOFS';

export const MainLayout: React.FC = () => {
  const location = useLocation();
  const navigate = useNavigate();
  const currentPath = location.pathname;

  // Mode switcher: Mobile Emulator vs Full PoC Dossier Document vs Output & Proofs
  const [workspaceMode, setWorkspaceMode] = useState<WorkspaceViewMode>('EMULATOR');

  // Entry onboarding flow always starts fresh at SPLASH -> LANGUAGE -> MAIN
  const [entryStep, setEntryStep] = useState<OnboardingStep>('SPLASH');
  const [currentTime, setCurrentTime] = useState('09:32');

  useEffect(() => {
    const updateTime = () => {
      const now = new Date();
      const hours = now.getHours().toString().padStart(2, '0');
      const minutes = now.getMinutes().toString().padStart(2, '0');
      setCurrentTime(`${hours}:${minutes}`);
    };
    updateTime();
    const interval = setInterval(updateTime, 30000);
    return () => clearInterval(interval);
  }, []);

  const isFullBleed = currentPath === '/splash' || currentPath === '/language';
  const isHomeScreen = currentPath === '/' || currentPath === '/home';
  const showBottomNav = !isFullBleed && (!isHomeScreen || entryStep === 'MAIN');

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

  return (
    <div className="h-[100dvh] w-screen bg-[#070A11] [background-image:radial-gradient(circle,rgba(255,255,255,0.10)_1.2px,transparent_1.2px)] [background-size:22px_22px] flex items-center justify-center p-2 text-urbanTextPrimary antialiased select-none overflow-hidden relative">

      {/* ============================================================ */}
      {/* 1. DOCUMENT DOSSIER MODE                                     */}
      {/* ============================================================ */}
      {workspaceMode === 'DOCUMENTS' && (
        <div className="w-full h-full flex items-center justify-center p-3 animate-fadeIn">
          <SubmissionDossierView
            onBackToEmulator={() => setWorkspaceMode('EMULATOR')}
            onOpenProofs={() => setWorkspaceMode('PROOFS')}
          />
        </div>
      )}

      {/* ============================================================ */}
      {/* 2. OUTPUT & PROOFS MODE (JSON / Photos / DUSt3R 3D)          */}
      {/* ============================================================ */}
      {workspaceMode === 'PROOFS' && (
        <div className="w-full h-full flex items-center justify-center p-3 animate-fadeIn">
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
        <div className="flex items-center gap-3.5 relative max-h-full animate-fadeIn">
          {/* Mobile Phone Chassis */}
          <div className="w-[380px] max-w-[380px] h-[812px] max-h-[96vh] bg-urbanSurface flex flex-col relative rounded-[46px] border-[8px] border-[#1C212E] shadow-[0_25px_80px_rgba(0,0,0,0.95),0_0_0_1px_rgba(255,255,255,0.06)] ring-1 ring-black/80 overflow-hidden select-none">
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
                isHomeScreen ? 'overflow-hidden' : 'overflow-y-auto overflow-x-hidden'
              }`}
            >
              {isHomeScreen ? (
                <AppEntryScreen onStepChange={setEntryStep} />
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
              onClick={() => window.location.reload()}
              className="w-8 h-8 rounded-xl flex items-center justify-center text-slate-300 hover:text-white hover:bg-white/10 transition-colors"
              title="Restart / Reload App"
            >
              <RotateCw className="w-4 h-4" />
            </button>

            <button
              onClick={() => navigate('/explore')}
              className="w-8 h-8 rounded-xl flex items-center justify-center text-slate-300 hover:text-white hover:bg-white/10 transition-colors"
              title="3D Digital Twin Viewer"
            >
              <Video className="w-4 h-4" />
            </button>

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
      {/* FLOATING VIEW SWITCHER (Bottom-Right Dock)                    */}
      {/* Options: Android Emulator | Documents | Output & Proofs      */}
      {/* ============================================================ */}
      <div className="fixed bottom-4 right-4 z-50 flex items-center gap-1.5 p-1.5 rounded-2xl bg-[#0c101d]/95 border border-slate-700/80 shadow-[0_12px_40px_rgba(0,0,0,0.85)] backdrop-blur-xl transition-all">
        {/* Option 1: Android Emulator */}
        <button
          onClick={() => setWorkspaceMode('EMULATOR')}
          className={`flex items-center gap-2 px-3 py-2 rounded-xl text-xs font-semibold transition-all ${
            workspaceMode === 'EMULATOR'
              ? 'bg-emerald-500 text-white shadow-md shadow-emerald-500/25 ring-1 ring-emerald-400/40'
              : 'text-slate-400 hover:text-slate-100 hover:bg-slate-800/60'
          }`}
          title="Switch to Android Mobile Emulator"
        >
          <Smartphone className="w-3.5 h-3.5" />
          <span>Android Emulator</span>
        </button>

        {/* Option 2: Documents (PoC Dossier) */}
        <button
          onClick={() => setWorkspaceMode('DOCUMENTS')}
          className={`flex items-center gap-2 px-3 py-2 rounded-xl text-xs font-semibold transition-all ${
            workspaceMode === 'DOCUMENTS'
              ? 'bg-indigo-600 text-white shadow-md shadow-indigo-600/30 ring-1 ring-indigo-400/40'
              : 'text-slate-400 hover:text-slate-100 hover:bg-slate-800/60'
          }`}
          title="Open Official PoC Submission Dossier"
        >
          <FileText className="w-3.5 h-3.5" />
          <span>Documents</span>
        </button>

        {/* Option 3: Output & Proofs */}
        <button
          onClick={() => setWorkspaceMode('PROOFS')}
          className={`flex items-center gap-2 px-3 py-2 rounded-xl text-xs font-semibold transition-all ${
            workspaceMode === 'PROOFS'
              ? 'bg-amber-500 text-slate-950 font-bold shadow-md shadow-amber-500/30 ring-1 ring-amber-400/50'
              : 'text-slate-400 hover:text-slate-100 hover:bg-slate-800/60'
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
