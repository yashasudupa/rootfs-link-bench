import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  ChevronLeft,
  Search,
  Sparkles,
  ExternalLink,
  FileCheck,
  FileText,
  CheckCircle2,
  ChevronDown,
  ChevronUp,
  ArrowRight,
  ShieldCheck
} from 'lucide-react';
import { useLanguage } from '../context/LanguageContext';
import { SchemeItem } from '../types';

const SCHEMES_CATALOG: SchemeItem[] = [
  {
    id: 'gruha_jyothi',
    title: 'Gruha Jyothi Scheme (ಗೃಹ ಜ್ಯೋತಿ)',
    subtitle: 'Up to 200 units of free residential electricity monthly for all domestic consumers in Karnataka.',
    tagCategory: 'ELECTRICITY',
    sourceLabel: 'GOVT OF KARNATAKA • SEVA SINDHU',
    benefitLabel: 'FREE POWER BENEFIT',
    benefitValue: '200 Units / Month',
    requiredDocs: ['Aadhaar Card', 'Electricity Consumer ID (BESCOM/HESCOM)'],
    eligibilitySummary: 'Available to all residential households in Karnataka whose average consumption is within 200 units per month.',
    howToApply: 'Apply online on Seva Sindhu portal (sevasindhuservices.karnataka.gov.in) or visit Karnataka One / Grama One centers with your BESCOM Consumer ID.',
    accentColor: '#D97706',
  },
  {
    id: 'gruha_lakshmi',
    title: 'Gruha Lakshmi Scheme (ಗೃಹ ಲಕ್ಷ್ಮಿ)',
    subtitle: 'Direct monthly financial support of ₹2,000 deposited into bank accounts of female heads of households.',
    tagCategory: 'WOMEN & FAMILY',
    sourceLabel: 'WOMEN & CHILD DEPT • KARNATAKA',
    benefitLabel: 'DIRECT BENEFIT TRANSFER',
    benefitValue: '₹2,000 / Month',
    requiredDocs: ['Aadhaar Card', 'Ration Card (BPL/AAY)', 'Bank Passbook'],
    eligibilitySummary: 'Women designated as family head on APL/BPL/Antyodaya ration cards whose family members do not pay income tax.',
    howToApply: 'Register at nearest Bangalore One, Grama One, or Bapu Seva Kendra with Aadhaar and Ration Card.',
    accentColor: '#DB2777',
  },
  {
    id: 'shakti_scheme',
    title: 'Shakti Scheme (ಶಕ್ತಿ ಯೋಜನೆ)',
    subtitle: '100% free bus travel for all women, students, and transgender persons in state transport buses across Karnataka.',
    tagCategory: 'WOMEN & TRANSPORT',
    sourceLabel: 'KSRTC / BMTC / NWKRTC / KKRTC',
    benefitLabel: 'BUS TRAVEL SUBSIDY',
    benefitValue: '100% Free Travel',
    requiredDocs: ['Karnataka Domicile Proof (Aadhaar, Voter ID, Driving License)'],
    eligibilitySummary: 'All female residents and domicile women in Karnataka travelling within state borders.',
    howToApply: 'Show any valid Karnataka address photo ID proof to the bus conductor to receive zero-fare ticket.',
    accentColor: '#7C3AED',
  },
  {
    id: 'yuva_nidhi',
    title: 'Yuva Nidhi Scheme (ಯುವ ನಿಧಿ)',
    subtitle: 'Monthly financial support for educated unemployed youth: ₹3,000 for graduates and ₹1,500 for diploma holders.',
    tagCategory: 'YOUTH & EDUCATION',
    sourceLabel: 'KARNATAKA SKILL DEV CORP',
    benefitLabel: 'UNEMPLOYMENT STIPEND',
    benefitValue: 'Up to ₹3,000 / Month',
    requiredDocs: ['Degree/Diploma Certificate', 'Aadhaar Card', 'Income Certificate'],
    eligibilitySummary: 'Graduates and diploma holders passing out in recent batches who remain unemployed after 6 months of graduation.',
    howToApply: 'Enroll via Seva Sindhu or the Yuva Nidhi dedicated portal with marks card and Aadhaar authentication.',
    accentColor: '#2563EB',
  },
  {
    id: 'annabhagya',
    title: 'Annabhagya Scheme (ಅನ್ನಭಾಗ್ಯ)',
    subtitle: '10 kg of food grains per person per month to BPL and Antyodaya families (includes direct cash equivalent for additional 5kg).',
    tagCategory: 'FOOD & RATION',
    sourceLabel: 'FOOD & CIVIL SUPPLIES • KARNATAKA',
    benefitLabel: 'FOODGRAINS ENTITLEMENT',
    benefitValue: '10 kg Free / ₹170 Cash',
    requiredDocs: ['BPL / Antyodaya Ration Card', 'Aadhaar Linked Bank Account'],
    eligibilitySummary: 'All holders of BPL (Below Poverty Line) and AAY (Antyodaya Anna Yojana) cards in Karnataka.',
    howToApply: 'Automatic entitlement via local Fair Price (ration) shops using biometric Aadhaar authentication.',
    accentColor: '#059669',
  },
  {
    id: 'pm_svanidhi',
    title: 'PM-SVANidhi (Drivers & Street Vendors)',
    subtitle: 'Collateral-free working capital loan up to ₹50,000 with 7% interest subsidy for auto drivers, vendors, and micro-entrepreneurs.',
    tagCategory: 'DRIVERS & VENDORS',
    sourceLabel: 'MOHUA • BBMP APPROVED',
    benefitLabel: 'MICRO-CREDIT FACILITY',
    benefitValue: '₹10,000 to ₹50,000 Loan',
    requiredDocs: ['Vending Certificate / Auto Badge', 'Aadhaar Card', 'Bank Account Passbook'],
    eligibilitySummary: 'Urban street vendors, auto drivers, and daily micro-business owners operating in municipal limits.',
    howToApply: 'Apply via PM-SVANidhi portal, BBMP Ward Office, or Common Service Centers (CSC).',
    accentColor: '#D97706',
  },
  {
    id: 'ayushman_bharat',
    title: 'Ayushman Bharat Arogya Karnataka (ಆರೋಗ್ಯ ಕರ್ನಾಟಕ)',
    subtitle: 'Cashless hospital treatment up to ₹5 Lakh per year for BPL families and 30% financial assistance for APL families.',
    tagCategory: 'HEALTHCARE',
    sourceLabel: 'NATIONAL HEALTH AUTHORITY • SAST',
    benefitLabel: 'HOSPITAL COVER',
    benefitValue: '₹5,00,000 Coverage / Year',
    requiredDocs: ['Aadhaar Card', 'Ration Card (BPL/APL)'],
    eligibilitySummary: 'BPL card holders get 100% free care in empanelled network hospitals; APL card holders get subsidized care.',
    howToApply: 'Visit any govt hospital or Arogya Mitra desk at empanelled private hospitals with your Ration Card.',
    accentColor: '#10B981',
  },
  {
    id: 'pm_kisan',
    title: 'PM-KISAN Samman Nidhi (ರೈತ ಸಮ್ಮಾನ್)',
    subtitle: 'Annual income support of ₹6,000 transferred in three equal 4-monthly installments to farmer families.',
    tagCategory: 'AGRICULTURE & FARMERS',
    sourceLabel: 'MINISTRY OF AGRICULTURE • GOVT OF INDIA',
    benefitLabel: 'INCOME SUPPORT',
    benefitValue: '₹6,000 / Year',
    requiredDocs: ['Aadhaar Card', 'Land Pahani/RTC Record', 'Bank Passbook'],
    eligibilitySummary: 'Small and marginal landholder farmer families owning cultivable land up to 2 hectares.',
    howToApply: 'Apply via pmkisan.gov.in or visit local Gram Panchayat / Raitha Samparka Kendra.',
    accentColor: '#059669',
  },
  {
    id: 'pmay_urban',
    title: 'PMAY Urban - Affordable Housing (ಪ್ರಧಾನಮಂತ್ರಿ ಆವಾಸ್)',
    subtitle: 'Interest subsidy up to ₹2.67 Lakh on home loans or ₹1.5 Lakh central construction grant for urban homeless.',
    tagCategory: 'URBAN HOUSING',
    sourceLabel: 'MOHUA • KARNATAKA HOUSING BOARD',
    benefitLabel: 'INTEREST SUBSIDY',
    benefitValue: 'Up to ₹2.67 Lakh Grant',
    requiredDocs: ['Aadhaar Card', 'Income Certificate', 'Affidavit of No Pucca House'],
    eligibilitySummary: 'Beneficiary family must not own a pucca house anywhere in India. Household income within EWS/LIG limits.',
    howToApply: 'Apply via pmaymis.gov.in or Karnataka Slum Development Board / BBMP Housing division.',
    accentColor: '#2563EB',
  },
  {
    id: 'pmmvy_matru',
    title: 'Pradhan Mantri Matru Vandana Yojana (ಮಾತೃ ವಂದನಾ)',
    subtitle: 'Direct financial incentive of ₹5,000 for first living child to pregnant women and lactating mothers.',
    tagCategory: 'WOMEN & FAMILY',
    sourceLabel: 'WOMEN & CHILD DEPT • GOVT OF INDIA',
    benefitLabel: 'MATERNITY INCENTIVE',
    benefitValue: '₹5,000 Direct Cash',
    requiredDocs: ['Mother & Father Aadhaar', 'MCP Mother & Child Card', 'Bank Passbook'],
    eligibilitySummary: 'Pregnant women and lactating mothers for first living child attending Anganwadi antenatal checkups.',
    howToApply: 'Enroll at nearest BBMP Anganwadi Centre or Primary Health Centre (PHC).',
    accentColor: '#DB2777',
  },
  {
    id: 'bbmp_driver_welfare',
    title: 'BBMP Auto & Taxi Driver Welfare Fund',
    subtitle: 'Direct accidental health insurance up to ₹5 Lakh and children education scholarship for registered Bengaluru drivers.',
    tagCategory: 'DRIVERS & VENDORS',
    sourceLabel: 'BBMP • TRANSPORT DEPT KARNATAKA',
    benefitLabel: 'DRIVER INSURANCE & SCHOLARSHIP',
    benefitValue: '₹5 Lakh Cover + ₹10k Study Aid',
    requiredDocs: ['Driving License / Badge', 'Vehicle RC', 'Aadhaar Card'],
    eligibilitySummary: 'Registered commercial auto-rickshaw, cab, and delivery gig drivers resident in BBMP limits.',
    howToApply: 'Apply through Bengaluru One centers or online on BBMP Citizen Portal.',
    accentColor: '#D97706',
  },
  {
    id: 'cmkkky_skills',
    title: 'Chief Minister Kaushalya Karnataka (CMKKKY)',
    subtitle: 'Free certified vocational skill development training with 100% placement assistance and ₹1,000 stipend.',
    tagCategory: 'YOUTH & EDUCATION',
    sourceLabel: 'KARNATAKA SKILL DEVELOPMENT MISSION',
    benefitLabel: 'FREE SKILL CERTIFICATION',
    benefitValue: '100% Free + Job Placement',
    requiredDocs: ['10th/12th Marks Card', 'Aadhaar Card', 'Domicile Certificate'],
    eligibilitySummary: 'Karnataka youth aged 18-35 seeking technical or corporate job placement.',
    howToApply: 'Register at kaushalkar.com or visit Government ITI / Polytechnic institutions.',
    accentColor: '#7C3AED',
  },
];

