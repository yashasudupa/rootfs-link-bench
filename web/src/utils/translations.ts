import { LanguageCode } from '../types';

export interface TranslationStrings {
  languageCode: string;
  welcomeTitle: string;
  welcomeSubtitle: string;
  chooseLanguage: string;
  continueBtn: string;

  // Home
  greeting: string;
  tagline: string;
  aiTitle: string;
  aiQuote: string;
  aiPromptDesc: string;
  askAiBtn: string;
  fileGrievance: string;
  mapPinSub: string;
  exploreCity: string;
  exploreSub: string;
  karmaWallet: string;
  petitions: string;
  brands: string;
  welfareTitle: string;
  exploreAll: string;
  activeGrievancesTitle: string;
  noActiveGrievances: string;
  fileGrievancePrompt: string;

  // Report / Grievance
  selectLocation: string;
  useMyGps: string;
  issueCategory: string;
  customCategoryPrompt: string;
  attachPhoto: string;
  liveCamera: string;
  fromGallery: string;
  submitBtn: string;

  // Navigation
  tabHome: string;
  tabExplore: string;
  tabTrack: string;
  tabWelfare: string;

  // Profile Screen
  profileTitle: string;
  editDetails: string;
  saveDetails: string;
  fullNameLabel: string;
  phoneLabel: string;
  emailLabel: string;
  wardLabel: string;
  citizenIdLabel: string;
  appLanguageSection: string;
  selectLanguagePrompt: string;
  karmaBalanceLabel: string;
  tierLabel: string;
  profileUpdatedToast: string;
  languageUpdatedToast: string;
  statsResolved: string;
  statsActive: string;
  statsUpvotes: string;

  // Welfare / Schemes Screen
  schemesTitle: string;
  schemesSubtitle: string;
  searchSchemes: string;
  allCategory: string;
  healthcareCategory: string;
  housingCategory: string;
  farmersCategory: string;
  checkEligibility: string;

  // Karma Wallet Screen
  walletTitle: string;
  walletSubtitle: string;
  redeemPoints: string;
  partnerRewards: string;

  // Tracking Screen
  trackingTitle: string;
  chatWithOfficer: string;
  shareIssue: string;

  // Spatial Explorer Screen
  spatialExplorer: string;
  map2d: string;
  twin3d: string;
}

