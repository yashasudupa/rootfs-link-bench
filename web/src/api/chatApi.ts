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

export const chatApi = {
  async sendMessage(payload: ChatRequestPayload): Promise<ChatResponsePayload> {
    try {
      const res = await apiClient.post<ChatResponsePayload>('/v1/chat', payload);
      if (res.data && res.data.reply) {
        return res.data;
      }
    } catch (err) {
      console.info('[ChatApi] Backend /v1/chat unreachable, using direct Gemini engine fallback');
    }

    // Direct Gemini 3.8 Flash Fallback matching Android AIChatScreen.kt
    return await chatApi.callGeminiDirect(payload.message, payload.language || 'en');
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

    const systemPrompt = `You are UrbanSetu Sahayak, an intelligent AI citizen assistant for India (specifically Bengaluru / Karnataka). 
Help citizens with any question, civic grievance, government scheme (Gruha Lakshmi, Yuva Nidhi, Gruha Jyothi, Shakti, Annabhagya), education, business, technology, or city issue. 
Always respond accurately, naturally, and fluently in the requested language (${targetLang}). Provide helpful, structured, comprehensive answers with clear bullet points and actionable steps.`;

    const url = `https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=${GEMINI_API_KEY}`;
    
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
        ]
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
