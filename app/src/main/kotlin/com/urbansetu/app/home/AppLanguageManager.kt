package com.urbansetu.app.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object AppLanguageManager {
    var currentLanguage by mutableStateOf("en")

    val strings: AppStrings
        get() = when (currentLanguage) {
            "kn" -> KannadaStrings
            "hi" -> HindiStrings
            "ta" -> TamilStrings
            "te" -> TeluguStrings
            "ml" -> MalayalamStrings
            else -> EnglishStrings
        }
}

interface AppStrings {
    val languageCode: String
    val welcomeTitle: String
    val welcomeSubtitle: String
    val chooseLanguage: String
    val continueBtn: String

    // Home
    val greeting: String
    val tagline: String
    val aiTitle: String
    val aiQuote: String
    val aiPromptDesc: String
    val askAiBtn: String
    val fileGrievance: String
    val mapPinSub: String
    val exploreCity: String
    val exploreSub: String
    val karmaWallet: String
    val petitions: String
    val brands: String
    val welfareTitle: String
    val exploreAll: String
    val activeGrievancesTitle: String
    val noActiveGrievances: String
    val fileGrievancePrompt: String

    // Report / Grievance
    val selectLocation: String
    val useMyGps: String
    val issueCategory: String
    val customCategoryPrompt: String
    val attachPhoto: String
    val liveCamera: String
    val fromGallery: String
    val submitBtn: String

    // Bottom Navigation
    val tabHome: String
    val tabExplore: String
    val tabTrack: String
    val tabWelfare: String

    // Profile Screen
    val profileTitle: String
    val editDetails: String
    val saveDetails: String
    val fullNameLabel: String
    val phoneLabel: String
    val emailLabel: String
    val wardLabel: String
    val citizenIdLabel: String
    val appLanguageSection: String
    val selectLanguagePrompt: String
    val karmaBalanceLabel: String
    val tierLabel: String
    val profileUpdatedToast: String
    val languageUpdatedToast: String
    val statsResolved: String
    val statsActive: String
    val statsUpvotes: String

    // Welfare / Schemes Screen
    val schemesTitle: String
    val schemesSubtitle: String
    val searchSchemes: String
    val allCategory: String
    val healthcareCategory: String
    val housingCategory: String
    val farmersCategory: String
    val checkEligibility: String

    // Karma Wallet Screen
    val walletTitle: String
    val walletSubtitle: String
    val redeemPoints: String
    val partnerRewards: String

    // Tracking Screen
    val trackingTitle: String
    val chatWithOfficer: String
    val shareIssue: String

    // Spatial Explorer Screen
    val spatialExplorer: String
    val map2d: String
    val twin3d: String
}

object EnglishStrings : AppStrings {
    override val languageCode = "en"
    override val welcomeTitle = "Welcome to"
    override val welcomeSubtitle = "Your civic command centre for Bengaluru."
    override val chooseLanguage = "Choose your preferred language"
    override val continueBtn = "Continue"

    override val greeting = "Welcome"
    override val tagline = "Your civic command centre for Bengaluru."
    override val aiTitle = "URBANSETU CIVIC AI"
    override val aiQuote = "\"There is a broken streetlight near CMH Road.\""
    override val aiPromptDesc = "Ask any civic grievance, welfare scheme, or city query."
    override val askAiBtn = "Ask AI Sahayak"
    override val fileGrievance = "File Grievance"
    override val mapPinSub = "MAP PIN & FORM"
    override val exploreCity = "Explore City"
    override val exploreSub = "MAP & 3D TWIN"
    override val karmaWallet = "Karma Wallet"
    override val petitions = "Petitions"
    override val brands = "Brands"
    override val welfareTitle = "Welfare Schemes for You"
    override val exploreAll = "EXPLORE ALL"
    override val activeGrievancesTitle = "Active Grievance in Progress"
    override val noActiveGrievances = "No Open Grievances"
    override val fileGrievancePrompt = "You haven't reported any civic complaints yet. Tap below to report an issue on the map."

    override val selectLocation = "Select Location on Map"
    override val useMyGps = "Use My GPS"
    override val issueCategory = "Issue Category"
    override val customCategoryPrompt = "Enter your custom category"
    override val attachPhoto = "Attach Photo Evidence (Optional)"
    override val liveCamera = "Live Camera"
    override val fromGallery = "From Gallery"
    override val submitBtn = "Submit Grievance (+30 Pts)"

    override val tabHome = "HOME"
    override val tabExplore = "EXPLORE"
    override val tabTrack = "TRACK"
    override val tabWelfare = "WELFARE"

