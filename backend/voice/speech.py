import os
import re
import base64
import io
from gtts import gTTS
from google import genai
from google.genai import types

LANG_MAP = {
    'kn': 'kn',
    'hi': 'hi',
    'ta': 'ta',
    'te': 'te',
    'ml': 'ml',
    'en': 'en',
    'en-IN': 'en',
    'kn-IN': 'kn',
    'hi-IN': 'hi',
    'ta-IN': 'ta',
    'te-IN': 'te',
    'ml-IN': 'ml',
}

def clean_text_for_speech(text: str) -> str:
    """Removes emojis, markdown symbols, and formatting for clear natural speech."""
    if not text:
        return ""
    # Strip all Unicode emojis and presentation selectors
    text = re.sub(
        r'[\U00010000-\U0010ffff]|[\u2600-\u27bf]|[\u2300-\u23ff]|[\u2b50-\u2b55]|[\ufe00-\ufe0f]|[\u200d]',
        '',
        text
    )
    # Strip markdown headers, bold, italics, code ticks, blockquotes
    text = re.sub(r'[*#_~`>]', ' ', text)
    # Convert markdown links [text](url) -> text
    text = re.sub(r'\[([^\]]+)\]\([^)]+\)', r'\1', text)
    # Remove web urls
    text = re.sub(r'https?://\S+', '', text)
    # Strip bullet characters (•, -, +, *) at line starts
    text = re.sub(r'^\s*[•\-\+\*]\s*', '', text, flags=re.MULTILINE)
    # Normalize multiple whitespace
    text = re.sub(r'\s+', ' ', text).strip()
    return text

def text_to_speech(text: str, language: str = 'en') -> str:
    """Synthesizes speech using Google Text-to-Speech in citizen language (Kannada, Hindi, Tamil, Telugu, Malayalam, English)."""
    lang_code = LANG_MAP.get(language, LANG_MAP.get(language[:2], 'en'))
    clean_text = clean_text_for_speech(text)
    if not clean_text:
        clean_text = "ಧನ್ಯವಾದಗಳು" if lang_code == 'kn' else "Thank you"
    
    # Allow full text playback up to 3000 characters without early truncation
    if len(clean_text) > 3000:
        clean_text = clean_text[:3000]
        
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
