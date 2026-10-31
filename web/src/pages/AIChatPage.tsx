import React, { useState, useEffect, useRef } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import {
  ChevronLeft,
  Send,
  Mic,
  Camera,
  Image as ImageIcon,
  Volume2,
  VolumeX,
  Sparkles,
  Trash2,
  AlertTriangle,
  Globe,
  MapPin,
  FileText
} from 'lucide-react';
import { useLanguage } from '../context/LanguageContext';
import { useSpeech } from '../hooks/useSpeech';
import { chatApi } from '../api/chatApi';
import { ChatMessage, LanguageCode } from '../types';

export const AIChatPage: React.FC = () => {
  const navigate = useNavigate();
  const location = useLocation();
  const { language: appLang } = useLanguage();

  const [chatLanguage, setChatLanguage] = useState<LanguageCode>(appLang);
  const [sessionId] = useState<string>(() => {
    let sid = localStorage.getItem('urbansetu_chat_session_id');
    if (!sid) {
      sid = 'session-' + Date.now();
      localStorage.setItem('urbansetu_chat_session_id', sid);
    }
    return sid;
  });

  const [messages, setMessages] = useState<ChatMessage[]>(() => {
    const saved = localStorage.getItem('urbansetu_chat_messages');
    if (saved) {
      try {
        const parsed = JSON.parse(saved);
        // Ensure all loaded messages are marked complete
        return parsed.map((m: ChatMessage) => ({
          ...m,
          text: m.fullText || m.text,
          isStreaming: false,
        }));
      } catch {}
    }
    return [
      {
        id: 'msg-welcome',
        sender: 'assistant',
        text: 'Namaskara! I am UrbanSetu Sahayak, your AI civic copilot for Bengaluru. How can I assist you with city maintenance, welfare schemes, or municipal petitions today?',
        timestamp: 'Just now',
      }
    ];
  });

  const [inputText, setInputText] = useState('');
  const [isGenerating, setIsGenerating] = useState(false);
  const [attachedPhoto, setAttachedPhoto] = useState<File | null>(null);
  const [photoPreview, setPhotoPreview] = useState<string | null>(null);
  const [showLangMenu, setShowLangMenu] = useState(false);

  const messagesEndRef = useRef<HTMLDivElement>(null);
  const streamingIntervalRef = useRef<any>(null);

  useEffect(() => {
    return () => {
      if (streamingIntervalRef.current) {
        clearInterval(streamingIntervalRef.current);
      }
    };
  }, []);
  const { isListening, startListening, speak, stopSpeaking, isSpeaking, speakingMessageId } = useSpeech(chatLanguage);

  // Handle initial prompt passed from HomeScreen messenger bar or Welfare page
  useEffect(() => {
    const initialPrompt = location.state?.initialPrompt;
    if (initialPrompt && typeof initialPrompt === 'string') {
      sendMessage(initialPrompt);
      // Clear location state
      window.history.replaceState({}, document.title);
    }
  }, [location.state]);

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
    const sanitizedToSave = messages.map((m) => ({
      ...m,
      text: m.fullText || m.text,
      isStreaming: false,
    }));
    localStorage.setItem('urbansetu_chat_messages', JSON.stringify(sanitizedToSave));
  }, [messages, isGenerating]);

  const handlePhotoSelect = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (file) {
      setAttachedPhoto(file);
      setPhotoPreview(URL.createObjectURL(file));
    }
  };

  const removePhoto = () => {
    setAttachedPhoto(null);
    setPhotoPreview(null);
  };

  const sendMessage = async (overrideText?: string) => {
    const query = (overrideText !== undefined ? overrideText : inputText).trim();
    if (!query && !attachedPhoto) return;
    if (isGenerating) return;

    if (streamingIntervalRef.current) {
      clearInterval(streamingIntervalRef.current);
      streamingIntervalRef.current = null;
    }

    // Immediately finalize any prior assistant streaming message to its fullText
    setMessages((prev) =>
      prev.map((m) =>
        m.isStreaming && m.fullText
          ? { ...m, text: m.fullText, isStreaming: false }
          : m
      )
    );

    const userMsgId = 'user-' + Date.now();
    const photoUrl = photoPreview || undefined;

    const newMsg: ChatMessage = {
      id: userMsgId,
      sender: 'user',
      text: query || 'Attached photo evidence for civic inspection',
      timestamp: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
      photoUrl,
    };

    setMessages((prev) => [...prev, newMsg]);
    setInputText('');
    setAttachedPhoto(null);
    setPhotoPreview(null);
    setIsGenerating(true);

    try {
      const response = await chatApi.sendMessage({
        message: query,
        language: chatLanguage,
        user_id: 'kiran_citizen',
      });

      setIsGenerating(false);

      const assistantMsgId = 'assistant-' + Date.now();
      const fullReply = response.reply || '';

      // Initialize assistant bubble with empty text & streaming cursor
      const initialAssistantMsg: ChatMessage = {
        id: assistantMsgId,
        sender: 'assistant',
        text: '',
        fullText: fullReply,
        isStreaming: true,
        timestamp: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
        detections: response.complaint_email_data ? [{ icon: '🏛️', label: 'Civic Complaint Registered' }] : undefined,
        quickActionTitle: response.quick_action_title,
        quickActionPayload: response.quick_action_payload,
      };

      setMessages((prev) => [...prev, initialAssistantMsg]);

      // Stream text line-by-line / word-by-word like ChatGPT & Claude
      if (streamingIntervalRef.current) {
        clearInterval(streamingIntervalRef.current);
      }

      let charPos = 0;
      const step = Math.max(4, Math.ceil(fullReply.length / 70));
      streamingIntervalRef.current = setInterval(() => {
        charPos += step;
        const isDone = charPos >= fullReply.length;
        if (isDone) {
          charPos = fullReply.length;
          if (streamingIntervalRef.current) {
            clearInterval(streamingIntervalRef.current);
            streamingIntervalRef.current = null;
          }
        }

        const currentSlice = isDone ? fullReply : fullReply.slice(0, charPos);
        setMessages((prev) =>
          prev.map((m) =>
            m.id === assistantMsgId
              ? { ...m, text: currentSlice, fullText: fullReply, isStreaming: !isDone }
              : m
          )
        );
      }, 16);

    } catch (err) {
      setIsGenerating(false);
      const errorMsg: ChatMessage = {
        id: 'error-' + Date.now(),
        sender: 'assistant',
        text: 'I could not connect to the civic intelligence server. Please check your internet connection or retry.',
        timestamp: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
      };
      setMessages((prev) => [...prev, errorMsg]);
    }
  };

  const clearChat = () => {
    if (confirm('Are you sure you want to clear this conversation?')) {
      setMessages([
        {
          id: 'msg-reset',
          sender: 'assistant',
          text: 'Conversation cleared. How can I assist you today?',
          timestamp: 'Just now',
        }
      ]);
      localStorage.removeItem('urbansetu_chat_messages');
    }
  };

  return (
    <div className="flex flex-col h-screen max-w-2xl mx-auto bg-urbanSurface">
      {/* Top Chat Bar */}
      <header className="bg-white border-b border-urbanBorder px-4 py-3 flex items-center justify-between sticky top-0 z-30 shadow-sm">
        <div className="flex items-center gap-3">
          <button
            onClick={() => navigate('/')}
            className="w-9 h-9 rounded-full bg-urbanSurface border border-urbanBorder flex items-center justify-center text-urbanNavy hover:bg-slate-100 transition-colors"
          >
            <ChevronLeft className="w-5 h-5" />
          </button>
          <div className="flex items-center gap-2.5">
            <div className="w-9 h-9 rounded-full bg-urbanTealLight flex items-center justify-center text-urbanTealDark shadow-inner">
              <Sparkles className="w-5 h-5" />
            </div>
            <div>
              <div className="text-sm font-bold text-urbanNavy flex items-center gap-1.5">
                UrbanSetu Sahayak
                <span className="w-1.5 h-1.5 rounded-full bg-emerald-500 animate-pulse" />
              </div>
              <div className="text-[10px] text-urbanTealDark font-semibold tracking-wider uppercase">
                Civic Sahayak Assistant · Multilingual
              </div>
            </div>
          </div>
        </div>

        <div className="flex items-center gap-2">
          {/* Language Selector Dropdown */}
          <div className="relative">
            <button
              onClick={() => setShowLangMenu(!showLangMenu)}
              className="px-2.5 py-1 rounded-full bg-urbanSurface border border-urbanBorder text-xs font-semibold text-urbanNavy hover:bg-slate-100 flex items-center gap-1.5 shadow-2xs"
            >
              <Globe className="w-3.5 h-3.5 text-urbanTeal" />
              <span>
                {chatLanguage === 'kn' ? 'ಕನ್ನಡ' :
                 chatLanguage === 'hi' ? 'हिन्दी' :
                 chatLanguage === 'ta' ? 'தமிழ்' :
                 chatLanguage === 'te' ? 'తెలుగు' :
                 chatLanguage === 'ml' ? 'മലയാളം' : 'English'} ▾
              </span>
            </button>

            {showLangMenu && (
              <div className="absolute right-0 mt-1 w-36 bg-white rounded-xl shadow-xl border border-urbanBorder py-1 z-50">
                {[
                  { code: 'en', label: 'English' },
                  { code: 'kn', label: 'ಕನ್ನಡ' },
                  { code: 'hi', label: 'हिन्दी' },
                  { code: 'ta', label: 'தமிழ்' },
                  { code: 'te', label: 'తెలుగు' },
                  { code: 'ml', label: 'മലയാളം' },
                ].map((l) => (
                  <button
                    key={l.code}
                    onClick={() => {
                      setChatLanguage(l.code as LanguageCode);
                      setShowLangMenu(false);
                    }}
                    className={`w-full text-left px-3 py-1.5 text-xs font-medium hover:bg-urbanTealLight/40 flex items-center justify-between ${
                      chatLanguage === l.code ? 'text-urbanTeal font-bold bg-urbanTealLight/20' : 'text-slate-700'
                    }`}
                  >
                    <span>{l.label}</span>
                    {chatLanguage === l.code && <span className="text-[10px]">✓</span>}
                  </button>
                ))}
              </div>
            )}
          </div>

          {/* Clear Chat Button */}
          <button
            onClick={clearChat}
            className="w-8 h-8 rounded-full hover:bg-slate-100 text-slate-400 hover:text-urbanRed flex items-center justify-center transition-colors"
            title="Clear Chat History"
          >
            <Trash2 className="w-4 h-4" />
          </button>
        </div>
      </header>

      {/* Messages Stream */}
      <div className="flex-1 overflow-y-auto p-4 space-y-4">
        {messages.map((msg) => {
          const isUser = msg.sender === 'user';

          return (
            <div
              key={msg.id}
              className={`flex flex-col ${isUser ? 'items-end' : 'items-start'} max-w-[88%] ${isUser ? 'ml-auto' : 'mr-auto'}`}
            >
              {/* Photo Evidence in user bubble */}
              {msg.photoUrl && (
                <div className="mb-1 rounded-2xl overflow-hidden border border-urbanBorder shadow-sm max-w-xs">
                  <img src={msg.photoUrl} alt="Attached Evidence" className="w-full h-44 object-cover" />
                </div>
              )}

              {/* Message Bubble */}
              <div
                className={`p-3.5 rounded-2xl text-xs sm:text-sm leading-relaxed shadow-sm ${
                  isUser
                    ? 'bg-urbanNavy text-white rounded-tr-none'
                    : 'bg-white text-urbanNavy border border-urbanBorder rounded-tl-none'
                }`}
              >
                {/* Detection Cards if present */}
                {msg.detections && msg.detections.length > 0 && (
                  <div className="mb-2 p-2 rounded-xl bg-urbanSurface border border-urbanBorder flex items-center gap-2">
                    {msg.detections.map((d, i) => (
                      <span key={i} className="text-xs font-bold text-urbanNavy flex items-center gap-1">
                        <span>{d.icon}</span>
                        <span>{d.label}</span>
                      </span>
                    ))}
                  </div>
                )}

                {/* Render clean text with bold formatting and bullets */}
                <div className="space-y-1.5 text-xs sm:text-[13px] leading-relaxed">
                  {msg.text.split('\n').map((line, lIdx) => {
                    if (!line.trim()) return <div key={lIdx} className="h-1.5" />;

                    // Render bold and bullet points cleanly
                    const isBullet = line.trim().startsWith('* ') || line.trim().startsWith('- ') || line.trim().startsWith('• ');
                    const cleanLine = isBullet ? line.trim().replace(/^[\*\-\•]\s*/, '') : line;

                    // Parse **bold** parts
                    const parts = cleanLine.split(/(\*\*[^*]+\*\*)/g);

                    return (
                      <div key={lIdx} className={isBullet ? 'flex items-start gap-1.5 pl-1.5' : ''}>
                        {isBullet && <span className="text-urbanTeal font-bold">•</span>}
                        <div>
                          {parts.map((p, pIdx) => {
                            if (p.startsWith('**') && p.endsWith('**')) {
                              return <strong key={pIdx} className="font-bold">{p.slice(2, -2)}</strong>;
                            }
                            return <span key={pIdx}>{p}</span>;
                          })}
                        </div>
                      </div>
                    );
                  })}
                </div>

                {/* Quick Action Button */}
                {msg.quickActionTitle && (
                  <div className="mt-3 pt-2 border-t border-slate-100 flex items-center gap-2">
                    <button
                      onClick={() => navigate('/report')}
                      className="px-3 py-1.5 rounded-full bg-urbanTeal hover:bg-urbanTealDark text-white text-xs font-semibold flex items-center gap-1.5 transition-colors shadow-sm"
                    >
                      <MapPin className="w-3.5 h-3.5" />
                      <span>{msg.quickActionTitle}</span>
                    </button>
                  </div>
                )}
              </div>

              {/* Timestamp & Action Buttons (TTS Speaker + Copy) */}
              <div className="mt-1 px-1 flex items-center gap-2.5 text-[10px] text-urbanTextMuted">
                <span>{msg.timestamp}</span>
                {!isUser && !msg.isStreaming && (
                  <>
                    {/* Read Aloud Button */}
                    <button
                      onClick={() => {
                        if (isSpeaking && speakingMessageId === msg.id) {
                          stopSpeaking();
                        } else {
                          speak(msg.text, chatLanguage, msg.id);
                        }
                      }}
                      className="hover:text-urbanTeal flex items-center gap-1 transition-colors p-0.5 rounded"
                      title={isSpeaking && speakingMessageId === msg.id ? 'Stop speaking' : 'Read aloud in native language'}
                    >
                      {isSpeaking && speakingMessageId === msg.id ? (
                        <VolumeX className="w-3.5 h-3.5 text-red-500 animate-pulse" />
                      ) : (
                        <Volume2 className="w-3.5 h-3.5 text-slate-500 hover:text-urbanNavy" />
                      )}
                    </button>

                    {/* Copy to Clipboard Button */}
                    <button
                      onClick={() => {
                        navigator.clipboard.writeText(msg.text);
                        alert('Message copied to clipboard!');
                      }}
                      className="hover:text-urbanTeal text-slate-500 transition-colors"
                      title="Copy message"
                    >
                      <FileText className="w-3 h-3" />
                    </button>
                  </>
                )}
              </div>
            </div>
          );
        })}

        {/* Streaming Thinking Bubble */}
        {isGenerating && (
          <div className="flex items-center gap-2.5 p-3 rounded-2xl bg-white border border-urbanBorder text-xs text-slate-600 max-w-xs shadow-xs">
            <div className="flex items-center gap-1">
              <span className="w-2 h-2 rounded-full bg-urbanTeal animate-bounce [animation-delay:-0.3s]" />
              <span className="w-2 h-2 rounded-full bg-urbanTeal animate-bounce [animation-delay:-0.15s]" />
              <span className="w-2 h-2 rounded-full bg-urbanTeal animate-bounce" />
            </div>
            <span className="text-[11.5px] font-medium text-slate-600">Sahayak is consulting ward records...</span>
          </div>
        )}

        <div ref={messagesEndRef} />
      </div>

      {/* Attached Photo Preview strip */}
      {photoPreview && (
        <div className="px-4 py-2 bg-white border-t border-urbanBorder flex items-center justify-between">
          <div className="flex items-center gap-2">
            <img src={photoPreview} alt="Preview" className="w-10 h-10 object-cover rounded-lg border border-urbanBorder" />
            <span className="text-xs font-medium text-urbanNavy">Photo evidence attached</span>
          </div>
          <button onClick={removePhoto} className="text-xs text-urbanRed font-semibold hover:underline">
            Remove
          </button>
        </div>
      )}

      {/* Message Input Dock */}
      <div className="bg-white border-t border-urbanBorder p-3 flex items-center gap-2">
        {/* Photo Attachment Button */}
        <label
          className="w-10 h-10 rounded-full bg-urbanSurface border border-urbanBorder flex items-center justify-center text-urbanTealDark hover:bg-slate-100 cursor-pointer transition-colors shrink-0"
          title="Attach Photo"
        >
          <Camera className="w-5 h-5" />
          <input type="file" accept="image/*" onChange={handlePhotoSelect} className="hidden" />
        </label>

        {/* Input Text Box */}
        <div className="flex-1 relative flex items-center">
          <input
            type="text"
            value={inputText}
            onChange={(e) => setInputText(e.target.value)}
            onKeyDown={(e) => {
              if (e.key === 'Enter') sendMessage();
            }}
            placeholder="Ask about grievances, schemes, or city rules..."
            className="w-full h-11 pl-3.5 pr-10 rounded-full bg-urbanSurface border border-urbanBorder text-xs sm:text-sm text-urbanNavy placeholder:text-slate-400 focus:outline-none focus:border-urbanTeal transition-colors"
          />

          {/* Voice Mic Trigger */}
          <button
            onClick={() => {
              startListening((text) => setInputText(text));
            }}
            className={`absolute right-3 w-6 h-6 rounded-full flex items-center justify-center transition-colors ${
              isListening ? 'text-urbanRed animate-pulse' : 'text-slate-400 hover:text-urbanTeal'
            }`}
            title="Speak query in vernacular"
          >
            <Mic className="w-4 h-4" />
          </button>
        </div>

        {/* Send Button */}
        <button
          onClick={() => sendMessage()}
          disabled={!inputText.trim() && !attachedPhoto}
          className="w-11 h-11 rounded-full bg-urbanNavy hover:bg-urbanNavySurface text-white flex items-center justify-center transition-all active:scale-95 disabled:opacity-40 disabled:pointer-events-none shrink-0 shadow-md"
          title="Send query"
        >
          <Send className="w-4 h-4" />
        </button>
      </div>
    </div>
  );
};