    override val profileTitle = "Citizen Profile"
    override val editDetails = "Edit Citizen Details"
    override val saveDetails = "Save Details"
    override val fullNameLabel = "Full Name"
    override val phoneLabel = "Phone Number"
    override val emailLabel = "Email Address"
    override val wardLabel = "Ward & Locality"
    override val citizenIdLabel = "Citizen ID"
    override val appLanguageSection = "App Language"
    override val selectLanguagePrompt = "Switch app language instantly"
    override val karmaBalanceLabel = "Karma Points"
    override val tierLabel = "Citizen Tier"
    override val profileUpdatedToast = "Profile details saved successfully!"
    override val languageUpdatedToast = "App language updated!"
    override val statsResolved = "Resolved Issues"
    override val statsActive = "Active Complaints"
    override val statsUpvotes = "Community Upvotes"

    override val schemesTitle = "Verified Welfare Schemes"
    override val schemesSubtitle = "Direct government benefits for citizens"
    override val searchSchemes = "Search schemes, benefits, keywords..."
    override val allCategory = "ALL"
    override val healthcareCategory = "HEALTHCARE"
    override val housingCategory = "HOUSING"
    override val farmersCategory = "FARMERS"
    override val checkEligibility = "Check Eligibility with AI"

    override val walletTitle = "Karma Wallet"
    override val walletSubtitle = "Earned through active civic participation"
    override val redeemPoints = "Redeem Points"
    override val partnerRewards = "Civic Partner Rewards"

    override val trackingTitle = "Live Issue Tracking"
    override val chatWithOfficer = "Chat with Officer"
    override val shareIssue = "Share Issue"

    override val spatialExplorer = "City Spatial Explorer"
    override val map2d = "2D Map View"
    override val twin3d = "3D Digital Twin"
}

object KannadaStrings : AppStrings {
    override val languageCode = "kn"
    override val welcomeTitle = "ಸ್ವಾಗತ"
    override val welcomeSubtitle = "ಬೆಂಗಳೂರಿಗಾಗಿ ನಿಮ್ಮ ನಾಗರಿಕ ಕಮಾಂಡ್ ಸೆಂಟರ್."
    override val chooseLanguage = "ನಿಮ್ಮ ಆದ್ಯತೆಯ ಭಾಷೆಯನ್ನು ಆಯ್ಕೆಮಾಡಿ"
    override val continueBtn = "ಮುಂದುವರಿಸಿ"

    override val greeting = "ಸ್ವಾಗತ"
    override val tagline = "ಬೆಂಗಳೂರಿಗಾಗಿ ನಿಮ್ಮ ನಾಗರಿಕ ಕಮಾಂಡ್ ಸೆಂಟರ್."
    override val aiTitle = "ಜೆಮಿನಿ  ಫ್ಲ್ಯಾಶ್ ಸಿವಿಕ್ AI"
    override val aiQuote = "\"ಸಿಎಂಹೆಚ್ ರಸ್ತೆ ಬಳಿ ಬೀದಿದೀಪ ಕೆಟ್ಟಿದೆ.\""
    override val aiPromptDesc = "ಯಾವುದೇ ನಾಗರಿಕ ಕುಂದುಕೊರತೆ, ಕಲ್ಯಾಣ ಯೋಜನೆ ಕೇಳಿ."
    override val askAiBtn = "AI ಸಹಾಯಕರನ್ನು ಕೇಳಿ"
    override val fileGrievance = "ದೂರು ಸಲ್ಲಿಸಿ"
    override val mapPinSub = "ನಕ್ಷೆ ಪಿನ್ ಮತ್ತು ಫಾರ್ಮ್"
    override val exploreCity = "ನಗರ ಅನ್ವೇಷಿಸಿ"
    override val exploreSub = "ನಕ್ಷೆ ಮತ್ತು 3D ಟ್ವಿನ್"
    override val karmaWallet = "ಕರ್ಮ ವಾಲೆಟ್"
    override val petitions = "ಮನವಿಗಳು"
    override val brands = "ಬ್ರ್ಯಾಂಡ್‌ಗಳು"
    override val welfareTitle = "ನಿಮಗಾಗಿ ಕಲ್ಯಾಣ ಯೋಜನೆಗಳು"
    override val exploreAll = "ಎಲ್ಲವನ್ನೂ ನೋಡಿ"
    override val activeGrievancesTitle = "ಪ್ರಗತಿಯಲ್ಲಿರುವ ಸಕ್ರಿಯ ದೂರುಗಳು"
    override val noActiveGrievances = "ಯಾವುದೇ ದೂರುಗಳಿಲ್ಲ"
    override val fileGrievancePrompt = "ನೀವು ಇನ್ನೂ ಯಾವುದೇ ದೂರು ದಾಖಲಿಸಿಲ್ಲ. ನಕ್ಷೆಯಲ್ಲಿ ಸಮಸ್ಯೆ ವರದಿ ಮಾಡಲು ಕೆಳಗೆ ಟ್ಯಾಪ್ ಮಾಡಿ."

