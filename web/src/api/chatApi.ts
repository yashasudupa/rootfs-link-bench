import { apiClient } from './apiClient';

export interface ChatRequestPayload {
  message: string;
  session_id?: string;
  user_id?: string;
  language?: string;
  tts?: boolean;
  latitude?: number;
  longitude?: number;
  location_name?: string;
  defect_data?: any;
  photo_path?: string;
  audio_b64?: string;
}

export interface ChatResponsePayload {
  session_id: string;
  reply: string;
  intent?: string;
  language?: string;
  audio_b64?: string;
  quick_action_title?: string;
  quick_action_payload?: string;
  complaint_email_data?: any;
}

const GEMINI_API_KEY = import.meta.env.VITE_GEMINI_API_KEY || 'AQ.Ab8RN6LaFssXfpnoJ6nFSWGiV_qGx5bf8ZXP_Ylgz0H9l9K-Pg';

// Fallback civic knowledge engine for Bengaluru / Karnataka public services
function getCivicKnowledgeFallback(userQuery: string, languageCode = 'en'): string {
  const lower = userQuery.toLowerCase().trim();
  const isKn = languageCode === 'kn';
  const isHi = languageCode === 'hi';

  // 1. Greetings
  if (lower === 'hlo' || lower === 'hi' || lower === 'hello' || lower === 'hey' || lower.includes('namaste') || lower.includes('namaskara')) {
    if (isKn) {
      return `ನಮಸ್ಕಾರ! ನಾನು **ಅರ್ಬನ್‌ಸೇತು ಸಹಾಯಕ** (UrbanSetu Sahayak), ನಿಮ್ಮ ಡಿಜಿಟಲ್ ನಾಗರಿಕ ಮಿತ್ರ. 
ರಸ್ತೆ ಗುಂಡಿಗಳು, ಕಸ ವಿಲೇವಾರಿ, ಬೀದಿ ದೀಪಗಳು ಅಥವಾ ಗ್ಯಾರಂಟಿ ಯೋಜನೆಗಳ (ಗೃಹ ಜ್ಯೋತಿ, ಗೃಹ ಲಕ್ಷ್ಮಿ, ಯುವ ನಿಧಿ) ಬಗ್ಗೆ ನೀವು ನನ್ನನ್ನು ಕೇಳಬಹುದು. ಇಂದು ನಾನು ನಿಮಗೆ ಹೇಗೆ ಸಹಾಯ ಮಾಡಲಿ?`;
    }
    if (isHi) {
      return `नमस्ते! मैं **अर्बनसेतु सहायक** (UrbanSetu Sahayak) हूँ, आपका डिजिटल नागरिक सहायक। 
सड़क के गड्ढों, कचरे, स्ट्रीट लाइट या कर्नाटक की जनकल्याण योजनाओं (गृह ज्योति, गृह लक्ष्मी, युवा निधि) से जुड़े किसी भी सवाल के लिए आप मुझसे पूछ सकते हैं। मैं आपकी किस प्रकार सहायता कर सकता हूँ?`;
    }
    return `Hello! Welcome to **UrbanSetu Sahayak**, your dedicated citizen assistant for Bengaluru and Karnataka.

I am here to help you resolve civic grievances, access government welfare schemes, and navigate municipal services:
- **Report Civic Issues:** Potholes, broken streetlights, garbage dumping, or water leakages (use the center '+' button to capture photo evidence).
- **Government Schemes:** Get verified eligibility and application steps for *Gruha Jyothi*, *Gruha Lakshmi*, *Yuva Nidhi*, *Shakti*, and *Annabhagya*.
- **Department Escalation:** File structured grievance reports to BBMP, BESCOM, and BWSSB.

How can I assist you today?`;
  }

  // 1.5 Karnataka 5 Guarantee Schemes Comprehensive Guide
  if (lower.includes('scheme') || lower.includes('welfare') || lower.includes('guarantee') || lower.includes('benefit') || lower.includes('yojana')) {
    if (isKn) {
      return `**ಕರ್ನಾಟಕ ಸರ್ಕಾರದ ಪ್ರಮುಖ ಪಂಚ ಗ್ಯಾರಂಟಿ ಯೋಜನೆಗಳ ವಿವರ:**

1. **ಗೃಹ ಜ್ಯೋತಿ (Gruha Jyothi):** ತಿಂಗಳಿಗೆ 200 ಯುನಿಟ್‌ವರೆಗೆ ಉಚಿತ ಗೃಹಬಳಕೆಯ ವಿದ್ಯುತ್. (ದಾಖಲೆ: ಆಧಾರ್, BESCOM Consumer ID).
2. **ಗೃಹ ಲಕ್ಷ್ಮಿ (Gruha Lakshmi):** ಕುಟುಂಬದ ಯಜಮಾನಿ ಮಹಿಳೆಗೆ ಪ್ರತಿ ತಿಂಗಳು ₹2,000 ನೇರ ನಗದು ವರ್ಗಾವಣೆ. (ದಾಖಲೆ: ರೇಷನ್ ಕಾರ್ಡ್, ಆಧಾರ್, ಬ್ಯಾಂಕ್ ಖಾತೆ).
3. **ಯುವ ನಿಧಿ (Yuva Nidhi):** ನಿರುದ್ಯೋಗಿ ಪದವೀಧರರಿಗೆ ₹3,000/ತಿಂಗಳು, ಡಿಪ್ಲೊಮಾ ಪಾಸಾದವರಿಗೆ ₹1,500/ತಿಂಗಳು (ಗರಿಷ್ಠ 2 ವರ್ಷ).
4. **ಶಕ್ತಿ ಯೋಜನೆ (Shakti):** ಕರ್ನಾಟಕದ ಎಲ್ಲಾ ಮಹಿಳೆಯರಿಗೆ ರಾಜ್ಯದಾದ್ಯಂತ BMTC/KSRTC ಬಸ್‌ಗಳಲ್ಲಿ ಉಚಿತ ಪ್ರಯಾಣ.
5. **ಅನ್ನ ಭಾಗ್ಯ (Anna Bhagya):** BPL/ಅಂತ್ಯೋದಯ ಫಲಾನುಭವಿಗಳಿಗೆ ಉಚಿತ ಅಕ್ಕಿ ಮತ್ತು ಪೌಷ್ಟಿಕ ಆಹಾರ ಧಾನ್ಯಗಳು/DBT.

**ಅರ್ಜಿ ಸಲ್ಲಿಸುವ ವಿಧಾನ:**
- **ಸೇವಾ ಸಿಂಧು ಪೋರ್ಟಲ್:** [sevasindhuservices.karnataka.gov.in](https://sevasindhuservices.karnataka.gov.in)
- ಅಥವಾ ಹತ್ತಿರದ **ಬೆಂಗಳೂರು ಒನ್ (Bangalore One)** / ಕರ್ನಾಟಕ ಒನ್ / ಗ್ರಾಮ ಒನ್ ಕೇಂದ್ರಗಳಿಗೆ ಭೇಟಿ ನೀಡಿ.`;
    }
    return `**Karnataka 5 Guarantee & Government Welfare Schemes Guide:**

The Government of Karnataka provides 5 flagship citizen guarantee programs to support households and students:

### 1. Gruha Jyothi (Free Domestic Electricity)
- **Benefit:** Up to **200 units of free power** per month for domestic households.
- **Eligibility:** Valid for all residential domestic electricity meters (both homeowners and tenants).
- **Documents:** Aadhaar Card, Consumer Account ID from your BESCOM/MESCOM bill, Rental Agreement (if tenant).

### 2. Gruha Lakshmi (Direct Income Support for Women)
- **Benefit:** **₹2,000 per month** transferred directly via DBT to the female head of the family.
- **Eligibility:** Designated woman head on BPL, APL, or Antyodaya ration cards (non-taxpayers).
- **Documents:** Aadhaar Card of woman and spouse, Ration Card, Aadhaar-seeded Bank Account.

### 3. Yuva Nidhi (Youth Unemployment Assistance)
- **Benefit:** **₹3,000/month** for degree graduates and **₹1,500/month** for diploma holders for up to 24 months.
- **Eligibility:** Karnataka students who graduated in eligible academic years and remain unemployed for 180+ days.
- **Documents:** Degree/Diploma Certificate, Aadhaar, Domicile Certificate, Bank Account.

### 4. Shakti Scheme (Free Public Transport)
- **Benefit:** **100% free bus travel** for all women, girl students, and transgender persons across Karnataka state corporations (BMTC, KSRTC, NWKRTC, KKRTC).
- **Documents:** Any Government ID with Karnataka residential address (Aadhaar, Voter ID, Driving License).

### 5. Anna Bhagya (Food Security Scheme)
- **Benefit:** **10 kg free food grains** (or equivalent cash DBT transfer) per person per month.
- **Eligibility:** Priority Household (BPL) and Antyodaya (AAY) ration cardholders.

---

### How to Apply & Verify Eligibility:
1. **Online Application:** Visit the official **Seva Sindhu Portal**: [sevasindhuservices.karnataka.gov.in](https://sevasindhuservices.karnataka.gov.in)
2. **Offline Centers:** Visit any **Bangalore One**, Karnataka One, or Grama One citizen facilitation counter with your Aadhaar and Ration Card.`;
  }

  // 2. Gruha Jyothi Scheme
  if (lower.includes('gruha jyothi') || lower.includes('jyoti') || lower.includes('electricity') || lower.includes('power') || lower.includes('current bill')) {
    if (isKn) {
      return `**ಗೃಹ ಜ್ಯೋತಿ ಯೋಜನೆ (Gruha Jyothi Scheme) ವಿವರ:**

ಕರ್ನಾಟಕ ಸರ್ಕಾರದ ಪ್ರಮುಖ ಯೋಜನೆಯಾಗಿದ್ದು, ಗೃಹಬಳಕೆಯ ಗ್ರಾಹಕರಿಗೆ ತಿಂಗಳಿಗೆ **200 ಯುನಿಟ್‌ವರೆಗೆ ಉಚಿತ ವಿದ್ಯುತ್** ನೀಡಲಾಗುತ್ತದೆ.

**ಅರ್ಹತೆ ಮತ್ತು ಷರತ್ತುಗಳು:**
- ಕೇವಲ ಗೃಹಬಳಕೆಯ ವಿದ್ಯುತ್ ಸಂಪರ್ಕಗಳಿಗೆ ಮಾತ್ರ ಅನ್ವಯಿಸುತ್ತದೆ (ವಾಣಿಜ್ಯ ಉದ್ದೇಶಕ್ಕಲ್ಲ).
- ಸರಾಸರಿ ಬಳಕೆಯ ಲೆಕ್ಕಾಚಾರದ ಮೇಲೆ 10% ಹೆಚ್ಚುವರಿ ಯುನಿಟ್ ಉಚಿತ.

**ಅಗತ್ಯವಿರುವ ದಾಖಲೆಗಳು:**
1. ಆಧಾರ್ ಕಾರ್ಡ್ (Aadhaar Card)
2. ಇತ್ತೀಚಿನ ವಿದ್ಯುತ್ ಬಿಲ್ (Account ID / Consumer ID)
3. ಬಾಡಿಗೆದಾರರಾಗಿದ್ದರೆ ಬಾಡಿಗೆ ಒಪ್ಪಂದ ಪತ್ರ (Rental Agreement)

**ಅರ್ಜಿ ಸಲ್ಲಿಸುವ ವಿಧಾನ:**
- **ಸೇವಾ ಸಿಂಧು ಪೋರ್ಟಲ್:** [sevasindhuservices.karnataka.gov.in](https://sevasindhuservices.karnataka.gov.in)
- ಅಥವಾ ಸಮೀಪದ **ಬೆಂಗಳೂರು ಒನ್ (Bangalore One)** / ಗ್ರಾಮ ಒನ್ ಕೇಂದ್ರಗಳಿಗೆ ಭೇಟಿ ನೀಡಿ.`;
    }
    return `**Gruha Jyothi Scheme (Government of Karnataka) Guide:**

The Gruha Jyothi scheme provides up to **200 units of free electricity per month** to domestic households in Karnataka.

### Key Highlights & Eligibility:
- **Domestic Households Only:** Applicable to residential electrical connections (not commercial).
- **Tenants Eligible:** Tenants with a valid rental agreement and consumer ID can apply.
- **Consumption Cap:** Monthly average consumption calculated + 10% entitlement up to a maximum of 200 units.

### Required Documents:
1. **Aadhaar Card** of the house owner or tenant
2. **Consumer ID / Account ID** from your BESCOM electricity bill
3. **Rental Agreement** (if applying as a tenant)
4. Active Mobile number linked to Aadhaar

### How to Apply:
- Online via the official **Seva Sindhu Portal**: [sevasindhuservices.karnataka.gov.in](https://sevasindhuservices.karnataka.gov.in)
- Offline at any **Bangalore One**, Karnataka One, or Grama One service center.`;
  }

  // 3. Gruha Lakshmi Scheme
  if (lower.includes('gruha lakshmi') || lower.includes('lakshmi') || lower.includes('2000') || lower.includes('women scheme')) {
    return `**Gruha Lakshmi Scheme (Government of Karnataka) Guide:**

Provides **Rs. 2,000 per month** in direct financial assistance to the designated female head of the family.

### Eligibility:
- Female head of the household designated on the Antyodaya, BPL, or APL ration card.
- Government employees and income-tax-paying women or spouses are excluded.

### Required Documents:
1. **Aadhaar Card** of the woman head and spouse
2. **Ration Card** (BPL / APL / AAY)
3. **Bank Account Details** linked with Aadhaar NPCI for direct DBT transfer.

### Application:
Apply on **Seva Sindhu Portal** or at your local **Bangalore One / Karnataka One / Grama One** center.`;
  }

  // 4. Yuva Nidhi Scheme
  if (lower.includes('yuva nidhi') || lower.includes('unemployed') || lower.includes('graduate')) {
    return `**Yuva Nidhi Scheme (Unemployment Assistance) Guide:**

Provides monthly financial aid to fresh unemployed graduates and diploma holders in Karnataka for up to 2 years.

### Benefits:
- **Rs. 3,000/month** for unemployed degree graduates
- **Rs. 1,500/month** for unemployed diploma holders

### Eligibility:
- Must have graduated from a recognized university in Karnataka during the eligible academic year.
- Unemployed for at least 180 days after graduation.
- Apply through **Seva Sindhu Portal**.`;
  }

  // 5. Potholes & Road Complaints
  if (lower.includes('pothole') || lower.includes('road') || lower.includes('gundi') || lower.includes('asphalt') || lower.includes('hump')) {
    return `**Reporting Road Hazards & Potholes:**

I can help you file this complaint directly with the **BBMP Road Infrastructure Division**:

1. **Snap & Report:** Tap the **'+' (Report Hazard)** button in the bottom navigation bar.
2. **Attach Evidence:** Take a quick photo of the road defect. UrbanSetu automatically attaches your GPS coordinates and ward details.
3. **Automated Escalation:** Our system classifies the issue using computer vision and dispatches the complaint to the designated BBMP Ward Engineer.
4. **Track Status:** Monitor inspection, work order assignment, and field repair resolution directly in the **Track** tab.`;
  }

  // 6. Garbage & Sanitation
  if (lower.includes('garbage') || lower.includes('waste') || lower.includes('dump') || lower.includes('kasa') || lower.includes('clean')) {
    return `**Solid Waste Management Grievance:**

For uncollected garbage, illegal dumping, or lack of street sweeping:
- You can file an instant report using the **'+' button** with camera evidence.
- The complaint will be routed directly to the **BBMP Solid Waste Management (SWM) Junior Health Inspector** for your ward.
- Resolving verified civic issues earns you **Karma points** redeemable in the Welfare & Karma Wallet tab!`;
  }

  // 6.5 Central Government & Farmer Welfare Schemes
  if (lower.includes('farmer') || lower.includes('former') || lower.includes('kisan') || lower.includes('agriculture') || lower.includes('fasal') || lower.includes('krishi') || lower.includes('central government')) {
    return `**Central Government Schemes for Farmers (ಕೇಂದ್ರ ಸರ್ಕಾರದ ಕೃಷಿ ಯೋಜನೆಗಳು):**

Here is a comprehensive breakdown of major Government of India initiatives supporting farmers and rural welfare:

### 1. PM-KISAN (Pradhan Mantri Kisan Samman Nidhi)
- **Financial Benefit:** Direct income support of **₹6,000 per year** transferred in 3 equal installments of ₹2,000 directly into the farmer's bank account via DBT.
- **Eligibility:** All landholding farmer families with cultivable land in their name (State Land Records / RTC / Pahani).
- **Application Portal:** [pmkisan.gov.in](https://pmkisan.gov.in) or via Karnataka's **FRUITS Portal** ([fruits.karnataka.gov.in](https://fruits.karnataka.gov.in)) / Grama One.

### 2. PMFBY (Pradhan Mantri Fasal Bima Yojana)
- **Benefit:** Comprehensive crop insurance against non-preventable natural risks (drought, flood, unseasonal rain, pests).
- **Subsidized Premium:** Only **2% for Kharif crops**, **1.5% for Rabi crops**, and **5% for annual commercial/horticultural crops**.
- **Portal:** [pmfby.gov.in](https://pmfby.gov.in)

### 3. Kisan Credit Card (KCC)
- **Benefit:** Concessional institutional credit for crop cultivation and post-harvest expenses with an effective interest rate as low as **4% per annum** (with prompt repayment incentive).
- **Limit:** Up to ₹3 Lakhs loan facility.

### 4. PM-KUSUM (Solar Pumps & Renewable Energy)
- **Benefit:** Up to **60% subsidy** for installing standalone solar agriculture pumps and solarizing grid-connected agricultural pumps.

### 5. Soil Health Card Scheme
- **Benefit:** Free periodic soil nutrient testing and customized fertilizer advisory to optimize crop yield and reduce input costs.

---
**How to Apply in Karnataka:**
Farmers can register once on the **FRUITS Portal** (Farmer Registration and Unified Beneficiary Information System) or visit their local **Raitha Samparka Kendra (RSK)** or **Grama One** center with Aadhaar and RTC land records.`;
  }

  // 7. General Fallback
  return `**UrbanSetu Sahayak Guidance:**

Regarding your query: *"${userQuery}"*

I can assist you with:
- **Central & State Government Schemes:** Detailed guidance on PM-KISAN, PMFBY, Ayushman Bharat, PMAY, and Karnataka's 5 Guarantees (*Gruha Jyothi*, *Gruha Lakshmi*, *Yuva Nidhi*, *Shakti*, *Anna Bhagya*).
- **Civic Grievances:** Tap **'+' (Report)** to submit geo-tagged photo evidence for potholes, drainage, streetlights, or sanitation issues for rapid municipal dispatch.
- **Agriculture, Healthcare & Social Welfare:** Eligibility checks, required documentation, and direct portal links.

Please ask me any question and I will be glad to provide in-depth information!`;
}

