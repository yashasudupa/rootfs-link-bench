# -*- coding: utf-8 -*-
import os
import base64
import io
from gtts import gTTS
from google import genai
from google.genai import types

LANG_MAP = {'kn': 'kn', 'hi': 'hi', 'en': 'en', 'ta': 'ta', 'te': 'te'}

def text_to_speech(text: str, language: str = 'en') -> str:
    """Synthesizes speech using Google Text-to-Speech in citizen language (Kannada, Hindi, English)."""
    lang_code = LANG_MAP.get(language, 'en')
    # Filter out markdown formatting like **, ##, etc. for cleaner audio
    clean_text = text.replace('**', '').replace('##', '').replace('🏛️', '').replace('📧', '').replace('📍', '').replace('📸', '')
    # Truncate to first 300 characters for snappy voice response in mobile app
    if len(clean_text) > 300:
        clean_text = clean_text[:300] + "..."
    tts = gTTS(text=clean_text, lang=lang_code, slow=False)
    buf = io.BytesIO()
    tts.write_to_fp(buf)
    buf.seek(0)
    return base64.b64encode(buf.read()).decode('utf-8')

def decode_audio(b64: str) -> bytes:
    return base64.b64decode(b64)

def transcribe_audio_speech(audio_bytes: bytes, mime_type: str = "audio/mp3", api_key: str = None) -> str:
    """
    Transcribes vernacular citizen voice audio (Kannada, Hindi, English, Tanglish)
    using Gemini 3.8 Flash Multimodal Audio Intelligence.
    """
    key = api_key or os.environ.get("GEMINI_API_KEY", "")
    if not key:
        return "Audio received (Transcription key unavailable)."
    
    client = genai.Client(api_key=key)
    prompt = (
        "You are an expert Indian Speech-to-Text transcriber for the UrbanSetu Civic System. "
        "Transcribe this voice audio accurately. "
        "If the speaker speaks in Kannada, transcribe in authentic Kannada (or retain phonetic accuracy). "
        "If Hindi, transcribe in Hindi. If English or mixed Tanglish/Kanglish, capture accurately. "
        "Output ONLY the transcribed words, with no explanations or preamble."
    )
    try:
        response = client.models.generate_content(
            model="gemini-3.8-flash",
            contents=[
                types.Part.from_bytes(data=audio_bytes, mime_type=mime_type),
                prompt
            ]
        )
        return response.text.strip()
    except Exception as e:
        print(f"[SpeechService] Transcription error: {e}")
        return ""
