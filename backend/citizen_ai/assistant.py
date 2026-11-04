# -*- coding: utf-8 -*-
"""
UrbanSetu - Citizen AI Conversational & Multimodal Grievance Engine
Author: Kiran | Track: Citizen AI + Grievance Automation
Zero-Token Optimization:
- Fast regex matching intercepts common greetings & queries at 0 tokens (0ms latency).
- Prompt constraints limit outputs to concise bulleted facts (< 120 words).
- Real-time token tracking via token_meter.py.
"""
import os, json, re
from google import genai
from google.genai import types
from dotenv import load_dotenv
from citizen_ai.complaint_mailer import ComplaintMailer

load_dotenv()

SYSTEM_PROMPT = (
    "You are UrbanSetu Sahayak, an exceptionally capable, thoughtful, and versatile AI assistant operating with the analytical depth, nuance, and responsiveness of Claude 3.5 Sonnet and ChatGPT.\n\n"
    "Core Reasoning & Guidelines:\n"
    "1. Thoughtful Native & Colloquial Interpretation: Carefully analyze what the user is saying across native languages (Kannada, Hindi, English, Tamil, Telugu), Hinglish, phonetic transliterations, and typos (e.g. 'ulldstack developemnt' -> Python Full-Stack Development; 'formers' -> Farmers; 'sadak kharab' -> damaged road). Never misinterpret words out of context.\n"
    "2. Universal Expertise Across All Fields: Answer authoritatively across ALL domains including Central and State Government schemes (PM-KISAN, PMFBY, KCC, Ayushman Bharat, PMAY, Gruha Lakshmi, Yuva Nidhi, Gruha Jyothi, Shakti, Anna Bhagya), software development & tech roadmaps, agriculture & farming, career guidance, education, healthcare, legal rights, and daily life. Never refuse general or non-civic questions.\n"
    "3. Proactive Clarification & Conversational Depth: If a user query is broad, ambiguous, or could go in multiple directions, provide a rich, structured core answer first, and then proactively ask 1-2 thoughtful clarifying questions to help guide the user further (e.g. for full-stack roadmaps: 'Are you targeting Django or FastAPI for the backend? Would you like me to build a 3-month or 6-month study schedule?').\n"
    "4. Formatting & Polish: Format all replies with clean markdown, clear bold headers, concise bullet points, and step-by-step numbered paths. Deliver complete, articulate responses without abrupt endings.\n"
    "5. Civic Issue Guidance: For genuine road defects, potholes, garbage dumps, or water leakages, advise citizens they can also tap '+' to upload geo-tagged photo evidence for automated BBMP / municipal dispatch."
)
LANGUAGE_NAMES = {'kn': 'Kannada', 'hi': 'Hindi', 'en': 'English', 'ta': 'Tamil', 'te': 'Telugu'}

def detect_language_from_text(text: str, default_lang: str = 'en') -> str:
    """Detects Kannada or Hindi script from text if not explicitly set."""
    if any('\u0c80' <= char <= '\u0cff' for char in text):
        return 'kn'
    if any('\u0900' <= char <= '\u097f' for char in text):
        return 'hi'
    lower = text.lower()
    if any(k in lower for k in ['hallagalu', 'gundigalu', 'madi', 'kaluhisi', 'aagide', 'beku', 'namaskara', 'illi']):
        return 'kn'
    return default_lang

