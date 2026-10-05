// UrbanSetu Citizen Engagement Platform - Antigravity-Style Streaming Chat Controller
// Author: Kiran | Track: Citizen AI + Services + Rewards

const state = {
  userId: localStorage.getItem('urbansetu_user') || 'kiran_citizen',
  sessionId: 'session_' + Math.random().toString(36).substring(2, 9),
  language: 'en',
  points: 0,
  isGenerating: false
};

// SVG Icon Helpers
const ICONS = {
  bot: '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="11" width="18" height="10" rx="2"/><circle cx="12" cy="5" r="2"/><path d="M12 7v4"/><line x1="8" y1="16" x2="8" y2="16"/><line x1="16" y1="16" x2="16" y2="16"/></svg>',
  user: '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>',
  grocery: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="9" cy="21" r="1"/><circle cx="20" cy="21" r="1"/><path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6"/></svg>',
  health: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="m10.5 20.5 10-10a4.95 4.95 0 1 0-7-7l-10 10a4.95 4.95 0 1 0 7 7Z"/><path d="m8.5 8.5 7 7"/></svg>',
  mobility: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect width="16" height="16" x="4" y="3" rx="2"/><path d="M4 11h16"/><path d="M12 3v8"/><path d="m8 19-2 3"/><path d="m18 22-2-3"/><circle cx="8" cy="15" r="1"/><circle cx="16" cy="15" r="1"/></svg>',
  utility: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2"/></svg>',
  food: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M17 8h1a4 4 0 1 1 0 8h-1"/><path d="M3 8h14v9a4 4 0 0 1-4 4H7a4 4 0 0 1-4-4Z"/><line x1="6" y1="2" x2="6" y2="4"/><line x1="10" y1="2" x2="10" y2="4"/><line x1="14" y1="2" x2="14" y2="4"/></svg>',
  defaultReward: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="20 12 20 22 4 22 4 12"/><rect x="2" y="7" width="20" height="5"/><line x1="12" y1="22" x2="12" y2="7"/></svg>'
};

// DOM Elements
const chatContainer = document.getElementById('chat-container');
const chatInput = document.getElementById('chat-input');
const btnSend = document.getElementById('btn-send');
const btnVoice = document.getElementById('btn-voice');
const userPointsDisplay = document.getElementById('user-points-display');
const ttsAudio = document.getElementById('tts-audio');

// Toast Notification
function showToast(message, type = 'info') {
  const existing = document.querySelector('.toast');
  if (existing) existing.remove();
  const toast = document.createElement('div');
  toast.className = `toast ${type}`;
  toast.innerHTML = `<span>&bull;</span> <span>${escapeHtml(message)}</span>`;
  document.body.appendChild(toast);
  setTimeout(() => {
    toast.style.opacity = '0';
    toast.style.transition = 'opacity 0.3s ease';
    setTimeout(() => toast.remove(), 300);
  }, 3200);
}

// Language Selector
document.querySelectorAll('.lang-btn').forEach(btn => {
  btn.addEventListener('click', () => {
    document.querySelectorAll('.lang-btn').forEach(b => b.classList.remove('active'));
    btn.classList.add('active');
    state.language = btn.dataset.lang;
    showToast(`Language set to ${btn.textContent}`, 'success');
  });
});

// Navigation & Tabs
document.querySelectorAll('.nav-item').forEach(item => {
  item.addEventListener('click', () => {
    const tabName = item.dataset.tab;
    document.querySelectorAll('.nav-item').forEach(i => i.classList.remove('active'));
    item.classList.add('active');

    document.querySelectorAll('.tab').forEach(t => t.classList.remove('active'));
    const targetTab = document.getElementById(`tab-${tabName}`);
    if (targetTab) targetTab.classList.add('active');

    // Trigger tab-specific data load
    if (tabName === 'grievances') loadGrievances();
    if (tabName === 'schemes') loadSchemesCatalogue();
    if (tabName === 'health') loadFacilities();
    if (tabName === 'rewards') loadRewards();
  });
});