import { schemesApi } from '../api/schemesApi';

export const WelfarePage: React.FC = () => {
  const navigate = useNavigate();
  const { strings } = useLanguage();

  const [schemes, setSchemes] = useState<SchemeItem[]>(SCHEMES_CATALOG);
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedFilter, setSelectedFilter] = useState('ALL');
  const [expandedId, setExpandedId] = useState<string | null>(null);

  React.useEffect(() => {
    schemesApi.getSchemes().then((liveSchemes) => {
      if (liveSchemes && Array.isArray(liveSchemes) && liveSchemes.length > 0) {
        const mappedLive: SchemeItem[] = liveSchemes.map((s: any) => ({
          id: s.key,
          title: s.name,
          subtitle: s.benefit,
          tagCategory: s.category.toUpperCase().includes('HEALTH') ? 'HEALTHCARE' :
                       s.category.toUpperCase().includes('FOOD') ? 'FOOD & RATION' :
                       s.category.toUpperCase().includes('HOUSING') ? 'URBAN HOUSING' : 'AGRICULTURE & FARMERS',
          sourceLabel: s.authority || s.verified_source,
          benefitLabel: 'DIRECT BENEFIT',
          benefitValue: s.benefit.split('directly')[0].split('up to')[0].trim() || 'Verified Benefit',
          requiredDocs: s.documents ? (typeof s.documents === 'string' ? s.documents.split(' ') : s.documents) : ['Aadhaar Card', 'Ration Card'],
          eligibilitySummary: Array.isArray(s.eligibility) ? s.eligibility.join('. ') : s.eligibility,
          howToApply: `Apply at official portal: ${s.apply_at} or visit ${s.local_office}`,
          accentColor: '#0D9488',
        }));
        setSchemes((prev) => {
          const existingIds = new Set(prev.map(p => p.id));
          const newOnes = mappedLive.filter(m => !existingIds.has(m.id));
          return [...prev, ...newOnes];
        });
      }
    }).catch(() => {});
  }, []);

  const filters = [
    { id: 'ALL', label: `All Schemes (${schemes.length})` },
    { id: 'WOMEN & FAMILY', label: 'WOMEN & FAMILY' },
    { id: 'DRIVERS & VENDORS', label: 'DRIVERS & VENDORS' },
    { id: 'ELECTRICITY', label: 'ELECTRICITY' },
    { id: 'YOUTH & EDUCATION', label: 'YOUTH & EDUCATION' },
    { id: 'FOOD & RATION', label: 'FOOD & RATION' },
    { id: 'HEALTHCARE', label: 'HEALTHCARE' },
  ];

  const filteredSchemes = schemes.filter((scheme) => {
    const matchesCategory =
      selectedFilter === 'ALL' ||
      scheme.tagCategory.toUpperCase().includes(selectedFilter) ||
      (selectedFilter === 'WOMEN & FAMILY' && scheme.tagCategory.includes('WOMEN'));

    const matchesSearch =
      scheme.title.toLowerCase().includes(searchQuery.toLowerCase()) ||
      scheme.subtitle.toLowerCase().includes(searchQuery.toLowerCase()) ||
      scheme.tagCategory.toLowerCase().includes(searchQuery.toLowerCase());

    return matchesCategory && matchesSearch;
  });

  const handleCheckEligibility = (scheme: SchemeItem) => {
    navigate('/chat', {
      state: {
        initialPrompt: `Can you check my eligibility for the ${scheme.title}? What documents do I need and how can I apply in Bengaluru Ward 112?`,
      },
    });
  };

  const handleAskAIGeneral = () => {
    navigate('/chat', {
      state: {
        initialPrompt: `I want to find out what government welfare schemes and Karnataka Guarantee benefits I qualify for. Can you guide me?`,
      },
    });
  };

  return (
    <div className="min-h-full bg-urbanSurface flex flex-col pb-36 w-full max-w-full select-none overflow-x-hidden box-border">
      {/* Top Header matching Screenshot 1 */}
      <header className="bg-white border-b border-urbanBorder px-3.5 py-2.5 flex items-center justify-between sticky top-0 z-30 shadow-xs gap-2 w-full min-w-0 box-border">
        <div className="flex items-center gap-2.5 min-w-0 flex-1">
          <button
            onClick={() => navigate('/')}
            className="w-8 h-8 rounded-full bg-white border border-urbanBorder shadow-xs flex items-center justify-center text-urbanNavy hover:bg-slate-50 transition-colors shrink-0"
          >
            <ChevronLeft className="w-4 h-4" />
          </button>
          <div className="min-w-0 flex-1">
            <h1 className="text-[14px] font-serif font-bold text-urbanNavy leading-tight truncate">
              Verified Welfare Schemes
            </h1>
            <p className="text-[9.5px] font-bold text-emerald-600 tracking-wide truncate">
              {schemes.length} Verified Schemes Active
            </p>
          </div>
        </div>

        {/* Top Right "Ask AI" pill button matching Screenshot 1 */}
        <button
          onClick={handleAskAIGeneral}
          className="px-2.5 py-1 rounded-full bg-[#0B1220] hover:bg-slate-900 text-white text-[11px] font-semibold flex items-center gap-1 shadow-sm transition-all active:scale-95 shrink-0"
        >
          <Sparkles className="w-3 h-3 text-teal-300" />
          <span>Ask AI</span>
        </button>
      </header>

      {/* Search Input matching Screenshot 1 */}
      <div className="p-3 bg-white border-b border-urbanBorder space-y-2.5 w-full box-border">
        <div className="relative w-full">
          <Search className="w-4 h-4 text-slate-400 absolute left-3.5 top-1/2 -translate-y-1/2" />
          <input
            type="text"
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            placeholder="Search schemes (e.g. electricity, driver, women)..."
            className="w-full h-9 pl-9 pr-3 rounded-full bg-urbanSurface border border-urbanBorder text-[11px] text-urbanNavy placeholder:text-slate-400 focus:outline-none focus:border-urbanTeal transition-colors"
          />
        </div>

        {/* Filter Chips matching Screenshot 1 */}
        <div className="flex items-center gap-1.5 overflow-x-auto pb-1 scrollbar-none select-none w-full">
          {filters.map((f) => (
            <button
              key={f.id}
              onClick={() => setSelectedFilter(f.id)}
              className={`px-3 py-1 rounded-full text-[10px] font-bold uppercase tracking-wider whitespace-nowrap transition-all ${
                selectedFilter === f.id
                  ? 'bg-[#0B1220] text-white shadow-xs'
                  : 'bg-white text-slate-600 hover:text-urbanNavy border border-slate-200'
              }`}
            >
              {f.label}
            </button>
          ))}
        </div>
      </div>

      {/* Content Area */}
      <div className="p-3 space-y-3 flex-1 w-full box-border min-w-0">
        {/* Dark Navy Hero Card matching Screenshot 1 */}
        <div className="rounded-2xl bg-[#08101E] border border-slate-800 p-3.5 text-white shadow-md space-y-2.5 w-full box-border min-w-0">
          <div className="flex items-start gap-2.5">
            <div className="w-8 h-8 rounded-full bg-emerald-500/20 border border-emerald-400/40 flex items-center justify-center text-emerald-400 shrink-0">
              <Sparkles className="w-4 h-4" />
            </div>
            <div className="min-w-0 flex-1">
              <h2 className="text-sm font-bold text-white leading-tight">
                Ask AI Scheme Advisor
              </h2>
              <p className="text-[10px] font-medium text-[#2DD4BF] mt-0.5">
                Instant eligibility check in your language
              </p>
            </div>
          </div>

          <p className="text-[11px] text-slate-300 leading-relaxed">
            Not sure what government benefits you qualify for? Tap any scheme below to check eligibility or chat live with UrbanSetu AI.
          </p>

          <button
            onClick={handleAskAIGeneral}
            className="w-full h-9 rounded-full bg-white hover:bg-slate-100 text-[#08101E] text-xs font-bold flex items-center justify-center gap-2 shadow-sm transition-all active:scale-[0.98]"
          >
            <span>Find My Eligible Schemes</span>
            <ArrowRight className="w-3.5 h-3.5" />
          </button>
        </div>

        {/* Schemes List matching Screenshot 1 */}
        {filteredSchemes.map((scheme) => {
          const isExpanded = expandedId === scheme.id;

          return (
            <div
              key={scheme.id}
              className="bg-white rounded-2xl border border-urbanBorder shadow-xs p-3.5 transition-all space-y-2.5 w-full box-border min-w-0"
            >
              {/* Header Chips Row matching Screenshot 1 */}
              <div className="flex items-center justify-between gap-1.5 min-w-0">
                <span className="shrink-0 px-2 py-0.5 rounded text-[9px] font-bold uppercase tracking-wider bg-amber-50 text-amber-800 border border-amber-200">
                  {scheme.tagCategory}
                </span>

                <span className="min-w-0 truncate text-[8.5px] font-bold text-emerald-700 uppercase tracking-tight flex items-center gap-1">
                  <ShieldCheck className="w-3 h-3 text-emerald-600 shrink-0" />
                  <span className="truncate">{scheme.sourceLabel}</span>
                </span>
              </div>

              {/* Title & Subtitle */}
              <div className="min-w-0">
                <h3 className="text-[13px] font-bold text-urbanNavy leading-snug break-words">
                  {scheme.title}
                </h3>
                <p className="text-[11px] text-urbanTextSecondary mt-0.5 leading-relaxed break-words">
                  {scheme.subtitle}
                </p>
              </div>

              {/* Benefit Highlight Strip matching Screenshot 1 */}
              <div className="bg-slate-50 border border-slate-200/80 rounded-xl px-3 py-2 flex items-center justify-between gap-2 min-w-0">
                <span className="text-[9px] font-bold uppercase tracking-wider text-slate-400 shrink-0">
                  {scheme.benefitLabel}
                </span>
                <span className="text-[11.5px] font-extrabold text-amber-700 text-right truncate">
                  {scheme.benefitValue}
                </span>
              </div>

              {/* Documents Required matching Screenshot 1 */}
              <div className="space-y-1 min-w-0">
                <div className="text-[8.5px] font-bold text-slate-400 uppercase tracking-wider">
                  DOCUMENTS REQUIRED:
                </div>
                <div className="flex flex-wrap gap-1 min-w-0">
                  {scheme.requiredDocs.map((doc, idx) => (
                    <span
                      key={idx}
                      className="max-w-full px-2 py-0.5 rounded-lg bg-urbanSurface border border-urbanBorder text-[9.5px] text-slate-700 font-medium flex items-center gap-1 break-words"
                    >
                      <span className="shrink-0">📄</span>
                      <span className="truncate">{doc}</span>
                    </span>
                  ))}
                </div>
              </div>

              {/* Dual Action Buttons matching Screenshot 1 */}
              <div className="flex items-center gap-2 pt-0.5 min-w-0">
                {/* Left Button: Ask AI Eligibility */}
                <button
                  onClick={() => handleCheckEligibility(scheme)}
                  className="flex-1 min-w-0 h-9 rounded-full bg-[#0B1220] hover:bg-slate-900 text-white text-[11px] font-semibold flex items-center justify-center gap-1 shadow-xs transition-colors px-2"
                >
                  <Sparkles className="w-3.5 h-3.5 text-teal-300 shrink-0" />
                  <span className="truncate">Ask AI Eligibility</span>
                </button>

                {/* Right Button: Apply Steps */}
                <button
                  onClick={() => setExpandedId(isExpanded ? null : scheme.id)}
                  className="flex-1 min-w-0 h-9 rounded-full bg-white hover:bg-slate-50 border border-slate-200 text-slate-800 text-[11px] font-semibold flex items-center justify-center gap-1 shadow-2xs transition-colors px-2"
                >
                  <span className="truncate">Apply Steps</span>
                  <ArrowRight className="w-3.5 h-3.5 text-slate-600 shrink-0" />
                </button>
              </div>

              {/* Step-by-Step Application Accordion */}
              {isExpanded && (
                <div className="pt-2 border-t border-slate-100 space-y-2.5 text-xs animate-fade-in bg-slate-50/60 p-3 rounded-xl mt-2">
                  <div>
                    <div className="font-bold text-urbanNavy mb-0.5 flex items-center gap-1.5">
                      <CheckCircle2 className="w-3.5 h-3.5 text-urbanTeal" />
                      <span>Eligibility Criteria</span>
                    </div>
                    <p className="text-slate-600 leading-relaxed pl-5 text-[11px]">
                      {scheme.eligibilitySummary}
                    </p>
                  </div>

                  <div>
                    <div className="font-bold text-urbanNavy mb-0.5 flex items-center gap-1.5">
                      <FileText className="w-3.5 h-3.5 text-urbanTeal" />
                      <span>Application Steps</span>
                    </div>
                    <p className="text-slate-600 leading-relaxed pl-5 text-[11px]">
                      {scheme.howToApply}
                    </p>
                  </div>
                </div>
              )}
            </div>
          );
        })}
      </div>
    </div>
  );
};

