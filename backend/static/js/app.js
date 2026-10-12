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


// ==========================================
// 3D Digital Twin Navigation & Reconstruction Output
// ==========================================
window.switchTwinModel = function(modelType) {
  const defaultView = document.getElementById('twin-default-view');
  const reconstructionView = document.getElementById('twin-reconstruction-view');
  const modal = document.getElementById('research-phase-modal');
  
  // Update tab buttons
  document.querySelectorAll('.twin-tab-btn').forEach(btn => btn.classList.remove('active'));
  
  if (modelType === 'reconstruction') {
    const btn = document.getElementById('btn-twin-reconstruction');
    if (btn) btn.classList.add('active');
    
    if (defaultView) defaultView.style.display = 'none';
    if (reconstructionView) reconstructionView.style.display = 'block';
    
    // Open Research Phase Dialog Box
    if (modal) modal.style.display = 'flex';
    
    // Draw animated point cloud simulation on canvas
    initReconstructionCanvas();
  } else {
    const btn = modelType === 'street' ? document.getElementById('btn-twin-street') : document.getElementById('btn-twin-south');
    if (btn) btn.classList.add('active');
    
    if (reconstructionView) reconstructionView.style.display = 'none';
    if (defaultView) defaultView.style.display = 'flex';
  }
};

window.closeResearchModal = function() {
  const modal = document.getElementById('research-phase-modal');
  if (modal) modal.style.display = 'none';
};

function initReconstructionCanvas() {
  const canvas = document.getElementById('reconstruction-canvas');
  if (!canvas) return;
  const ctx = canvas.getContext('2d');
  if (!ctx) return;
  
  canvas.width = canvas.parentElement.clientWidth || 360;
  canvas.height = canvas.parentElement.clientHeight || 380;
  
  // Generate random 3D points
  const points = [];
  for (let i = 0; i < 400; i++) {
    points.push({
      x: (Math.random() - 0.5) * canvas.width * 0.8 + canvas.width / 2,
      y: (Math.random() - 0.5) * canvas.height * 0.7 + canvas.height / 2,
      r: Math.random() * 2 + 1,
      color: Math.random() > 0.85 ? '#ef4444' : (Math.random() > 0.5 ? '#2dd4bf' : '#38bdf8'),
      vx: (Math.random() - 0.5) * 0.4,
      vy: (Math.random() - 0.5) * 0.4
    });
  }
  
  function render() {
    if (canvas.offsetParent === null) return; // not visible
    ctx.clearRect(0, 0, canvas.width, canvas.height);
    
    // Draw grid lines
    ctx.strokeStyle = 'rgba(13, 148, 136, 0.15)';
    ctx.lineWidth = 1;
    for (let x = 0; x < canvas.width; x += 30) {
      ctx.beginPath();
      ctx.moveTo(x, 0);
      ctx.lineTo(x, canvas.height);
      ctx.stroke();
    }
    for (let y = 0; y < canvas.height; y += 30) {
      ctx.beginPath();
      ctx.moveTo(0, y);
      ctx.lineTo(canvas.width, y);
      ctx.stroke();
    }
    
    // Draw Camera Trajectory Path
    ctx.strokeStyle = '#38bdf8';
    ctx.lineWidth = 2;
    ctx.beginPath();
    ctx.moveTo(canvas.width * 0.2, canvas.height * 0.8);
    ctx.bezierCurveTo(canvas.width * 0.4, canvas.height * 0.5, canvas.width * 0.6, canvas.height * 0.6, canvas.width * 0.8, canvas.height * 0.25);
    ctx.stroke();
    
    // Draw Camera Poses along the path
    ctx.fillStyle = '#fde68a';
    for (let t = 0.1; t <= 0.9; t += 0.15) {
      const cx = canvas.width * (0.2 + t * 0.6);
      const cy = canvas.height * (0.8 - t * 0.55);
      ctx.beginPath();
      ctx.arc(cx, cy, 3.5, 0, Math.PI * 2);
      ctx.fill();
    }
    
    // Draw points
    points.forEach(p => {
      ctx.fillStyle = p.color;
      ctx.beginPath();
      ctx.arc(p.x, p.y, p.r, 0, Math.PI * 2);
      ctx.fill();
      
      p.x += p.vx;
      p.y += p.vy;
      if (p.x < 20 || p.x > canvas.width - 20) p.vx *= -1;
      if (p.y < 20 || p.y > canvas.height - 20) p.vy *= -1;
    });
    
    // Draw Pothole Defect Bounding Box
    ctx.strokeStyle = 'rgba(239, 68, 68, 0.8)';
    ctx.lineWidth = 2;
    ctx.strokeRect(canvas.width * 0.45, canvas.height * 0.48, 55, 38);
    ctx.fillStyle = 'rgba(239, 68, 68, 0.2)';
    ctx.fillRect(canvas.width * 0.45, canvas.height * 0.48, 55, 38);
    ctx.fillStyle = '#fca5a5';
    ctx.font = '9px monospace';
    ctx.fillText('#BBMP-8842', canvas.width * 0.45, canvas.height * 0.45);
    
    requestAnimationFrame(render);
  }
  render();
}