// User Points Sync
async function syncUserPoints() {
  try {
    const res = await fetch(`/v1/rewards/${state.userId}`);
    if (!res.ok) return;
    const data = await res.json();
    state.points = data.user_points || 0;
    if (userPointsDisplay) {
      userPointsDisplay.textContent = state.points;
    }
  } catch (err) {
    console.error('Failed to sync points:', err);
  }
}

// Markdown Parser (Fast & Clean)
function parseMarkdown(text) {
  if (!text) return '';
  return text
    .replace(/^### (.*$)/gim, '<h4 style="margin: 8px 0 4px; color: #A5B4FC; font-size: 0.95rem;">$1</h4>')
    .replace(/^## (.*$)/gim, '<h3 style="margin: 10px 0 4px; color: #A5B4FC; font-size: 1rem;">$1</h3>')
    .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
    .replace(/\*(.*?)\*/g, '<em>$1</em>')
    .replace(/^\s*[-*]\s+(.*$)/gim, '<div style="display:flex; gap:6px; margin: 3px 0;"><span style="color:#818CF8;">&bull;</span> <span>$1</span></div>')
    .replace(/^\s*(\d+)\.\s+(.*$)/gim, '<div style="display:flex; gap:6px; margin: 3px 0;"><span style="color:#A5B4FC; font-weight:600;">$1.</span> <span>$2</span></div>')
    .replace(/\n/g, '<br>');
}

// Typing Indicator Management
function showTypingIndicator() {
  removeTypingIndicator(); // Ensure no duplicates
  const typing = document.createElement('div');
  typing.id = 'chat-typing-bubble';
  typing.className = 'msg assistant';
  typing.innerHTML = `
    <div class="msg-avatar">${ICONS.bot}</div>
    <div class="msg-bubble">
      <div class="typing">
        <div class="dot"></div>
        <div class="dot"></div>
        <div class="dot"></div>
      </div>
    </div>
  `;
  chatContainer.appendChild(typing);
  chatContainer.scrollTop = chatContainer.scrollHeight;
}

function removeTypingIndicator() {
  const bubbles = document.querySelectorAll('#chat-typing-bubble');
  bubbles.forEach(b => b.remove());
}

// Antigravity-Style Streaming Message Renderer
function streamAssistantMessage(fullText, intent, audioB64) {
  removeTypingIndicator();

  const msgDiv = document.createElement('div');
  msgDiv.className = 'msg assistant';

  const avatar = document.createElement('div');
  avatar.className = 'msg-avatar';
  avatar.innerHTML = ICONS.bot;

  const bubble = document.createElement('div');
  bubble.className = 'msg-bubble';

  const contentDiv = document.createElement('div');
  bubble.appendChild(contentDiv);

  msgDiv.appendChild(avatar);
  msgDiv.appendChild(bubble);
  chatContainer.appendChild(msgDiv);

  // Typewriter streaming effect
  const words = fullText.split(' ');
  let currentWordIdx = 0;
  let accumulatedText = '';

  const streamInterval = setInterval(() => {
    if (currentWordIdx < words.length) {
      accumulatedText += (currentWordIdx > 0 ? ' ' : '') + words[currentWordIdx];
      contentDiv.innerHTML = parseMarkdown(accumulatedText);
      currentWordIdx++;
      chatContainer.scrollTop = chatContainer.scrollHeight;
    } else {
      clearInterval(streamInterval);
      state.isGenerating = false;
      setInputsEnabled(true);

      // Add Intent Tag
      if (intent) {
        const tag = document.createElement('div');
        tag.className = `intent-tag intent-${intent}`;
        tag.textContent = intent;
        bubble.appendChild(tag);
      }

      // Add Stop Voice / Play Voice Audio button
      addVoiceControlsToBubble(bubble, fullText, audioB64);
      chatContainer.scrollTop = chatContainer.scrollHeight;
    }
  }, 22); // Fast 22ms per word streaming
}

// Append User Message
function appendUserMessage(text) {
  const msgDiv = document.createElement('div');
  msgDiv.className = 'msg user';

  const avatar = document.createElement('div');
  avatar.className = 'msg-avatar';
  avatar.innerHTML = ICONS.user;

  const bubble = document.createElement('div');
  bubble.className = 'msg-bubble';
  bubble.innerHTML = `<div>${escapeHtml(text)}</div>`;

  msgDiv.appendChild(avatar);
  msgDiv.appendChild(bubble);
  chatContainer.appendChild(msgDiv);
  chatContainer.scrollTop = chatContainer.scrollHeight;
}

// Voice Audio Controls: Play Voice Audio + contextual Stop Voice right beside it
function addVoiceControlsToBubble(bubble, textToSpeak, audioB64) {
  const container = document.createElement('div');
  container.className = 'voice-btn-container';
  container.style.display = 'flex';
  container.style.alignItems = 'center';
  container.style.gap = '8px';
  container.style.marginTop = '8px';

  const ttsBtn = document.createElement('button');
  ttsBtn.className = 'btn tts-voice-btn';
  ttsBtn.style.padding = '5px 12px';
  ttsBtn.style.fontSize = '0.74rem';
  ttsBtn.style.borderRadius = '20px';
  ttsBtn.style.background = 'rgba(99, 102, 241, 0.15)';
  ttsBtn.style.color = '#A5B4FC';
  ttsBtn.style.border = '1px solid rgba(99, 102, 241, 0.35)';
  ttsBtn.style.cursor = 'pointer';
  ttsBtn.innerHTML = '&#x1F50A; Play Voice Audio';

  const stopBtn = document.createElement('button');
  stopBtn.className = 'btn tts-stop-btn';
  stopBtn.style.padding = '5px 12px';
  stopBtn.style.fontSize = '0.74rem';
  stopBtn.style.borderRadius = '20px';
  stopBtn.style.background = 'rgba(239, 68, 68, 0.25)';
  stopBtn.style.color = '#FCA5A5';
  stopBtn.style.border = '1px solid rgba(239, 68, 68, 0.5)';
  stopBtn.style.cursor = 'pointer';
  stopBtn.style.display = 'none'; // Hidden until playback starts
  stopBtn.innerHTML = '&#x23F9; Stop Voice';

  let isPlaying = false;

  const stopAudio = () => {
    if (ttsAudio) {
      ttsAudio.pause();
      ttsAudio.currentTime = 0;
    }
    if ('speechSynthesis' in window) {
      window.speechSynthesis.cancel();
    }
    isPlaying = false;
    stopBtn.style.display = 'none';
    ttsBtn.innerHTML = '&#x1F50A; Play Voice Audio';
    ttsBtn.style.background = 'rgba(99, 102, 241, 0.15)';
    ttsBtn.style.color = '#A5B4FC';
    ttsBtn.classList.remove('voice-playing');
  };

  const startPlayback = () => {
    // Stop any other active voice playback first
    document.querySelectorAll('.tts-stop-btn').forEach(b => {
      if (b.style.display !== 'none') b.click();
    });

    isPlaying = true;
    stopBtn.style.display = 'inline-flex';
    ttsBtn.classList.add('voice-playing');
    ttsBtn.innerHTML = '&#x1F50A; Playing...';
    ttsBtn.style.background = 'rgba(99, 102, 241, 0.3)';
    ttsBtn.style.color = '#C7D2FE';

    if (audioB64) {
      ttsAudio.src = `data:audio/mp3;base64,${audioB64}`;
      ttsAudio.play().catch(err => {
        fallbackWebSpeech(textToSpeak, stopAudio);
      });
    } else {
      fallbackWebSpeech(textToSpeak, stopAudio);
    }
  };

  ttsBtn.addEventListener('click', () => {
    if (!isPlaying) {
      startPlayback();
    }
  });

  stopBtn.addEventListener('click', () => {
    if (isPlaying) {
      stopAudio();
      showToast('Voice stopped', 'info');
    }
  });

  if (ttsAudio) {
    ttsAudio.addEventListener('ended', () => {
      if (isPlaying) stopAudio();
    });
  }

  container.appendChild(ttsBtn);
  container.appendChild(stopBtn);
  bubble.appendChild(container);
}

// Browser Web Speech Synthesis fallback (Instant Zero-Latency voice)
function fallbackWebSpeech(text, stopFn) {
  if ('speechSynthesis' in window) {
    window.speechSynthesis.cancel();
    const cleanText = text.replace(/[*#]/g, '');
    const utter = new SpeechSynthesisUtterance(cleanText);
    const langVoiceMap = { en: 'en-IN', hi: 'hi-IN', kn: 'kn-IN', ta: 'ta-IN', te: 'te-IN' };
    utter.lang = langVoiceMap[state.language] || 'en-IN';
    utter.rate = 1.05;

    utter.onend = () => stopFn();
    utter.onerror = () => stopFn();

    window.speechSynthesis.speak(utter);
  } else {
    showToast('Speech synthesis not supported in this browser', 'error');
    stopFn();
  }
}

// Inputs lock/unlock
function setInputsEnabled(enabled) {
  chatInput.disabled = !enabled;
  btnSend.disabled = !enabled;
  btnSend.style.opacity = enabled ? '1' : '0.6';
  document.querySelectorAll('.quick-btn').forEach(b => {
    b.disabled = !enabled;
    b.style.opacity = enabled ? '1' : '0.6';
  });
}

// Send Message Flow (Lightning Fast, Antigravity Style)
async function sendMessage(text) {
  if (state.isGenerating) return; // Prevent double trigger
  const query = text || chatInput.value.trim();
  if (!query) return;

  chatInput.value = '';
  state.isGenerating = true;
  setInputsEnabled(false);

  appendUserMessage(query);
  showTypingIndicator();

  try {
    const res = await fetch('/v1/chat', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        message: query,
        session_id: state.sessionId,
        user_id: state.userId,
        language: state.language,
        tts: false // Fast response! Audio handled via instant synthesis / on-demand
      })
    });

    if (!res.ok) {
      removeTypingIndicator();
      state.isGenerating = false;
      setInputsEnabled(true);
      streamAssistantMessage('Sorry, I encountered an issue connecting to the urban assistant service. Please try again.', 'GENERAL');
      return;
    }

    const data = await res.json();
    streamAssistantMessage(data.reply, data.intent, data.audio_b64);
    syncUserPoints();
  } catch (err) {
    removeTypingIndicator();
    state.isGenerating = false;
    setInputsEnabled(true);
    streamAssistantMessage('Network error. Please make sure the backend server is reachable.', 'GENERAL');
  }
}

btnSend.addEventListener('click', () => sendMessage());
chatInput.addEventListener('keydown', (e) => {
  if (e.key === 'Enter') sendMessage();
});

// Quick prompts
document.querySelectorAll('.quick-btn').forEach(btn => {
  btn.addEventListener('click', () => {
    if (!state.isGenerating) sendMessage(btn.dataset.query);
  });
});

// Voice Input (Web Speech Recognition)
let recognition = null;
if ('webkitSpeechRecognition' in window || 'SpeechRecognition' in window) {
  const SpeechRec = window.SpeechRecognition || window.webkitSpeechRecognition;
  recognition = new SpeechRec();
  recognition.continuous = false;
  recognition.interimResults = false;

  const langMap = { en: 'en-IN', hi: 'hi-IN', kn: 'kn-IN', ta: 'ta-IN', te: 'te-IN' };
  let isRecording = false;

  recognition.onstart = () => {
    isRecording = true;
    btnVoice.classList.add('recording');
    btnVoice.title = 'Recording... Click to Stop Voice';
    showToast('Listening... Speak now (click mic to Stop Voice)', 'info');
  };

  recognition.onresult = (event) => {
    const transcript = event.results[0][0].transcript;
    chatInput.value = transcript;
    sendMessage(transcript);
  };

  recognition.onerror = (e) => {
    console.error('Speech error:', e);
    isRecording = false;
    btnVoice.classList.remove('recording');
    showToast('Voice input error or microphone permission denied', 'error');
  };

  recognition.onend = () => {
    isRecording = false;
    btnVoice.classList.remove('recording');
    btnVoice.title = 'Voice Input (Speech Recognition)';
  };

  btnVoice.addEventListener('click', () => {
    if (isRecording) {
      recognition.stop();
      isRecording = false;
      btnVoice.classList.remove('recording');
      showToast('Voice input stopped', 'info');
    } else {
      recognition.lang = langMap[state.language] || 'en-IN';
      try {
        recognition.start();
      } catch (err) {
        console.log('Recognition start error:', err);
      }
    }
  });
} else {
  btnVoice.addEventListener('click', () => {
    showToast('Voice speech recognition not supported in this browser', 'error');
  });
}

// Global Stop Voice Button in Header
const btnGlobalStopVoice = document.getElementById('btn-global-stop-voice');
if (btnGlobalStopVoice) {
  btnGlobalStopVoice.addEventListener('click', () => {
    if (ttsAudio) {
      ttsAudio.pause();
      ttsAudio.currentTime = 0;
    }
    if ('speechSynthesis' in window) {
      window.speechSynthesis.cancel();
    }
    if (typeof recognition !== 'undefined' && recognition) {
      try { recognition.stop(); } catch(e) {}
      if (btnVoice) {
        btnVoice.classList.remove('recording');
        btnVoice.title = 'Voice Input (Speech Recognition)';
      }
    }
    document.querySelectorAll('.tts-voice-btn.voice-playing').forEach(b => {
      b.classList.remove('voice-playing');
      b.innerHTML = '&#x1F50A; Play Voice Audio';
      b.style.background = 'rgba(99, 102, 241, 0.15)';
      b.style.color = '#A5B4FC';
      b.style.borderColor = 'rgba(99, 102, 241, 0.35)';
    });
    showToast('Voice stopped', 'info');
  });
}

// Grievances Intake & Lifecycle
const grievanceForm = document.getElementById('grievance-form');
const grievanceList = document.getElementById('grievance-list');

if (grievanceForm) {
  grievanceForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const btn = document.getElementById('grv-submit-btn');
    btn.disabled = true;
    btn.textContent = 'Analyzing & Routing...';

    const formData = new FormData();
    formData.append('user_id', state.userId);
    formData.append('category', document.getElementById('grv-category').value);
    formData.append('location', document.getElementById('grv-location').value);
    formData.append('ward', document.getElementById('grv-ward').value);
    formData.append('description', document.getElementById('grv-desc').value);

    const fileInput = document.getElementById('grv-photo');
    if (fileInput.files.length > 0) {
      formData.append('image', fileInput.files[0]);
    }

    try {
      const res = await fetch('/v1/grievance/submit', {
        method: 'POST',
        body: formData
      });
      const data = await res.json();
      if (res.ok) {
        showToast(`Grievance submitted! Awarded +${data.points_awarded || 10} Karma Points`, 'success');
        grievanceForm.reset();
        loadGrievances();
        syncUserPoints();
      } else {
        showToast(data.error || 'Submission failed', 'error');
      }
    } catch (err) {
      showToast('Network error submitting grievance', 'error');
    } finally {
      btn.disabled = false;
      btn.innerHTML = '<span>Submit Civic Report</span>';
    }
  });
}

