import os, json
from google import genai
from google.genai import types
from dotenv import load_dotenv
load_dotenv()

SYSTEM_PROMPT = (
    "You are UrbanSetu Sahayak, an intelligent AI citizen assistant for India. "
    "You help citizens access government schemes, file civic grievances, navigate health services, and earn civic points. "
    "Guidelines: "
    "1. Always respond in the citizen's selected language. "
    "2. Provide complete, helpful, structured answers with headings and bullet points. "
    "3. Be polite, encouraging, and clear."
)
LANGUAGE_NAMES = {'kn': 'Kannada', 'hi': 'Hindi', 'en': 'English', 'ta': 'Tamil', 'te': 'Telugu'}

class CitizenAI:
    def __init__(self):
        self.client = genai.Client(api_key=os.environ['GEMINI_API_KEY'])
        self.model = 'gemini-3.8-flash'

    def detect_intent(self, text):
        t = text.lower()
        if any(w in t for w in ['scheme','yojana','benefit','pension','ration','subsidy','kisan','pmjay','pm-jay','awas']): return 'SCHEME'
        if any(w in t for w in ['pothole','garbage','road','water','electricity','complaint','broken','dirty','drainage','light']): return 'GRIEVANCE'
        if any(w in t for w in ['hospital','health','doctor','medicine','clinic','ayushman','surgery','ambulance']): return 'HEALTH'
        if any(w in t for w in ['points','reward','redeem','coins','offer','discount','karma']): return 'REWARDS'
        return 'GENERAL'

    def chat(self, message, history, language='en'):
        lang_name = LANGUAGE_NAMES.get(language, 'English')
        system = SYSTEM_PROMPT + f' Always respond in {lang_name}.'
        contents = []
        for h in history[-6:]:
            role = 'user' if h['role'] == 'user' else 'model'
            contents.append(types.Content(role=role, parts=[types.Part(text=h['content'])]))
        contents.append(types.Content(role='user', parts=[types.Part(text=message)]))

        response = self.client.models.generate_content(
            model=self.model,
            contents=contents,
            config=types.GenerateContentConfig(
                system_instruction=system,
                max_output_tokens=2048,
                temperature=0.3,
                thinking_config=types.ThinkingConfig(thinking_budget=0)
            )
        )
        return {'reply': response.text.strip(), 'intent': self.detect_intent(message)}
