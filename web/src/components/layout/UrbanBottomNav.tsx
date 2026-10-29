import React, { useState, useEffect } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import {
  Home,
  Compass,
  ClipboardList,
  HeartHandshake,
  Plus,
  Building2,
  Box,
  Wrench,
  Video,
  FileCheck
} from 'lucide-react';
import { useLanguage } from '../../context/LanguageContext';

export const UrbanBottomNav: React.FC = () => {
  const location = useLocation();
  const navigate = useNavigate();
  const { strings } = useLanguage();

  const [portalRole, setPortalRole] = useState<'citizen' | 'admin'>(() => {
    return (localStorage.getItem('urbansetu_portal_role') as 'citizen' | 'admin') || 'citizen';
  });

  useEffect(() => {
    const handleRoleUpdate = () => {
      const current = (localStorage.getItem('urbansetu_portal_role') as 'citizen' | 'admin') || 'citizen';
      setPortalRole(current);
    };
    window.addEventListener('storage', handleRoleUpdate);
    window.addEventListener('urbansetu_role_updated', handleRoleUpdate);
    return () => {
      window.removeEventListener('storage', handleRoleUpdate);
      window.removeEventListener('urbansetu_role_updated', handleRoleUpdate);
    };
  }, []);

  const currentPath = location.pathname;

  // Hide bottom nav on full-screen flows
  if (
    currentPath === '/report' ||
    currentPath === '/chat' ||
    currentPath === '/splash' ||
    currentPath === '/language' ||
    currentPath.startsWith('/verify-resolution')
  ) {
    return null;
  }

  const isTabActive = (path: string) => {
    if (path === '/' && (currentPath === '/' || currentPath === '/home')) return true;
    return currentPath === path;
  };

  return (
    <div className="absolute bottom-7 left-0 right-0 z-40 pointer-events-none px-2 flex justify-center">
      <div className="relative pointer-events-auto w-full max-w-[354px]">
        {/* Dock matching native Android UrbanBottomNav */}
        <div className="w-full h-[52px] rounded-2xl bg-[#09121E] shadow-2xl shadow-black/80 border border-slate-800/80 px-2 flex items-center justify-between backdrop-blur-md">
          {portalRole === 'admin' ? (
            /* ==================================================== */
            /* ADMIN MUNICIPAL COMMAND CENTER NAVIGATION            */
            /* ==================================================== */
            <>
              {/* Tab 1: COMMAND */}
              <button
                onClick={() => navigate('/')}
                className={`flex-1 flex flex-col items-center justify-center py-1 transition-all ${
                  isTabActive('/') ? 'text-amber-400 scale-105 font-bold' : 'text-slate-400 hover:text-slate-200'
                }`}
              >
                <Building2 className="w-[18px] h-[18px]" />
                <span className="text-[8.5px] uppercase tracking-wider mt-0.5">Command</span>
              </button>

              {/* Tab 2: 3D DIGITAL TWIN */}
              <button
                onClick={() => navigate('/explore')}
                className={`flex-1 flex flex-col items-center justify-center py-1 transition-all ${
                  isTabActive('/explore') ? 'text-amber-400 scale-105 font-bold' : 'text-slate-400 hover:text-slate-200'
                }`}
              >
                <Box className="w-[18px] h-[18px]" />
                <span className="text-[8.5px] uppercase tracking-wider mt-0.5">3D Twin</span>
              </button>

              {/* Center Space for Elevated Admin FAB */}
              <div className="w-12" />

              {/* Tab 3: TRIAGE & WORK ORDERS */}
              <button
                onClick={() => navigate('/track')}
                className={`flex-1 flex flex-col items-center justify-center py-1 transition-all ${
                  isTabActive('/track') ? 'text-amber-400 scale-105 font-bold' : 'text-slate-400 hover:text-slate-200'
                }`}
              >
                <FileCheck className="w-[18px] h-[18px]" />
                <span className="text-[8.5px] uppercase tracking-wider mt-0.5">Triage</span>
              </button>

              {/* Tab 4: SURVEYS & AUDITS */}
              <button
                onClick={() => navigate('/welfare')}
                className={`flex-1 flex flex-col items-center justify-center py-1 transition-all ${
                  isTabActive('/welfare') ? 'text-amber-400 scale-105 font-bold' : 'text-slate-400 hover:text-slate-200'
                }`}
              >
                <ClipboardList className="w-[18px] h-[18px]" />
                <span className="text-[8.5px] uppercase tracking-wider mt-0.5">Surveys</span>
              </button>
            </>
          ) : (
            /* ==================================================== */
            /* CITIZEN PORTAL NAVIGATION                            */
            /* ==================================================== */
            <>
              {/* Tab 1: HOME */}
              <button
                onClick={() => navigate('/')}
                className={`flex-1 flex flex-col items-center justify-center py-1 transition-all ${
                  isTabActive('/') ? 'text-urbanTeal scale-105 font-bold' : 'text-slate-400 hover:text-slate-200'
                }`}
              >
                <Home className="w-[18px] h-[18px]" />
                <span className="text-[8.5px] uppercase tracking-wider mt-0.5">{strings.tabHome}</span>
              </button>

              {/* Tab 2: EXPLORE (2D Hotspots & Photos) */}
              <button
                onClick={() => navigate('/explore')}
                className={`flex-1 flex flex-col items-center justify-center py-1 transition-all ${
                  isTabActive('/explore') ? 'text-urbanTeal scale-105 font-bold' : 'text-slate-400 hover:text-slate-200'
                }`}
              >
                <Compass className="w-[18px] h-[18px]" />
                <span className="text-[8.5px] uppercase tracking-wider mt-0.5">Hotspots</span>
              </button>

              {/* Center Space for Elevated FAB */}
              <div className="w-12" />

              {/* Tab 3: TRACK */}
              <button
                onClick={() => navigate('/track')}
                className={`flex-1 flex flex-col items-center justify-center py-1 transition-all ${
                  isTabActive('/track') ? 'text-urbanTeal scale-105 font-bold' : 'text-slate-400 hover:text-slate-200'
                }`}
              >
                <ClipboardList className="w-[18px] h-[18px]" />
                <span className="text-[8.5px] uppercase tracking-wider mt-0.5">My Issues</span>
              </button>

              {/* Tab 4: WELFARE */}
              <button
                onClick={() => navigate('/welfare')}
                className={`flex-1 flex flex-col items-center justify-center py-1 transition-all ${
                  isTabActive('/welfare') ? 'text-urbanTeal scale-105 font-bold' : 'text-slate-400 hover:text-slate-200'
                }`}
              >
                <HeartHandshake className="w-[18px] h-[18px]" />
                <span className="text-[8.5px] uppercase tracking-wider mt-0.5">{strings.tabWelfare}</span>
              </button>
            </>
          )}
        </div>

        {/* Center Elevated FAB */}
        {portalRole === 'admin' ? (
          /* Admin Center FAB: Open Grievance Triage Queue */
          <button
            onClick={() => navigate('/track')}
            className="absolute left-1/2 -top-3 -translate-x-1/2 w-11 h-11 rounded-full bg-[#0F172A] border-2 border-amber-400 shadow-lg shadow-amber-500/30 flex items-center justify-center text-amber-400 hover:bg-slate-800 hover:scale-105 transition-all active:scale-95 group"
            title="Open Municipal Grievance Triage"
          >
            <Wrench className="w-5 h-5 group-hover:rotate-45 transition-transform duration-200" />
            <span className="absolute -top-1 -right-1 w-2.5 h-2.5 rounded-full bg-rose-500 border border-white animate-pulse" />
          </button>
        ) : (
          /* Citizen Center FAB: 1-Tap Report Hazard */
          <button
            onClick={() => navigate('/report')}
            className="absolute left-1/2 -top-3 -translate-x-1/2 w-11 h-11 rounded-full bg-urbanNavy border-2 border-urbanTeal shadow-lg shadow-urbanTeal/30 flex items-center justify-center text-white hover:bg-urbanNavySurface hover:scale-105 transition-all active:scale-95 group"
            title="Report Civic Hazard"
          >
            <Plus className="w-5 h-5 group-hover:rotate-90 transition-transform duration-200" />
          </button>
        )}
      </div>
    </div>
  );
};

export default UrbanBottomNav;
