import React, { useState } from 'react';
import { Languages, Check, ArrowRight } from 'lucide-react';
import { useLanguage } from '../context/LanguageContext';
import { LanguageCode } from '../types';

interface LanguageOption {
  code: LanguageCode;
  glyph: string;
  title: string;
  nativeGreeting: string;
  tag: string;
}

const LANGUAGES: LanguageOption[] = [
  {
    code: 'en',
    glyph: 'Aa',
    title: 'English',
    nativeGreeting: "Welcome to Bengaluru's smart civic command centre.",
    tag: 'DEFAULT',
  },
  {
    code: 'kn',
    glyph: 'ಕ',
    title: 'ಕನ್ನಡ (Kannada)',
    nativeGreeting: 'ಸ್ವಾಗತ! ಬೆಂಗಳೂರಿನ ಸ್ಮಾರ್ಟ್ ನಾಗರಿಕ ಕಮಾಂಡ್ ಸೆಂಟರ್.',
    tag: 'REGIONAL',
  },
  {
    code: 'hi',
    glyph: 'अ',
    title: 'हिन्दी (Hindi)',
    nativeGreeting: 'नमस्ते! बेंगलुरु के स्मार्ट नागरिक कमांड सेंटर में आपका स्वागत है।',
    tag: 'NATIONAL',
  },
  {
    code: 'ta',
    glyph: 'த',
    title: 'தமிழ் (Tamil)',
    nativeGreeting: 'வணக்கம்! பெங்களூரின் ஸ்மார்ட் குடிமை கட்டளை மையம்.',
    tag: 'REGIONAL',
  },
  {
    code: 'te',
    glyph: 'తె',
    title: 'తెలుగు (Telugu)',
    nativeGreeting: 'స్వాగతం! బెంగళూరు స్మార్ట్ పౌర కమాండ్ సెంటర్.',
    tag: 'REGIONAL',
  },
  {
    code: 'ml',
    glyph: 'മ',
    title: 'മലയാളം (Malayalam)',
    nativeGreeting: 'സ്വാഗതം! ബെംഗളൂരുവിന്റെ സ്മാർട്ട് സിവിക് കമാൻഡ് സെന്റർ.',
    tag: 'REGIONAL',
  },
];

interface LanguagePageProps {
  onContinue?: (code: LanguageCode) => void;
}

export const LanguagePage: React.FC<LanguagePageProps> = ({ onContinue }) => {
  const { language, setLanguage, strings } = useLanguage();
  const [selected, setSelected] = useState<LanguageCode>(language);

  const currentOption = LANGUAGES.find((l) => l.code === selected) || LANGUAGES[0];

  const handleSelectLanguage = (code: LanguageCode) => {
    setSelected(code);
    setLanguage(code);
  };

  const handleProceed = () => {
    localStorage.setItem('urbansetu_onboarded', 'true');
    setLanguage(selected);
    if (onContinue) {
      onContinue(selected);
    }
  };

  return (
    <div className="relative w-full h-full flex flex-col overflow-hidden bg-urbanSurface select-none">
      {/* Scrollable Language Selection Body */}
      <div className="flex-1 overflow-y-auto p-4 pb-28 space-y-3">
        {/* Header: Logo + Badge matching LanguageSelectionScreen.kt */}
        <div className="flex items-center justify-between pt-1">
          <div className="flex items-center gap-3">
            <div className="w-11 h-11 rounded-xl bg-white border border-urbanBorder shadow-sm flex items-center justify-center p-1">
              <img src="/urbansetu_logo.png" alt="UrbanSetu Logo" className="w-full h-full object-contain" />
            </div>
            <div>
              <h2 className="text-xl font-serif font-bold text-urbanNavy leading-tight">UrbanSetu</h2>
              <span className="text-[9px] font-bold text-urbanTeal tracking-wider uppercase">CITIZEN PORTAL</span>
            </div>
          </div>
          <div className="w-10 h-10 rounded-xl bg-urbanTealLight flex items-center justify-center text-urbanTealDark shadow-sm">
            <Languages className="w-5 h-5" />
          </div>
        </div>

        {/* Heading */}
        <div className="pt-2">
          <h1 className="text-2xl font-serif font-bold text-urbanNavy">Choose your language</h1>
          <p className="text-xs text-urbanTextSecondary mt-0.5">ಭಾಷೆಯನ್ನು ಆಯ್ಕೆಮಾಡಿ / अपनी भाषा चुनें</p>
        </div>

        {/* Dynamic Native Greeting Preview Banner */}
        <div className="p-3.5 rounded-2xl bg-white border border-urbanBorder shadow-sm transition-all duration-300">
          <div className="flex items-center gap-2 text-[9.5px] font-bold uppercase tracking-wider text-urbanTealDark">
            <span className="w-2 h-2 rounded-full bg-urbanTeal animate-pulse" />
            <span>{currentOption.title.toUpperCase()} PREVIEW</span>
          </div>
          <p className="mt-1.5 text-xs font-semibold text-urbanNavy leading-relaxed animate-fade-in">
            {currentOption.nativeGreeting}
          </p>
        </div>

        {/* 6 Language Cards */}
        <div className="space-y-2">
          {LANGUAGES.map((item) => {
            const isSelected = selected === item.code;

            return (
              <div
                key={item.code}
                onClick={() => handleSelectLanguage(item.code)}
                className={`p-3 rounded-2xl border transition-all cursor-pointer flex items-center justify-between ${
                  isSelected
                    ? 'bg-urbanTealLight/40 border-urbanNavy shadow-md scale-[1.01]'
                    : 'bg-white border-urbanBorder hover:border-slate-300'
                }`}
              >
                <div className="flex items-center gap-3">
                  <div
                    className={`w-10 h-10 rounded-xl flex items-center justify-center font-serif text-base font-bold transition-colors shadow-sm ${
                      isSelected ? 'bg-urbanNavy text-white' : 'bg-urbanSurface text-urbanNavy'
                    }`}
                  >
                    {item.glyph}
                  </div>
                  <div>
                    <div className={`text-sm font-bold ${isSelected ? 'text-urbanNavy' : 'text-urbanTextPrimary'}`}>
                      {item.title}
                    </div>
                    <div
                      className={`text-[9px] font-bold tracking-wider uppercase ${
                        isSelected ? 'text-urbanTealDark font-extrabold' : 'text-urbanTextMuted'
                      }`}
                    >
                      {isSelected ? 'SELECTED' : item.tag}
                    </div>
                  </div>
                </div>

                <div
                  className={`w-6 h-6 rounded-full flex items-center justify-center border transition-all ${
                    isSelected
                      ? 'bg-urbanNavy border-urbanNavy text-white shadow-sm'
                      : 'border-urbanBorder bg-urbanSurface'
                  }`}
                >
                  {isSelected && <Check className="w-3.5 h-3.5 stroke-[3]" />}
                </div>
              </div>
            );
          })}
        </div>
      </div>

      {/* Permanently Pinned Bottom Continue Button Dock */}
      <div className="absolute bottom-0 left-0 right-0 p-4 bg-gradient-to-t from-urbanSurface via-urbanSurface/95 to-transparent z-20">
        <button
          onClick={handleProceed}
          className="w-full h-12 py-3 rounded-full bg-urbanNavy hover:bg-urbanNavySurface text-white text-sm font-bold flex items-center justify-center gap-2 shadow-xl shadow-urbanNavy/25 transition-all active:scale-[0.98]"
        >
          <span>{strings.continueBtn || 'Continue'}</span>
          <ArrowRight className="w-4 h-4 text-white" />
        </button>
      </div>
    </div>
  );
};

export default LanguagePage;