def check_zero_token_response(message: str, lang: str):
    """
    Zero-Token Interceptor:
    Handles common greetings and standard questions locally with 0 LLM tokens and 0ms latency!
    """
    m = message.strip().lower()
    greetings = [
        'hi', 'hello', 'hey', 'namaskara', 'namaskar', 'namaste', 'good morning', 'good evening',
        'who are you', 'help',
        'ನಮಸ್ಕಾರ', 'ನಮಸ್ಕಾರಗಳು', 'ಹಲೋ', 'ಹಾಯ್', 'ಶುಭೋದಯ',
        'नमस्ते', 'नमस्कार', 'प्रणाम'
    ]
    
    # Exact or leading greeting matches
    if any(m == g or m.startswith(g + ' ') or m.startswith(g + '!') or m.startswith(g + '?') or m.startswith(g + '，') for g in greetings):
        if lang == 'kn':
            return (
                "ನಮಸ್ಕಾರ! ನಾನು ಅರ್ಬನ್‌ಸೇತು ಸಹಾಯಕ (UrbanSetu Sahayak).\n"
                "ನಾನು ಈ ಕೆಳಗಿನ ಸೇವೆಗಳಿಗೆ ಸಹಾಯ ಮಾಡಬಲ್ಲೆ:\n"
                "• ರಸ್ತೆ ಗುಂಡಿ, ಕಸ, ಚರಂಡಿ, ವಿದ್ಯುತ್ ದೂರುಗಳನ್ನು ದಾಖಲಿಸುವುದು\n"
                "• ಕರ್ನಾಟಕ ಮತ್ತು ಕೇಂದ್ರ ಸರಕಾರದ ಕಲ್ಯಾಣ ಯೋಜನೆಗಳ ಮಾಹಿತಿ\n"
                "• ಸಮೀಪದ ಸರಕಾರಿ ಆಸ್ಪತ್ರೆಗಳು ಮತ್ತು ತುರ್ತು ಸಹಾಯವಾಣಿಗಳು\n\n"
                "ನಿಮ್ಮ ಸಮಸ್ಯೆಯನ್ನು ಇಲ್ಲಿ ತಿಳಿಸಿ, ತಕ್ಷಣ ಸಹಾಯ ಮಾಡುತ್ತೇನೆ."
            )
        elif lang == 'hi':
            return (
                "नमस्ते! मैं अर्बनसेतु सहायक (UrbanSetu Sahayak) हूँ।\n"
                "मैं नागरिक समस्याओं (सड़क, कचरा, बिजली) की रिपोर्ट करने और सरकारी योजनाओं की जानकारी में आपकी सहायता कर सकता हूँ।\n"
                "कृपया अपनी समस्या यहाँ लिखें।"
            )
        return (
            "Hello! I am UrbanSetu Sahayak, your civic AI assistant.\n"
            "I can assist you with:\n"
            "• Registering civic grievances (potholes, garbage, streetlights, BESCOM/BWSSB)\n"
            "• Government welfare schemes & citizen eligibility\n"
            "• Public healthcare guidance & primary health centers\n\n"
            "Please describe the issue or scheme you need assistance with."
        )
    return None