async function loadGrievances() {
  if (!grievanceList) return;
  try {
    const res = await fetch(`/v1/grievance/user/${state.userId}`);
    const data = await res.json();
    const grvs = data.grievances || [];

    if (grvs.length === 0) {
      grievanceList.innerHTML = '<div style="color: var(--text-muted); font-size: 0.88rem;">No grievances filed yet. Use the form above to report a civic issue.</div>';
      return;
    }

    grievanceList.innerHTML = grvs.map(g => `
      <div class="grievance-card">
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <div class="grievance-id">${g.grievance_id}</div>
          <span class="status-badge status-${(g.status || 'Draft').replace(/\s+/g, '')}">${g.status}</span>
        </div>
        <div class="grievance-title">${escapeHtml(g.description)}</div>
        <div class="grievance-meta">
          <span>Category: <strong style="color: var(--text);">${g.category}</strong></span>
          <span>Dept: <strong style="color: var(--text);">${g.department || 'BBMP'}</strong></span>
          <span>Severity: <strong style="color: ${g.severity === 'high' ? 'var(--danger)' : 'var(--warning)'};">${g.severity || 'medium'}</strong></span>
          <span>Date: <strong>${g.created_at ? g.created_at.substring(0, 16).replace('T', ' ') : ''}</strong></span>
        </div>
        ${g.status !== 'Citizen Verified' ? `
          <div style="margin-top: 14px; display: flex; gap: 8px;">
            <button class="btn btn-primary" style="padding: 6px 14px; font-size: 0.78rem;" onclick="verifyGrievance('${g.grievance_id}')">
              <span>&#x2714;</span> Verify Resolution (+20 pts)
            </button>
          </div>
        ` : '<div style="margin-top: 10px; font-size: 0.78rem; color: var(--success); font-weight: 600;">&#x2714; Verified by you (+20 points credited)</div>'}
      </div>
    `).join('');
  } catch (err) {
    grievanceList.innerHTML = '<div style="color: var(--danger); font-size: 0.88rem;">Failed to load grievances.</div>';
  }
}

