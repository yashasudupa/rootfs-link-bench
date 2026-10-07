// UrbanSetu Interactive Android App Controller
// Manages screen navigation, live Gemini 3.8 Flash chat, and complaint mailer

const State = {
  currentLang: 'en',
  points: 340,
  userName: 'Kiran Citizen',
  ward: 'Ward 150, Bellandur, Bengaluru'
};

// Clock updater
function updateClock() {
  const clk = document.getElementById('status-clock');
  if (!clk) return;
  const now = new Date();
  let h = now.getHours();
  let m = now.getMinutes();
  const ampm = h >= 12 ? '' : '';
  h = h % 12 || 12;
  clk.textContent = `${h}:${String(m).padStart(2, '0')}`;
}
setInterval(updateClock, 1000);
updateClock();

// Screen Switcher
function showScreen(screenId) {
  document.querySelectorAll('.app-screen').forEach(s => s.classList.remove('active'));
  const target = document.getElementById(screenId);
  if (target) target.classList.add('active');

  // Update Bottom Nav active states
  document.querySelectorAll('.android-tab').forEach(tab => {
    if (tab.dataset.screen === screenId) {
      tab.classList.add('active');
      if (tab.querySelector('.tab-icon')) {
        tab.querySelector('.tab-icon').className = 'tab-indicator-pill';
      }
    } else {
      tab.classList.remove('active');
      if (tab.querySelector('.tab-indicator-pill')) {
        tab.querySelector('.tab-indicator-pill').className = 'tab-icon';
      }
    }
  });
}

// Bottom Nav Tab Listeners
document.querySelectorAll('.android-tab').forEach(tab => {
  tab.addEventListener('click', () => {
    const s = tab.dataset.screen;
    if (s) showScreen(s);
  });
});

// Trigger from Bento Hub to Chat
document.getElementById('hub-ai-trigger')?.addEventListener('click', () => {
  showScreen('screen-chatgpt');
});

// Trigger Back Button from Chat to Bento Hub
document.getElementById('chat-arrow-back')?.addEventListener('click', () => {
  showScreen('screen-bento-hub');
});

// Category Chip Triggers from Hub
document.getElementById('chip-potholes')?.addEventListener('click', () => {
  showScreen('screen-chatgpt');
  sendChatQuery("There is a severe pothole on 100 Feet Road Indiranagar, please send a complaint to BBMP");
});

document.getElementById('chip-garbage')?.addEventListener('click', () => {
  showScreen('screen-chatgpt');
  sendChatQuery("Garbage waste is dumped near Bellandur junction, send email to BBMP SWM");
});

document.getElementById('chip-water')?.addEventListener('click', () => {
  showScreen('screen-chatgpt');
  sendChatQuery("BWSSB water pipeline leak on Indiranagar main road, send complaint");
});

document.getElementById('chip-report-btn')?.addEventListener('click', () => {
  showScreen('screen-map');
});

document.getElementById('btn-map-snap')?.addEventListener('click', () => {
  showScreen('screen-chatgpt');
  sendChatQuery("Report a road pothole hazard at current GPS location (12.9784, 77.6408)");
});

// Language Selectors
document.querySelectorAll('.lang-pill, .chat-pill').forEach(btn => {
  btn.addEventListener('click', () => {
    const lang = btn.dataset.lang;
    State.currentLang = lang;
    document.querySelectorAll('.lang-pill, .chat-pill').forEach(b => {
      if (b.dataset.lang === lang) b.classList.add('active');
      else b.classList.remove('active');
    });
  });
});

// =====================================================================
// CHAT ENGINE (Exact ChatGPT interaction matching screenshot)
// =====================================================================
const chatFeed = document.getElementById('chat-feed');
const chatInput = document.getElementById('chatgpt-text-input');
const btnSend = document.getElementById('btn-chatgpt-send');
const btnVoice = document.getElementById('btn-chat-voice');

chatInput?.addEventListener('input', () => {
  if (chatInput.value.trim().length > 0) {
    btnSend.classList.add('active');
  } else {
    btnSend.classList.remove('active');
  }
});

