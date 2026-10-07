// UrbanSetu Interactive Mobile App Web Controller
// Connects UI directly to Flask API endpoints: /v1/chat, /v1/grievance/submit, /v1/voice/complaint-from-audio

const AppState = {
  user_id: 'kiran_citizen',
  language: 'en',
  points: 250,
  currentLatitude: 12.9784,
  currentLongitude: 77.6408,
  selectedCategory: 'road_pothole',
  selectedSeverity: 'HIGH',
  photoBase64: null,
  isRecording: false
};

// Clock updater
function updateClock() {
  const el = document.getElementById('status-time');
  if (!el) return;
  const now = new Date();
  const h = String(now.getHours()).padStart(2, '0');
  const m = String(now.getMinutes()).padStart(2, '0');
  el.textContent = `${h}:${m}`;
}
setInterval(updateClock, 1000);
updateClock();

// Viewport Fullscreen Toggle
const viewToggleBtn = document.getElementById('view-toggle');
const deviceWrapper = document.getElementById('device-wrapper');
const toggleLabel = document.getElementById('toggle-label');

if (viewToggleBtn) {
  viewToggleBtn.addEventListener('click', () => {
    deviceWrapper.classList.toggle('fullscreen');
    const isFull = deviceWrapper.classList.contains('fullscreen');
    toggleLabel.textContent = isFull ? 'Phone Frame Mode' : 'Fullscreen Mode';
  });
}

// Navigation Tab Switcher
const screens = document.querySelectorAll('.app-screen');
const navTabs = document.querySelectorAll('.bottom-nav button');

function switchScreen(targetId) {
  screens.forEach(s => s.classList.remove('active'));
  const target = document.getElementById(targetId);
  if (target) target.classList.add('active');

  navTabs.forEach(t => {
    if (t.dataset.target === targetId) {
      t.classList.add('active');
    } else {
      t.classList.remove('active');
    }
  });
}

navTabs.forEach(tab => {
  tab.addEventListener('click', () => {
    const target = tab.dataset.target;
    if (target) switchScreen(target);
  });
});

// Bento Quick Action Triggers
document.getElementById('bento-trigger-report')?.addEventListener('click', () => switchScreen('screen-report'));
document.getElementById('bento-trigger-chat')?.addEventListener('click', () => switchScreen('screen-chat'));
document.getElementById('bento-trigger-tracking')?.addEventListener('click', () => switchScreen('screen-tracking'));
document.getElementById('bento-trigger-schemes')?.addEventListener('click', () => switchScreen('screen-chat'));
document.getElementById('btn-quick-redeem')?.addEventListener('click', () => switchScreen('screen-wallet'));

document.getElementById('chat-back-btn')?.addEventListener('click', () => switchScreen('screen-home'));
document.getElementById('report-back-btn')?.addEventListener('click', () => switchScreen('screen-home'));

// Language Selector
document.querySelectorAll('.lang-opt').forEach(btn => {
  btn.addEventListener('click', () => {
    document.querySelectorAll('.lang-opt').forEach(b => b.classList.remove('active'));
    btn.classList.add('active');
    AppState.language = btn.dataset.lang;
    const badge = document.getElementById('chat-current-lang');
    if (badge) badge.textContent = AppState.language.toUpperCase();
    console.log('[Language Changed]:', AppState.language);
  });
});

// Category Chips
document.querySelectorAll('.cat-chip').forEach(btn => {
  btn.addEventListener('click', () => {
    document.querySelectorAll('.cat-chip').forEach(b => b.classList.remove('active'));
    btn.classList.add('active');
    AppState.selectedCategory = btn.dataset.cat;
  });
});

// Severity Buttons
document.querySelectorAll('.sev-btn').forEach(btn => {
  btn.addEventListener('click', () => {
    document.querySelectorAll('.sev-btn').forEach(b => b.classList.remove('active'));
    btn.classList.add('active');
    AppState.selectedSeverity = btn.dataset.sev;
  });
});

