/**
 * UrbanSetu Technical and Civic Infrastructure Multi-Lingual Dictionary
 * Pre-compiled, instant municipal terms for:
 * 'kn' (Kannada), 'hi' (Hindi), 'ta' (Tamil), 'te' (Telugu), 'ml' (Malayalam), 'en' (English).
 */

export interface TechnicalTermTranslation {
  kn: string;
  hi: string;
  ta: string;
  te: string;
  ml: string;
  en: string;
}

export const TECHNICAL_DICTIONARY: Record<string, TechnicalTermTranslation> = {
  // Admin, Top Bar & Role Switcher
  'citizen portal': {
    kn: 'ನಾಗರಿಕ ಪೋರ್ಟಲ್',
    hi: 'नागरिक पोर्टल',
    ta: 'குடிமக்கள் போர்டல்',
    te: 'పౌర పోర్టల్',
    ml: 'പൗര പോർട്ടൽ',
    en: 'Citizen Portal'
  },
  'municipality staff': {
    kn: 'ಪುರಸಭೆ ಸಿಬ್ಬಂದಿ',
    hi: 'नगरपालिका कर्मचारी',
    ta: 'நகராட்சி ஊழியர்கள்',
    te: 'మున్సిపల్ సిబ్బంది',
    ml: 'മുനിസിപ്പൽ ജീവനക്കാർ',
    en: 'Municipality Staff'
  },
  'municipality admin': {
    kn: 'ಪುರಸಭೆ ಆಡಳಿತಾಧಿಕಾರಿ',
    hi: 'नगरपालिका व्यवस्थापक',
    ta: 'நகராட்சி நிர்வாகி',
    te: 'మున్సిపల్ అడ్మిన్',
    ml: 'മുനിസിപ്പൽ അഡ്മിൻ',
    en: 'MUNICIPALITY ADMIN'
  },
  'switch role': {
    kn: 'ಪಾತ್ರ ಬದಲಿಸಿ',
    hi: 'भूमिका बदलें',
    ta: 'நிலையை மாற்றுக',
    te: 'పాత్ర మార్చు',
    ml: 'റോൾ മാറ്റുക',
    en: 'Switch Role'
  },

  // Municipal Grievance Triage (/track in admin mode)
  'municipality staff grievance triage': {
    kn: 'ಪುರಸಭೆ ದೂರು ಪರಿಶೀಲನೆ ಮತ್ತು ವಿಲೇವಾರಿ',
    hi: 'नगरपालिका शिकायत समीक्षा व निवारण',
    ta: 'நகராட்சி குறைதீர்ப்பு பரிசீலனை',
    te: 'మున్సిపల్ ఫిర్యాదుల పరిష్కారం',
    ml: 'മുനിസിപ്പൽ പരാതി പരിഹാരം',
    en: 'Municipality Staff Grievance Triage'
  },
  'ward 193 / 112 • digital twin executive triage panel': {
    kn: 'ವಾರ್ಡ್ 193 / 112 • ಡಿಜಿಟಲ್ ಟ್ವಿನ್ ಪರಿಶೀಲನಾ ಸಮಿತಿ',
    hi: 'वार्ड 193 / 112 • डिजिटल ट्विन समीक्षा पैनल',
    ta: 'வார்டு 193 / 112 • டிஜிட்டல் ட்வின் பரிசீலனை குழு',
    te: 'వార్డు 193 / 112 • డిజిటల్ ట్విన్ ప్యానెల్',
    ml: 'വാർഡ് 193 / 112 • ഡിജിറ്റൽ ട്വിൻ പാനൽ',
    en: 'Ward 193 / 112 • Digital Twin Executive Triage Panel'
  },
  'active cases': {
    kn: 'ಸಕ್ರಿಯ ಪ್ರಕರಣಗಳು',
    hi: 'सक्रिय मामले',
    ta: 'செயலில் உள்ள வழக்குகள்',
    te: 'యాక్టివ్ కేసులు',
    ml: 'സജീവ കേസുകൾ',
    en: 'Active Cases'
  },
  'citizen verified': {
    kn: 'ನಾಗರಿಕ ದೃಢೀಕೃತ',
    hi: 'नागरिक सत्यापित',
    ta: 'குடிமக்கள் சரிபார்க்கப்பட்டது',
    te: 'పౌరులు ధృవీకరించారు',
    ml: 'പൗരൻ സ്ഥിരീകരിച്ചു',
    en: 'Citizen Verified'
  },
  'escalating': {
    kn: 'ಮುಂದುವರಿದ',
    hi: 'प्रगतिरत',
    ta: 'முன்னேறும் வழக்குகள்',
    te: 'ముందుకు సాగుతున్నవి',
    ml: 'പുരോഗമിക്കുന്നവ',
    en: 'Escalating'
  },
  'in execution': {
    kn: 'ಕಾಮಗಾರಿ ಪ್ರಗತಿಯಲ್ಲಿದೆ',
    hi: 'निष्पादनाधीन कार्य',
    ta: 'பணிகள் நடப்பில் உள்ளது',
    te: 'పనులు జరుగుతున్నాయి',
    ml: 'നിർവ്വഹണത്തിൽ',
    en: 'In Execution'
  },
  'all tickets': {
    kn: 'ಎಲ್ಲಾ ದೂರುಗಳು',
    hi: 'सभी शिकायतें',
    ta: 'அனைத்து புகார்கள்',
    te: 'అన్ని ఫిర్యాదులు',
    ml: 'എല്ലാ പരാതികളും',
    en: 'All Tickets'
  },
  'p1 critical': {
    kn: 'P1 ಅತ್ಯಂತ ತುರ್ತು',
    hi: 'P1 अत्यंत गंभीर',
    ta: 'P1 மிகவும் அவசரம்',
    te: 'P1 అత్యంత తీవ్రమైనది',
    ml: 'P1 അടിയന്തിരം',
    en: 'P1 Critical'
  },
  'awaiting work order': {
    kn: 'ಕಾಮಗಾರಿ ಆದೇಶ ಬಾಕಿ',
    hi: 'कार्य आदेश प्रतीक्षारत',
    ta: 'பணி ஆணை நிலுவையில்',
    te: 'వర్క్ ఆర్డర్ పెండింగ్‌లో',
    ml: 'വർക്ക് ഓർഡർ കാത്തിരിക്കുന്നു',
    en: 'Awaiting Work Order'
  },
  'crew dispatched': {
    kn: 'ಸಿಬ್ಬಂದಿ ನಿಯೋಜಿಸಲಾಗಿದೆ',
    hi: 'दल तैनात किया गया',
    ta: 'பணியாளர்கள் அனுப்பப்பட்டனர்',
    te: 'సిబ్బందిని పంపారు',
    ml: 'ജീവനക്കാരെ നിയോഗിച്ചു',
    en: 'Crew Dispatched'
  },
  'flags': {
    kn: 'ಫ್ಲ್ಯಾಗ್‌ಗಳು',
    hi: 'ध्वज',
    ta: 'கொடிகள்',
    te: 'ఫ్లాగ్‌లు',
    ml: 'ഫ്ലാഗുകൾ',
    en: 'Flags'
  },
  'ground proof': {
    kn: 'ವಾಸ್ತವ ಸಾಕ್ಷ್ಯ',
    hi: 'जमीनी साक्ष्य',
    ta: 'நேரடி ஆதாரம்',
    te: 'క్షేత్ర స్థాయి సాక్ష్యం',
    ml: 'ഗ്രൗണ്ട് തെളിവ്',
    en: 'GROUND PROOF'
  },
  'reported by:': {
    kn: 'ವರದಿ ಮಾಡಿದವರು:',
    hi: 'रिपोर्टकर्ता:',
    ta: 'புகாரளித்தவர்:',
    te: 'నివేదించినది:',
    ml: 'റിപ്പോർട്ട് ചെയ്തത്:',
    en: 'Reported by:'
  },
  'citizen verifier (via survey window)': {
    kn: 'ನಾಗರಿಕ ಪರಿಶೀಲಕ (ಸಮೀಕ್ಷೆ ಮೂಲಕ)',
    hi: 'नागरिक सत्यापनकर्ता (सर्वेक्षण द्वारा)',
    ta: 'குடிமக்கள் ஆய்வாளர்',
    te: 'పౌర పరిశీలకుడు (సర్వే ద్వారా)',
    ml: 'പൗര പരിശോധകൻ',
    en: 'Citizen Verifier (Via Survey Window)'
  },
  'municipality rapid response cell': {
    kn: 'ಪುರಸಭೆ ತ್ವರಿತ ಕಾರ್ಯಪಡೆ',
    hi: 'नगरपालिका त्वरित प्रतिक्रिया प्रकोष्ठ',
    ta: 'நகராட்சி விரைவு அதிரடி பிரிவு',
    te: 'మున్సిపల్ త్వరిత ప్రతిస్పందన విభాగం',
    ml: 'മുനിസിപ്പൽ ദ്രുത കർമ്മ സേന',
    en: 'Municipality Rapid Response Cell'
  },
  'submitted -> verified (forwarded to ward officer)': {
    kn: 'ಸಲ್ಲಿಸಲಾಗಿದೆ ➔ ದೃಢೀಕರಿಸಲಾಗಿದೆ (ವಾರ್ಡ್ ಅಧಿಕಾರಿಗೆ ರವಾನೆ)',
    hi: 'प्रस्तुत ➔ सत्यापित (वार्ड अधिकारी को अग्रेषित)',
    ta: 'சமர்ப்பிக்கப்பட்டது ➔ வார்டு அதிகாரிக்கு அனுப்பப்பட்டது',
    te: 'సమర్పించబడింది ➔ వార్డు అధికారికి పంపబడింది',
    ml: 'സമർപ്പിച്ചു ➔ വാർഡ് ഓഫീസർക്ക് കൈമാറി',
    en: 'Submitted -> Verified (Forwarded to Ward Officer)'
  },

  // Survey Studio (/survey)
  'ward survey & telemetry studio': {
    kn: 'ವಾರ್ಡ್ ಸಮೀಕ್ಷೆ & ಟೆಲಿಮೆಟ್ರಿ ಸ್ಟುಡಿಯೋ',
    hi: 'वार्ड सर्वेक्षण व टेलीमेट्री स्टूडियो',
    ta: 'வார்டு ஆய்வு & டெலிமெட்ரி ஸ்டுடியோ',
    te: 'వార్డు సర్వే & టెలిమెట్రీ స్టూడియో',
    ml: 'വാർഡ് സർവേ & ടെലിമെട്രി സ്റ്റുഡിയോ',
    en: 'Ward Survey & Telemetry Studio'
  },
  'admin survey initiation • annotx ai pipeline': {
    kn: 'ಅಧಿಕಾರಿ ಸಮೀಕ್ಷಾ ಚಾಲನೆ • AnnotX AI ಪೈಪ್‌ಲೈನ್',
    hi: 'प्रशासकीय सर्वेक्षण • AnnotX AI पाइपलाइन',
    ta: 'நிர்வாக ஆய்வு • AnnotX AI',
    te: 'అడ్మిన్ సర్వే • AnnotX AI',
    ml: 'അഡ്മിൻ സർവേ • AnnotX AI',
    en: 'Admin Survey Initiation • AnnotX AI Pipeline'
  },
  'active municipal survey corridor': {
    kn: 'ಸಕ್ರಿಯ ಪುರಸಭೆ ಸಮೀಕ್ಷಾ ಕಾರಿಡಾರ್',
    hi: 'सक्रिय नगरपालिका सर्वेक्षण गलियारा',
    ta: 'செயலில் உள்ள நகராட்சி ஆய்வுக் காரிடார்',
    te: 'యాక్టివ్ మున్సిపల్ సర్వే కారిడార్',
    ml: 'സജീവ മുനിസിപ്പൽ സർവേ ഇടനാഴി',
    en: 'Active Municipal Survey Corridor'
  },
  'step 1: street video inspection': {
    kn: 'ಹಂತ 1: ರಸ್ತೆ ವಿಡಿಯೋ ತಪಾಸಣೆ',
    hi: 'चरण 1: सड़क वीडियो निरीक्षण',
    ta: 'படி 1: சாலை வீடியோ ஆய்வு',
    te: 'దశ 1: రోడ్డు వీడియో తనిఖీ',
    ml: 'ഘട്ടം 1: റോഡ് വീഡിയോ പരിശോധന',
    en: 'Step 1: Street Video Inspection'
  },
  'synchronized phone camera, gps & motion telemetry': {
    kn: 'ಮೊಬೈಲ್ ಕ್ಯಾಮೆರಾ, ಜಿಪಿಎಸ್ ಮತ್ತು ಚಲನೆ ಟೆಲಿಮೆಟ್ರಿ ಸಿಂಕ್ ಆಗಿದೆ',
    hi: 'मोबाइल कैमरा, जीपीएस व मोशन टेलीमेट्री सिंक्रोनाइज़्ड',
    ta: 'மொபைல் கேமரா, ஜிபிஎஸ் & மோஷன் ஒருங்கிணைப்பு',
    te: 'మొబైల్ కెమెరా, జీపీఎస్ & మోషన్ సమన్వయం',
    ml: 'മൊബൈൽ ക്യാമറ, ജിപിഎസ് & ചലന വിവരങ്ങൾ സമന്വയിപ്പിച്ചു',
    en: 'Synchronized phone camera, GPS & motion telemetry'
  },
  'connect phone cam': {
    kn: 'ಮೊಬೈಲ್ ಕ್ಯಾಮೆರಾ ಸಂಪರ್ಕಿಸಿ',
    hi: 'फोन कैमरा कनेक्ट करें',
    ta: 'மொபைல் கேமராவை இணைக்கவும்',
    te: 'ఫోన్ కెమెరా కనెక్ట్ చేయండి',
    ml: 'ഫോൺ ക്യാമറ കണക്റ്റ് ചെയ്യുക',
    en: 'Connect Phone Cam'
  },
  'live sensors synced': {
    kn: 'ಲೈವ್ ಸೆನ್ಸರ್‌ಗಳು ಸಿಂಕ್ ಆಗಿವೆ',
    hi: 'सेंसर लाइव कनेक्टेड',
    ta: 'நேரடி சென்சார்கள் இணைக்கப்பட்டன',
    te: 'లైవ్ సెన్సార్లు సమన్వయమయ్యాయి',
    ml: 'സെൻസറുകൾ തത്സമയം സമന്വയിപ്പിച്ചു',
    en: 'Live Sensors Synced'
  },
  'telemetry hud': {
    kn: 'ಟೆಲಿಮೆಟ್ರಿ ಮಾಹಿತಿ (HUD)',
    hi: 'टेलीमेट्री HUD',
    ta: 'டெலிமெட்ரி HUD',
    te: 'టెలిమెట్రీ HUD',
    ml: 'ടെലിമെട്രി HUD',
    en: 'Telemetry HUD'
  },
  'start camera recording': {
    kn: 'ರೆಕಾರ್ಡಿಂಗ್ ಪ್ರಾರಂಭಿಸಿ',
    hi: 'रिकॉर्डिंग शुरू करें',
    ta: 'பதிவைத் தொடங்கவும்',
    te: 'రికార్డింగ్ ప్రారంభించండి',
    ml: 'റെക്കോർഡിംഗ് ആരംഭിക്കുക',
    en: 'Start Camera Recording'
  },
  'stop recording': {
    kn: 'ರೆಕಾರ್ಡಿಂಗ್ ನಿಲ್ಲಿಸಿ',
    hi: 'रिकॉर्डिंग रोकें',
    ta: 'பதிவை நிறுத்தவும்',
    te: 'రికార్డింగ్ ఆపండి',
    ml: 'റെക്കോർഡിംഗ് നിർത്തുക',
    en: 'Stop Recording'
  },
  'upload media': {
    kn: 'ವಿಡಿಯೋ / ಫೋಟೋ ಅಪ್ಲೋಡ್',
    hi: 'मीडिया अपलोड करें',
    ta: 'மீடியா பதிவேற்றுக',
    te: 'మీడియా అప్‌లోడ్ చేయండి',
    ml: 'മീഡിയ അപ്‌ലോഡ് ചെയ്യുക',
    en: 'Upload Media'
  },
  'save survey clip': {
    kn: 'ಕ್ಲಿಪ್ ಉಳಿಸಿ',
    hi: 'सर्वेक्षण क्लिप सहेजें',
    ta: 'கிளிப்பை சேமிக்கவும்',
    te: 'క్లిప్ సేవ్ చేయండి',
    ml: 'ക്ലിപ്പ് സൂക്ഷിക്കുക',
    en: 'Save Survey Clip'
  },
  'step 2: automated hazard extraction': {
    kn: 'ಹಂತ 2: ಸ್ವಯಂಚಾಲಿತ ದೋಷ ವಿಶ್ಲೇಷಣೆ',
    hi: 'चरण 2: स्वचालित दोष पहचान',
    ta: 'படி 2: தானியங்கி குறைபாடு கண்டறிதல்',
    te: 'దశ 2: ఆటోమేటెడ్ లోపాల గుర్తింపు',
    ml: 'ഘട്ടം 2: യാന്ത്രിക തകരാർ കണ്ടെത്തൽ',
    en: 'Step 2: Automated Hazard Extraction'
  },
  'cloud ai georeferencing and ward hazard mapping': {
    kn: 'ಕ್ಲೌಡ್ AI ಮ್ಯಾಪಿಂಗ್ ಮತ್ತು ಜಿಯೋ-ರೆಫರೆನ್ಸಿಂಗ್',
    hi: 'क्लाउड AI मैपिंग व जियो-रेफरेंसिंग',
    ta: 'கிளவுட் AI வரைபடம் மற்றும் புவிக்குறிப்பு',
    te: 'క్లౌడ్ AI మ్యాపింగ్ & జియో రిఫరెన్సింగ్',
    ml: 'ക്ലൗഡ് AI മാപ്പിംഗും ജിയോ റഫറൻസിംഗും',
    en: 'Cloud AI georeferencing and ward hazard mapping'
  },
  'restart survey': {
    kn: 'ಮರುಪ್ರಾರಂಭಿಸಿ',
    hi: 'पुनः आरंभ करें',
    ta: 'மீண்டும் தொடங்குக',
    te: 'మళ్లీ ప్రారంభించండి',
    ml: 'വീണ്ടും തുടങ്ങുക',
    en: 'Restart Survey'
  },
  'ready': {
    kn: 'ಸಿದ್ಧವಾಗಿದೆ',
    hi: 'तैयार',
    ta: 'தயார்',
    te: 'సిద్ధంగా ఉంది',
    ml: 'തയ്യാറാണ്',
    en: 'READY'
  },

  // Navigation & Page Headers
  'citizen hotspots': {
    kn: 'ನಾಗರಿಕ ಹಾಟ್‌ಸ್ಪಾಟ್‌ಗಳು',
    hi: 'नागरिक हॉटस्पॉट',
    ta: 'குடிமக்கள் ஹாட்ஸ்பாட்கள்',
    te: 'పౌర హాట్‌స్పాట్లు',
    ml: 'പൗര ഹോട്ട്സ്പോട്ടുകൾ',
    en: 'Citizen Hotspots'
  },
  'ward 193 • 2d hotspots': {
    kn: 'ವಾರ್ಡ್ 193 • 2D ಹಾಟ್‌ಸ್ಪಾಟ್‌ಗಳು',
    hi: 'वार्ड 193 • 2D हॉटस्पॉट',
    ta: 'வார்டு 193 • 2D ஹாட்ஸ்பாட்',
    te: 'వార్డు 193 • 2D హాట్‌స్పాట్లు',
    ml: 'വാർഡ് 193 • 2D ഹോട്ട്സ്പോട്ടുകൾ',
    en: 'Ward 193 • 2D Hotspots'
  },
  'photos': {
    kn: 'ಫೋಟೋಗಳು',
    hi: 'तस्वीरें',
    ta: 'புகைப்படங்கள்',
    te: 'ఫోటోలు',
    ml: 'ഫോട്ടോകൾ',
    en: 'Photos'
  },
  '2d map': {
    kn: '2D ನಕ್ಷೆ',
    hi: '2D नक्शा',
    ta: '2D வரைபடம்',
    te: '2D మ్యాప్',
    ml: '2D മാപ്പ്',
    en: '2D Map'
  },
  'instant civic defects': {
    kn: 'ತತ್ಕ್ಷಣ ನಾಗರಿಕ ದೋಷಗಳು',
    hi: 'त्वरित नागरिक दोष',
    ta: 'உடனடி குடிமக்கள் குறைபாடுகள்',
    te: 'తక్షణ పೌర లోపాలు',
    ml: 'തൽക്ഷണ പൗര തകരാറുകൾ',
    en: 'Instant Civic Defects'
  },
  'ground truth inspection photos': {
    kn: 'ವಾಸ್ತವ ತಪಾಸಣಾ ಫೋಟೋಗಳು',
    hi: 'जमीनी निरीक्षण तस्वीरें',
    ta: 'நேரடி ஆய்வு புகைப்படங்கள்',
    te: 'క్షేత్ర స్థాయి తనిఖీ ఫోటోలు',
    ml: 'നേരിട്ടുള്ള പരിശോധനാ ഫോട്ടോകൾ',
    en: 'Ground truth inspection photos'
  },
  'my issues': {
    kn: 'ನನ್ನ ದೂರುಗಳು',
    hi: 'मेरी शिकायतें',
    ta: 'எனது புகார்கள்',
    te: 'నా ఫిర్యాదులు',
    ml: 'എന്റെ പരാതികൾ',
    en: 'My Issues'
  },
  'hotspots': {
    kn: 'ಹಾಟ್‌ಸ್ಪಾಟ್‌ಗಳು',
    hi: 'हॉटस्पॉट',
    ta: 'ஹாட்ஸ்பாட்கள்',
    te: 'హాట్‌స్పాట్లు',
    ml: 'ഹോട്ട്സ്പോട്ടുകൾ',
    en: 'Hotspots'
  },
  'command': {
    kn: 'ಕಮಾಂಡ್ ಕೇಂದ್ರ',
    hi: 'कमांड सेंटर',
    ta: 'கட்டளை மையம்',
    te: 'కమాండ్ కేంద్రం',
    ml: 'കമാൻഡ് സെന്റർ',
    en: 'Command'
  },
  '3d twin': {
    kn: '3D ಡಿಜಿಟಲ್ ಟ್ವಿನ್',
    hi: '3D डिजिटल ट्विन',
    ta: '3D டிஜிட்டல் ட்வின்',
    te: '3D డిజిటల్ ట్విన్',
    ml: '3D ഡിജിറ്റൽ ട്വിൻ',
    en: '3D Twin'
  },
  'triage': {
    kn: 'ಪರಿಶೀಲನೆ (ಟ್ರಯೇಜ್)',
    hi: 'समीक्षा व वर्गीकरण',
    ta: 'பரிசீலனை வரிசை',
    te: 'పరిశీలన వర్గీకరణ',
    ml: 'പരിശോധനാ നിര',
    en: 'Triage'
  },
  'surveys': {
    kn: 'ಸಮೀಕ್ಷೆಗಳು',
    hi: 'सर्वेक्षण',
    ta: 'கணக்கெடுப்புகள்',
    te: 'సర్వేలు',
    ml: 'സർവേകൾ',
    en: 'Surveys'
  },

  // Defect Categories
  'pothole': {
    kn: 'ರಸ್ತೆ ಮೇಲ್ಮೈ ಗುಂಡಿ (Pothole)',
    hi: 'सड़क का गड्ढा (Pothole)',
    ta: 'சாலை பள்ளம் (Pothole)',
    te: 'రోడ్డు గుంత (Pothole)',
    ml: 'റോഡ് കുഴി (Pothole)',
    en: 'Road Surface Cavity (Pothole)'
  },
  'pothole defect': {
    kn: 'ರಸ್ತೆ ಗುಂಡಿ ದೋಷ',
    hi: 'सड़क गड्ढा दोष',
    ta: 'சாலை பள்ள குறைபாடு',
    te: 'రోడ్డు గుంత లోపం',
    ml: 'റോഡ് കുഴി തകരാർ',
    en: 'Pothole Defect'
  },
  'garbage dump': {
    kn: 'ಕಸದ ರಾಶಿ / ತ್ಯಾಜ್ಯ',
    hi: 'कचरे का ढेर',
    ta: 'குப்பை குவியல்',
    te: 'చెత్త కుప్ప',
    ml: 'മാലിന്യക്കൂമ്പാരം',
    en: 'Garbage Dump'
  },
  'manhole cover': {
    kn: 'ಮ್ಯಾನ್‌ಹೋಲ್ ಮುಚ್ಚಳ',
    hi: 'मैनहोल ढक्कन',
    ta: 'கழிவுநீர் தொட்டி மூடி',
    te: 'మ్యాన్‌హోల్ మూత',
    ml: 'മാൻഹോൾ മൂടി',
    en: 'Manhole Cover'
  },
  'patch work': {
    kn: 'ರಸ್ತೆ ಪ್ಯಾಚ್‌ವರ್ಕ್ ಕಾಮಗಾರಿ',
    hi: 'सड़क पैच वर्क कार्य',
    ta: 'சாலை சீரமைப்பு வேலை',
    te: 'రోడ్డు ప్యాచ్ వర్క్ పనులు',
    ml: 'റോഡ് അറ്റകുറ്റപ്പണി',
    en: 'Roadway Patch Work'
  },

  // 9 Ground-Truth Defect Card Titles
  'waterlogged carriageway crater': {
    kn: 'ನೀರು ತುಂಬಿದ ರಸ್ತೆ ಗುಂಡಿ',
    hi: 'जलभराव वाला सड़क गड्ढा',
    ta: 'நீர் தேங்கிய சாலை பள்ளம்',
    te: 'నీరు నిలిచిన రోడ్డు గుంత',
    ml: 'വെള്ളക്കെട്ടുള്ള റോഡ് കുഴി',
    en: 'Waterlogged Carriageway Crater'
  },
  'sidewalk solid waste black-spot': {
    kn: 'ಪಾದಚಾರಿ ಮಾರ್ಗದ ಕಸದ ಬ್ಲಾಕ್-ಸ್ಪಾಟ್',
    hi: 'फुटपाथ पर कचरे का ढेर',
    ta: 'நடைபாதை குப்பை குவியல்',
    te: 'పాదచారుల మార్గంలో చెత్త కుప్ప',
    ml: 'നടപ്പാതയിലെ മാലിന്യക്കൂമ്പാരം',
    en: 'Sidewalk Solid Waste Black-Spot'
  },
  'stormwater conduit & curb breakdown': {
    kn: 'ಮಳೆನೀರು ಚರಂಡಿ ಮತ್ತು ಕರ್ಬ್ ಕಲ್ಲು ಕುಸಿತ',
    hi: 'वर्षा जल नाली व कर्ब टूटना',
    ta: 'மழைநீர் வடிகால் மற்றும் நடைபாதை உடைப்பு',
    te: 'వర్షపు కాలువ & కాలిబాట దెబ్బతినడం',
    ml: 'മഴവെള്ള ഓടയും നടപ്പാത തകർച്ചയും',
    en: 'Stormwater Conduit & Curb Breakdown'
  },
  'high-speed carriageway asphalt peeling': {
    kn: 'ಹೆದ್ದಾರಿ ಡಾಂಬರು ಮೇಲ್ಮೈ ಕಿತ್ತುಬರುವುದು',
    hi: 'मुख्य सड़क की डामर उखड़ना',
    ta: 'சாலை தார் பெயர்தல்',
    te: 'రోడ్డు తారు పెచ్చులూడటం',
    ml: 'റോഡ് ടാർ ഇളകിപ്പോകൽ',
    en: 'High-Speed Carriageway Asphalt Peeling'
  },
  'sunken inspection chamber lid': {
    kn: 'ಕುಸಿದ ಮ್ಯಾನ್‌ಹೋಲ್ / ಚೇಂಬರ್ ಮುಚ್ಚಳ',
    hi: 'धंसा हुआ मैनहोल ढक्कन',
    ta: 'ஆழ்ந்த கழிவுநீர் தொட்டி மூடி',
    te: 'క్రుంగిపోయిన మ్యాన్‌హోల్ మూత',
    ml: 'താഴ്ന്നുപോയ മാൻഹോൾ മൂടി',
    en: 'Sunken Inspection Chamber Lid'
  },
  'pedestrian footpath obstruction': {
    kn: 'ಪಾದಚಾರಿ ಮಾರ್ಗ ಅಡಚಣೆ',
    hi: 'फुटपाथ पर बाधा',
    ta: 'நடைபாதை ஆக்கிரமிப்பு',
    te: 'ఫుట్‌పాత్ అడ్డంకి',
    ml: 'നടപ്പാത തടസ്സം',
    en: 'Pedestrian Footpath Obstruction'
  },
  'faded high-visibility zebra crossing': {
    kn: 'ಮಸುಕಾದ ಝೀಬ್ರಾ ಕ್ರಾಸಿಂಗ್',
    hi: 'धुंधला जेब्रा क्रॉसिंग',
    ta: 'மங்கிய ஜீப்ரா கிராசிங்',
    te: 'మసకబారిన జీబ్రా క్రాసింగ్',
    ml: 'മങ്ങിയ സീബ്ര ക്രോസിംഗ്',
    en: 'Faded High-Visibility Zebra Crossing'
  },
  'streetlight luminaire circuit outage': {
    kn: 'ಬೀದಿ ದೀಪ ವಿದ್ಯುತ್ ಸ್ಥಗಿತ',
    hi: 'स्ट्रीट लाइट खराबी',
    ta: 'தெரு விளக்கு பழுது',
    te: 'వీధి దీపం పనిచేయకపోవడం',
    ml: 'തെരുവ് വിളക്ക് തകരാർ',
    en: 'Streetlight Luminaire Circuit Outage'
  },
  'unpaved earthen shoulder washout': {
    kn: 'ರಸ್ತೆ ಬದಿಯ ಮಣ್ಣು ಸವೆತ',
    hi: 'सड़क के किनारे का कटाव',
    ta: 'சாலை ஓர மண் அரிப்பு',
    te: 'రోడ్డు పక్కన మట్టి కొట్టుకుపోవడం',
    ml: 'റോഡരികിലെ മണ്ണൊലിപ്പ്',
    en: 'Unpaved Earthen Shoulder Washout'
  },

  // Environmental Impact & Consequence Descriptions
  'causes deep water stagnation, mosquito breeding, and severe commuter two-wheeler skidding.': {
    kn: 'ಆಳವಾದ ನೀರು ನಿಲ್ಲುವಿಕೆ, ಸೊಳ್ಳೆಗಳ ಉತ್ಪತ್ತಿ ಮತ್ತು ದ್ವಿಚಕ್ರ ವಾಹನ ಸವಾರರು ಜಾರಿ ಬೀಳುವ ಅಪಾಯ.',
    hi: 'गहरा जलभराव, मच्छरों का पनपना और दोपहिया वाहनों के फिसलने का गंभीर खतरा।',
    ta: 'ஆழமான நீர் தேங்குதல், கொசுக்கள் பெருக்கம் மற்றும் இருசக்கர வாகனங்கள் சறுக்கும் அபாயம்.',
    te: 'లోతైన నీటి నిల్వ, దోమల వ్యాప్తి మరియు ద్విచక్ర వాహనాలు జారిపడే ప్రమాదం.',
    ml: 'ആഴത്തിലുള്ള വെള്ളക്കെട്ട്, കൊതുക് പെരുകൽ, ഇരുചക്ര വാഹനങ്ങൾ തെന്നി വീഴാനുള്ള സാധ്യത.',
    en: 'Causes deep water stagnation, mosquito breeding, and severe commuter two-wheeler skidding.'
  },
  'causes solid waste leachate soil contamination, pedestrian footpath blockage, and stray animal foraging.': {
    kn: 'ಘನತ್ಯಾಜ್ಯ ಸೋರಿಕೆ, ಮಣ್ಣು ಮಾಲಿನ್ಯ, ಪಾದಚಾರಿ ಮಾರ್ಗ ಅಡಚಣೆ ಮತ್ತು ಬೀದಿ ಪ್ರಾಣಿಗಳ ಕಾಟ.',
    hi: 'कचरे से मिट्टी का प्रदूषण, फुटपाथ अवरुद्ध होना और आवारा पशुओं का जमावड़ा।',
    ta: 'மண் மாசுபாடு, நடைபாதை அடைப்பு மற்றும் தெரு விலங்குகளின் தொல்லை.',
    te: 'వ్యర్థాల లీకేజీ, నేల కాలుష్యం, నడకదారి నిరోధం మరియు వీధి జంతువుల సంచారం.',
    ml: 'മാലിന്യ ചോർച്ച, മണ്ണു മലിനീകരണം, നടപ്പാത തടസ്സം, തെരുവ് മൃഗങ്ങളുടെ ശല്യം.',
    en: 'Causes solid waste leachate soil contamination, pedestrian footpath blockage, and stray animal foraging.'
  },
  'bitumen aggregate detachment creating dangerous projectile stone hazards for following vehicles.': {
    kn: 'ಡಾಂಬರು ಕಿತ್ತುಬಂದು ಹಿಂದಿನ ವಾಹನಗಳಿಗೆ ಹರಳು ಕಲ್ಲುಗಳು ಸಿಡಿದು ಅಪಾಯವನ್ನುಂಟುಮಾಡುತ್ತದೆ.',
    hi: 'डामर उखड़ने से पीछे आ रहे वाहनों पर उड़ने वाले पत्थरों का गंभीर खतरा।',
    ta: 'தார் பெயர்ந்து பின்னால் வரும் வாகனங்கள் மீது கற்கள் தெறிக்கும் அபாயம்.',
    te: 'తారు ఊడిపోయి వెనుక వచ్చే వాహనాలపై రాళ్ళు ఎగిరిపడే ప్రమాదం.',
    ml: 'ടാർ ഇളകി പിന്നാലെ വരുന്ന വാഹനങ്ങളിലേക്ക് കല്ലുകൾ തെറിക്കുന്ന അപകടം.',
    en: 'Bitumen aggregate detachment creating dangerous projectile stone hazards for following vehicles.'
  },
  'stormwater channel sedimentation causing sudden street inundation and flash ponding during rainfall.': {
    kn: 'ಚರಂಡಿಯಲ್ಲಿ ಹೂಳು ತುಂಬಿ ಮಳೆಯ ಸಮಯದಲ್ಲಿ ರಸ್ತೆಯಲ್ಲಿ ದಿಢೀರ್ ಪ್ರವಾಹ ಉಂಟಾಗುವುದು.',
    hi: 'नाली में गाद जमने से बारिश में अचानक सड़क पर जलभराव और बाढ़ की स्थिति।',
    ta: 'வடிகாலில் வண்டல் படிந்து மழையின் போது திடீர் வெள்ளப்பெருக்கு ஏற்படுதல்.',
    te: 'కాలువలో పూడిక పేరుకుపోయి వర్షం పడినప్పుడు రోడ్డుపై ఆకస్మిక వరద రావడం.',
    ml: 'ഓടയിൽ ചെളി അടിഞ്ഞ് മഴക്കാലത്ത് റോഡിൽ പെട്ടെന്ന് വെള്ളപ്പൊക്കമുണ്ടാകുന്നു.',
    en: 'Stormwater channel sedimentation causing sudden street inundation and flash ponding during rainfall.'
  },

  // Descriptions
  'deep waterlogged cavity formed under elevated metro viaduct. causes autos and two-wheelers to swerve into oncoming traffic.': {
    kn: 'ಮೆಟ್ರೋ ಸೇತುವೆ ಕೆಳಗೆ ಆಳವಾದ ಗುಂಡಿ ಬಿದ್ದಿದೆ. ವಾಹನಗಳು ಎದುರಿನ ಟ್ರಾಫಿಕ್‌ಗೆ ಮುಖಾಮುಖಿಯಾಗುವ ಅಪಾಯ.',
    hi: 'मेट्रो पिलर के नीचे गहरा गड्ढा। वाहन विपरीत दिशा के ट्रैफिक की ओर मुड़ने को मजबूर।',
    ta: 'மெட்ரோ பாலத்தின் கீழ் ஆழமான பள்ளம். வாகனங்கள் எதிரே வரும் போக்குவரத்தில் மோதும் அபாயம்.',
    te: 'మెట్రో వయాడక్ట్ కింద లోతైన గుంత. వాహనాలు ఎదురుగా వచ్చే ట్రాఫిక్‌లోకి మళ్లే ప్రమాదం.',
    ml: 'മെട്രോ പാലത്തിനടിയിൽ ആഴത്തിലുള്ള കുഴി. എതിർദിശയിലെ ട്രാഫിക്കിലേക്ക് വാഹനങ്ങൾ തെന്നിമാറുന്ന അപകടം.',
    en: 'Deep waterlogged cavity formed under elevated metro viaduct. Causes autos and two-wheelers to swerve into oncoming traffic.'
  },
  'debris and municipal solid waste obstructing pedestrian walkway. creates health hazard and road constriction.': {
    kn: 'ಪಾದಚಾರಿ ಮಾರ್ಗದಲ್ಲಿ ತ್ಯಾಜ್ಯ ರಾಶಿ ಬಿದ್ದಿದ್ದು, ರಸ್ತೆ ಕಿರಿದಾಗಿ ಪಾದಚಾರಿಗಳಿಗೆ ಆರೋಗ್ಯ ಸಮಸ್ಯೆ ಉಂಟುಮಾಡಿದೆ.',
    hi: 'फुटपाथ पर मलबा और ठोस कचरा। स्वास्थ्य के लिए खतरा और सड़क का संकरा होना।',
    ta: 'நடைபாதையில் குப்பைகள் தேங்கி சுகாதார சீர்கேடு மற்றும் போக்குவரத்து நெரிசல் ஏற்படுத்துகிறது.',
    te: 'నడకదారిలో వ్యర్థాలు పేరుకుపోయి ఆరోగ్య సమస్యలు మరియు ట్రాఫిక్ ఇబ్బందులు సృష్టిస్తున్నాయి.',
    ml: 'നടപ്പാതയിൽ മാലിന്യം കുന്നുകൂടി ആരോഗ്യപ്രശ്നങ്ങളും ഗതാഗതക്കുരുക്കും ഉണ്ടാക്കുന്നു.',
    en: 'Debris and municipal solid waste obstructing pedestrian walkway. Creates health hazard and road constriction.'
  },

  // Section Labels & Badges
  'location': {
    kn: 'ಸ್ಥಳ',
    hi: 'स्थान',
    ta: 'இடம்',
    te: 'స్థలం',
    ml: 'സ്ഥലം',
    en: 'Location'
  },
  'environmental impact': {
    kn: 'ಪರಿಸರ ಮತ್ತು ಸಾರ್ವಜನಿಕ ಪರಿಣಾಮ',
    hi: 'पर्यावरण व सार्वजनिक प्रभाव',
    ta: 'சுற்றுச்சூழல் & பொது தாக்கம்',
    te: 'పర్యావరణ & ప్రజా ప్రభావం',
    ml: 'പരിസ്ഥിതി & പൊതു ആഘാതം',
    en: 'Environmental Impact'
  },
  'civic & environmental consequence': {
    kn: 'ಪರಿಸರ ಮತ್ತು ಸಾರ್ವಜನಿಕ ಪರಿಣಾಮ',
    hi: 'पर्यावरण व सार्वजनिक प्रभाव',
    ta: 'சுற்றுச்சூழல் & பொது தாக்கம்',
    te: 'పర్యావరణ & ప్రజా ప్రభావం',
    ml: 'പരിസ്ഥിതി & പൊതു ആഘാതം',
    en: 'Civic & Environmental Consequence'
  },
  'citizen hazard description': {
    kn: 'ನಾಗರಿಕ ದೂರು ವಿವರಣೆ',
    hi: 'नागरिक शिकायत विवरण',
    ta: 'குடிமக்கள் புகார் விளக்கம்',
    te: 'పౌర ఫిర్యాదు వివరణ',
    ml: 'പൗര പരാതി വിവരണം',
    en: 'Citizen Hazard Description'
  },
  'live capture': {
    kn: 'ಲೈವ್ ಕ್ಯಾಪ್ಚರ್',
    hi: 'लाइव कैप्चर',
    ta: 'நேரடி பதிவு',
    te: 'లైవ్ క్యాప్చర్',
    ml: 'തത്സമയ റെക്കോർഡ്',
    en: 'LIVE CAPTURE'
  },
  'survey logged': {
    kn: 'ಸಮೀಕ್ಷೆ ದಾಖಲಾಗಿದೆ',
    hi: 'सर्वेक्षण दर्ज',
    ta: 'கணக்கெடுப்பு பதிவு',
    te: 'సర్వే నమోదైంది',
    ml: 'സർവേ രേഖപ്പെടുത്തി',
    en: 'SURVEY LOGGED'
  },
  'citizen-verified': {
    kn: 'ನಾಗರಿಕ ದೃಢೀಕೃತ',
    hi: 'नागरिक सत्यापित',
    ta: 'குடிமக்கள் சரிபார்க்கப்பட்டது',
    te: 'పౌరులు ధృవీకరించారు',
    ml: 'പൗരൻ സ്ഥിരീകരിച്ചു',
    en: 'Citizen-Verified'
  },
  'ai-detected': {
    kn: 'AI ಗುರುತಿಸಿದೆ',
    hi: 'AI द्वारा पता लगाया',
    ta: 'AI கண்டறிந்தது',
    te: 'AI గుర్తించింది',
    ml: 'AI കണ്ടെത്തി',
    en: 'AI-Detected'
  },
  'critical • p1': {
    kn: 'ಅತ್ಯಂತ ತುರ್ತು • P1',
    hi: 'अत्यंत गंभीर • P1',
    ta: 'மிகவும் அவசரம் • P1',
    te: 'అత్యంత తీవ్రమైనది • P1',
    ml: 'അടിയന്തിരം • P1',
    en: 'Critical • P1'
  },
  'high • p1 sanitary': {
    kn: 'ಹೆಚ್ಚಿನ ಆದ್ಯತೆ • P1 ಸ್ವಚ್ಛತೆ',
    hi: 'उच्च प्राथमिकता • P1 स्वच्छता',
    ta: 'அதிக முன்னுரிமை • P1 சுகாதாரம்',
    te: 'అధిక ప్రాధాన్యత • P1 పరిశుభ్రత',
    ml: 'ഉയർന്ന മുൻഗണന • P1 ശുചിത്വം',
    en: 'High • P1 Sanitary'
  },
  'high • p2 drainage': {
    kn: 'ಹೆಚ್ಚಿನ ಆದ್ಯತೆ • P2 ಚರಂಡಿ',
    hi: 'उच्च प्राथमिकता • P2 जल निकासी',
    ta: 'அதிக முன்னுரிமை • P2 வடிகால்',
    te: 'అధిక ప్రాధాన్యత • P2 డ్రైనేజీ',
    ml: 'ഉയർന്ന മുൻഗണന • P2 ഡ്രെയിനേജ്',
    en: 'High • P2 Drainage'
  },

  // Timeline & Tracking
  'official municipal audit timeline': {
    kn: 'ಅಧಿಕೃತ ಪುರಸಭೆ ಲೆಕ್ಕಪರಿಶೋಧನೆ ಕಾಲಮಿತಿ',
    hi: 'आधिकारिक नगरपालिका ऑडिट समयरेखा',
    ta: 'அதிகாரப்பூர்வ நகராட்சி தணிக்கை காலவரிசை',
    te: 'అధికారిక మున్సిపల్ ఆడిట్ కాలక్రమం',
    ml: 'ഔദ്യോഗിക മുനിസിപ്പൽ ഓഡിറ്റ് ടൈംലൈൻ',
    en: 'Official Municipal Audit Timeline'
  },
  'submitted ➔ citizen-verified': {
    kn: 'ಸಲ್ಲಿಸಲಾಗಿದೆ ➔ ನಾಗರಿಕ ದೃಢೀಕೃತ',
    hi: 'जमा किया गया ➔ नागरिक सत्यापित',
    ta: 'சமர்ப்பிக்கப்பட்டது ➔ சரிபார்க்கப்பட்டது',
    te: 'సమర్పించబడింది ➔ ధృవీకరించబడింది',
    ml: 'സമർപ്പിച്ചു ➔ സ്ഥിരീകരിച്ചു',
    en: 'Submitted ➔ Citizen-Verified'
  },
  'submitted -> citizen-verified': {
    kn: 'ಸಲ್ಲಿಸಲಾಗಿದೆ ➔ ನಾಗರಿಕ ದೃಢೀಕೃತ',
    hi: 'जमा किया गया ➔ नागरिक सत्यापित',
    ta: 'சமர்ப்பிக்கப்பட்டது ➔ சரிபார்க்கப்பட்டது',
    te: 'సమర్పించబడింది ➔ ధృవీకరించబడింది',
    ml: 'സമർപ്പിച്ചു ➔ സ്ഥിരീകരിച്ചു',
    en: 'Submitted ➔ Citizen-Verified'
  },
  'ward officer triage': {
    kn: 'ವಾರ್ಡ್ ಅಧಿಕಾರಿ ಪರಿಶೀಲನೆ (ವರ್ಗೀಕರಣ)',
    hi: 'वार्ड अधिकारी द्वारा समीक्षा',
    ta: 'வார்டு அதிகாரி மதிப்பாய்வு',
    te: 'వార్డు అధికారి పరిశీలన',
    ml: 'വാർഡ് ഓഫീസർ പരിശോധന',
    en: 'Ward Officer Triage'
  },
  'aee budget sanction': {
    kn: 'ಸಹಾಯಕ ಕಾರ್ಯಪಾಲಕ ಇಂಜಿನಿಯರ್ (AEE) ಅನುಮೋದನೆ',
    hi: 'सहायक कार्यपालक अभियंता (AEE) बजट स्वीकृति',
    ta: 'உதவி செயற்பொறியாளர் (AEE) நிதி அனுமதி',
    te: 'అసిస్టెంట్ ఎగ్జిక్యూటివ్ ఇంజనీర్ (AEE) బడ్జెట్ ఆమోదం',
    ml: 'അസിസ്റ്റന്റ് എക്സിക്യൂട്ടീവ് എഞ്ചിനീയർ (AEE) ഫണ്ട് അനുമതി',
    en: 'AEE Budget Sanction'
  },
  'sub-division engineering execution': {
    kn: 'ಉಪ-ವಿಭಾಗೀಯ ಇಂಜಿನಿಯರಿಂಗ್ ಕಾಮಗಾರಿ',
    hi: 'उप-प्रभागीय इंजीनियरिंग कार्य निष्पादन',
    ta: 'துணை பிரிவு பொறியியல் வேலைப்பாடு',
    te: 'ఉప-విభాగ ఇంజనీరింగ్ పనుల అమలు',
    ml: 'സബ് ഡിവിഷണൽ എഞ്ചിനീയറിംഗ് നിർവ്വഹണം',
    en: 'Sub-Division Engineering Execution'
  },
  'ground photo corroboration attached to 3d digital twin': {
    kn: '3D ಡಿಜಿಟಲ್ ಟ್ವಿನ್‌ಗೆ ಸತ್ಯ ಪರಿಶೀಲನಾ ಫೋಟೋ ಲಗತ್ತಿಸಲಾಗಿದೆ',
    hi: '3D डिजिटल ट्विन से जमीनी साक्ष्य जोड़ा गया',
    ta: '3D டிஜிட்டல் ட்வினுடன் நேரடி புகைப்படம் இணைக்கப்பட்டது',
    te: '3D డిజిటల్ ట్విన్‌కు క్షేత్ర ఫోటో జతచేయబడింది',
    ml: '3D ഡിജിറ്റൽ ട്വിനിൽ ഗ്രൗണ്ട് ഫോട്ടോ ചേർത്തു',
    en: 'Ground photo corroboration attached to 3D Digital Twin'
  },
  'audited & escalated for budget approval': {
    kn: 'ಪರಿಶೀಲಿಸಿ ಬಜೆಟ್ ಮಂಜೂರಾತಿಗಾಗಿ ಮುಂದುವರಿಸಲಾಗಿದೆ',
    hi: 'सत्यापित और बजट मंजूरी के लिए भेजा गया',
    ta: 'மதிப்பாய்வு செய்யப்பட்டு நிதி ஒப்புதலுக்கு அனுப்பப்பட்டது',
    te: 'ఆడిట్ చేయబడి బడ్జెట్ ఆమోదానికి పంపబడింది',
    ml: 'പരിശോധിച്ച് ഫണ്ട് അംഗീകാരത്തിനായി സമർപ്പിച്ചു',
    en: 'Audited & escalated for budget approval'
  },
  'assistant executive engineer sanction pending': {
    kn: 'ಸಹಾಯಕ ಕಾರ್ಯಪಾಲಕ ಇಂಜಿನಿಯರ್ ಮಂಜೂರಾತಿ ಬಾಕಿ',
    hi: 'सहायक कार्यपालक अभियंता की मंजूरी प्रतीक्षारत',
    ta: 'உதவி செயற்பொறியாளர் ஒப்புதல் நிலுவையில்',
    te: 'అసిస్టెంట్ ఎగ్జిక్యూటివ్ ఇంజనీర్ ఆమోదం పెండింగ్‌లో',
    ml: 'അസിസ്റ്റന്റ് എക്സിക്യൂട്ടീവ് എഞ്ചിനീയറുടെ അനുമതി കാത്തിരിക്കുന്നു',
    en: 'Assistant Executive Engineer Sanction Pending'
  },
  'sub-division engineering department assigned for execution': {
    kn: 'ದುರಸ್ತಿ ಕಾರ್ಯಕ್ಕೆ ಉಪ-ವಿಭಾಗೀಯ ಇಂಜಿನಿಯರಿಂಗ್ ನಿಯೋಜಿಸಲಾಗಿದೆ',
    hi: 'मरम्मत कार्य के लिए उप-प्रभागीय विभाग नियुक्त',
    ta: 'பழுதுபார்ப்பு பணிகளுக்கு துணை பிரிவு நியமிக்கப்பட்டது',
    te: 'మరమ్మతు పనులకు ఉప విభాగం కేటాయించబడింది',
    ml: 'അറ്റകുറ്റപ്പണിക്ക് സബ് ഡിവിഷനെ ചുമതലപ്പെടുത്തി',
    en: 'Sub-Division Engineering Department assigned for execution'
  },
  'under review': {
    kn: 'ಪರಿಶೀಲನೆಯಲ್ಲಿದೆ',
    hi: 'समीक्षाधीन',
    ta: 'பரிசீலனையில் உள்ளது',
    te: 'పరిశీలనలో ఉంది',
    ml: 'പരിശോധനയിലാണ്',
    en: 'Under Review'
  },
  'pending closure': {
    kn: 'ಮುಕ್ತಾಯ ಬಾಕಿ',
    hi: 'समापन लंबित',
    ta: 'முடிவு நிலுவையில்',
    te: 'ముగింపు పెండింగ్‌లో',
    ml: 'പൂർത്തിയാക്കൽ ബാക്കി',
    en: 'Pending Closure'
  },
  'resolved': {
    kn: 'ಪರಿಹರಿಸಲಾಗಿದೆ',
    hi: 'समाधान हो गया',
    ta: 'தீர்க்கப்பட்டது',
    te: 'పరిష్కరించబడింది',
    ml: 'പരിഹരിച്ചു',
    en: 'Resolved'
  },
  'remediated': {
    kn: 'ದುರಸ್ತಿ ಪೂರ್ಣಗೊಂಡಿದೆ',
    hi: 'मरम्मत पूर्ण',
    ta: 'பழுதுபார்க்கப்பட்டது',
    te: 'మరమ్మతు పూర్తయింది',
    ml: 'അറ്റകുറ്റപ്പണി പൂർത്തിയായി',
    en: 'Remediated'
  },
  'view wallet': {
    kn: 'ವಾಲೆಟ್ ನೋಡಿ',
    hi: 'वॉलेट देखें',
    ta: 'வாலட் காண்க',
    te: 'వాలెట్ చూడండి',
    ml: 'വാലറ്റ് കാണുക',
    en: 'View Wallet'
  },
  'report an issue now': {
    kn: 'ಈಗಲೇ ದೂರು ದಾಖಲಿಸಿ',
    hi: 'अभी समस्या दर्ज करें',
    ta: 'இப்போது புகார் அளிக்கவும்',
    te: 'ఇప్పుడే ఫిర్యాదు చేయండి',
    ml: 'ഇപ്പോൾ പരാതിപ്പെടുക',
    en: 'Report an Issue Now'
  },
  'civic resolution closed & verified!': {
    kn: 'ಸಾರ್ವಜನಿಕ ಸಮಸ್ಯೆ ಪರಿಹರಿಸಲಾಗಿದೆ & ದೃಢೀಕರಿಸಲಾಗಿದೆ!',
    hi: 'समस्या का समाधान व सत्यापन पूर्ण!',
    ta: 'குறைபாடு சரிசெய்யப்பட்டு உறுதிப்படுத்தப்பட்டது!',
    te: 'సమస్య పరిష్కరించబడింది & ధృవీకరించబడింది!',
    ml: 'പരാതി പരിഹരിച്ച് സ്ഥിരീകരിച്ചു!',
    en: 'Civic Resolution Closed & Verified!'
  },
  'admin inspected & verified repair. +30 karma credited.': {
    kn: 'ಅಧಿಕಾರಿಗಳು ದುರಸ್ತಿಯನ್ನು ಪರಿಶೀಲಿಸಿದ್ದಾರೆ. +30 ಕರ್ಮ ಅಂಕಗಳು ಜಮೆಯಾಗಿವೆ.',
    hi: 'अधिकारी ने मरम्मत का निरीक्षण किया। +30 कर्म अंक जोड़े गए।',
    ta: 'அதிகாரி பழுதுபார்ப்பை சரிபார்த்தார். +30 கர்மா வரவு வைக்கப்பட்டது.',
    te: 'అధికారులు మరమ్మతులను పరిశీలించారు. +30 కర్మ పాయింట్లు జమయ్యాయి.',
    ml: 'അധികൃതർ അറ്റകുറ്റപ്പണി പരിശോധിച്ചു. +30 കർമ്മ ക്രെഡിറ്റ് ആയി.',
    en: 'Admin inspected & verified repair. +30 Karma credited.'
  },
  '⏳ +30 karma reward pending': {
    kn: '⏳ +30 ಕರ್ಮ ಬಹುಮಾನ ಬಾಕಿ',
    hi: '⏳ +30 कर्म अंक लंबित',
    ta: '⏳ +30 கர்மா வெகுமதி நிலுவையில்',
    te: '⏳ +30 కర్మ పాయింట్లు పెండింగ్‌లో',
    ml: '⏳ +30 കർമ്മ പോയിന്റുകൾ ബാക്കി',
    en: '⏳ +30 Karma Reward Pending'
  },
  'unlocked after municipal admin inspects, verifies, & closes this issue.': {
    kn: 'ಪುರಸಭೆ ಆಡಳಿತವು ಪರಿಶೀಲಿಸಿ, ದೃಢೀಕರಿಸಿ ಮುಕ್ತಾಯಗೊಳಿಸಿದ ನಂತರ ಕ್ರೆಡಿಟ್ ಆಗುತ್ತದೆ.',
    hi: 'नगरपालिका द्वारा निरीक्षण, सत्यापन और बंद करने के बाद अनलॉक होगा।',
    ta: 'நகராட்சி நிர்வாகம் ஆய்வு செய்து முடித்த பின் வழங்கப்படும்.',
    te: 'మున్సిపల్ అధికారులు తనిఖీ చేసి ముగించిన తర్వాత లభిస్తాయి.',
    ml: 'മുനിസിപ്പൽ അഡ്മിൻ പരിശോധിച്ച് പൂർത്തിയാക്കിയ ശേഷം ലഭിക്കും.',
    en: 'Unlocked after Municipal Admin inspects, verifies, & closes this issue.'
  },

  // Button actions in modals
  'tap to open survey window & refine flag (karma pending)': {
    kn: 'ದೂರು ಪರಿಶೀಲಿಸಿ & ದೃಢೀಕರಿಸಿ (ಕರ್ಮ ಅಂಕಗಳು ಲಭ್ಯ)',
    hi: 'शिकायत की पुष्टि करें व दर्ज करें (कर्म अंक लंबित)',
    ta: 'குறையை சரிபார்த்து உறுதிப்படுத்தவும்',
    te: 'సమస్యను పరిశీలించి ధృవీకరించండి',
    ml: 'പരാതി പരിശോധിച്ച് സ്ഥിരീകരിക്കുക',
    en: 'Tap to Open Survey Window & Refine Flag (Karma Pending)'
  },
  'view citizen survey record & twin status': {
    kn: 'ದಾಖಲಾದ ದೂರು & ಡಿಜಿಟಲ್ ಟ್ವಿನ್ ಸ್ಥಿತಿ ನೋಡಿ',
    hi: 'दर्ज शिकायत और डिजिटल ट्विन स्थिति देखें',
    ta: 'பதிவு செய்யப்பட்ட புகார் மற்றும் நிலை காண்க',
    te: 'నమోదైన ఫిర్యాదు & ట్విన్ స్థితి చూడండి',
    ml: 'രേഖപ്പെടുത്തിയ പരാതിയും നിലയും കാണുക',
    en: 'View Citizen Survey Record & Twin Status'
  },
  'submit survey flag & sync twin (karma pending)': {
    kn: 'ದೂರು ಸಲ್ಲಿಸಿ & ಟ್ವಿನ್‌ಗೆ ಸಿಂಕ್ ಮಾಡಿ',
    hi: 'शिकायत दर्ज करें व 3D ट्विन से जोड़ें',
    ta: 'புகாரை சமர்ப்பித்து இணைக்கவும்',
    te: 'ఫిర్యాదును సమర్పించి సమకాలీకరించండి',
    ml: 'പരാതി സമർപ്പിച്ച് സമന്വയിപ്പിക്കുക',
    en: 'Submit Survey Flag & Sync Twin (Karma Pending)'
  },
  'already submitted': {
    kn: 'ಈಗಾಗಲೇ ಸಲ್ಲಿಸಲಾಗಿದೆ',
    hi: 'पहले ही दर्ज किया जा चुका है',
    ta: 'ஏற்கனவே சமர்ப்பிக்கப்பட்டது',
    te: 'ఇప్పటికే సమర్పించబడింది',
    ml: 'ഇതിനകം സമർപ്പിച്ചു',
    en: 'Already Submitted'
  },
  'open in municipal triage queue ➔': {
    kn: 'ಪುರಸಭೆ ಪರಿಶೀಲನಾ ಸರತಿಯಲ್ಲಿ ನೋಡಿ ➔',
    hi: 'नगरपालिका समीक्षा कतार में देखें ➔',
    ta: 'நகராட்சி பரிசீலனை வரிசையில் காண்க ➔',
    te: 'మున్సిపల్ పరిశీలన క్యూలో చూడండి ➔',
    ml: 'മുനിസിപ്പൽ പരിശോധനാ ക്യൂവിൽ കാണുക ➔',
    en: 'Open in Municipal Triage Queue ➔'
  },
  'cancel': {
    kn: 'ರದ್ದುಮಾಡಿ',
    hi: 'रद्द करें',
    ta: 'ரத்துசெய்',
    te: 'రద్దు చేయండి',
    ml: 'റദ്ദാക്കുക',
    en: 'Cancel'
  },
  'close': {
    kn: 'ಮುಚ್ಚಿ',
    hi: 'बंद करें',
    ta: 'மூடு',
    te: 'మూసివేయి',
    ml: 'അടയ്ക്കുക',
    en: 'Close'
  },

  // Open-Vocabulary / YOLO / Infrastructure objects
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
    ml: 'റോഡ് സൈൻബോർഡ്',
    en: 'Corridor Signboard Fixture'
  },
  'billboard': {
    kn: 'ವಾಣಿಜ್ಯ ಜಾಹೀರಾತು ಫಲಕ',
    hi: 'व्यावसायिक होर्डिंग / बिलबोर्ड',
    ta: 'விளம்பர பலகை',
    te: 'వాణిజ్య ప్రకటనల బోర్డు',
    ml: 'പരസ്യ ബോർഡ്',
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
    kn: 'ಭಾರಿ ಸರಕು ವಾಹನ / ಲಾರಿ',
    hi: 'भारी वाणिज्यिक वाहन (ट्रक)',
    ta: 'சரக்கு லாரி',
    te: 'భారీ సరుకు రవాణా వాహనం',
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
    en: 'Two-Wheeler Traffic'
  },
  'bicycle': {
    kn: 'ಸೈಕಲ್ ಸವಾರ',
    hi: 'साइकिल चालक',
    ta: 'சைக்கிள்',
    te: 'సైకిల్',
    ml: 'സൈക്കിൾ',
    en: 'Cyclist / Active Mobility'
  },
  'drain cover': {
    kn: 'ಚರಂಡಿ ಮುಚ್ಚಳ',
    hi: 'नाली का ढक्कन',
    ta: 'வடிகால் மூடி',
    te: 'కాలువ మూత',
    ml: 'ഓട മൂടി',
    en: 'Stormwater Drain Cover Fixture'
  },
  'circular drain': {
    kn: 'ಗುಂಡಗಿನ ಮ್ಯಾನ್‌ಹೋಲ್ ಮುಚ್ಚಳ',
    hi: 'गोल मैनहोल ढक्कन',
    ta: 'வட்ட கழிவுநீர் தொட்டி மூடி',
    te: 'గుండ్రని మ్యాన్‌హోల్ మూత',
    ml: 'വൃത്താകൃതിയിലുള്ള മാൻഹോൾ മൂടി',
    en: 'Inspection Chamber Utility Cover'
  },
  'storm drain': {
    kn: 'ಮಳೆನೀರು ಚರಂಡಿ ಇನ್ಲೆಟ್',
    hi: 'वर्षा जल निकासी नाली',
    ta: 'மழைநீர் வடிகால்',
    te: 'వర్షపు నీటి కాలువ',
    ml: 'മഴവെള്ള ഡ്രെയിനേജ്',
    en: 'Stormwater Drainage Inlet'
  },
  'garbage': {
    kn: 'ಘನತ್ಯಾಜ್ಯ / ಕಸದ ರಾಶಿ',
    hi: 'सड़क किनारे कचरा',
    ta: 'திடக்கழிவு / குப்பை',
    te: 'ఘన వ్యర్థాలు / చెత్త',
    ml: 'ഖരമാലിന്യം',
    en: 'Roadside Solid Waste / Litter'
  },
  'litter': {
    kn: 'ರಸ್ತೆ ಬದಿಯ ತ್ಯಾಜ್ಯ',
    hi: 'सड़क पर बिखरा कचरा',
    ta: 'சாலையோர குப்பைகள்',
    te: 'రోడ్డు పక్కన చెత్త',
    ml: 'റോഡരികിലെ മാലിന്യം',
    en: 'Carriageway Litter / Debris'
  },
  'waste pile': {
    kn: 'ಕಸದ ರಾಶಿ ಸಂಗ್ರಹ',
    hi: 'कचरे का ढेर',
    ta: 'குப்பை குவியல்',
    te: 'చెత్త కుప్ప',
    ml: 'മാലിന്യക്കൂമ്പാരം',
    en: 'Solid Waste Accumulation'
  },
  'debris': {
    kn: 'ರಸ್ತೆ ಕಟ್ಟಡ ಅವಶೇಷ / ಮಣ್ಣು',
    hi: 'सड़क का मलबा / रोड़ा',
    ta: 'கட்டுமான இடிபாடுகள்',
    te: 'నిర్మాణ వ్యర్థాలు',
    ml: 'നിർമ്മാണ അവശിഷ്ടങ്ങൾ',
    en: 'Corridor Shoulder Debris'
  },
  'road crack': {
    kn: 'ಡಾಂಬರು ರಸ್ತೆ ಬಿರುಕು',
    hi: 'सड़क की दरार',
    ta: 'சாலை விரிசல்',
    te: 'రోడ్డు పగులు',
    ml: 'റോഡ് വിള്ളൽ',
    en: 'Asphalt Longitudinal Fracture'
  },
  'fence': {
    kn: 'ರಸ್ತೆ ಬದಿಯ ಬೇಲಿ',
    hi: 'सड़क किनारे की बाड़',
    ta: 'சாலை ஓர வேலி',
    te: 'రోడ్డు పక్క కంచె',
    ml: 'റോഡരികിലെ വേലി',
    en: 'Perimeter Corridor Fence'
  },
  'person': {
    kn: 'ವ್ಯಕ್ತಿ / ಸಮೀಕ್ಷಕ',
    hi: 'व्यक्ति / सर्वेक्षक',
    ta: 'நபர் / ஆய்வாளர்',
    te: 'వ్యక్తి / సర్వేయర్',
    ml: 'വ്യക്തി / സർവേയർ',
    en: 'Survey Operator / Person'
  },
  'pedestrian': {
    kn: 'ಪಾದಚಾರಿ ನಾಗರಿಕ',
    hi: 'पैदल यात्री / नागरिक',
    ta: 'பாதசாரி',
    te: 'పాదచారి',
    ml: 'കാൽനടയാത്രക്കാരൻ',
    en: 'Pedestrian / Citizen'
  },

  // Severities
  'critical': {
    kn: 'ಅತ್ಯಂತ ತುರ್ತು (Critical)',
    hi: 'अत्यंत गंभीर (Critical)',
    ta: 'மிகவும் அவசரம் (Critical)',
    te: 'అత్యంత తీవ్రమైనది (Critical)',
    ml: 'അടിയന്തിരം (Critical)',
    en: 'Critical'
  },
  'high': {
    kn: 'ಹೆಚ್ಚಿನ ಆದ್ಯತೆ (High)',
    hi: 'उच्च प्राथमिकता (High)',
    ta: 'அதிக முன்னுரிமை (High)',
    te: 'అధిక ప్రాధాన్యత (High)',
    ml: 'ഉയർന്ന മുൻഗണന (High)',
    en: 'High'
  },
  'moderate': {
    kn: 'ಮಧ್ಯಮ ಆದ್ಯತೆ (Moderate)',
    hi: 'मध्यम प्राथमिकता (Moderate)',
    ta: 'நடுத்தர முன்னுரிமை (Moderate)',
    te: 'మధ్యస్థ ప్రాధాన్యత (Moderate)',
    ml: 'ഇടത്തരം മുൻഗണന (Moderate)',
    en: 'Moderate'
  },
  'attention': {
    kn: 'ಗಮನಿಸಿ (Attention)',
    hi: 'ध्यान देने योग्य (Attention)',
    ta: 'கவனிக்கப்பட வேண்டியது (Attention)',
    te: 'గమనించదగినది (Attention)',
    ml: 'ശ്രദ്ധിക്കുക (Attention)',
    en: 'Attention'
  },
  'low': {
    kn: 'ಸಾಮಾನ್ಯ (Low)',
    hi: 'सामान्य (Low)',
    ta: 'குறைந்த முன்னுரிமை (Low)',
    te: 'సాధారణ (Low)',
    ml: 'സാധാരണ (Low)',
    en: 'Low'
  },

  // Categories
  'road_surface': {
    kn: 'ರಸ್ತೆ ಮೇಲ್ಮೈ',
    hi: 'सड़क की सतह',
    ta: 'சாலை மேற்பரப்பு',
    te: 'రోడ్డు ఉపరితలం',
    ml: 'റോഡ് ഉപരിതലം',
    en: 'Road Surface'
  },
  'encroachment': {
    kn: 'ಅನಧಿಕೃತ ಒತ್ತುವರಿ',
    hi: 'अवैध अतिक्रमण',
    ta: 'ஆக்கிரமிப்பு',
    te: 'అక్రమ ఆక్రమణ',
    ml: 'കയ്യേറ്റം',
    en: 'Encroachment'
  },
  'solid_waste': {
    kn: 'ಘನತ್ಯಾಜ್ಯ ನಿರ್ವಹಣೆ',
    hi: 'ठोस अपशिष्ट',
    ta: 'திடக்கழிவு மேலாண்மை',
    te: 'ఘన వ్యర్థాల నిర్వహణ',
    ml: 'ഖരമാലിന്യ സംസ്കരണം',
    en: 'Solid Waste'
  },
  'underground_utility': {
    kn: 'ಭೂಗತ ಸಾರ್ವಜನಿಕ ಸೌಲಭ್ಯ',
    hi: 'भूमिगत उपयोगिता / सीवर',
    ta: 'நிலத்தடி பயன்பாடுகள்',
    te: 'భూగర్భ ప్రజా వినియోగ లైన్లు',
    ml: 'ഭൂഗർഭ യൂട്ടിലിറ്റി',
    en: 'Underground Utility'
  },
  'storm_drain': {
    kn: 'ಮಳೆನೀರು ಚರಂಡಿ',
    hi: 'तूफानी नाला (ड्रेनेज)',
    ta: 'மழைநீர் வடிகால்',
    te: 'వాన నీటి డ్రైనేజీ',
    ml: 'മഴവെള്ള ഡ്രെയിനേജ്',
    en: 'Storm Drain'
  },
  'traffic_flow': {
    kn: 'ಟ್ರಾಫಿಕ್ ವಾಹನ ಸಂಚಾರ',
    hi: 'यातायात संचलन',
    ta: 'போக்குவரத்து இயக்கம்',
    te: 'ట్రాఫిక్ కదలిక',
    ml: 'ട്രാഫിക് പ്രവാഹം',
    en: 'Traffic Flow'
  },
  'infrastructure': {
    kn: 'ನಾಗರಿಕ ಮೂಲಸೌಕರ್ಯ',
    hi: 'नागरिक बुनियादी ढांचा',
    ta: 'உள்கட்டமைப்பு',
    te: 'పౌర మౌలిక సదుపాయాలు',
    ml: 'നഗര അടിസ്ഥാന സൗകര്യങ്ങൾ',
    en: 'Civic Infrastructure'
  },

  // Telemetry, HUD & Keyframe Inspection
  'conf:': {
    kn: 'ವಿಶ್ವಾಸಾರ್ಹತೆ:',
    hi: 'सटीकता:',
    ta: 'நம்பகத்தன்மை:',
    te: 'ఖచ్చితత్వం:',
    ml: 'കൃത്യത:',
    en: 'CONF:'
  },
  'anomaly:': {
    kn: 'ವ್ಯತ್ಯಯ ಅಂಕ:',
    hi: 'विसंगति स्कोर:',
    ta: 'முரண்பாடு மதிப்பு:',
    te: 'క్రమరాహిత్య స్కోర్:',
    ml: 'അപാകത സ്കോർ:',
    en: 'ANOMALY:'
  },
  'objects tagged': {
    kn: 'ವಸ್ತುಗಳನ್ನು ಗುರುತಿಸಲಾಗಿದೆ',
    hi: 'वस्तुएं चिह्नित',
    ta: 'பொருட்கள் குறிக்கப்பட்டன',
    te: 'వస్తువులు గుర్తించబడ్డాయి',
    ml: 'വസ്തുക്കൾ കണ്ടെത്തി',
    en: 'Objects Tagged'
  },
  'subject proximity:': {
    kn: 'ವಸ್ತು ಸಾಮೀಪ್ಯ:',
    hi: 'वस्तु से दूरी:',
    ta: 'பொருளின் தூரம்:',
    te: 'వస్తువు సామీప్యం:',
    ml: 'വസ്തുവിന്റെ അകലം:',
    en: 'Subject Proximity:'
  },
  'stationary view': {
    kn: 'ಸ್ಥಿರ ಕ್ಯಾಮೆರಾ ನೋಟ',
    hi: 'स्थिर कैमरा दृश्य',
    ta: 'நிலையான கேமரா காட்சி',
    te: 'స్థిర కెమెరా వీక్షణ',
    ml: 'സ്ഥിര ക്യാമറ കാഴ്ച',
    en: 'Stationary View'
  },
  'keyframe inspection (stationary footage)': {
    kn: 'ಕೀಫ್ರೇಮ್ ತಪಾಸಣೆ (ಸ್ಥಿರ ವಿಡಿಯೋ)',
    hi: 'कीफ्रेम निरीक्षण (स्थिर फुटेज)',
    ta: 'கீபிரேம் ஆய்வு (நிலையான காட்சி)',
    te: 'కీఫ్రేమ్ తనిఖీ (స్థిర దృశ్యం)',
    ml: 'കീഫ്രെയിം പരിശോധന (നിശ്ചല ദൃശ്യം)',
    en: 'KEYFRAME INSPECTION (STATIONARY FOOTAGE)'
  },
  'video keyframe scrubber (slide selector)': {
    kn: 'ವಿಡಿಯೋ ಕೀಫ್ರೇಮ್ ಸ್ಕ್ರಬ್ಬರ್ (ಸ್ಲೈಡ್ ಆಯ್ಕೆ)',
    hi: 'वीडियो कीफ्रेम स्क्रबर (स्लाइड चयन)',
    ta: 'வீடியோ கீபிரேம் ஸ்க்ரப்பர் (ஸ்லைடு தேர்வு)',
    te: 'వీడియో కీఫ్రేమ్ స్క్రబ్బర్',
    ml: 'വീഡിയോ കീഫ്രെയിം സ്ക്രബ്ബർ',
    en: 'VIDEO KEYFRAME SCRUBBER (SLIDE SELECTOR)'
  },
  'objects detected on active keyframe': {
    kn: 'ಸಕ್ರಿಯ ಕೀಫ್ರೇಮ್‌ನಲ್ಲಿ ಪತ್ತೆಯಾದ ವಸ್ತುಗಳು',
    hi: 'सक्रिय कीफ्रेम पर पहचानी गई वस्तुएं',
    ta: 'தற்போதைய பிரேமில் கண்டறியப்பட்ட பொருட்கள்',
    te: 'యాక్టివ్ కీఫ్రేమ్‌లో గుర్తించిన వస్తువులు',
    ml: 'സജീവ ഫ്രെയിമിൽ കണ്ടെത്തിയ വസ്തുക്കൾ',
    en: 'Objects Detected on Active Keyframe'
  },
  'defect attributes & photogrammetry': {
    kn: 'ದೋಷ ಲಕ್ಷಣಗಳು ಮತ್ತು ಫೋಟೋಗ್ರಾಮೆಟ್ರಿ',
    hi: 'दोष विशेषताएँ एवं फोटोग्रामेट्री',
    ta: 'குறைபாட்டின் பண்புகள் மற்றும் அளவீடு',
    te: 'లోప లక్షణాలు మరియు ఫోటోగ్రామెట్రీ',
    ml: 'തകരാർ സവിശേഷതകളും ഫോട്ടോഗ്രാമെട്രിയും',
    en: 'Defect Attributes & Photogrammetry'
  },
  'est:': {
    kn: 'ಅಂದಾಜು:',
    hi: 'अनुमानित:',
    ta: 'மதிப்பிடப்பட்ட:',
    te: 'అంచనా:',
    ml: 'കണക്കാക്കിയത്:',
    en: 'Est:'
  },
  'within 24h': {
    kn: '24 ಗಂಟೆಗಳ ಒಳಗೆ',
    hi: '24 घंटे के भीतर',
    ta: '24 மணி நேரத்திற்குள்',
    te: '24 గంటల్లోగా',
    ml: '24 മണിക്കൂറിനുള്ളിൽ',
    en: 'Within 24h'
  },
  'within 48h': {
    kn: '48 ಗಂಟೆಗಳ ಒಳಗೆ',
    hi: '48 घंटे के भीतर',
    ta: '48 மணி நேரத்திற்குள்',
    te: '48 గంటల్లోగా',
    ml: '48 മണിക്കൂറിനുള്ളിൽ',
    en: 'Within 48h'
  },
  'add or refine details': {
    kn: 'ವಿವರಗಳನ್ನು ಸೇರಿಸಿ ಅಥವಾ ತಿದ್ದಿ',
    hi: 'विवरण जोड़ें या सुधारें',
    ta: 'விவரங்களை சேர்க்க அல்லது திருத்த',
    te: 'వివరాలను జోడించండి లేదా సవరించండి',
    ml: 'വിശദാംശങ്ങൾ ചേർക്കുക',
    en: 'Add or refine details'
  },
  'syncs to 3d twin': {
    kn: '3D ಟ್ವಿನ್‌ಗೆ ಸಿಂಕ್ ಆಗುತ್ತದೆ',
    hi: '3D ट्विन से सिंक होता है',
    ta: '3D ட்வினுடன் இணைகிறது',
    te: '3D ట్విన్‌కు సింక్ అవుతుంది',
    ml: '3D ട്വിനിലേക്ക് സമന്വയിപ്പിക്കുന്നു',
    en: 'Syncs to 3D Twin'
  },

  // Object Detection Labels from YOLO & Gemini Vision
  'survey operator / person': {
    kn: 'ಸರ್ವೇ ಅಧಿಕಾರಿ / ವ್ಯಕ್ತಿ',
    hi: 'सर्वेक्षण ऑपरेटर / नागरिक',
    ta: 'கள ஆய்வாளர் / நபர்',
    te: 'సర్వే అధికారి / వ్యక్తి',
    ml: 'സർവേ ഉദ്യോഗസ്ഥൻ / വ്യക്തി',
    en: 'Survey Operator / Person'
  },
  'perimeter banner / signage': {
    kn: 'ಬ್ಯಾನರ್ / ಜಾಹೀರಾತು ಫಲಕ',
    hi: 'बैनर / साइन बोर्ड',
    ta: 'பதாகை / விளம்பர பலகை',
    te: 'బ్యానర్ / సైన్ బోర్డు',
    ml: 'ബാനർ / പരസ്യ ബോർഡ്',
    en: 'Perimeter Banner / Signage'
  },
  'corridor advertisement banner': {
    kn: 'ಅನಧಿಕೃತ ಜಾಹೀರಾತು ಬ್ಯಾನರ್',
    hi: 'अवैध विज्ञापन बैनर',
    ta: 'விளம்பர பதாகை',
    te: 'ప్రకటనల బ్యానర్',
    ml: 'പരസ്യ ബാനർ',
    en: 'Corridor Advertisement Banner'
  },
  'corridor signboard fixture': {
    kn: 'ರಸ್ತೆ ಸೂಚನಾ ಫಲಕ',
    hi: 'सड़क संकेत पट्ट',
    ta: 'சாலை தகவல் பலகை',
    te: 'రోడ్డు సమాచార బోర్డు',
    ml: 'റോഡ് സൂചനാ ബോർഡ്',
    en: 'Corridor Signboard Fixture'
  },
  'commercial billboard': {
    kn: 'ವಾಣಿಜ್ಯ ಜಾಹೀರಾತು ಫಲಕ',
    hi: 'वाणिज्यिक बिलबोर्ड',
    ta: 'வணிக விளம்பர பலகை',
    te: 'వాణిజ్య బిల్‌బోర్డ్',
    ml: 'വാണിജ്യ ബിൽബോർഡ്',
    en: 'Commercial Billboard'
  },
  'notice / poster fixture': {
    kn: 'ಅನಧಿಕೃತ ಪೋಸ್ಟರ್',
    hi: 'पोस्टर / सूचना',
    ta: 'சுவரொட்டி',
    te: 'పోస్టర్ / ప్రకటన',
    ml: 'പോസ്റ്റർ',
    en: 'Notice / Poster Fixture'
  },
  'transit vehicle (auto-rickshaw)': {
    kn: 'ಸಾರಿಗೆ ವಾಹನ (ಆಟೋ ರಿಕ್ಷಾ)',
    hi: 'ऑटो रिक्शा',
    ta: 'ஆட்டோ ரிக்ஷா',
    te: 'ఆటో రిక్షా',
    ml: 'ഓട്ടോറിക്ഷ',
    en: 'Transit Vehicle (Auto-Rickshaw)'
  },
  'transit corridor vehicle': {
    kn: 'ಸಂಚಾರ ವಾಹನ',
    hi: 'यातायात वाहन',
    ta: 'போக்குவரத்து வாகனம்',
    te: 'రవాణా వాహనం',
    ml: 'ഗതാഗത വാഹനം',
    en: 'Transit Corridor Vehicle'
  },
  'transit vehicle (car)': {
    kn: 'ಸಾರಿಗೆ ವಾಹನ (ಕಾರು)',
    hi: 'कार',
    ta: 'கார்',
    te: 'కారు',
    ml: 'കാർ',
    en: 'Transit Vehicle (Car)'
  },
  'commercial logistics vehicle': {
    kn: 'ವಾಣಿಜ್ಯ ಸರಕು ಸಾಗಣೆ ವಾಹನ',
    hi: 'व्यावसायिक वाहन / ट्रक',
    ta: 'சரக்கு வாகனம்',
    te: 'సరుకు రవాణా వాహనం',
    ml: 'ചരക്ക് വാഹനം',
    en: 'Commercial Logistics Vehicle'
  },
  'public transit bus': {
    kn: 'ಸಾರ್ವಜನಿಕ ಸಾರಿಗೆ ಬಸ್',
    hi: 'सार्वजनिक बस',
    ta: 'பொதுப் போக்குவரத்து பேருந்து',
    te: 'ప్రజా రవాణా బస్సు',
    ml: 'കെ.എസ്.ആർ.ടി.സി / പൊതു ബസ്',
    en: 'Public Transit Bus'
  },
  'two-wheeler traffic flow': {
    kn: 'ದ್ವಿಚಕ್ರ ವಾಹನ ಸಂಚಾರ',
    hi: 'दोपहिया यातायात',
    ta: 'இருசக்கர வாகனப் போக்குவரத்து',
    te: 'ద్విచక్ర వాహన రద్దీ',
    ml: 'ഇരുചക്ര വാഹന ഗതാഗതം',
    en: 'Two-Wheeler Traffic Flow'
  },
  'cyclist / active mobility': {
    kn: 'ಸೈಕಲ್ ಸವಾರ',
    hi: 'साइकिल चालक',
    ta: 'மிதிவண்டி ஓட்டுநர்',
    te: 'సైకిలిస్ట్',
    ml: 'സൈക്കിൾ യാത്രികൻ',
    en: 'Cyclist / Active Mobility'
  },
  'underground utility inspection cover': {
    kn: 'ಭೂಗತ ಮ್ಯಾನ್‌ಹೋಲ್ / ಚೇಂಬರ್ ಮುಚ್ಚಳ',
    hi: 'भूमिगत मैनहोल ढक्कन',
    ta: 'நிலத்தடி கழிவுநீர் தொட்டி மூடி',
    te: 'భూగర్భ మ్యాన్‌హోల్ మూత',
    ml: 'ഭൂഗർഭ മാൻഹോൾ മൂടി',
    en: 'Underground Utility Inspection Cover'
  },
  'stormwater drain cover fixture': {
    kn: 'ಮಳೆನೀರು ಚರಂಡಿ ಮುಚ್ಚಳ',
    hi: 'तूफानी नाली का ढक्कन',
    ta: 'மழைநீர் வடிகால் மூடி',
    te: 'వాన నీటి డ్రైన్ మూత',
    ml: 'മഴവെള്ള ഓട മൂടി',
    en: 'Stormwater Drain Cover Fixture'
  },
  'inspection chamber utility cover': {
    kn: 'ತಪಾಸಣಾ ಚೇಂಬರ್ ಮುಚ್ಚಳ',
    hi: 'निरीक्षण कक्ष ढक्कन',
    ta: 'ஆய்வு தொட்டி மூடி',
    te: 'తనిఖీ ఛాంబర్ మూత',
    ml: 'പരിശോധനാ ചേമ്പർ മൂടി',
    en: 'Inspection Chamber Utility Cover'
  },
  'stormwater drainage inlet': {
    kn: 'ಮಳೆನೀರು ಚರಂಡಿ ಪ್ರವೇಶದ್ವಾರ',
    hi: 'जल निकासी इनलेट',
    ta: 'வடிகால் நுழைவுவாய்',
    te: 'డ్రైనేజీ ఇన్‌లెట్',
    ml: 'ഡ്രെയിനേജ് ഇൻലെറ്റ്',
    en: 'Stormwater Drainage Inlet'
  },
  'roadside solid waste / litter': {
    kn: 'ರಸ್ತೆಬದಿಯ ಘನತ್ಯಾಜ್ಯ / ಕಸದ ರಾಶಿ',
    hi: 'सड़क किनारे ठोस कचरा',
    ta: 'சாலை ஓர திடக்கழிவு',
    te: 'రోడ్డు పక్కన చెత్త కుప్ప',
    ml: 'റോഡരികിലെ ഖരമാലിന്യം',
    en: 'Roadside Solid Waste / Litter'
  },
  'carriageway litter / debris': {
    kn: 'ರಸ್ತೆಯ ಮೇಲಿನ ಕಸ / ತ್ಯಾಜ್ಯ',
    hi: 'सड़क पर बिखरा कचरा',
    ta: 'சாலையில் உள்ள குப்பை',
    te: 'రోడ్డుపై చెత్తాచెదారం',
    ml: 'റോഡിലെ അവശിഷ്ടങ്ങൾ',
    en: 'Carriageway Litter / Debris'
  },
  'solid waste accumulation': {
    kn: 'ಘನತ್ಯಾಜ್ಯ ಶೇಖರಣೆ',
    hi: 'ठोस अपशिष्ट संचय',
    ta: 'திடக்கழிவு தேக்கம்',
    te: 'ఘన వ్యర్థాల నిల్వ',
    ml: 'ഖരമാലിന്യ ശേഖരണം',
    en: 'Solid Waste Accumulation'
  },
  'corridor shoulder debris': {
    kn: 'ರಸ್ತೆ ಬದಿಯ ಭಗ್ನಾವಶೇಷ',
    hi: 'सड़क किनारे का मलबा',
    ta: 'சாலை ஓர இடிபாடுகள்',
    te: 'రోడ్డు పక్కన శిథిలాలు',
    ml: 'റോഡരികിലെ അവശിഷ്ടങ്ങൾ',
    en: 'Corridor Shoulder Debris'
  },
  'road surface cavity (pothole defect)': {
    kn: 'ರಸ್ತೆ ಮೇಲ್ಮೈ ಗುಂಡಿ (Pothole)',
    hi: 'सड़क का गड्ढा (Pothole)',
    ta: 'சாலை பள்ளம் (Pothole)',
    te: 'రోడ్డు గుంత (Pothole)',
    ml: 'റോഡിലെ കുഴി (Pothole)',
    en: 'Road Surface Cavity (Pothole Defect)'
  },
  'perimeter corridor fence': {
    kn: 'ರಸ್ತೆ ಬದಿಯ ತಡೆಗೋಡೆ / ಬೇಲಿ',
    hi: 'सड़क किनारे बाड़',
    ta: 'சாலை பாதுகாப்பு வேலி',
    te: 'రోడ్డు పక్కన కంచె',
    ml: 'റോഡരികിലെ വേലി',
    en: 'Perimeter Corridor Fence'
  },

  // Onboarding & Portal Gateway Selection
  'portal gateway': {
    kn: 'ಪೋರ್ಟಲ್ ಪ್ರವೇಶದ್ವಾರ',
    hi: 'पोर्टल प्रवेश द्वार',
    ta: 'போர்டல் நுழைவாயில்',
    te: 'పోర్టల్ ప్రవేశ ద్వారం',
    ml: 'പോർട്ടൽ കവാടം',
    en: 'Portal Gateway'
  },
  'step 2 of 2': {
    kn: 'ಹಂತ 2/2',
    hi: 'चरण 2/2',
    ta: 'படி 2/2',
    te: 'దశ 2/2',
    ml: 'ഘട്ടം 2/2',
    en: 'Step 2 of 2'
  },
  'select your portal': {
    kn: 'ನಿಮ್ಮ ಪ್ರವೇಶದ್ವಾರವನ್ನು ಆಯ್ಕೆಮಾಡಿ',
    hi: 'अपना पोर्टल चुनें',
    ta: 'உங்கள் போர்ட்டலைத் தேர்வுசெய்க',
    te: 'మీ పోర్టల్‌ను ఎంచుకోండి',
    ml: 'നിങ്ങളുടെ പോർട്ടൽ തിരഞ്ഞെടുക്കുക',
    en: 'Select Your Portal'
  },
  'choose your portal to enter urbansetu': {
    kn: 'ಮುಂದುವರಿಯಲು ನಿಮ್ಮ ಪೋರ್ಟಲ್ ಆಯ್ಕೆಮಾಡಿ',
    hi: 'अर्बनसेतु में प्रवेश करने के लिए अपना पोर्टल चुनें',
    ta: 'அர்பன்சேதுவுக்குள் நுழைய உங்கள் போர்ட்டலைத் தேர்வுசெய்க',
    te: 'అర్బన్‌సేతులోకి ప్రవేశించడానికి మీ పోర్టల్‌ను ఎంచుకోండి',
    ml: 'അർബൻസേതുവിലേക്ക് പ്രവേശിക്കാൻ നിങ്ങളുടെ പോർട്ടൽ തിരഞ്ഞെടുക്കുക',
    en: 'Choose your portal to enter UrbanSetu'
  },
  'normal user (citizen)': {
    kn: 'ಸಾಮಾನ್ಯ ಬಳಕೆದಾರ (ನಾಗರಿಕ)',
    hi: 'सामान्य उपयोगकर्ता (नागरिक)',
    ta: 'பொதுப் பயனர் (குடிமகன்)',
    te: 'సాధారణ వినియోగదారు (పౌరుడు)',
    ml: 'സാധാരണ ഉപയോക്താവ് (പൗരൻ)',
    en: 'Normal User (Citizen)'
  },
  'report civic issues, 2d defect map & track grievances': {
    kn: 'ದೂರು ನೋಂದಣಿ, 2D ಮ್ಯಾಪ್ ಹಾಗೂ ಲೈವ್ ಟ್ರ್ಯಾಕಿಂಗ್',
    hi: 'नागरिक समस्याएं दर्ज करें, 2D मैप व शिकायत ट्रैकिंग',
    ta: 'குடிமைப் பிரச்சனைகள் பதிவு, 2D வரைபடம் & நேரலை கண்காணிப்பு',
    te: 'పౌర సమస్యల నమోదు, 2D మ్యాప్ & ప్రత్యక్ష ట్రాకింగ్',
    ml: 'പരാതികൾ രജിസ്റ്റർ ചെയ്യുക, 2D മാപ്പും ലൈവ് ട്രാക്കിംഗും',
    en: 'Report civic issues, 2D defect map & track grievances'
  },
  'municipality staff (admin portal)': {
    kn: 'ನಗರಸಭೆ ಸಿಬ್ಬಂದಿ (ಅಡ್ಮಿನ್ ಪೋರ್ಟಲ್)',
    hi: 'नगरपालिका कर्मचारी (एडमिन पोर्टल)',
    ta: 'நகராட்சி ஊழியர்கள் (நிர்வாக போர்டல்)',
    te: 'మున్సిపల్ సిబ్బంది (అడ్మిన్ పోర్టల్)',
    ml: 'മുനിസിപ്പാലിറ്റി ജീവനക്കാർ (അഡ്മിൻ പോർട്ടൽ)',
    en: 'Municipality Staff (Admin Portal)'
  },
  '3d digital twin, triage command & contractor dispatch': {
    kn: '3D ಡಿಜಿಟಲ್ ಟ್ವಿನ್, ಟ್ರಯೇಜ್ ಹಾಗೂ ಗುತ್ತಿಗೆದಾರರ ನಿಯೋಜನೆ',
    hi: '3D डिजिटल ट्विन, ट्राइएज कमांड व ठेकेदार तैनाती',
    ta: '3D டிஜிட்டல் ட்வின், ஆய்வுக் கட்டளை & ஒப்பந்ததாரர் அனுப்புதல்',
    te: '3D డిజిటల్ ట్విన్, ట్రయాజ్ కమాండ్ & కాంట్రాక్టర్ల నియామకం',
    ml: '3D ഡിജിറ്റൽ ട്വിൻ, ട്രയേജ് കമാൻഡും കരാറുകാരുടെ വിന്യാസവും',
    en: '3D digital twin, triage command & contractor dispatch'
  },
  'you can easily switch between portals at any time': {
    kn: 'ಮೇಲಿನ ಬಟನ್ ಬಳಸಿ ನೀವು ಯಾವುದೇ ಸಮಯದಲ್ಲಿ ಪೋರ್ಟಲ್ ಬದಲಾಯಿಸಬಹುದು',
    hi: 'आप किसी भी समय शीर्ष बटन से आसानी से पोर्टल बदल सकते हैं',
    ta: 'மேலே உள்ள பொத்தானைப் பயன்படுத்தி எப்போது வேண்டுமானாலும் போர்ட்டலை மாற்றலாம்',
    te: 'ఎగువ బటన్ ఉపయోగించి మీరు ఎప్పుడైనా పోర్టల్‌ను మార్చవచ్చు',
    ml: 'മുകളിലെ ബട്ടൺ ഉപയോഗിച്ച് നിങ്ങൾക്ക് എപ്പോൾ വേണമെങ്കിലും പോർട്ടൽ മാറ്റാം',
    en: 'You can easily switch between portals at any time'
  },
  'public': {
    kn: 'ಸಾರ್ವಜನಿಕ',
    hi: 'सार्वजनिक',
    ta: 'பொது',
    te: 'ప్రజా',
    ml: 'പൊതുവായ',
    en: 'PUBLIC'
  },
  'official': {
    kn: 'ಅಧಿಕೃತ',
    hi: 'आधिकारिक',
    ta: 'அதிகாரப்பூர்வ',
    te: 'అధికారిక',
    ml: 'ഔദ്യോഗികം',
    en: 'OFFICIAL'
  },
};

/**
 * Returns localized term for any technical keyword in the given language.
 */
export function getTechnicalTerm(term: string | undefined | null, lang: string = 'en'): string {
  if (!term || lang === 'en') return term || '';

  const key = term.trim().toLowerCase();
  const directMatch = TECHNICAL_DICTIONARY[key] || TECHNICAL_DICTIONARY[term];
  if (directMatch && directMatch[lang as keyof TechnicalTermTranslation]) {
    return directMatch[lang as keyof TechnicalTermTranslation];
  }

  // Check substring matches, prioritizing longer, more specific phrases first
  const sortedEntries = Object.entries(TECHNICAL_DICTIONARY).sort((a, b) => b[0].length - a[0].length);
  for (const [dictKey, translations] of sortedEntries) {
    const dLower = dictKey.toLowerCase();
    if (dLower.length >= 3 && key.includes(dLower)) {
      const match = translations[lang as keyof TechnicalTermTranslation];
      if (match) return match;
    }
  }

  return term;
}
