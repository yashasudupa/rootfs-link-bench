import React, { useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import {
  ChevronLeft,
  CheckCircle,
  AlertTriangle,
  ShieldCheck,
  Award
} from 'lucide-react';
import confetti from 'canvas-confetti';
import { useWallet } from '../context/WalletContext';
import { useGrievances } from '../context/GrievanceContext';
import { grievanceApi } from '../api/grievanceApi';

export const VerifyResolutionPage: React.FC = () => {
  const navigate = useNavigate();
  const { id } = useParams();
  const { addPoints } = useWallet();
  const { verifyGrievance } = useGrievances();

  const caseId = id ? (id.startsWith('#') ? id : `#${id}`) : '#BBMP-8842';
  const [verifying, setVerifying] = useState(false);

  const handleConfirmVerification = async () => {
    setVerifying(true);

    try {
      await grievanceApi.verifyResolution(caseId, 'kiran_citizen');
    } catch {}

    // 1. Award +20 points
    addPoints(20);

    // 2. Mark verified in context
    verifyGrievance(caseId);

    // 3. Fire confetti
    try {
      confetti({
        particleCount: 80,
        spread: 60,
        origin: { y: 0.7 },
        colors: ['#10B981', '#0D9488', '#F59E0B']
      });
    } catch {}

    setTimeout(() => {
      setVerifying(false);
      navigate('/wallet');
    }, 700);
  };

  const handleReopen = () => {
    alert(`Case ${caseId} marked as Incomplete. Escalation filed to Ward Executive Engineer.`);
    navigate('/track');
  };

  return (
    <div className="min-h-full bg-urbanSurface flex flex-col pb-4 max-w-lg mx-auto">
      {/* Top Header */}
      <header className="bg-white border-b border-urbanBorder px-4 py-3 flex items-center justify-between sticky top-0 z-30 shadow-sm">
        <div className="flex items-center gap-3">
          <button
            onClick={() => navigate(-1)}
            className="w-9 h-9 rounded-full bg-urbanSurface border border-urbanBorder flex items-center justify-center text-urbanNavy hover:bg-slate-100 transition-colors"
          >
            <ChevronLeft className="w-5 h-5" />
          </button>
          <div>
            <h1 className="text-base font-serif font-bold text-urbanNavy">Verify Resolution</h1>
            <p className="text-[10px] font-bold text-urbanTeal uppercase tracking-wider font-mono">
              CASE ID: {caseId}
            </p>
          </div>
        </div>
      </header>

      {/* Body Content */}
      <div className="p-5 space-y-5 flex-1">
        <div>
          <h2 className="text-2xl font-serif font-bold text-urbanNavy">Did we fix it?</h2>
          <p className="mt-1 text-xs text-urbanTextSecondary leading-relaxed">
            Verify the municipal repair on-site to help us close this case and earn Karma reward points.
          </p>
        </div>

        {/* Photo 1: BEFORE (REPORTED) */}
        <div className="space-y-1.5">
          <div className="text-[10px] font-bold tracking-wider uppercase text-urbanRed flex items-center gap-1.5">
            <span>BEFORE (REPORTED)</span>
            <span>•</span>
            <span className="text-slate-400">12 AUG 2024</span>
          </div>
          <div className="w-full h-36 rounded-2xl bg-slate-800 border border-slate-700 overflow-hidden shadow-inner flex items-center justify-center relative">
            <img
              src="/pre_annotated.png"
              alt="Before Repair Proof"
              className="w-full h-full object-cover"
              onError={(e) => {
                // fallback if missing
                (e.target as HTMLElement).style.display = 'none';
              }}
            />
            <span className="absolute bottom-2 left-2 px-2 py-0.5 rounded bg-black/60 text-[10px] font-bold text-white">
              Initial Pothole Evidence
            </span>
          </div>
        </div>

        {/* Photo 2: AFTER (CONTRACTOR PROOF) */}
        <div className="space-y-1.5">
          <div className="text-[10px] font-bold tracking-wider uppercase text-urbanTeal flex items-center gap-1.5">
            <span>AFTER (CONTRACTOR PROOF)</span>
            <span>•</span>
            <span className="text-slate-400">TODAY, 09:45 AM</span>
          </div>
          <div className="w-full h-36 rounded-2xl bg-slate-700 border border-slate-600 overflow-hidden shadow-inner flex items-center justify-center relative">
            <img
              src="/hero_banner.png"
              alt="After Repair Proof"
              className="w-full h-full object-cover"
              onError={(e) => {
                (e.target as HTMLElement).style.display = 'none';
              }}
            />
            <span className="absolute bottom-2 left-2 px-2 py-0.5 rounded bg-black/60 text-[10px] font-bold text-emerald-400 flex items-center gap-1">
              <CheckCircle className="w-3 h-3" />
              Asphalt Patch Completed
            </span>
          </div>
        </div>

        {/* Citizen Audit Disclaimer Card */}
        <div className="p-4 rounded-2xl bg-urbanNavy text-white shadow-md flex items-center gap-3.5">
          <div className="w-10 h-10 rounded-xl bg-slate-800 border border-slate-700 flex items-center justify-center text-urbanMint shrink-0">
            <ShieldCheck className="w-6 h-6" />
          </div>
          <div>
            <div className="text-[10px] font-bold text-slate-400 uppercase tracking-wider">
              Citizen Audit Assurance
            </div>
            <div className="text-xs font-semibold text-white mt-0.5 leading-snug">
              Your confirmation triggers municipal contractor clearance. Please ensure field satisfaction!
            </div>
          </div>
        </div>
      </div>

      {/* Floating Bottom Verification Buttons */}
      <div className="sticky bottom-0 left-0 right-0 p-3 bg-white/95 backdrop-blur-md border-t border-urbanBorder flex justify-center z-20 shadow-lg mt-auto">
        <div className="w-full max-w-md space-y-2.5">
          {/* Verify Resolution (+20 Karma) */}
          <button
            onClick={handleConfirmVerification}
            disabled={verifying}
            className="w-full h-[52px] rounded-full bg-urbanMint hover:bg-emerald-600 text-white font-semibold text-sm flex items-center justify-center gap-2 shadow-lg shadow-urbanMint/25 transition-all active:scale-[0.98] disabled:opacity-50"
          >
            {verifying ? (
              <div className="w-5 h-5 border-2 border-white border-t-transparent rounded-full animate-spin" />
            ) : (
              <>
                <CheckCircle className="w-4 h-4" />
                <span>Verify Resolution (+20 Karma)</span>
              </>
            )}
          </button>

          {/* Reopen / Work Incomplete */}
          <button
            onClick={handleReopen}
            className="w-full h-[50px] rounded-full bg-white hover:bg-urbanCardSubtle text-urbanNavy border border-urbanBorder font-semibold text-xs sm:text-sm flex items-center justify-center gap-2 transition-all"
          >
            <AlertTriangle className="w-4 h-4 text-amber-500" />
            <span>Reopen / Work Incomplete</span>
          </button>
        </div>
      </div>
    </div>
  );
};