    override val selectLocation = "ನಕ್ಷೆಯಲ್ಲಿ ಸ್ಥಳ ಆಯ್ಕೆಮಾಡಿ"
    override val useMyGps = "ನನ್ನ ಜಿಪಿಎಸ್ ಬಳಸಿ"
    override val issueCategory = "ಸಮಸ್ಯೆಯ ವರ್ಗ"
    override val customCategoryPrompt = "ನಿಮ್ಮ ವರ್ಗವನ್ನು ನಮೂದಿಸಿ"
    override val attachPhoto = "ಫೋಟೋ ಲಗತ್ತಿಸಿ (ಐಚ್ಛಿಕ)"
    override val liveCamera = "ಲೈವ್ ಕ್ಯಾಮೆರಾ"
    override val fromGallery = "ಗ್ಯಾಲರಿಯಿಂದ"
    override val submitBtn = "ದೂರು ಸಲ್ಲಿಸಿ (+30 ಅಂಕಗಳು)"

    override val tabHome = "ಮುಖಪುಟ"
    override val tabExplore = "ಅನ್ವೇಷಿಸಿ"
    override val tabTrack = "ಟ್ರ್ಯಾಕ್"
    override val tabWelfare = "ಯೋಜನೆಗಳು"

    override val profileTitle = "ನಾಗರಿಕ ಪ್ರೊಫೈಲ್"
    override val editDetails = "ನಾಗರಿಕ ವಿವರಗಳನ್ನು ಸಂಪಾದಿಸಿ"
    override val saveDetails = "ವಿವರಗಳನ್ನು ಉಳಿಸಿ"
    override val fullNameLabel = "ಪೂರ್ಣ ಹೆಸರು"
    override val phoneLabel = "ದೂರವಾಣಿ ಸಂಖ್ಯೆ"
    override val emailLabel = "ಇಮೇಲ್ ವಿಳಾಸ"
    override val wardLabel = "ವಾರ್ಡ್ ಮತ್ತು ಪ್ರದೇಶ"
    override val citizenIdLabel = "ನಾಗರಿಕ ಐಡಿ"
    override val appLanguageSection = "ಅಪ್ಲಿಕೇಶನ್ ಭಾಷೆ"
    override val selectLanguagePrompt = "ಅಪ್ಲಿಕೇಶನ್ ಭಾಷೆಯನ್ನು ತಕ್ಷಣ ಬದಲಾಯಿಸಿ"
    override val karmaBalanceLabel = "ಕರ್ಮ ಅಂಕಗಳು"
    override val tierLabel = "ನಾಗರಿಕ ಶ್ರೇಣಿ"
    override val profileUpdatedToast = "ಪ್ರೊಫೈಲ್ ವಿವರಗಳನ್ನು ಉಳಿಸಲಾಗಿದೆ!"
    override val languageUpdatedToast = "ಅಪ್ಲಿಕೇಶನ್ ಭಾಷೆ ಬದಲಾಗಿದೆ!"
    override val statsResolved = "ಪರಿಹರಿಸಲಾದ ಸಮಸ್ಯೆಗಳು"
    override val statsActive = "ಸಕ್ರಿಯ ದೂರುಗಳು"
    override val statsUpvotes = "ಸಮುದಾಯದ ಬೆಂಬಲ"

    override val schemesTitle = "ದೃಢೀಕರಿಸಿದ ಕಲ್ಯಾಣ ಯೋಜನೆಗಳು"
    override val schemesSubtitle = "ನಾಗರಿಕರಿಗಾಗಿ ನೇರ ಸರ್ಕಾರಿ ಪ್ರಯೋಜನಗಳು"
    override val searchSchemes = "ಯೋಜನೆಗಳು, ಪ್ರಯೋಜನಗಳನ್ನು ಹುಡುಕಿ..."
    override val allCategory = "ಎಲ್ಲವೂ"
    override val healthcareCategory = "ಆರೋಗ್ಯ"
    override val housingCategory = "ವಸತಿ"
    override val farmersCategory = "ರೈತರು"
    override val checkEligibility = "AI ಮೂಲಕ ಅರ್ಹತೆ ಪರಿಶೀಲಿಸಿ"

    override val walletTitle = "ಕರ್ಮ ವಾಲೆಟ್"
    override val walletSubtitle = "ಸಕ್ರಿಯ ನಾಗರಿಕ ಭಾಗವಹಿಸುವಿಕೆಯಿಂದ ಗಳಿಸಲಾಗಿದೆ"
    override val redeemPoints = "ಅಂಕಗಳನ್ನು ಪಡೆದುಕೊಳ್ಳಿ"
    override val partnerRewards = "ನಾಗರಿಕ ಪಾಲುದಾರ ಬಹುಮಾನಗಳು"