window.verifyGrievance = async function(gid) {
  try {
    const res = await fetch(`/v1/grievance/${gid}/verify`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ user_id: state.userId })
    });
    const data = await res.json();
    showToast(data.message || 'Verified! Karma points awarded.', 'success');
    loadGrievances();
    syncUserPoints();
  } catch (err) {
    showToast('Failed to verify grievance', 'error');
  }
};

// Schemes Navigator
const schemesCardsContainer = document.getElementById('schemes-cards-container');
const schemesSearchBtn = document.getElementById('schemes-search-btn');
const schemesSearchInput = document.getElementById('schemes-search-input');
const schemesAiOutput = document.getElementById('schemes-ai-output');
const schemesResultsSection = document.getElementById('schemes-results');

async function loadSchemesCatalogue() {
  if (!schemesCardsContainer) return;
  try {
    const res = await fetch('/v1/schemes');
    const data = await res.json();
    const schemes = data.schemes || [];

    schemesCardsContainer.innerHTML = schemes.map(s => `
      <div class="scheme-card" onclick="askAboutScheme('${escapeHtml(s.name)}')">
        <div style="display: flex; justify-content: space-between; align-items: flex-start;">
          <div class="scheme-name">${s.name}</div>
          <span style="font-size: 0.68rem; background: rgba(16,185,129,0.12); color: #34D399; border: 1px solid rgba(16,185,129,0.3); padding: 2px 8px; border-radius: 8px; font-weight: 700;">
            &#x2713; Verified Govt Source
          </span>
        </div>
        <div class="scheme-benefit">Benefit: ${s.benefit}</div>
        <div style="font-size: 0.78rem; color: var(--text-muted); margin-top: 6px;">
          <strong>Eligibility:</strong> ${Array.isArray(s.eligibility) ? s.eligibility.join(', ') : s.eligibility}
        </div>
        <div style="font-size: 0.74rem; color: var(--text-muted); margin-top: 4px;">
          <strong>Authority:</strong> ${s.authority || 'Government Authority'}
        </div>
        <div style="margin-top: 10px; display: flex; justify-content: space-between; align-items: center; font-size: 0.74rem;">
          <span style="color: #A5B4FC;">Local Office: ${s.local_office || 'Ward Office'}</span>
          ${s.apply_at ? `<a href="${s.apply_at}" target="_blank" onclick="event.stopPropagation()" style="color: #60A5FA; text-decoration: underline; font-weight: 600;">Official Portal &rarr;</a>` : ''}
        </div>
      </div>
    `).join('');
  } catch (err) {
    schemesCardsContainer.innerHTML = '<div style="color: var(--danger); font-size: 0.88rem;">Failed to load schemes catalogue.</div>';
  }
}

