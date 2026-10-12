import { useState, useCallback, useEffect, useRef } from 'react';
import { chatApi } from '../api/chatApi';

// Detect authentic Indian vernacular language from text script
export function detectLanguageFromText(text: string, fallback = 'en'): string {
  if (!text) return fallback;
  if (/[\u0C80-\u0CFF]/.test(text)) return 'kn'; // Kannada script
  if (/[\u0900-\u097F]/.test(text)) return 'hi'; // Hindi / Devanagari script
  if (/[\u0B80-\u0BFF]/.test(text)) return 'ta'; // Tamil script
  if (/[\u0C00-\u0C7F]/.test(text)) return 'te'; // Telugu script
  if (/[\u0D00-\u0D7F]/.test(text)) return 'ml'; // Malayalam script
  return fallback;
}

// Strip emojis, markdown, and formatting so speech engine sounds natural and uninterrupted
export function stripMarkdownForSpeech(md: string): string {
  if (!md) return '';
  return md
    // Strip Unicode emojis, pictographs, symbols and variation selectors
    .replace(/[\uD800-\uDBFF][\uDC00-\uDFFF]|[\u2600-\u27bf]|[\u2300-\u23ff]|[\u2b50-\u2b55]|[\ufe00-\ufe0f]|[\u200d]/g, '')
    // Strip markdown formatting characters
    .replace(/[*#_~`>]/g, ' ')
    // Strip markdown links [text](url) -> text
    .replace(/\[([^\]]+)\]\([^)]+\)/g, '$1')
    // Strip URLs
    .replace(/https?:\/\/\S+/g, '')
    // Strip bullet markers at line starts
    .replace(/^\s*[•\-\+\*]\s*/gm, '')
    // Normalize extra whitespace
    .replace(/\s+/g, ' ')
    .trim();
}