    override val trackingTitle = "ಲೈವ್ ಸಮಸ್ಯೆ ಟ್ರ್ಯಾಕಿಂಗ್"
    override val chatWithOfficer = "ಅಧಿಕಾರಿಯೊಂದಿಗೆ ಚಾಟ್ ಮಾಡಿ"
    override val shareIssue = "ಸಮಸ್ಯೆ ಹಂಚಿಕೊಳ್ಳಿ"

    override val spatialExplorer = "ನಗರ ನಕ್ಷೆ ಅನ್ವೇಷಕ"
    override val map2d = "2D ನಕ್ಷೆ ನೋಟ"
    override val twin3d = "3D ಡಿಜಿಟಲ್ ಟ್ವಿನ್"
}

object HindiStrings : AppStrings {
    override val languageCode = "hi"
    override val welcomeTitle = "नमस्ते"
    override val welcomeSubtitle = "बेंगलुरु के लिए आपका नागरिक कमांड सेंटर।"
    override val chooseLanguage = "अपनी पसंदीदा भाषा चुनें"
    override val continueBtn = "जारी रखें"

    override val greeting = "नमस्ते"
    override val tagline = "बेंगलुरु के लिए आपका नागरिक कमांड सेंटर।"
    override val aiTitle = "जेमिनी  फ्लैश नागरिक AI"
    override val aiQuote = "\"सीएमएच रोड के पास स्ट्रीटलाइट टूटी हुई है।\""
    override val aiPromptDesc = "कोई भी नागरिक समस्या, कल्याणकारी योजना या शहर संबंधी प्रश्न पूछें।"
    override val askAiBtn = "AI सहायक से पूछें"
    override val fileGrievance = "शिकायत दर्ज करें"
    override val mapPinSub = "नक्शा पिन और फॉर्म"
    override val exploreCity = "शहर एक्सप्लोर करें"
    override val exploreSub = "नक्शा और 3D ट्विन"
    override val karmaWallet = "कर्मा वॉलेट"
    override val petitions = "याचिकाएं"
    override val brands = "ब्रांड्स"
    override val welfareTitle = "आपके लिए कल्याणकारी योजनाएं"
    override val exploreAll = "सभी देखें"
    override val activeGrievancesTitle = "प्रगति में सक्रिय शिकायतें"
    override val noActiveGrievances = "कोई खुली शिकायत नहीं"
    override val fileGrievancePrompt = "आपने अभी तक कोई शिकायत दर्ज नहीं की है। नक्शे पर समस्या दर्ज करने के लिए नीचे टैप करें।"

    override val selectLocation = "नक्शे पर स्थान चुनें"
    override val useMyGps = "मेरा GPS उपयोग करें"
    override val issueCategory = "समस्या की श्रेणी"
    override val customCategoryPrompt = "अपनी श्रेणी दर्ज करें"
    override val attachPhoto = "फोटो साक्ष्य संलग्न करें (वैकल्पिक)"
    override val liveCamera = "लाइव कैमरा"
    override val fromGallery = "गैलरी से"
    override val submitBtn = "शिकायत जमा करें (+30 अंक)"

    override val tabHome = "होम"
    override val tabExplore = "एक्सप्लोर"
    override val tabTrack = "ट्रैक"
    override val tabWelfare = "कल्याण"

    override val profileTitle = "नागरिक प्रोफ़ाइल"
    override val editDetails = "नागरिक विवरण संपादित करें"
    override val saveDetails = "विवरण सहेजें"
    override val fullNameLabel = "पूरा नाम"
    override val phoneLabel = "फ़ोन नंबर"
    override val emailLabel = "ईमेल पता"
    override val wardLabel = "वार्ड और इलाका"
    override val citizenIdLabel = "नागरिक आईडी"
    override val appLanguageSection = "ऐप की भाषा"
    override val selectLanguagePrompt = "ऐप की भाषा तुरंत बदलें"
    override val karmaBalanceLabel = "कर्मा अंक"
    override val tierLabel = "नागरिक स्तर"
    override val profileUpdatedToast = "प्रोफ़ाइल विवरण सहेजा गया!"
    override val languageUpdatedToast = "ऐप की भाषा बदल दी गई!"
    override val statsResolved = "हल की गई समस्याएं"
    override val statsActive = "सक्रिय शिकायतें"
    override val statsUpvotes = "समुदाय का समर्थन"