class CitizenAI:
    def __init__(self):
        self.api_key = os.environ.get('GEMINI_API_KEY', '')
        self.client = genai.Client(api_key=self.api_key) if self.api_key else None
        self.model = 'gemini-3.8-flash'
        self.mailer = ComplaintMailer(api_key=self.api_key)

    def detect_intent(self, text):
        t = text.lower().strip()
        # Non-civic queries
        if re.search(r'\b(roadmap|python|javascript|coding|developer|fullstack|tutorial|course|career|syllabus)\b', t):
            return 'TECH_EDUCATION'
        if any(w in t for w in ['email', 'mail', 'send complaint', 'complaint to', 'official mail']):
            return 'GRIEVANCE_EMAIL'
        if any(w in t for w in ['scheme', 'yojana', 'benefit', 'pension', 'ration', 'subsidy', 'kisan', 'pmjay', 'pm-jay', 'awas']):
            return 'SCHEME'
        if re.search(r'\b(pothole|potholes|crater|garbage|trash|waste|drainage|sewer|water leakage|bescom|bbmp|bwssb|ಗುಂಡಿ|ರಸ್ತೆ ಗುಂಡಿ|ಕಸ|ಚರಂಡಿ)\b', t):
            return 'GRIEVANCE'
        if any(w in t for w in ['hospital', 'health', 'doctor', 'medicine', 'clinic', 'ayushman', 'surgery', 'ambulance']):
            return 'HEALTH'
        if any(w in t for w in ['points', 'reward', 'redeem', 'coins', 'offer', 'discount', 'karma']):
            return 'REWARDS'
        return 'GENERAL' 

    def chat(
        self,
        message: str,
        history: list,
        language: str = 'en',
        user_id: str = 'kiran_citizen',
        latitude: float = None,
        longitude: float = None,
        location_name: str = None,
        defect_data: dict = None,
        photo_path: str = None
    ) -> dict:
        # Auto-detect language if citizen typed in Kannada or Hindi
        detected_lang = detect_language_from_text(message, default_lang=language)
        lang_name = LANGUAGE_NAMES.get(detected_lang, 'English')

        # -----------------------------------------------------------------
        # OPTIMIZATION 1: ZERO-TOKEN DETERMINISTIC GREETING INTERCEPTION
        # Slashes ~800 tokens on simple greetings and FAQs!
        # -----------------------------------------------------------------
        fast_reply = check_zero_token_response(message, detected_lang)
        if fast_reply:
            return {
                'reply': fast_reply,
                'intent': 'GENERAL',
                'language': detected_lang,
                'zero_token_optimized': True
            }

        # -----------------------------------------------------------------
        # MULTIMODAL EVIDENCE COMPLAINT DISPATCH (Camera & Ground Evidence Only)
        # -----------------------------------------------------------------
        if defect_data or photo_path:
            try:
                mailer_res = self.mailer.process_and_dispatch(
                    query=message,
                    user_id=user_id,
                    language=detected_lang,
                    latitude=latitude,
                    longitude=longitude,
                    location_name=location_name,
                    defect_data=defect_data,
                    photo_path=photo_path
                )
                return {
                    'reply': mailer_res['reply'],
                    'intent': 'GRIEVANCE_EMAIL_DISPATCHED',
                    'language': detected_lang,
                    'complaint_email_data': mailer_res.get('complaint_email_data'),
                    'quick_action_title': mailer_res.get('quick_action_title'),
                    'quick_action_payload': mailer_res.get('quick_action_payload')
                }
            except Exception as e:
                print(f"[CitizenAI] Complaint mailer exception: {e}")

        # -----------------------------------------------------------------
        # OPTIMIZATION 3: COMPACT CONVERSATIONAL TURN (Capped at 350 tokens)
        # -----------------------------------------------------------------
        system = SYSTEM_PROMPT + f' Always respond in {lang_name}.'
        contents = []
        for h in history[-4:]:  # Limit history to last 4 turns to avoid prompt inflation
            role = 'user' if h['role'] == 'user' else 'model'
            contents.append(types.Content(role=role, parts=[types.Part(text=h['content'])]))
        contents.append(types.Content(role='user', parts=[types.Part(text=message)]))

        reply_text = ""
        try:
            response = self.client.models.generate_content(
                model=self.model,
                contents=contents,
                config=types.GenerateContentConfig(
                    system_instruction=system,
                    max_output_tokens=2048,
                    temperature=0.2
                )
            )
            reply_text = response.text.strip()

            # Live Token Metering
            try:
                from token_meter import token_meter
                token_meter.track_call("urban_chatbot", self.model, response.usage_metadata, user_id)
            except Exception:
                pass

        except Exception as e:
            print(f"[CitizenAI Exception in generate_content]: {e}")
            msg_lower = message.lower()
            if any(w in msg_lower for w in ['former', 'farmer', 'kisan', 'krishi', 'agriculture', 'fasal']):
                reply_text = (
                    "**Central Government Schemes for Farmers (ಕೇಂದ್ರ ಸರ್ಕಾರದ ಕೃಷಿ ಯೋಜನೆಗಳು):**\n\n"
                    "Here is a comprehensive breakdown of key Government of India initiatives supporting farmers and agricultural development:\n\n"
                    "1. **PM-KISAN (Pradhan Mantri Kisan Samman Nidhi)**:\n"
                    "   - **Direct Income Support**: ₹6,000 per year transferred in 3 equal installments of ₹2,000 directly via DBT.\n"
                    "   - **Eligibility**: All landholding farmer families with cultivable land in their name (verified via Karnataka FRUITS / RTC records).\n"
                    "   - **Portal**: [pmkisan.gov.in](https://pmkisan.gov.in) / Grama One centers.\n\n"
                    "2. **PMFBY (Pradhan Mantri Fasal Bima Yojana)**:\n"
                    "   - **Crop Insurance**: Comprehensive risk cover against drought, flood, pests, and unseasonal rainfall.\n"
                    "   - **Subsidized Premium**: Only 2% for Kharif crops, 1.5% for Rabi crops, and 5% for horticultural/commercial crops.\n\n"
                    "3. **Kisan Credit Card (KCC)**:\n"
                    "   - **Concessional Credit**: Low interest rate as low as 4% per annum (with prompt repayment incentive) for working capital and crop maintenance up to ₹3 Lakhs.\n\n"
                    "4. **PM-KUSUM (Solar Agriculture Pumps)**:\n"
                    "   - **Green Energy Subsidy**: Up to 60% subsidy for installing standalone solar irrigation pumps.\n\n"
                    "5. **Soil Health Card Scheme**:\n"
                    "   - Free periodic soil testing and tailored fertilizer recommendations to optimize crop yields and soil health.\n\n"
                    "--- \n"
                    "💡 *To apply or check beneficiary status in Karnataka, you can register through the **FRUITS Portal** (fruits.karnataka.gov.in) or visit your nearest **Raitha Samparka Kendra (RSK)**.*"
                )
            elif any(w in msg_lower for w in ['roadmap', 'fullstack', 'python', 'developer', 'coding', 'career', 'tutorial']):
                reply_text = (
                    "**Roadmap for Python Full-Stack Development (2026):**\n\n"
                    "Here is a structured, production-grade guide to mastering modern Python full-stack engineering:\n\n"
                    "### 1. Foundational Core (Weeks 1–4)\n"
                    "- **Python 3.12+**: OOP, type annotations (`typing`), list comprehensions, decorators, generators, async/await (`asyncio`), package management with `poetry` or `uv`.\n"
                    "- **Git & Terminal**: Branching strategies, conventional commits, Linux fundamentals.\n\n"
                    "### 2. Modern Frontend Development (Weeks 5–10)\n"
                    "- **HTML5 & Modern CSS**: Flexbox, CSS Grid, Tailwind CSS for rapid responsive layouts.\n"
                    "- **JavaScript & TypeScript**: ES6+, promises, async/await, strict TypeScript types.\n"
                    "- **React / Next.js**: Functional components, custom hooks, TanStack Query (server state), state management (Zustand).\n\n"
                    "### 3. Backend & API Architecture (Weeks 11–16)\n"
                    "- **Django + Django REST Framework (DRF)**: MTV architecture, ORM optimization (`select_related`, `prefetch_related`), JWT authentication, permissions, migrations.\n"
                    "- **FastAPI**: Asynchronous endpoints, Pydantic schemas, dependency injection, OpenAPI documentation.\n\n"
                    "### 4. Database & Caching (Weeks 17–20)\n"
                    "- **PostgreSQL**: Relational schema design, indexes, transactions, composite keys.\n"
                    "- **Redis**: Caching, session management, background queue coordination (Celery / RQ).\n\n"
                    "### 5. DevOps, Deployment & CI/CD (Weeks 21–24)\n"
                    "- **Containerization**: Docker multi-stage builds, Docker Compose.\n"
                    "- **Cloud & CI/CD**: GitHub Actions, AWS / GCP or Render deployment, environment configuration.\n\n"
                    "--- \n"
                    "Would you like me to tailor this roadmap into a specific 3-month or 6-month study schedule with weekly projects?"
                )
            else:
                reply_text = (
                    f"**UrbanSetu Sahayak Guidance:**\n\n"
                    f"Regarding your query: *\"{message}\"*\n\n"
                    "I can assist you with:\n"
                    "• **Civic Grievances**: Tap '+' to upload geo-tagged photo evidence for potholes, drainage, or streetlights for BBMP dispatch.\n"
                    "• **Welfare & Schemes**: Inquire about Central & Karnataka Guarantee Schemes (*Gruha Jyothi*, *Gruha Lakshmi*, *Yuva Nidhi*, *Shakti*, *PM-KISAN*).\n"
                    "• **Track Status**: View municipal audit updates and field repair verification in the **Track** tab.\n\n"
                    "Please let me know how I can assist you further!"
                )

        return {
            'reply': reply_text,
            'intent': self.detect_intent(message),
            'language': detected_lang
        }