if (schemesSearchBtn) {
  schemesSearchBtn.addEventListener('click', async () => {
    const query = schemesSearchInput.value.trim();
    if (!query) {
      showToast('Please enter what scheme or benefit you need', 'error');
      return;
    }

    schemesSearchBtn.disabled = true;
    schemesSearchBtn.textContent = 'Searching...';
    schemesResultsSection.style.display = 'block';
    schemesAiOutput.textContent = 'Analyzing government welfare schemes with Gemini 3.8 Flash...';

    const userInfo = {
      age: document.getElementById('scheme-age').value || undefined,
      occupation: document.getElementById('scheme-occupation').value || undefined,
      income: document.getElementById('scheme-income').value || undefined
    };

    try {
      const res = await fetch('/v1/schemes/search', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          query: query,
          user_info: userInfo,
          language: state.language
        })
      });
      const data = await res.json();
      schemesAiOutput.textContent = data.response || 'No schemes matched your criteria.';
    } catch (err) {
      schemesAiOutput.textContent = 'Error finding schemes. Please try again.';
    } finally {
      schemesSearchBtn.disabled = false;
      schemesSearchBtn.textContent = 'Find Schemes';
    }
  });
}

window.askAboutScheme = function(schemeName) {
  document.querySelector('.nav-item[data-tab="chat"]').click();
  sendMessage(`Tell me complete details and application steps for ${schemeName}`);
};