    override val schemesTitle = "सत्यापित कल्याणकारी योजनाएं"
    override val schemesSubtitle = "नागरिकों के लिए प्रत्यक्ष सरकारी लाभ"
    override val searchSchemes = "योजनाएं, लाभ, कीवर्ड खोजें..."
    override val allCategory = "सभी"
    override val healthcareCategory = "स्वास्थ्य"
    override val housingCategory = "आवास"
    override val farmersCategory = "किसान"
    override val checkEligibility = "AI से पात्रता जांचें"

    override val walletTitle = "कर्मा वॉलेट"
    override val walletSubtitle = "सक्रिय नागरिक भागीदारी से अर्जित"
    override val redeemPoints = "अंक भुनाएं"
    override val partnerRewards = "नागरिक भागीदार पुरस्कार"

    override val trackingTitle = "लाइव समस्या ट्रैकिंग"
    override val chatWithOfficer = "अधिकारी से चैट करें"
    override val shareIssue = "समस्या साझा करें"

    override val spatialExplorer = "नगर स्थानिक एक्सप्लोरर"
    override val map2d = "2D नक्शा दृश्य"
    override val twin3d = "3D डिजिटल ट्विन"
}

object TamilStrings : AppStrings {
    override val languageCode = "ta"
    override val welcomeTitle = "வணக்கம்"
    override val welcomeSubtitle = "பெங்களூருக்கான உங்கள் குடிமை கட்டளை மையம்."
    override val chooseLanguage = "உங்கள் விருப்ப மொழியைத் தேர்ந்தெடுக்கவும்"
    override val continueBtn = "தொடரவும்"

    override val greeting = "வணக்கம்"
    override val tagline = "பெங்களூருக்கான உங்கள் குடிமை கட்டளை மையம்."
    override val aiTitle = "ஜெமினி  ஃப்ளாஷ் சிவிக் AI"
    override val aiQuote = "\"சிஎம்ஹெச் சாலை அருகில் தெருவிளக்கு பழுதடைந்துள்ளது.\""
    override val aiPromptDesc = "எந்தவொரு குடிமை குறை அல்லது நலத்திட்டம் பற்றியும் கேட்கலாம்."
    override val askAiBtn = "AI உதவியாளரிடம் கேளுங்கள்"
    override val fileGrievance = "புகார் பதிவு செய்க"
    override val mapPinSub = "வரைபட பின் மற்றும் படிவம்"
    override val exploreCity = "நகரத்தை ஆராயுங்கள்"
    override val exploreSub = "வரைபடம் மற்றும் 3D இரட்டை"
    override val karmaWallet = "கர்மா பணப்பை"
    override val petitions = "மனுக்கள்"
    override val brands = "பிராண்டுகள்"
    override val welfareTitle = "உங்களுக்கான நலத்திட்டங்கள்"
    override val exploreAll = "அனைத்தையும் காண்க"
    override val activeGrievancesTitle = "நடவடிக்கையில் உள்ள புகார்கள்"
    override val noActiveGrievances = "நடப்புப் புகார்கள் இல்லை"
    override val fileGrievancePrompt = "நீங்கள் இன்னும் எந்தப் புகாரும் அளிக்கவில்லை. வரைபடத்தில் சிக்கலைத் தெரிவிக்க கீழே தட்டவும்."

    override val selectLocation = "வரைபடத்தில் இடத்தை தேர்வு செய்யவும்"
    override val useMyGps = "என் ஜி.பி.எஸ் பயன்படுத்தவும்"
    override val issueCategory = "பிரச்சினை வகை"
    override val customCategoryPrompt = "உங்கள் வகையை உள்ளிடவும்"
    override val attachPhoto = "புகைப்பட சான்றை இணைக்கவும் (விருப்பமானது)"
    override val liveCamera = "நேரலை கேமரா"
    override val fromGallery = "கேலரியிலிருந்து"
    override val submitBtn = "புகாரை சமர்ப்பிக்கவும் (+30 புள்ளிகள்)"

    override val tabHome = "முகப்பு"
    override val tabExplore = "ஆராய்க"
    override val tabTrack = "கண்காணி"
    override val tabWelfare = "திட்டங்கள்"