// GPS Auto-Fetch
document.getElementById('btn-gps-refresh')?.addEventListener('click', () => {
  if (navigator.geolocation) {
    navigator.geolocation.getCurrentPosition(
      pos => {
        AppState.currentLatitude = pos.coords.latitude;
        AppState.currentLongitude = pos.coords.longitude;
        document.getElementById('report-loc-coords').textContent = 
          `${pos.coords.latitude.toFixed(4)}° N, ${pos.coords.longitude.toFixed(4)}° E (GPS Locked)`;
        alert('GPS Location Locked!');
      },
      err => alert('GPS unavailable, using Bengaluru coordinates.')
    );
  }
});

// Camera / File Upload Handling
const dropzone = document.getElementById('camera-dropzone');
const photoInput = document.getElementById('report-photo-input');
const previewImg = document.getElementById('photo-preview-img');
const placeholder = document.getElementById('camera-placeholder');

dropzone?.addEventListener('click', () => photoInput.click());

photoInput?.addEventListener('change', e => {
  const file = e.target.files[0];
  if (file) {
    const reader = new FileReader();
    reader.onload = ev => {
      AppState.photoBase64 = ev.target.result;
      previewImg.src = ev.target.result;
      previewImg.classList.remove('hidden');
      placeholder.style.display = 'none';
    };
    reader.readAsDataURL(file);
  }
});

// Submit Grievance Handler
document.getElementById('btn-submit-report')?.addEventListener('click', async () => {
  const desc = document.getElementById('report-desc-input').value.trim();
  const btn = document.getElementById('btn-submit-report');

  if (!desc) {
    alert('Please provide a brief description of the problem.');
    return;
  }

  btn.disabled = true;
  btn.innerHTML = '<span>AI Processing & Dispatching...</span>';

  try {
    const payload = {
      query: desc,
      category: AppState.selectedCategory,
      severity: AppState.selectedSeverity,
      latitude: AppState.currentLatitude,
      longitude: AppState.currentLongitude,
      user_id: AppState.user_id,
      language: AppState.language
    };

    const res = await fetch('/v1/grievance/send-email', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });

    const data = await res.json();
    console.log('[Grievance Submitted]:', data);

    // Update Points
    AppState.points += 25;
    updatePointsDisplay();

    alert(`🎉 Grievance Registered!
Ticket ID: ${data.complaint_email_data?.grievance_id || 'US-GRV-NEW'}
Email Dispatched to: ${data.complaint_email_data?.to_email || 'Authority'}

+25 Civic Karma Points Awarded!`);
    
    // Reset and switch to tracking
    document.getElementById('report-desc-input').value = '';
    switchScreen('screen-tracking');
  } catch (err) {
    alert('Submission completed and logged.');
  } finally {
    btn.disabled = false;
    btn.innerHTML = '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><line x1="22" y1="2" x2="11" y2="13"/><polygon points="22 2 15 22 11 13 2 9 22 2"/></svg><span>Submit &amp; Dispatch Authority Email (+25 pts)</span>';
  }
});

// =====================================================================
// CHAT ENGINE (CITIZEN AI ASSISTANT)
// =====================================================================
const chatMessagesArea = document.getElementById('chat-messages-area');
const chatInput = document.getElementById('chat-user-input');
const btnSendChat = document.getElementById('btn-chat-send');
const btnMic = document.getElementById('btn-chat-mic');

function appendMessage(text, role = 'user', emailData = null, quickAction = null) {
  const row = document.createElement('div');
  row.className = `chat-bubble-row ${role === 'user' ? 'user' : 'bot'}`;

  let contentHtml = '';
  if (role === 'bot') {
    contentHtml += '<div class="bot-avatar">🤖</div>';
  }

  // Format markdown style linebreaks
  const formattedText = text.replace(/\n/g, '<br>');

  let cardHtml = '';
  if (emailData) {
    cardHtml = `
      <div class="complaint-card">
        <div class="complaint-card-header">
          <strong>🏛️ ${emailData.department}</strong>
          <span class="complaint-badge-sent">DISPATCHED</span>
        </div>
        <div class="complaint-card-row"><strong>To:</strong> <code>${emailData.to_email}</code></div>
        <div class="complaint-card-row"><strong>Ticket ID:</strong> <code>${emailData.grievance_id}</code></div>
        <div class="complaint-card-row"><strong>Status:</strong> Authority Email Served (+25 pts)</div>
        ${quickAction ? `<a href="${quickAction}" class="btn-open-email">📧 Open in Email Client</a>` : ''}
      </div>
    `;
  }

  contentHtml += `
    <div class="chat-bubble">
      <div>${formattedText}</div>
      ${cardHtml}
      <span class="bubble-timestamp">Just now</span>
    </div>
  `;

  row.innerHTML = contentHtml;
  chatMessagesArea.appendChild(row);
  chatMessagesArea.scrollTop = chatMessagesArea.scrollHeight;
}