// Speech Recognition & Text-To-Speech hook
export function useSpeech(languageCode = 'en') {
  const [isListening, setIsListening] = useState(false);
  const [transcript, setTranscript] = useState('');
  const [speechSupported, setSpeechSupported] = useState(false);
  const [isSpeaking, setIsSpeaking] = useState(false);
  const [speakingMessageId, setSpeakingMessageId] = useState<string | null>(null);

  const recognitionRef = useRef<any>(null);
  const audioPlayerRef = useRef<HTMLAudioElement | null>(null);

  // Check Web Speech Recognition support
  useEffect(() => {
    const SpeechRecognition =
      (window as any).SpeechRecognition || (window as any).webkitSpeechRecognition;
    setSpeechSupported(!!SpeechRecognition);

    return () => {
      // Cleanup any playing audio on unmount
      if (audioPlayerRef.current) {
        audioPlayerRef.current.pause();
        audioPlayerRef.current = null;
      }
      if ('speechSynthesis' in window) {
        window.speechSynthesis.cancel();
      }
    };
  }, []);

  // Voice Input Recognition
  const startListening = useCallback(
    (onResult?: (text: string) => void) => {
      const SpeechRecognition =
        (window as any).SpeechRecognition || (window as any).webkitSpeechRecognition;

      if (!SpeechRecognition) {
        alert('Voice input is not supported in this browser. Please use Chrome, Edge, or a modern browser.');
        return;
      }

      try {
        if (recognitionRef.current) {
          try {
            recognitionRef.current.abort();
          } catch {}
        }

        const recognition = new SpeechRecognition();
        recognitionRef.current = recognition;
        recognition.continuous = false;
        recognition.interimResults = false;

        const langTags: Record<string, string> = {
          en: 'en-IN',
          kn: 'kn-IN',
          hi: 'hi-IN',
          ta: 'ta-IN',
          te: 'te-IN',
          ml: 'ml-IN',
        };
        recognition.lang = langTags[languageCode] || 'en-IN';

        recognition.onstart = () => {
          setIsListening(true);
        };

        recognition.onresult = (event: any) => {
          const text = event.results[0][0].transcript;
          setTranscript(text);
          if (onResult) onResult(text);
        };

        recognition.onerror = (e: any) => {
          console.warn('[Speech] Recognition error:', e);
          setIsListening(false);
        };

        recognition.onend = () => {
          setIsListening(false);
        };

        recognition.start();
      } catch (err) {
        console.error('[Speech] Start error:', err);
        setIsListening(false);
      }
    },
    [languageCode]
  );

  // Stop currently playing speech immediately
  const stopSpeaking = useCallback(() => {
    if (audioPlayerRef.current) {
      audioPlayerRef.current.pause();
      audioPlayerRef.current.currentTime = 0;
      audioPlayerRef.current = null;
    }
    if ('speechSynthesis' in window) {
      window.speechSynthesis.cancel();
    }
    setIsSpeaking(false);
    setSpeakingMessageId(null);
  }, []);

  // Local Web Speech API Fallback (with chunking for long sentences)
  const fallbackToWebSpeech = useCallback(
    (cleanText: string, lang: string, messageId?: string) => {
      if (!('speechSynthesis' in window)) {
        setIsSpeaking(false);
        setSpeakingMessageId(null);
        return;
      }

      window.speechSynthesis.cancel();
      const utterance = new SpeechSynthesisUtterance(cleanText);

      const langTags: Record<string, string> = {
        en: 'en-IN',
        kn: 'kn-IN',
        hi: 'hi-IN',
        ta: 'ta-IN',
        te: 'te-IN',
        ml: 'ml-IN',
      };
      const targetLangTag = langTags[lang] || 'en-IN';
      utterance.lang = targetLangTag;
      utterance.rate = 0.95;

      const voices = window.speechSynthesis.getVoices();
      if (voices && voices.length > 0) {
        const langPrefix = targetLangTag.split('-')[0].toLowerCase();
        const matchedVoice =
          voices.find((v) => v.lang.toLowerCase() === targetLangTag.toLowerCase()) ||
          voices.find((v) => v.lang.toLowerCase().startsWith(langPrefix)) ||
          voices.find((v) => v.lang.toLowerCase().includes('in'));

        if (matchedVoice) {
          utterance.voice = matchedVoice;
        }
      }

      utterance.onstart = () => {
        setIsSpeaking(true);
        if (messageId) setSpeakingMessageId(messageId);
      };
      utterance.onend = () => {
        setIsSpeaking(false);
        setSpeakingMessageId(null);
      };
      utterance.onerror = () => {
        setIsSpeaking(false);
        setSpeakingMessageId(null);
      };

      window.speechSynthesis.speak(utterance);
    },
    []
  );

  // Text-to-Speech Speak function: plays complete Google Neural TTS audio in exact vernacular language
  const speak = useCallback(
    async (rawText: string, lang = languageCode, messageId?: string) => {
      // Stop any active playback first
      stopSpeaking();

      const cleanText = stripMarkdownForSpeech(rawText);
      if (!cleanText) return;

      // Detect language from text or fallback to passed language
      const detectedLang = detectLanguageFromText(cleanText, lang || languageCode);

      setIsSpeaking(true);
      if (messageId) setSpeakingMessageId(messageId);

      // Attempt 1: Call UrbanSetu backend TTS (gTTS Google Neural Audio)
      try {
        const res = await chatApi.getTTS(cleanText, detectedLang);
        if (res && res.audio_b64) {
          const audio = new Audio(`data:audio/mp3;base64,${res.audio_b64}`);
          audioPlayerRef.current = audio;

          audio.onplay = () => {
            setIsSpeaking(true);
            if (messageId) setSpeakingMessageId(messageId);
          };

          audio.onended = () => {
            setIsSpeaking(false);
            setSpeakingMessageId(null);
            audioPlayerRef.current = null;
          };

          audio.onerror = (e) => {
            console.warn('[useSpeech] Audio player error, falling back to Web Speech API', e);
            fallbackToWebSpeech(cleanText, detectedLang, messageId);
          };

          await audio.play();
          return;
        }
      } catch (err) {
        console.warn('[useSpeech] Backend TTS failed or offline, falling back to Web Speech API:', err);
      }

      // Attempt 2: Fallback to browser's SpeechSynthesis
      fallbackToWebSpeech(cleanText, detectedLang, messageId);
    },
    [languageCode, stopSpeaking, fallbackToWebSpeech]
  );

  return {
    isListening,
    transcript,
    speechSupported,
    startListening,
    speak,
    stopSpeaking,
    isSpeaking,
    speakingMessageId,
  };
}