    override val profileTitle = "குடிமக்கள் சுயவிவரம்"
    override val editDetails = "விவரங்களைத் திருத்தவும்"
    override val saveDetails = "விவரங்களைச் சேமிக்கவும்"
    override val fullNameLabel = "முழு பெயர்"
    override val phoneLabel = "தொலைபேசி எண்"
    override val emailLabel = "மின்னஞ்சல் முகவரி"
    override val wardLabel = "வார்டு & பகுதி"
    override val citizenIdLabel = "குடிமக்கள் ஐடி"
    override val appLanguageSection = "செயலி மொழி"
    override val selectLanguagePrompt = "செயலி மொழியை உடனே மாற்றவும்"
    override val karmaBalanceLabel = "கர்மா புள்ளிகள்"
    override val tierLabel = "குடிமை நிலை"
    override val profileUpdatedToast = "சுயவிவர விவரங்கள் சேமிக்கப்பட்டன!"
    override val languageUpdatedToast = "செயலி மொழி மாற்றப்பட்டது!"
    override val statsResolved = "தீர்க்கப்பட்ட பிரச்சினைகள்"
    override val statsActive = "நடப்பு புகார்கள்"
    override val statsUpvotes = "சமூக ஆதரவு"

    override val schemesTitle = "சரிபார்க்கப்பட்ட நலத்திட்டங்கள்"
    override val schemesSubtitle = "குடிமக்களுக்கான நேரடி அரசு நன்மைகள்"
    override val searchSchemes = "திட்டங்கள், நன்மைகளைத் தேடுங்கள்..."
    override val allCategory = "அனைத்தும்"
    override val healthcareCategory = "சுகாதாரம்"
    override val housingCategory = "வீட்டுவசதி"
    override val farmersCategory = "விவசாயிகள்"
    override val checkEligibility = "AI உடன் தகுதியைச் சரிபார்க்கவும்"

    override val walletTitle = "கர்மா பணப்பை"
    override val walletSubtitle = "செயலில் உள்ள குடிமக்கள் பங்களிப்பால் பெறப்பட்டது"
    override val redeemPoints = "புள்ளிகளை மீட்டெடுக்கவும்"
    override val partnerRewards = "குடிமை கூட்டாளர் வெகுமதிகள்"

    override val trackingTitle = "நேரலை சிக்கல் கண்காணிப்பு"
    override val chatWithOfficer = "அதிகாரியுடன் பேசவும்"
    override val shareIssue = "சிக்கலைப் பகிரவும்"

    override val spatialExplorer = "நகர இடஞ்சார்ந்த எக்ஸ்ப்ளோரர்"
    override val map2d = "2D வரைபட காட்சி"
    override val twin3d = "3D டிஜிட்டல் இரட்டை"
}

object TeluguStrings : AppStrings {
    override val languageCode = "te"
    override val welcomeTitle = "స్వాగతం"
    override val welcomeSubtitle = "బెంగళూరు కోసం మీ పౌర కమాండ్ సెంటర్."
    override val chooseLanguage = "మీ ప్రాధాన్య భాషను ఎంచుకోండి"
    override val continueBtn = "కొనసాగించండి"

    override val greeting = "స్వాగతం"
    override val tagline = "బెంగళూరు కోసం మీ పౌర కమాండ్ సెంటర్."
    override val aiTitle = "జెమిని  ఫ్లాష్ పౌర AI"
    override val aiQuote = "\"సీఎంహెచ్ రోడ్డు వద్ద వీధిదీపం పనిచేయడం లేదు.\""
    override val aiPromptDesc = "ఏదైనా పౌర సమస్య లేదా సంక్షేమ పథకం గురించి అడగండి."
    override val askAiBtn = "AI సహాయకుడిని అడగండి"
    override val fileGrievance = "ఫిర్యాదు చేయండి"
    override val mapPinSub = "మ్యాప్ పిన్ & ఫారమ్"
    override val exploreCity = "నగరాన్ని అన్వేషించండి"
    override val exploreSub = "మ్యాప్ & 3D ట్విన్"
    override val karmaWallet = "కర్మ వాలెట్"
    override val petitions = "పిటిషన్లు"
    override val brands = "బ్రాండ్‌లు"
    override val welfareTitle = "మీ కోసం సంక్షేమ పథకాలు"
    override val exploreAll = "అన్నీ చూడండి"
    override val activeGrievancesTitle = "పురోగతిలో ఉన్న ఫిర్యాదులు"
    override val noActiveGrievances = "ఫిర్యాదులు లేవు"
    override val fileGrievancePrompt = "మీరు ఇంకా ఎటువంటి ఫిర్యాదు చేయలేదు. సమస్యను నివేదించడానికి క్రింద నొక్కండి."

    override val selectLocation = "మ్యాప్‌లో స్థలాన్ని ఎంచుకోండి"
    override val useMyGps = "నా GPS ఉపయోగించండి"
    override val issueCategory = "సమస్య వర్గం"
    override val customCategoryPrompt = "మీ వర్గాన్ని నమోదు చేయండి"
    override val attachPhoto = "ఫోటో సాక్ష్యం జోడించండి (ఐచ్ఛికం)"
    override val liveCamera = "లైవ్ కెమెరా"
    override val fromGallery = "గ్యాలరీ నుండి"
    override val submitBtn = "ఫిర్యాదు సమర్పించండి (+30 పాయింట్లు)"

