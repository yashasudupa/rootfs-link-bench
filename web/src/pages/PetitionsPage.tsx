import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { ChevronLeft, FileSignature, Share2, Save, Send, CheckCircle2 } from 'lucide-react';
import { useLanguage } from '../context/LanguageContext';

export const PetitionsPage: React.FC = () => {
  const navigate = useNavigate();
  const { strings } = useLanguage();

  const [title, setTitle] = useState('Clean Ward 152 – Overflowing Garbage Bins');
  const [ward, setWard] = useState('Ward 152, Jayanagar');
  const [summary, setSummary] = useState(
    'Request immediate BBMP municipal action to add 10 segregated bins and daily sanitation pickup on 4th Main.'
  );
  const [target, setTarget] = useState('BBMP Solid Waste Management Division');
  const [email, setEmail] = useState('citizen@example.com');
  const [savedSuccess, setSavedSuccess] = useState(false);

  const handleShare = () => {
    const textBody = `Petition: ${title}\nWard: ${ward}\nTarget Authority: ${target}\nSummary:\n${summary}`;
    if (navigator.share) {
      navigator.share({
        title: `UrbanSetu Petition: ${title}`,
        text: textBody,
        url: window.location.href,
      }).catch(() => {});
    } else {
      navigator.clipboard.writeText(textBody);
      alert('Petition content copied to clipboard! You can share via WhatsApp or Email.');
    }
  };

  const handleSaveDraft = () => {
    localStorage.setItem(
      'urbansetu_petition_draft',
      JSON.stringify({ title, ward, summary, target, email })
    );
    setSavedSuccess(true);
    setTimeout(() => setSavedSuccess(false), 3000);
  };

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
            <h1 className="text-base font-serif font-bold text-urbanNavy">Start a Petition</h1>
            <p className="text-[10px] font-bold text-urbanTeal uppercase tracking-wider">
              Statutory Citizen Initiative
            </p>
          </div>
        </div>
      </header>

      {/* Success Banner */}
      {savedSuccess && (
        <div className="m-4 p-3 rounded-2xl bg-emerald-50 border border-emerald-300 flex items-center gap-2 text-xs font-semibold text-emerald-800 animate-fade-in">
          <CheckCircle2 className="w-4 h-4 text-emerald-600" />
          <span>Draft petition saved successfully!</span>
        </div>
      )}

      {/* Petition Form */}
      <div className="p-4 space-y-4 flex-1">
        <div className="p-4 rounded-2xl bg-white border border-urbanBorder shadow-sm space-y-3.5">
          <div>
            <label className="text-xs font-bold text-urbanNavy block mb-1 uppercase tracking-wider">
              Petition Title
            </label>
            <input
              type="text"
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              className="w-full h-10 px-3 rounded-xl bg-urbanSurface border border-urbanBorder text-xs text-urbanNavy focus:outline-none focus:border-urbanTeal"
            />
          </div>

          <div>
            <label className="text-xs font-bold text-urbanNavy block mb-1 uppercase tracking-wider">
              Ward / Locality
            </label>
            <input
              type="text"
              value={ward}
              onChange={(e) => setWard(e.target.value)}
              className="w-full h-10 px-3 rounded-xl bg-urbanSurface border border-urbanBorder text-xs text-urbanNavy focus:outline-none focus:border-urbanTeal"
            />
          </div>

          <div>
            <label className="text-xs font-bold text-urbanNavy block mb-1 uppercase tracking-wider">
              Target Authority
            </label>
            <input
              type="text"
              value={target}
              onChange={(e) => setTarget(e.target.value)}
              className="w-full h-10 px-3 rounded-xl bg-urbanSurface border border-urbanBorder text-xs text-urbanNavy focus:outline-none focus:border-urbanTeal"
            />
          </div>

          <div>
            <label className="text-xs font-bold text-urbanNavy block mb-1 uppercase tracking-wider">
              Your Contact Email
            </label>
            <input
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              className="w-full h-10 px-3 rounded-xl bg-urbanSurface border border-urbanBorder text-xs text-urbanNavy focus:outline-none focus:border-urbanTeal"
            />
          </div>

          <div>
            <label className="text-xs font-bold text-urbanNavy block mb-1 uppercase tracking-wider">
              Summary & Civic Demand
            </label>
            <textarea
              value={summary}
              onChange={(e) => setSummary(e.target.value)}
              rows={4}
              className="w-full p-3 rounded-xl bg-urbanSurface border border-urbanBorder text-xs text-urbanNavy focus:outline-none focus:border-urbanTeal leading-relaxed"
            />
          </div>
        </div>

        {/* Action Buttons */}
        <div className="flex items-center gap-3 pt-2">
          <button
            type="button"
            onClick={handleShare}
            className="flex-1 h-12 rounded-full bg-urbanNavy hover:bg-urbanNavySurface text-white text-xs font-semibold flex items-center justify-center gap-2 shadow-sm transition-colors"
          >
            <Share2 className="w-4 h-4" />
            <span>Share Petition</span>
          </button>

          <button
            type="button"
            onClick={handleSaveDraft}
            className="flex-1 h-12 rounded-full bg-white hover:bg-slate-50 text-slate-700 border border-urbanBorder text-xs font-semibold flex items-center justify-center gap-2 transition-colors"
          >
            <Save className="w-4 h-4" />
            <span>Save Draft</span>
          </button>
        </div>
      </div>
    </div>
  );
};