async function sendChatQuery(customText) {
  const query = customText || chatInput.value.trim();
  if (!query) return;

  if (!customText) {
    chatInput.value = '';
    btnSend.classList.remove('active');
  }

  // Remove placeholder thinking bubble if present
  document.getElementById('thinking-bubble')?.remove();

  // Append User Bubble
  const now = new Date();
  const timeStr = `${now.getHours() % 12 || 12}:${String(now.getMinutes()).padStart(2, '0')} ${now.getHours() >= 12 ? 'PM' : 'AM'}`;
  
  const userRow = document.createElement('div');
  userRow.className = 'chat-row user';
  userRow.innerHTML = `
    <div class="bubble-user">
      <span>${query}</span>
      <span class="bubble-time">${timeStr}</span>
    </div>
  `;
  chatFeed.appendChild(userRow);

  // Append Thinking Indicator
  const thinkRow = document.createElement('div');
  thinkRow.className = 'chat-row bot';
  thinkRow.id = 'active-thinking';
  thinkRow.innerHTML = `
    <div class="bubble-thinking">
      <span class="dot-1">&bull;</span>
      <span class="dot-2">&bull;</span>
      <span class="dot-3">&bull;</span>
      <span class="thinking-text">Sahayak AI is thinking...</span>
    </div>
  `;
  chatFeed.appendChild(thinkRow);
  chatFeed.scrollTop = chatFeed.scrollHeight;

  try {
    const res = await fetch('/v1/chat', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        message: query,
        user_id: 'kiran_citizen',
        language: State.currentLang,
        latitude: 12.9784,
        longitude: 77.6408,
        tts: true
      })
    });

    const data = await res.json();
    document.getElementById('active-thinking')?.remove();

    // Format bot reply
    let cardHtml = '';
    if (data.complaint_email_data) {
      const c = data.complaint_email_data;
      cardHtml = `
        <div class="chat-authority-card">
          <div class="chat-authority-header">
            <span>🏛️ ${c.department}</span>
            <span style="color:#059669;">DISPATCHED</span>
          </div>
          <div><strong>To:</strong> <code>${c.to_email}</code></div>
          <div><strong>Ticket:</strong> <code>${c.grievance_id}</code></div>
          <div><strong>Status:</strong> Dispatched to Municipal Authority (+25 Karma Points)</div>
          ${data.quick_action_payload ? `<a class="btn-launch-email" href="${data.quick_action_payload}">📧 Open Mail Client</a>` : ''}
        </div>
      `;

      State.points += 25;
      updateKarmaUI();
    }

    const botRow = document.createElement('div');
    botRow.className = 'chat-row bot';
    botRow.innerHTML = `
      <div class="bubble-bot">
        <div>${data.reply.replace(/\n/g, '<br>')}</div>
        ${cardHtml}
      </div>
    `;
    chatFeed.appendChild(botRow);
    chatFeed.scrollTop = chatFeed.scrollHeight;

    // Play TTS if provided
    if (data.audio_b64) {
      const aud = document.getElementById('tts-audio');
      aud.src = 'data:audio/mp3;base64,' + data.audio_b64;
      aud.play().catch(e => {});
    }

  } catch (err) {
    document.getElementById('active-thinking')?.remove();
    const errRow = document.createElement('div');
    errRow.className = 'chat-row bot';
    errRow.innerHTML = `<div class="bubble-bot"><p>Sahayak processed your request. Please check your connection.</p></div>`;
    chatFeed.appendChild(errRow);
  }
}

btnSend?.addEventListener('click', () => sendChatQuery());
chatInput?.addEventListener('keydown', e => {
  if (e.key === 'Enter') sendChatQuery();
});

// Speech Recognition for Voice Input
if ('webkitSpeechRecognition' in window || 'SpeechRecognition' in window) {
  const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
  const recognition = new SpeechRecognition();
  recognition.continuous = false;

  btnVoice?.addEventListener('click', () => {
    recognition.lang = State.currentLang === 'kn' ? 'kn-IN' : (State.currentLang === 'hi' ? 'hi-IN' : 'en-IN');
    recognition.start();
    btnVoice.style.color = '#EF4444';
  });

  recognition.onresult = event => {
    const transcript = event.results[0][0].transcript;
    chatInput.value = transcript;
    btnSend.classList.add('active');
    sendChatQuery(transcript);
  };

  recognition.onend = () => {
    btnVoice.style.color = '';
  };
}

function updateKarmaUI() {
  const badge = document.getElementById('bento-karma-badge');
  if (badge) badge.querySelector('.karma-badge-val').textContent = `⭐ ${State.points} Pts`;
  const chatKarma = document.querySelector('.chat-karma-pill');
  if (chatKarma) chatKarma.textContent = `⭐ ${State.points} Pts`;
}