// Health Benefits
const healthSearchBtn = document.getElementById('health-search-btn');
const healthSearchInput = document.getElementById('health-search-input');
const healthAiContainer = document.getElementById('health-ai-container');
const healthAiOutput = document.getElementById('health-ai-output');
const facilitiesContainer = document.getElementById('facilities-container');

async function loadFacilities() {
  if (!facilitiesContainer) return;
  try {
    const res = await fetch('/v1/health/facilities?city=Bengaluru');
    const data = await res.json();
    const list = data.facilities || [];

    facilitiesContainer.innerHTML = list.map(f => `
      <div class="scheme-card">
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <div class="scheme-name">${f.name}</div>
          <span style="font-size: 0.72rem; color: #818CF8; background: rgba(99,102,241,0.12); padding: 2px 8px; border-radius: 6px; font-weight: 700;">${f.type}</span>
        </div>
        <div style="font-size: 0.8rem; color: var(--text-muted); margin-top: 4px;">
          Ward: <strong style="color: var(--text);">${f.ward}</strong>, ${f.city}
        </div>
        <div style="font-size: 0.76rem; color: #34D399; margin-top: 4px;">
          Services: ${(f.services || []).join(', ')}
        </div>
        <div style="font-size: 0.76rem; color: var(--text-muted); margin-top: 4px;">
          Contact: <a href="tel:${f.contact}" style="color: #60A5FA; text-decoration: underline;">${f.contact}</a>
        </div>
      </div>
    `).join('');
  } catch (err) {
    facilitiesContainer.innerHTML = '<div style="color: var(--danger); font-size: 0.88rem;">Failed to load facilities.</div>';
  }
}

