/**
 * Technical and Computer Vision Civic Taxonomy Localization
 * Supports Kannada (kn), Hindi (hi), Tamil (ta), Telugu (te), Malayalam (ml), and English (en).
 */

export interface TechnicalTermTranslation {
  [langCode: string]: string;
}

export const TECHNICAL_DICTIONARY: Record<string, TechnicalTermTranslation> = {
  // Detected Civic Assets & Hazards
  'advertisement banner': {
    kn: 'ಅನಧಿಕೃತ ಜಾಹೀರಾತು ಬ್ಯಾನರ್',
    hi: 'अनाधिकृत विज्ञापन बैनर',
    ta: 'அங்கீகரிக்கப்படாத விளம்பர பேனர்',
    te: 'అనధికారిక ప్రకటనల బ్యానర్',
    ml: 'അനധികൃത പരസ്യ ബാനർ',
    en: 'Corridor Advertisement Banner'
  },
  'banner': {
    kn: 'ಜಾಹೀರಾತು ಬ್ಯಾನರ್ / ಫಲಕ',
    hi: 'विज्ञापन बैनर / साइनबोर्ड',
    ta: 'விளம்பர பேனர்',
    te: 'ప్రకటనల బ్యానర్',
    ml: 'പരസ്യ ബോർഡ്',
    en: 'Perimeter Banner / Signage'
  },
  'signboard': {
    kn: 'ರಸ್ತೆ ಸೂಚನಾ ಫಲಕ',
    hi: 'सड़क सूचना पट्ट (साइनबोर्ड)',
    ta: 'சாலை அறிவிப்பு பலகை',
    te: 'రహదారి సమాచార బోర్డు',
    ml: 'സൈൻബോർഡ് / വഴികാട്ടി',
    en: 'Corridor Signboard Fixture'
  },
  'billboard': {
    kn: 'ವಾಣಿಜ್ಯ ಜಾಹೀರಾತು ಹೋರ್ಡಿಂಗ್',
    hi: 'व्यावसायिक होर्डिंग / बिलबोर्ड',
    ta: 'விளம்பர பலகை',
    te: 'వాణిజ్య బిల్బోర్డ్',
    ml: 'പരസ്യ ബിൽബോർഡ്',
    en: 'Commercial Billboard'
  },
  'auto rickshaw': {
    kn: 'ಆಟೋ ರಿಕ್ಷಾ (ಸಾರಿಗೆ ವಾಹನ)',
    hi: 'ऑटो रिक्शा (यातायात वाहन)',
    ta: 'ஆட்டோ ரிக்ஷா',
    te: 'ఆటో రిక్షా',
    ml: 'ഓട്ടോ റിക്ഷ',
    en: 'Transit Vehicle (Auto-Rickshaw)'
  },
  'car': {
    kn: 'ಕಾರು (ಸಾರಿಗೆ ವಾಹನ)',
    hi: 'कार (यातायात वाहन)',
    ta: 'கார்',
    te: 'కారు',
    ml: 'കാർ',
    en: 'Transit Vehicle (Car)'
  },
  'truck': {
    kn: 'ವಾಣಿಜ್ಯ ಸರಕು ಲಾರಿ / ಟ್ರಕ್',
    hi: 'भारी वाणिज्यिक वाहन (ट्रक)',
    ta: 'சரக்கு லாரி',
    te: 'భారీ సరుకు రవాణా లారీ',
    ml: 'ചരക്ക് ലോറി',
    en: 'Commercial Logistics Vehicle'
  },
  'bus': {
    kn: 'ಸಾರ್ವಜನಿಕ ಸಾರಿಗೆ ಬಸ್ಸು',
    hi: 'सार्वजनिक परिवहन बस',
    ta: 'பேருந்து',
    te: 'ప్రజా రవాణా బస్సు',
    ml: 'ബസ്',
    en: 'Public Transit Bus'
  },
  'motorcycle': {
    kn: 'ದ್ವಿಚಕ್ರ ವಾಹನ (ಬೈಕ್ / ಸ್ಕೂಟರ್)',
    hi: 'दोपहिया वाहन (मोटरसाइकिल)',
    ta: 'இருசக்கர வாகனம்',
    te: 'ద్విచక్ర వాహనం',
    ml: 'ഇരുചക്ര വാഹനം',
    en: 'Two-Wheeler Traffic Flow'
  },
  'bicycle': {
    kn: 'ಸೈಕಲ್ / ಸವಾರ',
    hi: 'साइकिल',
    ta: 'மிதிவண்டி (சைக்கிள்)',
    te: 'సైకిల్',
    ml: 'സൈക്കിൾ',
    en: 'Cyclist / Active Mobility'
  },
  'manhole cover': {
    kn: 'ಭೂಗತ ಒಳಚರಂಡಿ ಮ್ಯಾನ್‌ಹೋಲ್ ಮುಚ್ಚಳ',
    hi: 'भूमिगत सीवर मैनहोल ढक्कन',
    ta: 'பாதாள சாக்கடை மேன்ஹோல் மூடி',
    te: 'భూగర్భ డ్రైనేజీ మ్యాన్‌హోల్ మూత',
    ml: 'ഭൂഗർഭ അഴുക്കുചാൽ മാൻഹോൾ മൂടി',
    en: 'Underground Utility Inspection Cover'
  },
  'drain cover': {
    kn: 'ಮಳೆನೀರು ಚರಂಡಿ ಗ್ರಿಲ್ ಮುಚ್ಚಳ',
    hi: 'नाली की जाली / ढक्कन',
    ta: 'வடிகால் மூடி',
    te: 'మురుగు కాలువ మూత',
    ml: 'ഓവുചാൽ മൂടി',
    en: 'Stormwater Drain Cover Fixture'
  },
  'circular drain': {
    kn: 'ವೃತ್ತಾಕಾರದ ಪರಿವೀಕ್ಷಣಾ ಚೇಂಬರ್ ಮುಚ್ಚಳ',
    hi: 'गोल निरीक्षण चैंबर ढक्कन',
    ta: 'வட்ட வடிவ ஆய்வு அறை மூடி',
    te: 'గుండ్రని డ్రైనేజీ పరిశీలనా మూత',
    ml: 'വൃത്താകൃതിയിലുള്ള മാൻഹോൾ',
    en: 'Inspection Chamber Utility Cover'
  },
  'storm drain': {
    kn: 'ಮಳೆನೀರು ಹರಿವಿನ ಚರಂಡಿ',
    hi: 'वर्षा जल निकासी नाली',
    ta: 'மழைநீர் வடிகால்',
    te: 'వర్షపు నీటి కాలువ',
    ml: 'മഴവെള്ള ഓവുചാൽ',
    en: 'Stormwater Drainage Inlet'
  },
  'garbage': {
    kn: 'ರಸ್ತೆಬದಿಯ ಘನತ್ಯಾಜ್ಯ / ಕಸದ ರಾಶಿ',
    hi: 'सड़क किनारे ठोस कचरा / कूड़े का ढेर',
    ta: 'சாலையோர திடக்கழிவு / குப்பை',
    te: 'రోడ్డు పక్కన చెత్త కుప్ప',
    ml: 'റോഡരികിലെ ഖരമാലിന്യം',
    en: 'Roadside Solid Waste / Litter'
  },
  'litter': {
    kn: 'ರಸ್ತೆಯ ಕಸ / ತ್ಯಾಜ್ಯ',
    hi: 'सड़क पर बिखरा कचरा',
    ta: 'சிதறிய குப்பை',
    te: 'చెల్లాచెదురుగా ఉన్న చెత్త',
    ml: 'വഴിയരികിലെ മാലിന്യം',
    en: 'Carriageway Litter / Debris'
  },
  'pothole': {
    kn: 'ರಸ್ತೆ ಮೇಲ್ಮೈ ಗುಂಡಿ (Pothole Defect)',
    hi: 'सड़क की सतह का गड्ढा (पॉथोल)',
    ta: 'சாலை மேற்பரப்பு பள்ளம்',
    te: 'రోడ్డు ఉపరితల గుంత',
    ml: 'റോഡിലെ കുഴി',
    en: 'Road Surface Cavity (Pothole Defect)'
  },
  'road crack': {
    kn: 'ಡಾಂಬರು ಬಿರುಕು / ಬಿರುಕು ಬಿಟ್ಟ ರಸ್ತೆ',
    hi: 'डामर में दरार (सड़क फ्रैक्चर)',
    ta: 'தார் சாலை விரிசல்',
    te: 'తారు రోడ్డు పగులు',
    ml: 'റോഡിലെ വിള്ളൽ',
    en: 'Asphalt Longitudinal Fracture'
  },
  'fence': {
    kn: 'ಪರಿಧಿ ಬೇಲಿ / ತಂತಿ ಬೇಲಿ',
    hi: 'सुरक्षा बाड़ (तार की बाड़)',
    ta: 'வேலி',
    te: 'రక్షణ కంచె',
    ml: 'വേലി',
    en: 'Perimeter Corridor Fence'
  },
  'person': {
    kn: 'ಸರ್ವೇ ಅಧಿಕಾರಿ / ವ್ಯಕ್ತಿ',
    hi: 'सर्वेक्षण ऑपरेटर / नागरिक',
    ta: 'கள ஆய்வாளர் / நபர்',
    te: 'సర్వే అధికారి / వ్యక్తి',
    ml: 'സർവേ ഉദ്യോഗസ്ഥൻ / വ്യക്തി',
    en: 'Survey Operator / Person'
  },
  'pedestrian': {
    kn: 'ಪಾದಚಾರಿ / ನಾಗರಿಕ',
    hi: 'पैदल यात्री / नागरिक',
    ta: 'பாதசாரி / குடிமகன்',
    te: 'పాదచారి / పౌరుడు',
    ml: 'കാൽനടയാത്രക്കാരൻ',
    en: 'Pedestrian / Citizen'
  },

  // Severities
  'Critical': {
    kn: 'ಅತ್ಯಂತ ತುರ್ತು (Critical)',
    hi: 'अत्यंत गंभीर (Critical)',
    ta: 'மிகவும் அவசரம் (Critical)',
    te: 'అత్యంత తీవ్రమైనది (Critical)',
    ml: 'അടിയന്തിരം (Critical)',
    en: 'Critical'
  },
  'High': {
    kn: 'ಹೆಚ್ಚಿನ ಆದ್ಯತೆ (High)',
    hi: 'उच्च प्राथमिकता (High)',
    ta: 'அதிக முன்னுரிமை (High)',
    te: 'అధిక ప్రాధాన్యత (High)',
    ml: 'ഉയർന്ന മുൻഗണന (High)',
    en: 'High'
  },
  'Moderate': {
    kn: 'ಮಧ್ಯಮ ಆದ್ಯತೆ (Moderate)',
    hi: 'मध्यम प्राथमिकता (Moderate)',
    ta: 'நடுத்தர முன்னுரிமை (Moderate)',
    te: 'మధ్యస్థ ప్రాధాన్యత (Moderate)',
    ml: 'ഇടത്തരം മുൻഗണന (Moderate)',
    en: 'Moderate'
  },
  'Attention': {
    kn: 'ಗಮನಿಸಿ (Attention)',
    hi: 'ध्यान देने योग्य (Attention)',
    ta: 'கவனிக்கப்பட வேண்டியது (Attention)',
    te: 'గమనించదగినది (Attention)',
    ml: 'ശ്രദ്ധിക്കുക (Attention)',
    en: 'Attention'
  },
  'Low': {
    kn: 'ಸಾಮಾನ್ಯ (Low)',
    hi: 'सामान्य (Low)',
    ta: 'குறைந்த முன்னுரிமை (Low)',
    te: 'సాధారణ (Low)',
    ml: 'സാധാരണ (Low)',
    en: 'Low'
  },

  // Categories
  'ROAD_SURFACE': {
    kn: 'ರಸ್ತೆ ಮೇಲ್ಮೈ',
    hi: 'सड़क की सतह',
    ta: 'சாலை மேற்பரப்பு',
    te: 'రోడ్డు ఉపరితలం',
    ml: 'റോഡ് ഉപരിതലം',
    en: 'Road Surface'
  },
  'ENCROACHMENT': {
    kn: 'ಅನಧಿಕೃತ ಒತ್ತುವರಿ',
    hi: 'अवैध अतिक्रमण',
    ta: 'ஆக்கிரமிப்பு',
    te: 'అక్రమ ఆక్రమణ',
    ml: 'കയ്യേറ്റം',
    en: 'Encroachment'
  },
  'SOLID_WASTE': {
    kn: 'ಘನತ್ಯಾಜ್ಯ ನಿರ್ವಹಣೆ',
    hi: 'ठोस अपशिष्ट',
    ta: 'திடக்கழிவு மேலாண்மை',
    te: 'ఘన వ్యర్థాల నిర్వహణ',
    ml: 'ഖരമാലിന്യം',
    en: 'Solid Waste'
  },
  'UNDERGROUND_UTILITY': {
    kn: 'ಭೂಗತ ಒಳಚರಂಡಿ ಸೌಲಭ್ಯ',
    hi: 'भूमिगत उपयोगिता / सीवर',
    ta: 'பாதாள பயன்பாடுகள்',
    te: 'భూగర్భ డ్రైనేజీ సదుపాయం',
    ml: 'ഭൂഗർഭ സേവനങ്ങൾ',
    en: 'Underground Utility'
  },
  'STORM_DRAIN': {
    kn: 'ಮಳೆನೀರು ಚರಂಡಿ',
    hi: 'तूफानी नाली (ड्रेनेज)',
    ta: 'மழைநீர் வடிகால்',
    te: 'వరద నీటి కాలువ',
    ml: 'മഴവെള്ള ഡ്രെയിനേജ്',
    en: 'Storm Drain'
  },
  'TRAFFIC_FLOW': {
    kn: 'ಸಂಚಾರ ದಟ್ಟಣೆ ನಿರ್ವಹಣೆ',
    hi: 'यातायात प्रवाह',
    ta: 'போக்குவரத்து மேலாண்மை',
    te: 'ట్రాఫిక్ ప్రవాహం',
    ml: 'ഗതാഗത പ്രവാഹം',
    en: 'Traffic Flow'
  },
  'INFRASTRUCTURE': {
    kn: 'ನಾಗರಿಕ ಮೂಲಸೌಕರ್ಯ',
    hi: 'नागरिक अवसंरचना',
    ta: 'உள்கட்டமைப்பு',
    te: 'పౌర మౌలిక సదుపాయాలు',
    ml: 'അടിസ്ഥാന സൗകര്യങ്ങൾ',
    en: 'Civic Infrastructure'
  }
};

/**
 * Returns localized term for any technical keyword in the given language.
 */
export function getTechnicalTerm(term: string, lang: string = 'en'): string {
  if (!term || lang === 'en') return term;

  const key = term.trim().toLowerCase();
  const directMatch = TECHNICAL_DICTIONARY[key] || TECHNICAL_DICTIONARY[term];
  if (directMatch && directMatch[lang]) {
    return directMatch[lang];
  }

  // Check substring matches (e.g., "Pothole Defect" -> "pothole")
  for (const [dictKey, translations] of Object.entries(TECHNICAL_DICTIONARY)) {
    if (key.includes(dictKey.toLowerCase()) && translations[lang]) {
      return translations[lang];
    }
  }

  return term;
}