    override val tabHome = "హోమ్"
    override val tabExplore = "అన్వేషించండి"
    override val tabTrack = "ట్రాక్"
    override val tabWelfare = "సంక్షేమం"

    override val profileTitle = "పౌర ప్రొఫైల్"
    override val editDetails = "పౌర వివరాలను సవరించండి"
    override val saveDetails = "వివరాలను సేవ్ చేయండి"
    override val fullNameLabel = "పూర్తి పేరు"
    override val phoneLabel = "ఫోన్ నంబర్"
    override val emailLabel = "ఇమెయిల్ చిరునామా"
    override val wardLabel = "వార్డు & ప్రాంతం"
    override val citizenIdLabel = "పౌర ఐడి"
    override val appLanguageSection = "యాప్ భాష"
    override val selectLanguagePrompt = "యాప్ భాషను తక్షణమే మార్చండి"
    override val karmaBalanceLabel = "కర్మ పాయింట్లు"
    override val tierLabel = "పౌర స్థాయి"
    override val profileUpdatedToast = "ప్రొఫైల్ వివరాలు సేవ్ చేయబడ్డాయి!"
    override val languageUpdatedToast = "యాప్ భాష మార్చబడింది!"
    override val statsResolved = "పరిష్కరించబడిన సమస్యలు"
    override val statsActive = "క్రియాశీల ఫిర్యాదులు"
    override val statsUpvotes = "కమ్యూనిటీ మద్దతు"

    override val schemesTitle = "ధృవీకరించబడిన సంక్షేమ పథకాలు"
    override val schemesSubtitle = "పౌరుల కోసం ప్రత్యక్ష ప్రభుత్వ ప్రయోజనాలు"
    override val searchSchemes = "పథకాలు, ప్రయోజనాలను శోధించండి..."
    override val allCategory = "అన్నీ"
    override val healthcareCategory = "ఆరోగ్యం"
    override val housingCategory = "గృహనిర్మాణం"
    override val farmersCategory = "రైతులు"
    override val checkEligibility = "AI తో అర్హతను తనిఖీ చేయండి"

    override val walletTitle = "కర్మ వాలెట్"
    override val walletSubtitle = "క్రియాశీల పౌర భాగస్వామ్యం ద్వారా సంపాదించారు"
    override val redeemPoints = "పాయింట్లను రీడీమ్ చేయండి"
    override val partnerRewards = "పౌర భాగస్వామి రివార్డులు"

    override val trackingTitle = "ప్రత్యక్ష సమస్య ట్రాకింగ్"
    override val chatWithOfficer = "అధికారితో చాట్ చేయండి"
    override val shareIssue = "సమస్యను షేర్ చేయండి"

    override val spatialExplorer = "నగర ప్రాదేశిక ఎక్స్‌ప్లోరర్"
    override val map2d = "2D మ్యాప్ వీక్షణ"
    override val twin3d = "3D డిజిటల్ ట్విన్"
}

object MalayalamStrings : AppStrings {
    override val languageCode = "ml"
    override val welcomeTitle = "സ്വാഗതം"
    override val welcomeSubtitle = "ബെംഗളൂരുവിനായുള്ള നിങ്ങളുടെ സിവിക് കമാൻഡ് സെന്റർ."
    override val chooseLanguage = "നിങ്ങളുടെ ഭാഷ തിരഞ്ഞെടുക്കുക"
    override val continueBtn = "തുടരുക"

    override val greeting = "സ്വാഗതം"
    override val tagline = "ബെംഗളൂരുവിനായുള്ള നിങ്ങളുടെ സിവിക് കമാൻഡ് സെന്റർ."
    override val aiTitle = "ജെമിനി  ഫ്ലാഷ് സിവിക് AI"
    override val aiQuote = "\"സിഎംഎച്ച് റോഡിനടുത്ത് തെരുവ് വിളക്ക് തകരാറിലാണ്.\""
    override val aiPromptDesc = "ഏതെങ്കിലും പരാതിയോ ക്ഷേമപദ്ധതിയോ ചോദിക്കാം."
    override val askAiBtn = "AI സഹായിയോട് ചോദിക്കുക"
    override val fileGrievance = "പരാതി നൽകുക"
    override val mapPinSub = "മാപ്പ് പിൻ & ഫോം"
    override val exploreCity = "നഗരം കാണുക"
    override val exploreSub = "മാപ്പ്, 3D ട്വിൻ"
    override val karmaWallet = "കർമ്മ വാലറ്റ്"
    override val petitions = "ഹർജികൾ"
    override val brands = "ബ്രാൻഡുകൾ"
    override val welfareTitle = "നിങ്ങൾക്കുള്ള ക്ഷേമപദ്ധതികൾ"
    override val exploreAll = "എല്ലാം കാണുക"
    override val activeGrievancesTitle = "നടപടിയുള്ള പരാതികൾ"
    override val noActiveGrievances = "പരാതികൾ ഒന്നുമില്ല"
    override val fileGrievancePrompt = "നിങ്ങൾ പരാതികളൊന്നും നൽകിയിട്ടില്ല. മാപ്പിൽ പരാതി നൽകാൻ താഴെ ടാപ്പ് ചെയ്യുക."

