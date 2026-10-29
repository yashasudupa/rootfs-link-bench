import React, { useState, useEffect } from 'react';
import { ArrowRight, ShieldCheck, Sparkles, Box as CubeIcon } from 'lucide-react';

interface SplashPageProps {
  onFinish?: () => void;
}

export const SplashPage: React.FC<SplashPageProps> = ({ onFinish }) => {
  // Step-by-step reveal states matching SplashScreen.kt Animatable
  const [step1Logo, setStep1Logo] = useState(false);
  const [step2Content, setStep2Content] = useState(false);
  const [step3Chips, setStep3Chips] = useState(false);
  const [step4Button, setStep4Button] = useState(false);

  useEffect(() => {
    // Step 1: Logo spring zoom & fade (0ms)
    const t1 = setTimeout(() => setStep1Logo(true), 50);
    // Step 2: Content reveal (350ms)
    const t2 = setTimeout(() => setStep2Content(true), 400);
    // Step 3: Feature chips (650ms)
    const t3 = setTimeout(() => setStep3Chips(true), 750);
    // Step 4: Button reveal (850ms)
    const t4 = setTimeout(() => setStep4Button(true), 950);
    // Auto-advance to language selection after splash branding display
    const t5 = setTimeout(() => {
      if (onFinish) onFinish();
    }, 2500);

    return () => {
      clearTimeout(t1);
      clearTimeout(t2);
      clearTimeout(t3);
      clearTimeout(t4);
      clearTimeout(t5);
    };
  }, [onFinish]);

  const handleProceed = () => {
    if (onFinish) {
      onFinish();
    }
  };

  return (
    <div
      onClick={handleProceed}
      className="w-full h-full bg-urbanSurface flex flex-col justify-between items-center p-5 text-center select-none relative overflow-hidden cursor-pointer"
    >
      {/* Decorative radial soft glow background matching SplashScreen.kt */}
      <div className="absolute top-1/3 left-1/2 -translate-x-1/2 -translate-y-1/2 w-80 h-80 rounded-full bg-gradient-to-tr from-urbanTealLight via-indigo-100 to-transparent opacity-40 blur-3xl pointer-events-none" />

      {/* Top spacing */}
      <div className="w-full pt-2" />

      {/* Main Brand Content */}
      <div className="relative z-10 max-w-sm w-full flex flex-col items-center my-auto">
        {/* Official UrbanSetu Emblem in Elevated Card with Spring Scale */}
        <div
          className={`w-32 h-32 rounded-[28px] bg-white border border-urbanBorder shadow-xl shadow-urbanNavy/10 flex items-center justify-center p-2.5 transition-all duration-700 ease-out ${
            step1Logo ? 'scale-100 opacity-100' : 'scale-[0.80] opacity-0'
          }`}
          style={{
            transitionTimingFunction: 'cubic-bezier(0.34, 1.56, 0.64, 1)', // Spring bounce
          }}
        >
          <img
            src="/urbansetu_logo.png"
            alt="UrbanSetu Logo"
            className="w-full h-full object-contain p-1 rounded-[22px]"
          />
        </div>

        {/* Brand Title (revealed in Step 2) */}
        <div
          className={`transition-all duration-700 ease-out mt-6 flex flex-col items-center ${
            step2Content ? 'translate-y-0 opacity-100' : 'translate-y-6 opacity-0'
          }`}
        >
          <h1 className="text-4xl font-serif font-bold text-urbanNavy tracking-tight">
            UrbanSetu
          </h1>

          {/* Sub-headline Badge */}
          <div className="mt-2.5 inline-flex items-center gap-1.5 px-3.5 py-1 rounded-full bg-urbanTealLight border border-urbanTeal/35 text-urbanTealDark text-[9.5px] font-bold uppercase tracking-wider">
            CITIZEN COMMAND CENTRE · BENGALURU
          </div>

          {/* Tagline */}
          <p className="mt-3.5 text-sm leading-relaxed text-urbanTextSecondary max-w-xs font-normal">
            Governance Redefined.<br />
            Empowering every citizen to shape a smarter city.
          </p>
        </div>

        {/* Feature Badges Row (revealed in Step 3) */}
        <div
          className={`mt-6 flex items-center justify-center gap-2 transition-all duration-500 ease-out ${
            step3Chips ? 'translate-y-0 opacity-100' : 'translate-y-4 opacity-0'
          }`}
        >
          <div className="flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-white border border-urbanBorder shadow-sm text-[9.5px] font-bold text-urbanNavy uppercase">
            <ShieldCheck className="w-3.5 h-3.5 text-urbanTeal" />
            BBMP 3.0
          </div>
          <div className="flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-white border border-urbanBorder shadow-sm text-[9.5px] font-bold text-urbanNavy uppercase">
            <Sparkles className="w-3.5 h-3.5 text-urbanTeal" />
            UrbanSetu AI
          </div>
          <div className="flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-white border border-urbanBorder shadow-sm text-[9.5px] font-bold text-urbanNavy uppercase">
            <CubeIcon className="w-3.5 h-3.5 text-urbanTeal" />
            3D Twin
          </div>
        </div>

        {/* Primary Dark Navy Pill Button: "Get Started ->" (revealed in Step 4) */}
        <div
          className={`mt-9 w-full px-4 transition-all duration-500 ease-out ${
            step4Button ? 'translate-y-0 opacity-100' : 'translate-y-4 opacity-0'
          }`}
        >
          <button
            onClick={(e) => {
              e.stopPropagation();
              handleProceed();
            }}
            className="w-full h-13 py-3.5 rounded-full bg-urbanNavy hover:bg-urbanNavySurface text-white text-sm font-bold flex items-center justify-center gap-2 shadow-lg shadow-urbanNavy/25 transition-all active:scale-[0.98]"
          >
            <span>Get Started</span>
            <ArrowRight className="w-4 h-4 text-white" />
          </button>
        </div>
      </div>

      {/* Bottom Footer Status */}
      <div
        className={`relative z-10 pb-2 flex items-center gap-2 text-[9px] font-bold tracking-widest uppercase text-urbanTextMuted transition-all duration-700 ${
          step2Content ? 'opacity-100' : 'opacity-0'
        }`}
      >
        <span className="w-1.5 h-1.5 rounded-full bg-emerald-500 animate-pulse" />
        CITIZEN GRID OPERATIONAL · WARD 112
      </div>
    </div>
  );
};

export default SplashPage;