export const chatApi = {
  async sendMessage(payload: ChatRequestPayload): Promise<ChatResponsePayload> {
    // 1. Primary Attempt: Live Backend /v1/chat
    try {
      const res = await apiClient.post<ChatResponsePayload>('/v1/chat', payload);
      if (res.data && res.data.reply) {
        return res.data;
      }
    } catch (err) {
      console.warn('[ChatApi] Backend /v1/chat failed, attempting direct Gemini 3.8 Flash client API...');
    }

    // 2. Direct Gemini 3.8 Flash Client API (ChatGPT-level intelligence on all topics)
    if (GEMINI_API_KEY && GEMINI_API_KEY.trim().length > 10) {
      try {
        return await chatApi.callGeminiDirect(payload.message, payload.language || 'en');
      } catch (err) {
        console.warn('[ChatApi] Direct Gemini call failed, retrying backend /v1/chat once...');
      }
    }

    // 3. Retry Attempt on Backend: In case Render is waking up from cold boot
    try {
      await new Promise((r) => setTimeout(r, 800));
      const retryRes = await apiClient.post<ChatResponsePayload>('/v1/chat', payload);
      if (retryRes.data && retryRes.data.reply) {
        return retryRes.data;
      }
    } catch (err) {
      console.info('[ChatApi] Backend unreachable after retry, activating offline knowledge engine');
    }

    // 4. Bulletproof In-Memory Knowledge Engine (Guaranteed 100% Uptime)
    const fallbackText = getCivicKnowledgeFallback(payload.message, payload.language || 'en');
    return {
      session_id: 'session-' + Date.now(),
      reply: fallbackText,
      intent: 'civic_guidance',
      language: payload.language || 'en',
    };
  },

  async callGeminiDirect(userQuery: string, languageCode: string): Promise<ChatResponsePayload> {
    const langNames: Record<string, string> = {
      kn: 'Kannada',
      hi: 'Hindi',
      ta: 'Tamil',
      te: 'Telugu',
      ml: 'Malayalam',
      en: 'English',
    };
    const targetLang = langNames[languageCode] || 'English';

    const systemPrompt = `You are UrbanSetu Sahayak, an exceptionally capable, intelligent, and versatile AI assistant for citizens across India and Karnataka, operating with ChatGPT-level broad knowledge and responsiveness.
Answer questions accurately, helpfully, and authoritatively across ALL domains and fields without exception:
1. Central and State Government schemes (PM-KISAN, PM Fasal Bima, KCC, Soil Health Card, PM-KUSUM, Ayushman Bharat, PMAY, Mudra, Sukanya Samriddhi, Gruha Lakshmi, Yuva Nidhi, Gruha Jyothi, Shakti, Anna Bhagya).
2. Agriculture, farming, rural development, subsidies, business, technology, healthcare, education, legal rights, and daily life.
3. For civic issues (potholes, garbage, streetlights, BESCOM electricity, BWSSB water), guide citizens to tap '+' to upload geo-tagged photo evidence.
Never refuse general or non-civic questions. Always provide rich, comprehensive, structured, and actionable explanations with clear markdown headings, bullet points, eligibility criteria, and step-by-step guidance in the user's requested language (${targetLang}).`;

    const url = `https://generativelanguage.googleapis.com/v1beta/models/gemini-3.8-flash:generateContent?key=${GEMINI_API_KEY}`;
    
    const response = await fetch(url, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        systemInstruction: {
          parts: [{ text: systemPrompt }]
        },
        contents: [
          {
            role: 'user',
            parts: [{ text: userQuery }]
          }
        ],
        generationConfig: {
          maxOutputTokens: 2048,
          temperature: 0.2
        }
      })
    });

    if (!response.ok) {
      throw new Error(`Gemini API error: ${response.statusText}`);
    }

    const data = await response.json();
    const replyText = data?.candidates?.[0]?.content?.parts?.[0]?.text || 'No response received from assistant.';

    return {
      session_id: 'session-' + Date.now(),
      reply: replyText,
      intent: 'general_query',
      language: languageCode,
    };
  },

  async sendVoiceComplaint(formData: FormData) {
    const res = await apiClient.post('/v1/voice/complaint-from-audio', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
    return res.data;
  },

  async getTTS(text: string, language = 'en') {
    const res = await apiClient.post('/v1/voice/tts', { text, language });
    return res.data;
  }
};