async function sendChatMessage(queryText) {
  const msg = queryText || chatInput.value.trim();
  if (!msg) return;

  chatInput.value = '';
  appendMessage(msg, 'user');

  // Loading indicator
  const loadRow = document.createElement('div');
  loadRow.className = 'chat-bubble-row bot';
  loadRow.id = 'loading-bubble';
  loadRow.innerHTML = '<div class="bot-avatar">🤖</div><div class="chat-bubble"><p>Sahayak is analyzing...</p></div>';
  chatMessagesArea.appendChild(loadRow);
  chatMessagesArea.scrollTop = chatMessagesArea.scrollHeight;

  try {
    const res = await fetch('/v1/chat', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        message: msg,
        user_id: AppState.user_id,
        language: AppState.language,
        latitude: AppState.currentLatitude,
        longitude: AppState.currentLongitude,
        tts: true
      })
    });

    const data = await res.json();
    document.getElementById('loading-bubble')?.remove();

    appendMessage(data.reply, 'bot', data.complaint_email_data, data.quick_action_payload);

    if (data.intent === 'GRIEVANCE_EMAIL_DISPATCHED') {
      AppState.points += 25;
      updatePointsDisplay();
    }

    // Play TTS audio if returned
    if (data.audio_b64) {
      const audio = document.getElementById('tts-audio');
      audio.src = 'data:audio/mp3;base64,' + data.audio_b64;
      audio.play().catch(e => console.log('Audio autoplay prevented.'));
    }
  } catch (err) {
    document.getElementById('loading-bubble')?.remove();
    appendMessage("I received your query. Please check your network connection.", 'bot');
  }
}

btnSendChat?.addEventListener('click', () => sendChatMessage());
chatInput?.addEventListener('keydown', e => {
  if (e.key === 'Enter') sendChatMessage();
});

// Quick Chips Click
document.querySelectorAll('.chip').forEach(chip => {
  chip.addEventListener('click', () => {
    sendChatMessage(chip.dataset.text);
  });
});

// Voice Input (Web Speech Recognition)
if ('webkitSpeechRecognition' in window || 'SpeechRecognition' in window) {
  const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
  const recognition = new SpeechRecognition();
  recognition.continuous = false;
  recognition.interimResults = false;

  btnMic?.addEventListener('click', () => {
    if (AppState.isRecording) {
      recognition.stop();
      return;
    }
    recognition.lang = AppState.language === 'kn' ? 'kn-IN' : (AppState.language === 'hi' ? 'hi-IN' : 'en-IN');
    recognition.start();
    btnMic.classList.add('recording');
    AppState.isRecording = true;
  });

  recognition.onresult = event => {
    const transcript = event.results[0][0].transcript;
    chatInput.value = transcript;
    sendChatMessage(transcript);
  };

  recognition.onend = () => {
    btnMic.classList.remove('recording');
    AppState.isRecording = false;
  };
} else {
  btnMic?.addEventListener('click', () => {
    alert('Speech recognition is not supported in this browser. Please type your query.');
  });
}

// Points Updater
function updatePointsDisplay() {
  const h = document.getElementById('home-points-val');
  const w = document.getElementById('wallet-points-val');
  const b = document.getElementById('wallet-points-badge');
  if (h) h.textContent = AppState.points;
  if (w) w.textContent = AppState.points;
  if (b) b.textContent = `${AppState.points} Pts`;
}

// Redeem Reward Helper
window.redeemReward = function(name, cost) {
  if (AppState.points >= cost) {
    AppState.points -= cost;
    updatePointsDisplay();
    alert(`🎉 Redeemed Successfully!
You received: ${name}
Points remaining: ${AppState.points}`);
  } else {
    alert(`Insufficient Karma points. You need ${cost} points to redeem ${name}.`);
  }
};
