# UrbanSetu Web (ಅರ್ಬನ್ ಸೇತು / अर्बन सेतु)

> **Citizen-Centric Hyper-Local Governance Platform & Digital Twin**  
> A production-ready, fully responsive Web version of the native UrbanSetu Android application. Built with React, Vite, TypeScript, Tailwind CSS, Leaflet GIS, Three.js Digital Twin, and Lucide Icons.

---

## 🌟 Key Features Preserved from Android

| Android Feature | Web Implementation | Technology / API |
| :--- | :--- | :--- |
| **Instant Multilingual Onboarding** | Vernacular language selector (EN, KN, HI, TA, TE, ML) + Splash screen | `LanguageContext`, LocalStorage, Lucide |
| **Civic Hazard Map & Hotspots** | Interactive GIS Map with hazard pins, filters (Pothole, Garbage, Water, Light, Wire) | Leaflet, React-Leaflet, OpenStreetMap |
| **1-Tap Quick Grievance Reporting** | Live Camera Capture, File upload, Location auto-fill, Category selector | WebRTC `navigator.mediaDevices`, Geolocation API |
| **AI Defect Detection** | Automatic pothole/litter severity analysis from image | Flask backend `/api/analyze-upload` + Gemini 3.8 Flash Vision fallback |
| **Conversational AI Assistant** | Multilingual civic bot with voice input, quick suggestions & action cards | Flask `/v1/chat`, Web Speech API (`SpeechRecognition`), SpeechSynthesis |
| **Digital Twin 3D Viewer** | Interactive 3D photogrammetric street model with inspection controls | Three.js WebGL, OrbitControls, GLTFLoader |
| **Live Grievance Tracking** | Timeline logs (Submitted → Under Review → Assigned → In Progress → Resolved) | Local state + API synchronization, Case Switcher |
| **Community Resolution Verification**| Before/After resolution photo audit, Upvote/Reject, +20 Karma reward | Interactive Canvas & Confetti |
| **Verified Welfare Schemes** | Karnataka & National government schemes catalog with AI eligibility wizard | `schemesApi`, Filter chips, vernacular descriptions |
| **Karma Civic Rewards Wallet** | Eco-Karma balance, tier badges, partner discounts (Metro, Nandini, BESCOM) | Dynamic Voucher QR modal, `WalletContext` |
| **Geo-fenced Local Brands** | Distance-sorted local merchants, Haversine geo-distance, geofence radius check | Browser Geolocation API |
| **Civic Petitions & Demands** | Community signature collection and BBMP petition drafting | Share API / Clipboard fallbacks |

---

## 📁 Project Structure

```
urbansetu/
├── app/                  # Original Native Android App (UNTOUCHED)
└── web/                  # Separate Production Web Application
    ├── public/           # Static 3D models (.glb), GeoJSON, brand logos
    ├── src/
    │   ├── api/          # Clean API services (apiClient, chatApi, grievanceApi, etc.)
    │   ├── components/   # Reusable UI (HomeMap, ThreeTwinViewer, UrbanBottomNav, etc.)
    │   ├── context/      # Language, UserProfile, Wallet, Grievance contexts
    │   ├── hooks/        # useGeolocation, useSpeech
    │   ├── layouts/      # MainLayout (Responsive desktop sidebar + mobile dock)
    │   ├── pages/        # 14 Full Page Views matching Android screens
    │   ├── types/        # TypeScript data contracts & models
    │   ├── utils/        # Translations (6 languages), formatters
    │   ├── App.tsx       # Route definitions & protected paths
    │   └── main.tsx      # Entry point
    ├── index.html        # HTML shell with Google Fonts & responsive viewport
    ├── package.json      # Dependencies and scripts
    ├── tailwind.config.js# Custom UrbanSetu theme tokens (UrbanNavy, UrbanTeal, etc.)
    ├── tsconfig.json     # Strict TypeScript configuration
    ├── vercel.json       # Vercel SPA routing configuration
    └── vite.config.ts    # Vite build config with backend dev proxy
```

---

## 🚀 Getting Started Locally

### Prerequisites
- **Node.js**: v18.0.0 or higher
- **npm**: v9.0.0 or higher

### Installation

```bash
# Navigate to the web project directory
cd web

# Install dependencies
npm install
```

### Running the Development Server

```bash
npm run dev
```

The web application will be live at:
```
http://localhost:5173
```

*(If the UrbanSetu Flask backend is running on `http://127.0.0.1:5005`, Vite automatically proxies `/api`, `/v1`, and `/health` requests to it!)*

### Building for Production

```bash
npm run build
```

This compiles TypeScript and outputs an optimized bundle to the `dist/` folder.

To preview the production build locally:
```bash
npm run preview
```

---

## 🌐 Deploying to Vercel

The web application is fully pre-configured for **zero-config deployment to Vercel**:

### Option 1: Via Vercel CLI

```bash
# Install Vercel CLI globally (if not already installed)
npm install -g vercel

# Deploy from the web directory
cd web
vercel --prod
```

### Option 2: Via GitHub / Vercel Web Dashboard

1. Push your repository to GitHub.
2. Go to [https://vercel.com/new](https://vercel.com/new).
3. Import your repository.
4. Set **Root Directory** to `urbansetu/web` (or `web`).
5. Build settings will be detected automatically:
   - **Framework Preset**: Vite
   - **Build Command**: `npm run build`
   - **Output Directory**: `dist`
   - **Install Command**: `npm install`
6. Add the following **Environment Variables** in the Vercel dashboard:
   - `VITE_API_BASE_URL`: `https://your-backend-api.onrender.com` (or your deployed Flask server URL)
   - `VITE_GEMINI_API_KEY`: *(Optional)* Your Google Gemini API Key for direct browser fallback
7. Click **Deploy**.

Vercel will deploy the site to:
`https://urbansetu-web.vercel.app` (or your chosen project name).

The included `vercel.json` ensures all sub-routes (`/explore`, `/chat`, `/report`, `/track`, etc.) resolve to `index.html` without 404 errors.

---

## 🔒 Environment Variables

See `.env.example`:

```env
# URL of the UrbanSetu Flask/FastAPI Backend API
VITE_API_BASE_URL=http://127.0.0.1:5005

# Gemini API Key (for direct client-side multimodal Vision & LLM assistance)
VITE_GEMINI_API_KEY=your_gemini_api_key_here
```

---

## 📱 Responsive Design Matrix

- **Mobile Viewport (< 768px)**: Floating bottom navigation dock with elevated report button, drawer overlays, full-screen touch-friendly modal sheets.
- **Tablet & Desktop (≥ 768px)**: Sleek left navigation rail with brand header, widescreen 2D/3D dual-pane viewing, expanded grid cards for welfare schemes and rewards.
