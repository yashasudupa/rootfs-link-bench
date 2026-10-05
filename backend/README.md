# UrbanSetu ? Citizen AI, Citizen Services & Civic Rewards

**Intern Track:** Kiran ? Citizen AI + Citizen Services + Civic Participation + UrbanSetu Rewards  
**Platform Version:** 1.0.0 (Bengaluru PoC Release)  
**Powered by:** Google Gemini 3.8 Flash, Python Flask, SQLite WAL, Web Speech API & HTML5/CSS3  

---

## 1. Executive Summary & Objective

UrbanSetu's Citizen Engagement layer serves as the digital bridge connecting urban residents with municipal authorities, welfare safety nets, and local public infrastructure.

The system empowers citizens to:
1. **Understand & Access Government Schemes** via source-grounded RAG intelligence.
2. **Submit & Track Civic Grievances** with AI computer-vision routing and live lifecycle tracking.
3. **Navigate Public Health Benefits & PHC Facilities** without medical diagnosis jargon.
4. **Earn & Redeem Karma Points** for verified civic contributions (reporting hazards and validating municipal works).

---

## 2. Architecture & Modules

```
backend/
??? app.py                      # Flask API Server & Route Controller
??? citizen_ai/
?   ??? assistant.py            # Multilingual Conversational AI (Gemini 3.8 Flash)
??? civic/
?   ??? verification.py         # Anti-Spam, Duplicate Detection & Audit Engine
??? database/
?   ??? db.py                   # SQLite Schema (WAL Mode), Session & Ledger Tables
??? grievance/
?   ??? intake.py               # Grievance Intake, Routing & Lifecycle Tracker
??? health/
?   ??? navigator.py            # Health Scheme Guidance & Public Clinic Directory
??? rewards/
?   ??? ledger.py               # Civic Karma Points Ledger & Redemption Catalogue
??? schemes/
?   ??? navigator.py            # Scheme Knowledge Base & RAG Source Grounding
??? static/
?   ??? css/style.css           # Glassmorphic Dark UI Design System
?   ??? js/app.js               # Reactive Client Controller & Voice Integration
??? templates/
?   ??? index.html              # Multi-Tab Web Application Interface
??? urban_intelligence/
?   ??? client.py               # Standardized Integration Contract (Pavitra Track)
??? test_poc.py                 # Automated End-to-End PoC Test Suite
??? requirements.txt            # Python Dependencies
```

---

## 3. Core Module Deliverables

### A. Citizen AI (Conversational Intelligence & Multilingual Voice)
- **Model**: Powered by `gemini-3.8-flash`.
- **Multilingual Support**: Supports English, Kannada (?????), Hindi (?????), Tamil (?????), Telugu (??????).
- **Voice Integration**: In-browser speech-to-text (Web Speech API) and text-to-speech (TTS) audio base64 playback.
- **Intent Classifier**: Categorizes queries into `SCHEME`, `GRIEVANCE`, `HEALTH`, `REWARDS`, and `GENERAL`.

### B. Civic Participation & Verification Engine (`civic/verification.py`)
- **Anti-Spam Filter**: Rejects descriptions shorter than 8 characters and prevents rapid automated bot submissions.
- **Duplicate & Corroboration Engine**: Scans active reports within a 48-hour window for spatial overlap. Merges repeated reports as secondary confirmations without filing redundant municipal tickets.
- **Audit Ledger**: Auditable records saved into `civic_actions` with verification status (`ACCEPTED`, `CORROBORATED`, `FLAGGED`, `REJECTED`).

### C. Urban Intelligence Integration (`urban_intelligence/client.py`)
- **Integration Contract**: Decoupled from hardcoded CV logic to interface with Pavitra's Urban Intelligence layer.
- **Standard Contract Payload**:
  ```json
  POST /v1/urban-intelligence/classify
  {
    "description": "Deep pothole on road",
    "category": "road",
    "location": "Outer Ring Road",
    "image_path": "uploads/evidence.jpg"
  }
  ```