if (healthSearchBtn) {
  healthSearchBtn.addEventListener('click', async () => {
    const query = healthSearchInput.value.trim();
    if (!query) {
      showToast('Please enter your healthcare query', 'error');
      return;
    }

    healthSearchBtn.disabled = true;
    healthSearchBtn.textContent = 'Navigating...';
    healthAiContainer.style.display = 'block';
    healthAiOutput.textContent = 'Navigating health options with Gemini 3.8 Flash...';

    try {
      const res = await fetch('/v1/health/navigate', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          query: query,
          user_info: { ward: 'Ward 150', city: 'Bengaluru' },
          language: state.language
        })
      });
      const data = await res.json();
      healthAiOutput.textContent = data.response + '\n\n' + (data.disclaimer || '') + '\n' + (data.emergency || '');
    } catch (err) {
      healthAiOutput.textContent = 'Error navigating health benefits.';
    } finally {
      healthSearchBtn.disabled = false;
      healthSearchBtn.textContent = 'Navigate Services';
    }
  });
}

// Rewards Catalogue & Ledger
const rewardsGrid = document.getElementById('rewards-grid');
const rewardsHistoryList = document.getElementById('rewards-history-list');

async function loadRewards() {
  if (!rewardsGrid) return;
  await syncUserPoints();

  try {
    const res = await fetch(`/v1/rewards/${state.userId}`);
    const data = await res.json();
    const catalogue = data.catalogue || [];

    rewardsGrid.innerHTML = catalogue.map(r => {
      const cost = r.points_required || r.cost || 30;
      const canAfford = state.points >= cost;
      const rId = r.reward_id || r.id;
      const cat = (r.category || '').toLowerCase();
      let icon = ICONS.defaultReward;
      if (cat.includes('grocery')) icon = ICONS.grocery;
      else if (cat.includes('health')) icon = ICONS.health;
      else if (cat.includes('mobility')) icon = ICONS.mobility;
      else if (cat.includes('utility')) icon = ICONS.utility;
      else if (cat.includes('food')) icon = ICONS.food;

      return `
        <div class="reward-card ${canAfford ? '' : 'locked'}">
          <div class="reward-icon-box">${icon}</div>
          <div class="reward-name">${r.name}</div>
          <div class="reward-category">${r.category}</div>
          <div class="reward-pts">&#x1FA99; ${cost} Karma Points</div>
          <button class="btn btn-primary" style="margin-top: 10px; width: 100%; justify-content: center; font-size: 0.8rem;"
            ${canAfford ? '' : 'disabled style="opacity: 0.45; cursor: not-allowed;"'}
            onclick="redeemReward('${rId}', '${escapeHtml(r.name)}', ${cost})">
            ${canAfford ? 'Redeem Voucher' : `Need ${cost - state.points} more`}
          </button>
        </div>
      `;
    }).join('');

    loadRewardsHistory();
  } catch (err) {
    rewardsGrid.innerHTML = '<div style="color: var(--danger); font-size: 0.88rem;">Failed to load catalogue.</div>';
  }
}

