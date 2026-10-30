import React from 'react';
import { useNavigate } from 'react-router-dom';
import { Shield, Building2, ArrowRight } from 'lucide-react';
import { useLanguage } from '../context/LanguageContext';

export type PortalRole = 'citizen' | 'admin';

export interface PortalSelectionPageProps {
  onSelectRole?: (role: PortalRole) => void;
}

export const PortalSelectionPage: React.FC<PortalSelectionPageProps> = ({ onSelectRole }) => {
  const navigate = useNavigate();
  const { language } = useLanguage();
  const isKannada = language === 'kn';

  const selectPortalAndEnter = (role: PortalRole) => {
    localStorage.setItem('urbansetu_portal_role', role);
    localStorage.setItem('urbansetu_portal_selected', 'true');
    window.dispatchEvent(new CustomEvent('urbansetu_role_updated', { detail: role }));

    if (onSelectRole) {
      onSelectRole(role);
    }

    if (role === 'admin') {
      navigate('/explore');
    } else {
      navigate('/');
    }
  };

  return (
    <div className="w-full h-full min-h-[620px] bg-urbanSurface flex flex-col justify-between p-5 select-none relative">
      {/* Top Header & Logo */}
      <div className="space-y-4 pt-2">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2.5">
            <div className="w-10 h-10 rounded-xl bg-white border border-urbanBorder shadow-sm flex items-center justify-center p-1">
              <img src="/urbansetu_logo.png" alt="UrbanSetu Logo" className="w-full h-full object-contain" />
            </div>
            <div>
              <h2 className="text-lg font-bold text-urbanNavy leading-tight">UrbanSetu</h2>
              <span className="text-[9px] font-bold text-urbanTeal tracking-wider uppercase font-mono">
                {isKannada ? 'ಪೋರ್ಟಲ್ ಆಯ್ಕೆ' : 'PORTAL GATEWAY'}
              </span>
            </div>
          </div>
          <div className="px-2.5 py-1 rounded-full bg-urbanTealLight text-urbanTealDark text-[10px] font-bold tracking-wider uppercase border border-urbanTeal/20">
            {isKannada ? 'ಹಂತ 2/2' : 'STEP 2 OF 2'}
          </div>
        </div>

        <div>
          <h1 className="text-xl font-bold text-urbanNavy">
            {isKannada ? 'ನಿಮ್ಮ ಪ್ರವೇಶದ್ವಾರವನ್ನು ಆಯ್ಕೆಮಾಡಿ' : 'Select Your Portal'}
          </h1>
          <p className="text-xs text-urbanTextSecondary mt-0.5">
            {isKannada
              ? 'ಮುಂದುವರಿಯಲು ನಿಮ್ಮ ಪೋರ್ಟಲ್ ಆಯ್ಕೆಮಾಡಿ'
              : 'Choose your portal to enter UrbanSetu'}
          </p>
        </div>
      </div>

      {/* Two Direct Simple Buttons */}
      <div className="space-y-3.5 my-auto py-4">
        {/* Button 1: Normal User / Citizen */}
        <button
          onClick={() => selectPortalAndEnter('citizen')}
          className="w-full p-4 rounded-2xl bg-white hover:bg-slate-50 border-2 border-urbanNavy shadow-md hover:shadow-lg transition-all active:scale-[0.98] cursor-pointer text-left flex items-center justify-between group"
        >
          <div className="flex items-center gap-3.5">
            <div className="w-12 h-12 rounded-xl bg-urbanNavy text-white flex items-center justify-center shadow-sm shrink-0 group-hover:scale-105 transition-transform">
              <Shield className="w-6 h-6" />
            </div>
            <div>
              <div className="flex items-center gap-2">
                <h3 className="text-sm font-bold text-urbanNavy">
                  {isKannada ? 'ಸಾಮಾನ್ಯ ಬಳಕೆದಾರ (ನಾಗರಿಕ)' : 'Normal User (Citizen)'}
                </h3>
                <span className="text-[9px] font-extrabold px-1.5 py-0.2 rounded bg-emerald-100 text-emerald-800">
                  PUBLIC
                </span>
              </div>
              <p className="text-[11px] text-slate-500 mt-0.5 leading-snug">
                {isKannada
                  ? 'ದೂರು ನೋಂದಣಿ, 2D ಮ್ಯಾಪ್ ಹಾಗೂ ಲೈವ್ ಟ್ರ್ಯಾಕಿಂಗ್'
                  : 'Report civic issues, 2D defect map & track grievances'}
              </p>
            </div>
          </div>
          <ArrowRight className="w-5 h-5 text-urbanNavy shrink-0 group-hover:translate-x-1 transition-transform" />
        </button>

        {/* Button 2: Admin / Municipal Officer */}
        <button
          onClick={() => selectPortalAndEnter('admin')}
          className="w-full p-4 rounded-2xl bg-white hover:bg-slate-50 border-2 border-slate-300 hover:border-urbanTeal shadow-md hover:shadow-lg transition-all active:scale-[0.98] cursor-pointer text-left flex items-center justify-between group"
        >
          <div className="flex items-center gap-3.5">
            <div className="w-12 h-12 rounded-xl bg-amber-500/20 text-amber-700 border border-amber-400/40 flex items-center justify-center shadow-sm shrink-0 group-hover:scale-105 transition-transform">
              <Building2 className="w-6 h-6" />
            </div>
            <div>
              <div className="flex items-center gap-2">
                <h3 className="text-sm font-bold text-urbanNavy">
                  {isKannada ? 'ನಗರಸಭೆ ಸಿಬ್ಬಂದಿ (ಅಡ್ಮಿನ್)' : 'Municipality Staff (Admin Portal)'}
                </h3>
                <span className="text-[9px] font-extrabold px-1.5 py-0.2 rounded bg-blue-100 text-blue-800">
                  OFFICIAL
                </span>
              </div>
              <p className="text-[11px] text-slate-500 mt-0.5 leading-snug">
                {isKannada
                  ? '3D ಡಿಜಿಟಲ್ ಟ್ವಿನ್, ಟ್ರಯೇಜ್ ಹಾಗೂ ಗುತ್ತಿಗೆದಾರರ ನಿಯೋಜನೆ'
                  : '3D digital twin, triage command & contractor dispatch'}
              </p>
            </div>
          </div>
          <ArrowRight className="w-5 h-5 text-slate-400 group-hover:text-urbanTeal group-hover:translate-x-1 transition-all shrink-0" />
        </button>
      </div>

      {/* Footer Hint */}
      <div className="text-center text-[10.5px] text-slate-400 pb-2">
        {isKannada
          ? '💡 ಮೇಲಿನ ಬಟನ್ ಬಳಸಿ ನೀವು ಯಾವುದೇ ಸಮಯದಲ್ಲಿ ಪೋರ್ಟಲ್ ಬದಲಾಯಿಸಬಹುದು'
          : '💡 You can easily switch between portals at any time'}
      </div>
    </div>
  );
};