- **Returns**: Standard classification, confidence score, department routing (`BBMP Roads`, `BBMP Solid Waste`, `BWSSB Water`, `BESCOM Power`).

### D. Government Schemes Navigator (Source-Grounded RAG)
- **Verified Sources**: PM-KISAN (`pmkisan.gov.in`), Ayushman Bharat PM-JAY (`pmjay.gov.in`), PMAY-Urban (`pmaymis.gov.in`), Karnataka Anna Bhagya (`ahara.kar.nic.in`).
- **Audit Guidance**: Identifies verified benefits vs. documents requiring local confirmation at Tahsildar / BBMP ward offices.

### E. Health Benefit Navigation
- **Non-Diagnostic Focus**: Facilitates navigation to public healthcare benefits without dispensing unauthorized medical advice.
- **Emergency Helplines**: Clearly indicates Ambulance (`108`) and Health Helpline (`104`).
- **Facilities Directory**: Direct lookup for nearby Primary Health Centres (PHC) and government hospitals.

### F. UrbanSetu Rewards Ledger
- **Points Economy**:
  - `+10 Points`: Submitting a verified civic grievance.
  - `+5 Bonus Points`: Submitting validated photographic evidence.
  - `+20 Points`: Verifying that a resolved civic issue was properly fixed.
- **Mock Partner Catalogue**: BigBasket grocery vouchers, MedPlus pharmacy discounts, Namma Metro commute passes, BESCOM power bill credits, and CCD passes.

---

## 4. End-to-End PoC Demo Walkthrough

### PoC 1 ? Civic Grievance Workflow
1. Open the UI at `http://127.0.0.1:8000/`.
2. Select **????? (Kannada)** or English.
3. In the Chat tab, say or type: *"?????????? ????? ????????"* or *"There is a pothole on Outer Ring Road"*.
4. Switch to **Civic Grievances** tab, fill out the form, and click **Submit Grievance**.
5. Observe the AI assigning the issue to `BBMP Roads` and crediting **+10 Karma Points**.
6. Click **Verify Resolution** on the complaint card to confirm the fix and earn **+20 Karma Points**.

### PoC 2 ? Government Scheme Navigator
1. Switch to **Govt Schemes** tab.
2. In the query box, type: *"I am a small farmer needing financial support"*. Enter Age: `45`, Occupation: `Farmer`.
3. Click **Find Schemes**.
4. The system retrieves PM-KISAN from the verified knowledge base with official portal links and required documents checklist.

### PoC 3 ? Rewards Redemption
1. Switch to **Civic Rewards** tab.
2. View your updated **Karma Points** balance in the sidebar.
3. Click **Redeem Reward** on any eligible partner voucher (e.g., *BigBasket Rs 50* or *BESCOM Bill Off*).
4. System issues a unique voucher coupon (e.g., `SETU-XXXXX`) and logs the transaction in the ledger.

---

## 5. Verification & Testing

To run the automated End-to-End PoC test suite:
```bash
python test_poc.py
```

Expected output:
```text
============================================================
 URBANSETU END-TO-END POC VERIFICATION SUITE
============================================================

[PoC 1] Civic Grievance Workflow (Voice/Text -> AI -> Verify -> Points)
? PoC 1 Passed Successfully!

[PoC 2] Government Scheme Navigator (RAG Grounding & Sources)
? PoC 2 Passed Successfully!

[PoC 3] UrbanSetu Rewards Ledger & Mock Redemption
? PoC 3 Passed Successfully!

============================================================
 ALL 3 END-TO-END POCS PASSED WITH 100% SPEC COMPLIANCE!
============================================================
```

---

## 6. Git & Contribution Notice
Per project guidelines, all work is developed locally on the designated feature branch without unauthorized direct commits or pushes to remote main.
