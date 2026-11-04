import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  ChevronLeft,
  Save,
  Check,
  User,
  Phone,
  Mail,
  MapPin,
  Shield,
  Award,
  Globe,
  CheckCircle2
} from 'lucide-react';
import { useLanguage } from '../context/LanguageContext';
import { useUserProfile } from '../context/UserProfileContext';
import { useWallet } from '../context/WalletContext';
import { LanguageCode } from '../types';

export const ProfilePage: React.FC = () => {
  const navigate = useNavigate();
  const { strings, language, setLanguage } = useLanguage();
  const { profile, updateProfile } = useUserProfile();
  const { balancePoints } = useWallet();

  const [name, setName] = useState(profile.name);
  const [phone, setPhone] = useState(profile.phone);
  const [email, setEmail] = useState(profile.email);
  const [ward, setWard] = useState(profile.ward);
  const [showSuccess, setShowSuccess] = useState(false);

  const handleSave = (e: React.FormEvent) => {
    e.preventDefault();
    updateProfile(name, phone, email, ward);
    setShowSuccess(true);
    setTimeout(() => setShowSuccess(false), 3000);
  };

  const languages = [
    { code: 'en', title: 'English', glyph: 'Aa' },
    { code: 'kn', title: 'ಕನ್ನಡ (Kannada)', glyph: 'ಕ' },
    { code: 'hi', title: 'हिन्दी (Hindi)', glyph: 'अ' },
    { code: 'ta', title: 'தமிழ் (Tamil)', glyph: 'த' },
    { code: 'te', title: 'తెలుగు (Telugu)', glyph: 'తె' },
    { code: 'ml', title: 'മലയാളം (Malayalam)', glyph: 'മ' },
  ];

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
            <h1 className="text-base font-serif font-bold text-urbanNavy">{strings.profileTitle}</h1>
            <p className="text-[10px] font-bold text-urbanTeal uppercase tracking-wider font-mono">
              {profile.citizenId}
            </p>
          </div>
        </div>

        <button
          onClick={handleSave}
          className="px-3.5 py-1.5 rounded-full bg-urbanNavy hover:bg-urbanNavySurface text-white text-xs font-semibold flex items-center gap-1.5 transition-colors shadow-sm"
        >
          <Save className="w-3.5 h-3.5" />
          <span>Save</span>
        </button>
      </header>

      {/* Success Notification */}
      {showSuccess && (
        <div className="m-4 p-3 rounded-2xl bg-emerald-50 border border-emerald-300 flex items-center gap-2 text-xs font-semibold text-emerald-800 animate-fade-in">
          <CheckCircle2 className="w-4 h-4 text-emerald-600" />
          <span>{strings.profileUpdatedToast}</span>
        </div>
      )}

      {/* Profile Body */}
      <form onSubmit={handleSave} className="p-4 space-y-4 flex-1">
        {/* Tier Card */}
        <div className="p-5 rounded-3xl bg-urbanNavy text-white shadow-md space-y-3">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2.5">
              <div className="w-12 h-12 rounded-full bg-urbanTeal/20 border border-urbanTeal flex items-center justify-center text-urbanTeal text-xl font-bold font-serif">
                {name.charAt(0)}
              </div>
              <div>
                <h2 className="text-base font-bold text-white leading-tight">{name}</h2>
                <span className="text-[10px] text-slate-400 font-mono">{profile.citizenId}</span>
              </div>
            </div>

            <div className="text-right">
              <div className="text-sm font-extrabold text-urbanTeal">⭐ {balancePoints}</div>
              <div className="text-[9px] text-slate-400 uppercase tracking-wider">Karma Points</div>
            </div>
          </div>

          {/* Stats Bar */}
          <div className="pt-2 border-t border-white/10 grid grid-cols-3 gap-2 text-center text-xs">
            <div className="p-2 rounded-xl bg-white/5">
              <div className="font-extrabold text-white text-sm">{profile.resolvedCount}</div>
              <div className="text-[9px] text-slate-400 uppercase mt-0.5">{strings.statsResolved}</div>
            </div>
            <div className="p-2 rounded-xl bg-white/5">
              <div className="font-extrabold text-amber-400 text-sm">{profile.activeCount}</div>
              <div className="text-[9px] text-slate-400 uppercase mt-0.5">{strings.statsActive}</div>
            </div>
            <div className="p-2 rounded-xl bg-white/5">
              <div className="font-extrabold text-urbanTeal text-sm">{profile.upvotesCount}</div>
              <div className="text-[9px] text-slate-400 uppercase mt-0.5">{strings.statsUpvotes}</div>
            </div>
          </div>
        </div>

        {/* Form Inputs */}
        <div className="p-4 rounded-2xl bg-white border border-urbanBorder shadow-sm space-y-3">
          <h3 className="text-xs font-bold uppercase tracking-wider text-slate-400">
            {strings.editDetails}
          </h3>

          <div>
            <label className="text-xs font-semibold text-slate-600 mb-1 flex items-center gap-1.5">
              <User className="w-3.5 h-3.5 text-urbanTeal" />
              <span>{strings.fullNameLabel}</span>
            </label>
            <input
              type="text"
              value={name}
              onChange={(e) => setName(e.target.value)}
              className="w-full h-10 px-3 rounded-xl bg-urbanSurface border border-urbanBorder text-xs text-urbanNavy focus:outline-none focus:border-urbanTeal"
            />
          </div>

          <div>
            <label className="text-xs font-semibold text-slate-600 mb-1 flex items-center gap-1.5">
              <Phone className="w-3.5 h-3.5 text-urbanTeal" />
              <span>{strings.phoneLabel}</span>
            </label>
            <input
              type="text"
              value={phone}
              onChange={(e) => setPhone(e.target.value)}
              className="w-full h-10 px-3 rounded-xl bg-urbanSurface border border-urbanBorder text-xs text-urbanNavy focus:outline-none focus:border-urbanTeal"
            />
          </div>

          <div>
            <label className="text-xs font-semibold text-slate-600 mb-1 flex items-center gap-1.5">
              <Mail className="w-3.5 h-3.5 text-urbanTeal" />
              <span>{strings.emailLabel}</span>
            </label>
            <input
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              className="w-full h-10 px-3 rounded-xl bg-urbanSurface border border-urbanBorder text-xs text-urbanNavy focus:outline-none focus:border-urbanTeal"
            />
          </div>

          <div>
            <label className="text-xs font-semibold text-slate-600 mb-1 flex items-center gap-1.5">
              <MapPin className="w-3.5 h-3.5 text-urbanTeal" />
              <span>{strings.wardLabel}</span>
            </label>
            <input
              type="text"
              value={ward}
              onChange={(e) => setWard(e.target.value)}
              className="w-full h-10 px-3 rounded-xl bg-urbanSurface border border-urbanBorder text-xs text-urbanNavy focus:outline-none focus:border-urbanTeal"
            />
          </div>
        </div>

        {/* Application Language Preferences */}
        <div className="p-4 rounded-2xl bg-white border border-urbanBorder shadow-sm space-y-3">
          <div className="flex items-center justify-between">
            <h3 className="text-xs font-bold uppercase tracking-wider text-slate-400">
              {strings.appLanguageSection}
            </h3>
            <span className="text-[10px] font-bold text-urbanTeal uppercase">Active: {language}</span>
          </div>

          <div className="grid grid-cols-2 gap-2">
            {languages.map((l) => {
              const active = language === l.code;
              return (
                <button
                  type="button"
                  key={l.code}
                  onClick={() => setLanguage(l.code as LanguageCode)}
                  className={`p-2.5 rounded-xl border flex items-center justify-between transition-all ${
                    active
                      ? 'bg-urbanTealLight/40 border-urbanNavy shadow-sm'
                      : 'bg-urbanSurface border-urbanBorder hover:border-slate-300'
                  }`}
                >
                  <div className="flex items-center gap-2">
                    <span className="w-6 h-6 rounded-lg bg-white border border-urbanBorder flex items-center justify-center text-xs font-bold font-serif text-urbanNavy">
                      {l.glyph}
                    </span>
                    <span className={`text-xs ${active ? 'font-bold text-urbanNavy' : 'text-slate-700'}`}>
                      {l.title}
                    </span>
                  </div>
                  {active && <Check className="w-3.5 h-3.5 text-urbanNavy stroke-[3]" />}
                </button>
              );
            })}
          </div>
        </div>

        {/* 4. OPTION 2: MY CIVIC SURVEY & DEFECT HISTORY (CLEAN & IMPACT-FOCUSED) */}
        <div className="p-4 rounded-2xl bg-white border border-urbanBorder shadow-sm space-y-3">
          <div className="flex items-center justify-between">
            <div>
              <h3 className="text-xs font-bold uppercase tracking-wider text-slate-700 flex items-center gap-1.5">
                <span>My Civic Survey & Defect History</span>
                <span className="w-1.5 h-1.5 rounded-full bg-emerald-500 animate-pulse" />
              </h3>
              <p className="text-[10px] text-slate-400 mt-0.5">
                Impact-focused citizen survey feed synchronized with 3D Twin
              </p>
            </div>
            <button
              type="button"
              onClick={() => navigate('/explore')}
              className="text-[10px] font-bold text-urbanTeal hover:underline"
            >
              Open Camera ➔
            </button>
          </div>

          {(() => {
            const stored = typeof window !== 'undefined' ? localStorage.getItem('urbansetu_survey_issues') : null;
            const issues = stored ? JSON.parse(stored) : [];

            if (issues.length === 0) {
              return (
                <div className="p-4 rounded-xl bg-urbanSurface border border-dashed border-slate-300 text-center space-y-2">
                  <p className="text-xs text-slate-500">No citizen survey tickets logged yet.</p>
                  <button
                    type="button"
                    onClick={() => navigate('/explore')}
                    className="px-3 py-1.5 rounded-full bg-urbanTeal hover:bg-teal-600 text-white text-[11px] font-bold shadow-sm"
                  >
                    Open Survey Window
                  </button>
                </div>
              );
            }

            return (
              <div className="space-y-3 pt-1">
                {issues.map((item: any) => (
                  <div
                    key={item.id}
                    onClick={() => navigate('/track')}
                    className="p-3 rounded-xl bg-urbanSurface border border-urbanBorder hover:border-urbanTeal/50 transition-all cursor-pointer space-y-2.5 shadow-xs"
                  >
                    {/* Top Row: Photo Thumbnail + Title & Status */}
                    <div className="flex items-center gap-2.5">
                      <img
                        src={item.imageSrc}
                        alt={item.title}
                        className="w-12 h-12 rounded-lg object-cover border border-slate-200 shrink-0 bg-black"
                      />
                      <div className="min-w-0 flex-1">
                        <div className="flex items-center justify-between gap-1">
                          <h4 className="text-xs font-bold text-urbanNavy truncate">{item.title}</h4>
                          <span className="text-[8.5px] font-bold px-1.5 py-0.2 rounded bg-emerald-100 text-emerald-800 border border-emerald-300 shrink-0">
                            Citizen-Verified
                          </span>
                        </div>
                        <span className="text-[9.5px] font-mono text-slate-400">{item.id} • {item.timestamp}</span>
                      </div>
                    </div>

                    {/* Exact Option 2 Clean Lines */}
                    <div className="space-y-1.5 text-xs pt-1 border-t border-slate-200/60">
                      {/* Location Line */}
                      <div className="flex items-start gap-1.5 text-[11px]">
                        <span className="font-bold text-slate-600 shrink-0">Location:</span>
                        <span className="text-slate-800 font-medium truncate">{item.locationName}</span>
                      </div>

                      {/* Environmental Impact Line */}
                      <div className="flex items-start gap-1.5 text-[11px]">
                        <span className="font-bold text-amber-700 shrink-0">Environmental Impact:</span>
                        <span className="text-slate-700 leading-snug">
                          {item.environmentalImpact || 'Causes road cavity hazard and traffic swerving.'}
                        </span>
                      </div>
                    </div>

                    {/* Hierarchy Forwarding Status Pill */}
                    <div className="flex items-center justify-between text-[10px] text-urbanTeal font-bold pt-1">
                      <span>Status: {item.statusLabel || 'Forwarded to Ward Officer'}</span>
                      <span className="text-slate-400 font-normal">Track Live ➔</span>
                    </div>
                  </div>
                ))}
              </div>
            );
          })()}
        </div>
      </form>
    </div>
  );
};
