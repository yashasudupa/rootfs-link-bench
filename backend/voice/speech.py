import base64, io
from gtts import gTTS
LANG_MAP = {'kn':'kn','hi':'hi','en':'en','ta':'ta','te':'te'}
def text_to_speech(text, language='en'):
    tts = gTTS(text=text, lang=LANG_MAP.get(language,'en'), slow=False)
    buf = io.BytesIO()
    tts.write_to_fp(buf); buf.seek(0)
    return base64.b64encode(buf.read()).decode('utf-8')
def decode_audio(b64): return base64.b64decode(b64)