export const translations: Record<LanguageCode, TranslationStrings> = {
  en: {
    languageCode: 'en',
    welcomeTitle: 'Welcome to',
    welcomeSubtitle: 'Your civic command centre for Bengaluru.',
    chooseLanguage: 'Choose your preferred language',
    continueBtn: 'Continue',

    greeting: 'Welcome',
    tagline: 'Your civic command centre for Bengaluru.',
    aiTitle: 'URBANSETU CIVIC AI',
    aiQuote: '"There is a broken streetlight near CMH Road."',
    aiPromptDesc: 'Ask any civic grievance, welfare scheme, or city query.',
    askAiBtn: 'Ask AI Sahayak',
    fileGrievance: 'File Grievance',
    mapPinSub: 'MAP PIN & FORM',
    exploreCity: 'Explore City',
    exploreSub: 'MAP & 3D TWIN',
    karmaWallet: 'Karma Wallet',
    petitions: 'Petitions',
    brands: 'Brands',
    welfareTitle: 'Welfare Schemes for You',
    exploreAll: 'EXPLORE ALL',
    activeGrievancesTitle: 'Active Grievance in Progress',
    noActiveGrievances: 'No Open Grievances',
    fileGrievancePrompt: "You haven't reported any civic complaints yet. Tap below to report an issue on the map.",

    selectLocation: 'Select Location on Map',
    useMyGps: 'Use My GPS',
    issueCategory: 'Issue Category',
    customCategoryPrompt: 'Enter your custom category',
    attachPhoto: 'Attach Photo Evidence (Optional)',
    liveCamera: 'Live Camera',
    fromGallery: 'From Gallery',
    submitBtn: 'Submit Grievance (Karma Pending)',

    tabHome: 'HOME',
    tabExplore: 'EXPLORE',
    tabTrack: 'TRACK',
    tabWelfare: 'WELFARE',

    profileTitle: 'Citizen Profile',
    editDetails: 'Edit Profile Details',
    saveDetails: 'Save Changes',
    fullNameLabel: 'Full Legal Name',
    phoneLabel: 'Mobile Phone Number',
    emailLabel: 'Email Address',
    wardLabel: 'Jurisdiction Ward',
    citizenIdLabel: 'Citizen Registry ID',
    appLanguageSection: 'Application Language',
    selectLanguagePrompt: 'Choose your preferred language for the UI and AI assistant.',
    karmaBalanceLabel: 'Karma Points Balance',
    tierLabel: 'Citizenship Tier',
    profileUpdatedToast: 'Profile details saved successfully!',
    languageUpdatedToast: 'Application language updated!',
    statsResolved: 'Resolved',
    statsActive: 'In Progress',
    statsUpvotes: 'Upvotes',

    schemesTitle: 'Verified Citizen Schemes',
    schemesSubtitle: 'Browse and check eligibility for Karnataka Guarantee and Central civic welfare schemes.',
    searchSchemes: 'Search schemes by name, benefit, or department...',
    allCategory: 'ALL',
    healthcareCategory: 'HEALTHCARE',
    housingCategory: 'HOUSING',
    farmersCategory: 'FARMERS & DRIVERS',
    checkEligibility: 'Check Eligibility with AI',

    walletTitle: 'Karma Wallet',
    walletSubtitle: 'Earn points by verifying city maintenance and redeem for metro passes and partner discounts.',
    redeemPoints: 'Redeem Voucher',
    partnerRewards: 'Partner Perks & Coupons',

    trackingTitle: 'Grievance Tracker',
    chatWithOfficer: 'Chat with Case Officer',
    shareIssue: 'Share Grievance Report',

    spatialExplorer: 'Spatial Explorer',
    map2d: '2D MAP',
    twin3d: '3D TWIN',
  },

  kn: {
    languageCode: 'kn',
    welcomeTitle: 'ಸ್ವಾಗತ',
    welcomeSubtitle: 'ಬೆಂಗಳೂರಿನ ಸ್ಮಾರ್ಟ್ ನಾಗರಿಕ ಕಮಾಂಡ್ ಸೆಂಟರ್.',
    chooseLanguage: 'ನಿಮ್ಮ ಆದ್ಯತೆಯ ಭಾಷೆಯನ್ನು ಆಯ್ಕೆಮಾಡಿ',
    continueBtn: 'ಮುಂದುವರಿಯಿರಿ',

    greeting: 'ಸ್ವಾಗತ',
    tagline: 'ಬೆಂಗಳೂರಿನ ಸ್ಮಾರ್ಟ್ ನಾಗರಿಕ ಕಮಾಂಡ್ ಸೆಂಟರ್.',
    aiTitle: 'ಅರ್ಬನ್‌ಸೇತು ಸಿವಿಕ್ ಎಐ',
    aiQuote: '"ಸಿಎಂಹೆಚ್ ರಸ್ತೆಯ ಬಳಿ ಬೀದಿದೀಪ ಕೆಟ್ಟಿದೆ."',
    aiPromptDesc: 'ಯಾವುದೇ ನಾಗರಿಕ ದೂರು ಅಥವಾ ಯೋಜನೆಗಳ ಬಗ್ಗೆ ಎಐ ಜೊತೆ ಮಾತನಾಡಿ.',
    askAiBtn: 'ಎಐ ಸಹಾಯಕರನ್ನು ಕೇಳಿ',
    fileGrievance: 'ದೂರು ಸಲ್ಲಿಸಿ',
    mapPinSub: 'ಮ್ಯಾಪ್ ಪಿನ್ & ಫಾರ್ಮ್',
    exploreCity: 'ನಗರವನ್ನು ಅನ್ವೇಷಿಸಿ',
    exploreSub: 'ಮ್ಯಾಪ್ & 3D ಟ್ವಿನ್',
    karmaWallet: 'ಕರ್ಮ ವಾಲೆಟ್',
    petitions: 'ಅರ್ಜಿಗಳು',
    brands: 'ಬ್ರ್ಯಾಂಡ್‌ಗಳು',
    welfareTitle: 'ನಿಮಗಾಗಿ ಕಲ್ಯಾಣ ಯೋಜನೆಗಳು',
    exploreAll: 'ಎಲ್ಲವನ್ನೂ ವೀಕ್ಷಿಸಿ',
    activeGrievancesTitle: 'ಪ್ರಗತಿಯಲ್ಲಿರುವ ಸಕ್ರಿಯ ದೂರು',
    noActiveGrievances: 'ಯಾವುದೇ ತೆರೆದ ದೂರುಗಳಿಲ್ಲ',
    fileGrievancePrompt: 'ನೀವು ಇನ್ನೂ ಯಾವುದೇ ನಾಗರಿಕ ದೂರು ದಾಖಲಿಸಿಲ್ಲ. ಮ್ಯಾಪ್‌ನಲ್ಲಿ ಸಮಸ್ಯೆ ವರದಿ ಮಾಡಲು ಟ್ಯಾಪ್ ಮಾಡಿ.',

    selectLocation: 'ನಕ್ಷೆಯಲ್ಲಿ ಸ್ಥಳವನ್ನು ಆಯ್ಕೆಮಾಡಿ',
    useMyGps: 'ನನ್ನ ಜಿಪಿಎಸ್ ಬಳಸಿ',
    issueCategory: 'ಸಮಸ್ಯೆಯ ವರ್ಗ',
    customCategoryPrompt: 'ನಿಮ್ಮ ಕಸ್ಟಮ್ ವರ್ಗವನ್ನು ನಮೂದಿಸಿ',
    attachPhoto: 'ಫೋಟೋ ಸಾಕ್ಷಿ ಲಗತ್ತಿಸಿ (ಐಚ್ಛಿಕ)',
    liveCamera: 'ಲೈವ್ ಕ್ಯಾಮೆರಾ',
    fromGallery: 'ಗ್ಯಾಲರಿಯಿಂದ',
    submitBtn: 'ದೂರು ಸಲ್ಲಿಸಿ (ಕರ್ಮ ಬಾಕಿ)',

    tabHome: 'ಮುಖಪುಟ',
    tabExplore: 'ಹಾಟ್‌ಸ್ಪಾಟ್‌ಗಳು',
    tabTrack: 'ನನ್ನ ದೂರುಗಳು',
    tabWelfare: 'ಯೋಜನೆಗಳು',

    profileTitle: 'ನಾಗರಿಕ ಪ್ರೊಫೈಲ್',
    editDetails: 'ವಿವರಗಳನ್ನು ಸಂಪಾದಿಸಿ',
    saveDetails: 'ಬದಲಾವಣೆ ಉಳಿಸಿ',
    fullNameLabel: 'ಪೂರ್ಣ ಹೆಸರು',
    phoneLabel: 'ಮೊಬೈಲ್ ಸಂಖ್ಯೆ',
    emailLabel: 'ಇಮೇಲ್ ವಿಳಾಸ',
    wardLabel: 'ವಾರ್ಡ್ ಮಾಹಿತಿ',
    citizenIdLabel: 'ನಾಗರಿಕ ಐಡಿ',
    appLanguageSection: 'ಅಪ್ಲಿಕೇಶನ್ ಭಾಷೆ',
    selectLanguagePrompt: 'ನಿಮ್ಮ ಆದ್ಯತೆಯ ಭಾಷೆಯನ್ನು ಆಯ್ಕೆಮಾಡಿ.',
    karmaBalanceLabel: 'ಕರ್ಮ ಅಂಕಗಳ ಬ್ಯಾಲೆನ್ಸ್',
    tierLabel: 'ನಾಗರಿಕ ಹಂತ',
    profileUpdatedToast: 'ಪ್ರೊಫೈಲ್ ಯಶಸ್ವಿಯಾಗಿ ನವೀಕರಿಸಲಾಗಿದೆ!',
    languageUpdatedToast: 'ಭಾಷೆ ಬದಲಾಯಿಸಲಾಗಿದೆ!',
    statsResolved: 'ಪರಿಹರಿಸಲಾಗಿದೆ',
    statsActive: 'ಪ್ರಗತಿಯಲ್ಲಿದೆ',
    statsUpvotes: 'ಬೆಂಬಲ',

    schemesTitle: 'ಪರಿಶೀಲಿಸಿದ ಯೋಜನೆಗಳು',
    schemesSubtitle: 'ಕರ್ನಾಟಕ ಗ್ಯಾರಂಟಿ ಮತ್ತು ರಾಷ್ಟ್ರೀಯ ಕಲ್ಯಾಣ ಯೋಜನೆಗಳನ್ನು ಅನ್ವೇಷಿಸಿ.',
    searchSchemes: 'ಯೋಜನೆಗಳ ಹೆಸರು ಹುಡುಕಿ...',
    allCategory: 'ಎಲ್ಲವೂ',
    healthcareCategory: 'ಆರೋಗ್ಯ',
    housingCategory: 'ವಸತಿ',
    farmersCategory: 'ರೈತರು & ಚಾಲಕರು',
    checkEligibility: 'ಎಐ ಜೊತೆ ಅರ್ಹತೆ ಪರಿಶೀಲಿಸಿ',

    walletTitle: 'ಕರ್ಮ ವಾಲೆಟ್',
    walletSubtitle: 'ದೂರು ದೃಢೀಕರಿಸಿ ಅಂಕಗಳನ್ನು ಗಳಿಸಿ ಮತ್ತು ಮೆಟ್ರೋ ಪಾಸ್‌ಗಳಿಗೆ ರಿಡೀಮ್ ಮಾಡಿ.',
    redeemPoints: 'ರಿಡೀಮ್ ಮಾಡಿ',
    partnerRewards: 'ಪಾಲುದಾರ ಕೊಡುಗೆಗಳು',

    trackingTitle: 'ದೂರುಗಳ ಟ್ರ್ಯಾಕರ್',
    chatWithOfficer: 'ಅಧಿಕಾರಿಯೊಂದಿಗೆ ಚಾಟ್ ಮಾಡಿ',
    shareIssue: 'ವರದಿ ಹಂಚಿಕೊಳ್ಳಿ',

    spatialExplorer: 'ಸ್ಪೇಷಿಯಲ್ ಎಕ್ಸ್‌ಪ್ಲೋರರ್',
    map2d: '2D ಮ್ಯಾಪ್',
    twin3d: '3D ಟ್ವಿನ್',
  },

  hi: {
    languageCode: 'hi',
    welcomeTitle: 'स्वागत है',
    welcomeSubtitle: 'बेंगलुरु का स्मार्ट नागरिक कमांड सेंटर।',
    chooseLanguage: 'अपनी पसंदीदा भाषा चुनें',
    continueBtn: 'आगे बढ़ें',

    greeting: 'नमस्ते',
    tagline: 'बेंगलुरु का स्मार्ट नागरिक कमांड सेंटर।',
    aiTitle: 'अर्बनसेतु सिविक एआई',
    aiQuote: '"सीएमएच रोड के पास स्ट्रीटलाइट टूटी है।"',
    aiPromptDesc: 'किसी भी नागरिक समस्या या सरकारी योजना के बारे में पूछें।',
    askAiBtn: 'एआई सहायक से पूछें',
    fileGrievance: 'शिकायत दर्ज करें',
    mapPinSub: 'मैप पिन और फॉर्म',
    exploreCity: 'शहर एक्सप्लोर करें',
    exploreSub: 'मैप और 3D ट्विन',
    karmaWallet: 'कर्मा वॉलेट',
    petitions: 'याचिकाएं',
    brands: 'ब्रांड्स',
    welfareTitle: 'आपके लिए कल्याणकारी योजनाएं',
    exploreAll: 'सभी देखें',
    activeGrievancesTitle: 'सक्रिय शिकायत प्रगति पर',
    noActiveGrievances: 'कोई खुली शिकायत नहीं',
    fileGrievancePrompt: 'आपने अभी तक कोई शिकायत दर्ज नहीं की है। रिपोर्ट करने के लिए नीचे टैप करें।',

    selectLocation: 'मानचित्र पर स्थान चुनें',
    useMyGps: 'जीपीएस का उपयोग करें',
    issueCategory: 'मुद्दे की श्रेणी',
    customCategoryPrompt: 'अपनी कस्टम श्रेणी दर्ज करें',
    attachPhoto: 'फोटो प्रमाण जोड़ें (वैकल्पिक)',
    liveCamera: 'लाइव कैमरा',
    fromGallery: 'गैलरी से',
    submitBtn: 'शिकायत सबमिट करें (+30 अंक)',

    tabHome: 'होम',
    tabExplore: 'एक्सप्लोर',
    tabTrack: 'ट्रैक',
    tabWelfare: 'योजनाएं',

    profileTitle: 'नागरिक प्रोफाइल',
    editDetails: 'विवरण संपादित करें',
    saveDetails: 'बदलाव सहेजें',
    fullNameLabel: 'पूरा नाम',
    phoneLabel: 'मोबाइल नंबर',
    emailLabel: 'ईमेल पता',
    wardLabel: 'वार्ड का नाम',
    citizenIdLabel: 'नागरिक आईडी',
    appLanguageSection: 'ऐप की भाषा',
    selectLanguagePrompt: 'यूआई और एआई के लिए अपनी भाषा चुनें।',
    karmaBalanceLabel: 'कर्मा बैलेंस',
    tierLabel: 'नागरिक स्तर',
    profileUpdatedToast: 'प्रोफ़ाइल सफलतापूर्वक अपडेट हो गई!',
    languageUpdatedToast: 'भाषा अपडेट हो गई!',
    statsResolved: 'सुलझाए गए',
    statsActive: 'प्रगति पर',
    statsUpvotes: 'अपवोट',

    schemesTitle: 'सत्यापित योजनाएं',
    schemesSubtitle: 'कर्नाटक गारंटी और राष्ट्रीय कल्याण योजनाओं को देखें।',
    searchSchemes: 'योजना का नाम खोजें...',
    allCategory: 'सभी',
    healthcareCategory: 'स्वास्थ्य',
    housingCategory: 'आवास',
    farmersCategory: 'किसान व चालक',
    checkEligibility: 'एआई से पात्रता जांचें',

    walletTitle: 'कर्मा वॉलेट',
    walletSubtitle: 'शिकायत सत्यापन पर अंक अर्जित करें और कूपन रिडीम करें।',
    redeemPoints: 'रिडीम करें',
    partnerRewards: 'पार्टनर ऑफर्स',

    trackingTitle: 'शिकायत ट्रैकर',
    chatWithOfficer: 'अधिकारी से चैट करें',
    shareIssue: 'रिपोर्ट शेयर करें',

    spatialExplorer: 'स्थानिक अन्वेषक',
    map2d: '2D मैप',
    twin3d: '3D ट्विन',
  },

  ta: {
    languageCode: 'ta',
    welcomeTitle: 'வணக்கம்',
    welcomeSubtitle: 'பெங்களூரின் ஸ்மார்ட் குடிமை கட்டளை மையம்.',
    chooseLanguage: 'உங்கள் மொழியைத் தேர்ந்தெடுக்கவும்',
    continueBtn: 'தொடரவும்',

    greeting: 'வணக்கம்',
    tagline: 'பெங்களூரின் ஸ்மார்ட் குடிமை கட்டளை மையம்.',
    aiTitle: 'அர்பன்சேது குடிமை ஏஐ',
    aiQuote: '"சிஎம்எச் சாலையில் தெருவிளக்கு பழுதாகியுள்ளது."',
    aiPromptDesc: 'குடிமைப் பிரச்சனைகள் பற்றி ஏஐ-யிடம் கேளுங்கள்.',
    askAiBtn: 'ஏஐ உதவியாளரிடம் கேளுங்கள்',
    fileGrievance: 'புகார் அளிக்கவும்',
    mapPinSub: 'வரைபட பின் & படிவம்',
    exploreCity: 'நகரத்தை ஆராயுங்கள்',
    exploreSub: 'வரைபடம் & 3D இரட்டை',
    karmaWallet: 'கர்மா பணப்பை',
    petitions: 'மனுக்கள்',
    brands: 'பிராண்டுகள்',
    welfareTitle: 'நலத்திட்டங்கள்',
    exploreAll: 'அனைத்தையும் காண்க',
    activeGrievancesTitle: 'செயலில் உள்ள புகார்',
    noActiveGrievances: 'திறந்த புகார்கள் இல்லை',
    fileGrievancePrompt: 'நீங்கள் இன்னும் எந்த புகாரையும் அளிக்கவில்லை.',

    selectLocation: 'வரைபடத்தில் இடத்தைத் தேர்வுசெய்க',
    useMyGps: 'என் ஜிபிஎஸ் பயன்படுத்து',
    issueCategory: 'பிரச்சனை வகை',
    customCategoryPrompt: 'வகை உள்ளிடவும்',
    attachPhoto: 'புகைப்படம் இணைக்கவும்',
    liveCamera: 'கேமரா',
    fromGallery: 'கேலரி',
    submitBtn: 'புகாரைச் சமர்ப்பிக்கவும் (கர்மா நிலுவை)',

    tabHome: 'முகப்பு',
    tabExplore: 'ஆராய்க',
    tabTrack: 'கண்காணி',
    tabWelfare: 'திட்டங்கள்',

    profileTitle: 'குடிமகன் சுயவிவரம்',
    editDetails: 'திருத்துக',
    saveDetails: 'சேமிக்க',
    fullNameLabel: 'முழு பெயர்',
    phoneLabel: 'தொலைபேசி',
    emailLabel: 'மின்னஞ்சல்',
    wardLabel: 'வார்டு',
    citizenIdLabel: 'குடிமகன் ஐடி',
    appLanguageSection: 'மொழி',
    selectLanguagePrompt: 'மொழியைத் தேர்ந்தெடுக்கவும்.',
    karmaBalanceLabel: 'கர்மா புள்ளிகள்',
    tierLabel: 'நிலை',
    profileUpdatedToast: 'சேமிக்கப்பட்டது!',
    languageUpdatedToast: 'மொழி புதுப்பிக்கப்பட்டது!',
    statsResolved: 'தீர்க்கப்பட்டது',
    statsActive: 'செயலில்',
    statsUpvotes: 'வாக்குகள்',

    schemesTitle: 'நலத்திட்டங்கள்',
    schemesSubtitle: 'அரசு நலத்திட்டங்களை ஆராயுங்கள்.',
    searchSchemes: 'திட்டங்களைத் தேடுங்கள்...',
    allCategory: 'அனைத்தும்',
    healthcareCategory: 'சுகாதாரம்',
    housingCategory: 'வீடு',
    farmersCategory: 'விவசாயிகள்',
    checkEligibility: 'ஏஐ-யிடம் சரிபார்க்கவும்',

    walletTitle: 'கர்மா பணப்பை',
    walletSubtitle: 'புள்ளிகளைப் பயன்படுத்தி மெட்ரோ பாஸ்களைப் பெறுங்கள்.',
    redeemPoints: 'மீட்டெடுக்கவும்',
    partnerRewards: 'சலுகைகள்',

    trackingTitle: 'புகார் கண்காணிப்பு',
    chatWithOfficer: 'அதிகாரியுடன் அரட்டையடிக்கவும்',
    shareIssue: 'பகிர்',

    spatialExplorer: 'வரைபட உலாவல்',
    map2d: '2D வரைபடம்',
    twin3d: '3D இரட்டை',
  },

  te: {
    languageCode: 'te',
    welcomeTitle: 'స్వాగతం',
    welcomeSubtitle: 'బెంగళూరు స్మార్ట్ పౌర కమాండ్ సెంటర్.',
    chooseLanguage: 'మీ భాషను ఎంచుకోండి',
    continueBtn: 'కొనసాగించండి',

    greeting: 'నమస్కారం',
    tagline: 'బెంగళూరు స్మార్ట్ పౌర కమాండ్ సెంటర్.',
    aiTitle: 'అర్బన్‌సేతు ఏఐ',
    aiQuote: '"సిఎంహెచ్ రోడ్డు వద్ద వీధి దీపం పాడైంది."',
    aiPromptDesc: 'పౌర సమస్యలపై ఏఐని అడగండి.',
    askAiBtn: 'ఏఐ సహాయకుడిని అడగండి',
    fileGrievance: 'ఫిర్యాదు చేయండి',
    mapPinSub: 'మ్యాప్ పిన్ & ఫారమ్',
    exploreCity: 'నగరాన్ని అన్వేషించండి',
    exploreSub: 'మ్యాప్ & 3D ట్విన్',
    karmaWallet: 'కర్మ వాలెట్',
    petitions: 'పిటిషన్లు',
    brands: 'బ్రాండ్లు',
    welfareTitle: 'సంక్షేమ పథకాలు',
    exploreAll: 'అన్నీ చూడండి',
    activeGrievancesTitle: 'యాక్టివ్ ఫిర్యాదు పురోగతిలో ఉంది',
    noActiveGrievances: 'ఫిర్యాదులు లేవు',
    fileGrievancePrompt: 'మీరు ఇంకా ఎటువంటి ఫిర్యాదు చేయలేదు.',

    selectLocation: 'మ్యాప్‌లో స్థలాన్ని ఎంచుకోండి',
    useMyGps: 'నా GPS ఉపయోగించండి',
    issueCategory: 'సమస్య వర్గం',
    customCategoryPrompt: 'వర్గాన్ని నమోదు చేయండి',
    attachPhoto: 'ఫోటోను జత చేయండి',
    liveCamera: 'కెమెరా',
    fromGallery: 'గ్యాలరీ',
    submitBtn: 'ఫిర్యాదు సమర్పించండి (+30)',

    tabHome: 'హోమ్',
    tabExplore: 'అన్వేషించండి',
    tabTrack: 'ట్రాక్',
    tabWelfare: 'పథకాలు',

    profileTitle: 'పౌర ప్రొఫైల్',
    editDetails: 'సవరించండి',
    saveDetails: 'సేవ్ చేయండి',
    fullNameLabel: 'పూర్తి పేరు',
    phoneLabel: 'మొబైల్',
    emailLabel: 'ఈమెయిల్',
    wardLabel: 'వార్డు',
    citizenIdLabel: 'పౌర ఐడీ',
    appLanguageSection: 'యాప్ భాష',
    selectLanguagePrompt: 'భాషను ఎంచుకోండి.',
    karmaBalanceLabel: 'కర్మ పాయింట్లు',
    tierLabel: 'స్థాయి',
    profileUpdatedToast: 'సేవ్ చేయబడింది!',
    languageUpdatedToast: 'భాష నవీకరించబడింది!',
    statsResolved: 'పరిష్కరించబడింది',
    statsActive: 'పురోగతిలో ఉంది',
    statsUpvotes: 'ఓట్లు',

    schemesTitle: 'సంక్షేమ పథకాలు',
    schemesSubtitle: 'ప్రభుత్వ సంక్షేమ పథకాలను చూడండి.',
    searchSchemes: 'పథకాలను శోధించండి...',
    allCategory: 'అన్నీ',
    healthcareCategory: 'ఆరోగ్యం',
    housingCategory: 'గృహనిర్మాణం',
    farmersCategory: 'రైతులు',
    checkEligibility: 'ఏఐతో అర్హత తనిఖీ చేయండి',

    walletTitle: 'కర్మ వాలెట్',
    walletSubtitle: 'మెట్రో పాస్‌ల కోసం పాయింట్లను రీడీమ్ చేయండి.',
    redeemPoints: 'రీడీమ్ చేయండి',
    partnerRewards: 'రివార్డులు',

    trackingTitle: 'ఫిర్యాదు ట్రాకర్',
    chatWithOfficer: 'అధికారితో చాట్ చేయండి',
    shareIssue: 'షేర్ చేయండి',

    spatialExplorer: 'మ్యాప్ ఎక్స్‌ప్లోరర్',
    map2d: '2D మ్యాప్',
    twin3d: '3D ట్విన్',
  },

  ml: {
    languageCode: 'ml',
    welcomeTitle: 'സ്വാഗതം',
    welcomeSubtitle: 'ബെംഗളൂരുവിന്റെ സ്മാർട്ട് സിവിക് കമാൻഡ് സെന്റർ.',
    chooseLanguage: 'നിങ്ങളുടെ ഭാഷ തിരഞ്ഞെടുക്കുക',
    continueBtn: 'തുടരുക',

    greeting: 'സ്വാഗതം',
    tagline: 'ബെംഗളൂരുവിന്റെ സ്മാർട്ട് സിവിക് കമാൻഡ് സെന്റർ.',
    aiTitle: 'അർബൻസേതു സിവിക് എഐ',
    aiQuote: '"സിഎംഎച്ച് റോഡിലെ തെരുവ് വിളക്ക് തകരാറിലാണ്."',
    aiPromptDesc: 'സിവിക് പ്രശ്നങ്ങളെക്കുറിച്ച് എഐയോട് ചോദിക്കുക.',
    askAiBtn: 'എഐയോട് ചോദിക്കുക',
    fileGrievance: 'പരാതി നൽകുക',
    mapPinSub: 'മാപ്പ് പിൻ & ഫോം',
    exploreCity: 'നഗരം പര്യവേക്ഷണം ചെയ്യുക',
    exploreSub: 'മാപ്പ് & 3D ട്വിൻ',
    karmaWallet: 'കർമ്മ വാലറ്റ്',
    petitions: 'നിവേദനങ്ങൾ',
    brands: 'ബ്രാൻഡുകൾ',
    welfareTitle: 'ക്ഷേമ പദ്ധതികൾ',
    exploreAll: 'എല്ലാം കാണുക',
    activeGrievancesTitle: 'സജീവ പരാതി പുരോഗതിയിൽ',
    noActiveGrievances: 'തുറന്ന പരാതികളൊന്നുമില്ല',
    fileGrievancePrompt: 'നിങ്ങൾ ഇതുവരെ പരാതികളൊന്നും നൽകിയിട്ടില്ല.',

    selectLocation: 'മാപ്പിൽ സ്ഥലം തിരഞ്ഞെടുക്കുക',
    useMyGps: 'എന്റെ ജിപിഎസ് ഉപയോഗിക്കുക',
    issueCategory: 'വിഭാഗം',
    customCategoryPrompt: 'വിഭാഗം നൽകുക',
    attachPhoto: 'ഫോട്ടോ ചേർക്കുക',
    liveCamera: 'ക്യാമറ',
    fromGallery: 'ഗാലറി',
    submitBtn: 'പരാതി സമർപ്പിക്കുക (കർമ്മ ബാക്കി)',

    tabHome: 'ഹോം',
    tabExplore: 'പര്യവേക്ഷണം',
    tabTrack: 'ട്രാക്ക്',
    tabWelfare: 'പദ്ധതികൾ',

    profileTitle: 'പൗര പ്രൊഫൈൽ',
    editDetails: 'എഡിറ്റ് ചെയ്യുക',
    saveDetails: 'സേവ് ചെയ്യുക',
    fullNameLabel: 'പൂർണ്ണ പേര്',
    phoneLabel: 'മൊബൈൽ',
    emailLabel: 'ഇമെയിൽ',
    wardLabel: 'വാർഡ്',
    citizenIdLabel: 'പൗര ഐഡി',
    appLanguageSection: 'ഭാഷ',
    selectLanguagePrompt: 'ഭാഷ തിരഞ്ഞെടുക്കുക.',
    karmaBalanceLabel: 'കർമ്മ പോയിന്റുകൾ',
    tierLabel: 'നില',
    profileUpdatedToast: 'സേവ് ചെയ്തു!',
    languageUpdatedToast: 'ഭാഷ മാറ്റി!',
    statsResolved: 'പരിഹരിച്ചു',
    statsActive: 'സജീവം',
    statsUpvotes: 'പിന്തുണ',

    schemesTitle: 'ക്ഷേമ പദ്ധതികൾ',
    schemesSubtitle: 'സർക്കാർ ക്ഷേമ പദ്ധതികൾ കണ്ടെത്തുക.',
    searchSchemes: 'പദ്ധതികൾ തിരയുക...',
    allCategory: 'എല്ലാം',
    healthcareCategory: 'ആരോഗ്യം',
    housingCategory: 'ഭവനം',
    farmersCategory: 'കർഷകർ',
    checkEligibility: 'എഐ വഴി പരിശോധിക്കുക',

    walletTitle: 'കർമ്മ വാലറ്റ്',
    walletSubtitle: 'മെട്രോ പാസുകൾക്കായി പോയിന്റുകൾ ഉപയോഗിക്കുക.',
    redeemPoints: 'റെഡീം ചെയ്യുക',
    partnerRewards: 'ഓഫറുകൾ',

    trackingTitle: 'പരാതി ട്രാക്കർ',
    chatWithOfficer: 'ഉദ്യോഗസ്ഥനുമായി സംസാരിക്കുക',
    shareIssue: 'പങ്കുവെക്കുക',

    spatialExplorer: 'മാപ്പ് എക്സ്പ്ലോറർ',
    map2d: '2D മാപ്പ്',
    twin3d: '3D ട്വിൻ',
  },
};