    override val selectLocation = "മാപ്പിൽ സ്ഥലം തിരഞ്ഞെടുക്കുക"
    override val useMyGps = "എന്റെ GPS ഉപയോഗിക്കുക"
    override val issueCategory = "പ്രശ്ന വിഭാഗം"
    override val customCategoryPrompt = "നിങ്ങളുടെ വിഭാഗം നൽകുക"
    override val attachPhoto = "ഫോട്ടോ ചേർക്കുക (ഐച്ഛികം)"
    override val liveCamera = "ലൈവ് ക്യാമറ"
    override val fromGallery = "ഗാലറിയിൽ നിന്ന്"
    override val submitBtn = "പരാതി നൽകുക (+30 പോയിന്റുകൾ)"

    override val tabHome = "ഹോം"
    override val tabExplore = "അന്വേഷിക്കുക"
    override val tabTrack = "ട്രാക്ക്"
    override val tabWelfare = "ക്ഷേമം"

    override val profileTitle = "പൗര പ്രൊഫൈൽ"
    override val editDetails = "വിവരങ്ങൾ എഡിറ്റ് ചെയ്യുക"
    override val saveDetails = "വിവരങ്ങൾ സംരക്ഷിക്കുക"
    override val fullNameLabel = "പൂർണ്ണമായ പേര്"
    override val phoneLabel = "ഫോൺ നമ്പർ"
    override val emailLabel = "ഇമെയിൽ വിലാസം"
    override val wardLabel = "വാർഡും പ്രദേശവും"
    override val citizenIdLabel = "പൗര ഐഡി"
    override val appLanguageSection = "ആപ്പ് ഭാഷ"
    override val selectLanguagePrompt = "ആപ്പ് ഭാഷ തൽക്ഷണം മാറ്റുക"
    override val karmaBalanceLabel = "കർമ്മ പോയിന്റുകൾ"
    override val tierLabel = "പൗര തലം"
    override val profileUpdatedToast = "പ്രൊഫൈൽ വിവരങ്ങൾ സംരക്ഷിച്ചു!"
    override val languageUpdatedToast = "ആപ്പ് ഭാഷ വിജയകരമായി മാറ്റി!"
    override val statsResolved = "പരിഹരിച്ച പരാതികൾ"
    override val statsActive = "സജീവ പരാതികൾ"
    override val statsUpvotes = "സമൂഹ പിന്തുണ"

    override val schemesTitle = "സ്ഥിരീകരിച്ച ക്ഷേമ പദ്ധതികൾ"
    override val schemesSubtitle = "പൗരന്മാർക്കുള്ള സർക്കാർ ആനുകൂല്യങ്ങൾ"
    override val searchSchemes = "പദ്ധതികൾ, ആനുകൂല്യങ്ങൾ തിരയുക..."
    override val allCategory = "എല്ലാം"
    override val healthcareCategory = "ആരോഗ്യം"
    override val housingCategory = "ഭവനം"
    override val farmersCategory = "കർഷകർ"
    override val checkEligibility = "AI ഉപയോഗിച്ച് യോഗ്യത പരിശോധിക്കുക"

    override val walletTitle = "കർമ്മ വാലറ്റ്"
    override val walletSubtitle = "സജീവ പൗര പങ്കാളിത്തത്തിലൂടെ നേടി"
    override val redeemPoints = "പോയിന്റുകൾ വീണ്ടെടുക്കുക"
    override val partnerRewards = "സിവിക് പങ്കാളി റിവാർഡുകൾ"

    override val trackingTitle = "തത്സമയ പ്രശ്ന ട്രാക്കിംഗ്"
    override val chatWithOfficer = "ഉദ്യോഗസ്ഥനുമായി സംസാരിക്കുക"
    override val shareIssue = "പ്രശ്നം പങ്കിടുക"

    override val spatialExplorer = "സിറ്റി സ്പേഷ്യൽ എക്സ്പ്ലോറർ"
    override val map2d = "2D മാപ്പ് കാഴ്ച"
    override val twin3d = "3D ഡിജിറ്റൽ ഇരട്ട"
}
