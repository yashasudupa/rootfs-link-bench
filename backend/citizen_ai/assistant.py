# -*- coding: utf-8 -*-
"""
UrbanSetu - Citizen AI Conversational & Multimodal Grievance Engine
Author: Kiran | Track: Citizen AI + Grievance Automation
Powered by Gemini 3.8 Flash, Multimodal Evidence & Bilingual Kannada/English Engine.
"""
import os, json, re
from google import genai
from google.genai import types
from dotenv import load_dotenv
from citizen_ai.complaint_mailer import ComplaintMailer

load_dotenv()

SYSTEM_PROMPT = (
    "You are UrbanSetu Sahayak, an intelligent AI citizen assistant for India and Karnataka. "
    "You help citizens file civic grievances, access government welfare schemes, navigate healthcare, and earn civic points. "
    "Guidelines: "
    "1. Always respond in the citizen's selected language (especially Kannada if selected or detected). "
    "2. Provide complete, helpful, structured answers with headings and bullet points. "
    "3. Be polite, encouraging, and clear."
)
LANGUAGE_NAMES = {'kn': 'Kannada', 'hi': 'Hindi', 'en': 'English', 'ta': 'Tamil', 'te': 'Telugu'}

def detect_language_from_text(text: str, default_lang: str = 'en') -> str:
    """Detects Kannada or Hindi script from text if not explicitly set."""
    # Check Kannada Unicode range: 0x0C80 - 0x0CFF
    if any('\u0c80' <= char <= '\u0cff' for char in text):
        return 'kn'
    # Check Devanagari (Hindi) Unicode range: 0x0900 - 0x097F
    if any('\u0900' <= char <= '\u097f' for char in text):
        return 'hi'
    # Check Kanglish phonetic markers
    lower = text.lower()
    if any(k in lower for k in ['hallagalu', 'gundigalu', 'madi', 'kaluhisi', 'aagide', 'beku', 'namaskara', 'illi']):
        return 'kn'
    return default_lang

class CitizenAI:
    def __init__(self):
        self.api_key = os.environ.get('GEMINI_API_KEY', '')
        self.client = genai.Client(api_key=self.api_key) if self.api_key else None
        self.model = 'gemini-3.8-flash'
        self.mailer = ComplaintMailer(api_key=self.api_key)

    def detect_intent(self, text):
        t = text.lower()
        if any(w in t for w in ['email', 'mail', 'send complaint', 'complaint to', 'official mail']): return 'GRIEVANCE_EMAIL'
        if any(w in t for w in ['scheme','yojana','benefit','pension','ration','subsidy','kisan','pmjay','pm-jay','awas']): return 'SCHEME'
        if any(w in t for w in ['pothole','garbage','road','water','electricity','complaint','broken','dirty','drainage','light','bescom','bbmp','bwssb','ಗುಂಡಿ','ರಸ್ತೆ','ಕಸ','ನೀರು','ವಿದ್ಯುತ್']): return 'GRIEVANCE'
        if any(w in t for w in ['hospital','health','doctor','medicine','clinic','ayushman','surgery','ambulance']): return 'HEALTH'
        if any(w in t for w in ['points','reward','redeem','coins','offer','discount','karma']): return 'REWARDS'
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

        # If citizen query is a civic complaint or request to report/email an issue,
        # trigger multimodal and bilingual department email resolution and dispatching!
        if self.mailer.is_civic_complaint_query(message):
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

        # Standard Conversational Turn
        system = SYSTEM_PROMPT + f' Always respond in {lang_name}.'
        contents = []
        for h in history[-6:]:
            role = 'user' if h['role'] == 'user' else 'model'
            contents.append(types.Content(role=role, parts=[types.Part(text=h['content'])]))
        contents.append(types.Content(role='user', parts=[types.Part(text=message)]))

        try:
            response = self.client.models.generate_content(
                model=self.model,
                contents=contents,
                config=types.GenerateContentConfig(
                    system_instruction=system,
                    max_output_tokens=2048,
                    temperature=0.3
                )
            )
            reply_text = response.text.strip()
        except Exception as e:
            reply_text = f"UrbanSetu Sahayak: I received your query regarding '{message}'. I can help you report civic issues, track government schemes, and earn reward points."

        return {
            'reply': reply_text,
            'intent': self.detect_intent(message),
            'language': detected_lang
        }