async function loadRewardsHistory() {
  if (!rewardsHistoryList) return;
  try {
    const res = await fetch(`/v1/rewards/${state.userId}/history`);
    const data = await res.json();
    const history = data.history || [];

    if (history.length === 0) {
      rewardsHistoryList.innerHTML = '<div style="color: var(--text-muted); font-size: 0.88rem;">No rewards activity yet. Submit a grievance to earn your first +10 points!</div>';
      return;
    }

    rewardsHistoryList.innerHTML = history.map(item => `
      <div style="display: flex; justify-content: space-between; align-items: center; padding: 10px 0; border-bottom: 1px solid var(--border); font-size: 0.86rem;">
        <div>
          <div style="font-weight: 600; color: var(--text);">${escapeHtml(item.reason)}</div>
          <div style="font-size: 0.72rem; color: var(--text-muted); margin-top: 2px;">${item.created_at ? item.created_at.substring(0, 19).replace('T', ' ') : ''}</div>
        </div>
        <div style="font-weight: 700; font-size: 0.95rem; color: ${item.delta >= 0 ? '#34D399' : '#F87171'};">
          ${item.delta > 0 ? '+' : ''}${item.delta} pts
        </div>
      </div>
    `).join('');
  } catch (err) {
    rewardsHistoryList.innerHTML = '<div style="color: var(--danger); font-size: 0.88rem;">Failed to load history.</div>';
  }
}

window.redeemReward = async function(rewardId, rewardName, cost) {
  try {
    const res = await fetch(`/v1/rewards/${state.userId}/redeem`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ reward_id: rewardId })
    });
    const data = await res.json();
    if (res.ok && data.status === 'success') {
      showToast(`Redeemed ${rewardName}! Coupon: ${data.coupon_code || 'SETU-SUCCESS'}`, 'success');
      loadRewards();
    } else {
      showToast(data.error || 'Failed to redeem reward', 'error');
    }
  } catch (err) {
    showToast('Network error during redemption', 'error');
  }
};

function escapeHtml(text) {
  if (!text) return '';
  return String(text)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#039;');
}

// Initial Boot
syncUserPoints();
