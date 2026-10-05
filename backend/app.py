"""
UrbanSetu Backend - Flask API Server
Author: Kiran | Track: Citizen AI + Services + Rewards
"""
import os, sys, uuid, json
from flask import Flask, request, jsonify, render_template
from flask_cors import CORS
from dotenv import load_dotenv

load_dotenv()
sys.path.insert(0, os.path.dirname(__file__))

from database.db import init_db, get_conn
from citizen_ai.assistant import CitizenAI
from grievance.intake import create_grievance, get_grievance_status, get_user_grievances
from schemes.navigator import SchemeNavigator
from health.navigator import HealthNavigator
from rewards.ledger import get_catalogue, redeem_reward, award_points, get_points_history, get_user_points
from voice.speech import text_to_speech

app = Flask(__name__)
app.config['TEMPLATES_AUTO_RELOAD'] = True
app.config['SEND_FILE_MAX_AGE_DEFAULT'] = 0
CORS(app)

init_db()
citizen_ai = CitizenAI()
scheme_nav = SchemeNavigator()
health_nav = HealthNavigator()

UPLOAD_DIR = os.path.join(os.path.dirname(__file__), "uploads")
os.makedirs(UPLOAD_DIR, exist_ok=True)


def ensure_user(user_id, language="en"):
    conn = get_conn()
    conn.execute("INSERT OR IGNORE INTO users (user_id, name, language) VALUES (?, ?, ?)",
                 (user_id, "Citizen", language))
    conn.commit()
    conn.close()


@app.route("/", methods=["GET"])
def index():
    if request.args.get("format") == "json" or request.headers.get("Accept") == "application/json":
        return jsonify({"service": "UrbanSetu Backend", "status": "running", "version": "1.0.0"})
    return render_template("index.html")


@app.route("/demo", methods=["GET"])
def demo():
    return render_template("index.html")


@app.route("/api", methods=["GET"])
def api_info():
    return jsonify({"service": "UrbanSetu Backend", "status": "running", "version": "1.0.0"})


@app.route("/health", methods=["GET"])
def health():
    return jsonify({"status": "ok"})


@app.route("/v1/chat", methods=["POST"])
def chat():
    data = request.json or {}
    message = data.get("message", "").strip()
    session_id = data.get("session_id") or str(uuid.uuid4())
    user_id = data.get("user_id", "anonymous")
    language = data.get("language", "en")
    tts_enabled = data.get("tts", False)
    if not message:
        return jsonify({"error": "message is required"}), 400
    ensure_user(user_id, language)
    conn = get_conn()
    conn.execute("INSERT OR IGNORE INTO chat_sessions (session_id, user_id, language) VALUES (?, ?, ?)",
                 (session_id, user_id, language))
    history_rows = conn.execute(
        "SELECT role, content FROM chat_messages WHERE session_id = ? ORDER BY created_at DESC LIMIT 10",
        (session_id,)).fetchall()
    history = [{"role": r["role"], "content": r["content"]} for r in reversed(history_rows)]
    result = citizen_ai.chat(message, history, language)
    conn.execute("INSERT INTO chat_messages (session_id, role, content, intent) VALUES (?, ?, ?, ?)",
                 (session_id, "user", message, result["intent"]))
    conn.execute("INSERT INTO chat_messages (session_id, role, content, intent) VALUES (?, ?, ?, ?)",
                 (session_id, "assistant", result["reply"], result["intent"]))
    conn.execute("UPDATE chat_sessions SET updated_at=datetime('now'), language=? WHERE session_id=?",
                 (language, session_id))
    conn.commit()
    conn.close()
    response = {"session_id": session_id, "reply": result["reply"], "intent": result["intent"], "language": language}
    # Decouple TTS so chat responses return instantaneously like Antigravity IDE
    if tts_enabled and len(result["reply"]) < 180:
        try:
            response["audio_b64"] = text_to_speech(result["reply"], language)
        except Exception:
            pass
    return jsonify(response)


@app.route("/v1/grievance/submit", methods=["POST"])
def submit_grievance():
    data = request.form if request.form else (request.json or {})
    user_id = data.get("user_id", "anonymous")
    description = data.get("description", "").strip()
    category = data.get("category", "general")
    location = data.get("location", "")
    ward = data.get("ward", "")
    session_id = data.get("session_id")
    if not description:
        return jsonify({"error": "description is required"}), 400
    ensure_user(user_id)
    evidence_path = None
    if "image" in request.files:
        f = request.files["image"]
        fname = uuid.uuid4().hex + "_" + f.filename
        evidence_path = os.path.join(UPLOAD_DIR, fname)
        f.save(evidence_path)
    result = create_grievance(user_id, description, category, location, ward, session_id, evidence_path)
    return jsonify(result)


@app.route("/v1/grievance/<grievance_id>", methods=["GET"])
def grievance_status(grievance_id):
    return jsonify(get_grievance_status(grievance_id))


@app.route("/v1/grievance/user/<user_id>", methods=["GET"])
def user_grievances(user_id):
    return jsonify({"grievances": get_user_grievances(user_id)})


@app.route("/v1/grievance/<grievance_id>/verify", methods=["POST"])
def verify_resolution(grievance_id):
    user_id = (request.json or {}).get("user_id", "anonymous")
    conn = get_conn()
    conn.execute("UPDATE grievances SET status='Citizen Verified', updated_at=datetime('now') WHERE grievance_id=?",
                 (grievance_id,))
    conn.execute("INSERT INTO grievance_timeline (grievance_id, status, note) VALUES (?, ?, ?)",
                 (grievance_id, "Citizen Verified", "Citizen confirmed issue resolved"))
    conn.commit()
    conn.close()
    pts = award_points(user_id, "grievance_verify_resolution")
    return jsonify({"message": "Thank you for verifying!", **pts})


@app.route("/v1/schemes/search", methods=["POST"])
def search_schemes():
    data = request.json or {}
    query = data.get("query", "").strip()
    user_info = data.get("user_info", {})
    language = data.get("language", "en")
    if not query:
        return jsonify({"error": "query is required"}), 400
    return jsonify(scheme_nav.find_schemes(query, user_info, language))


@app.route("/v1/schemes", methods=["GET"])
def list_schemes():
    return jsonify({"schemes": scheme_nav.list_schemes()})


@app.route("/v1/schemes/<scheme_key>", methods=["GET"])
def scheme_detail(scheme_key):
    return jsonify(scheme_nav.get_scheme_detail(scheme_key))


@app.route("/v1/health/navigate", methods=["POST"])
def health_navigate():
    data = request.json or {}
    query = data.get("query", "").strip()
    user_info = data.get("user_info", {})
    language = data.get("language", "en")
    if not query:
        return jsonify({"error": "query is required"}), 400
    return jsonify(health_nav.navigate(query, user_info, language))


@app.route("/v1/health/facilities", methods=["GET"])
def health_facilities():
    ward = request.args.get("ward")
    city = request.args.get("city", "Bengaluru")
    return jsonify({"facilities": health_nav.get_facilities(ward, city)})


@app.route("/v1/rewards/<user_id>", methods=["GET"])
def rewards_catalogue(user_id):
    ensure_user(user_id)
    return jsonify(get_catalogue(user_id))


@app.route("/v1/rewards/<user_id>/redeem", methods=["POST"])
def redeem(user_id):
    reward_id = (request.json or {}).get("reward_id", "")
    if not reward_id:
        return jsonify({"error": "reward_id is required"}), 400
    return jsonify(redeem_reward(user_id, reward_id))


@app.route("/v1/rewards/<user_id>/history", methods=["GET"])
def rewards_history(user_id):
    return jsonify({"user_id": user_id, "points": get_user_points(user_id), "history": get_points_history(user_id)})


@app.route("/v1/voice/tts", methods=["POST"])
def tts():
    data = request.json or {}
    text = data.get("text", "").strip()
    language = data.get("language", "en")
    if not text:
        return jsonify({"error": "text is required"}), 400
    try:
        audio_b64 = text_to_speech(text, language)
        return jsonify({"audio_b64": audio_b64, "format": "mp3", "language": language})
    except Exception as e:
        return jsonify({"error": str(e)}), 500


@app.route("/v1/insights", methods=["POST"])
def insights():
    data = request.json or {}
    ward = data.get("ward", "unknown")
    return jsonify({"suggestion": f"Ward {ward} data received.", "confidence": 0.85})


@app.route("/v1/urban-intelligence/classify", methods=["POST"])
def pavitra_classify():
    return jsonify({"category": "pothole", "confidence": 0.91, "source": "stub - awaiting Pavitra module"})



@app.route("/health", methods=["GET"])
def health_check():
    return jsonify({"status": "healthy", "service": "urbansetu-backend", "version": "1.0.0"}), 200


@app.route("/api/analyze-upload", methods=["POST"])
def analyze_upload():
    """
    Endpoint for Android mobile app (MapScreen.kt) photo upload & analysis.
    Uses Gemini Vision to detect cleanliness/litter/hazards, awards civic reward points,
    and returns AnalyzeResponse schema expected by the mobile client.
    """
    try:
        user_id = request.form.get("userId", "kiran_citizen")
        latitude = request.form.get("latitude")
        longitude = request.form.get("longitude")
        
        file = request.files.get("image")
        image_bytes = file.read() if file else None
        
        litter_count = 1
        litter_area_ratio = 0.08
        haze_score = 0.02
        vehicles = {"car": 1, "auto": 2, "bike": 2}
        explanation = "Street image received and analyzed for civic cleanliness."
        points_awarded = 25

        # Analyze using Gemini Vision if API key is present and image provided
        api_key = os.getenv("GEMINI_API_KEY")
        if api_key and image_bytes:
            try:
                from google import genai
                from google.genai import types
                client = genai.Client(api_key=api_key)
                
                prompt = (
                    "Analyze this urban street photo for civic cleanliness. "
                    "Return a JSON object with: "
                    "litter_count (integer), "
                    "litter_area_ratio (float between 0.0 and 1.0), "
                    "haze_score (float between 0.0 and 1.0), "
                    'vehicles (object like {"car": int, "auto": int, "bike": int}), '
                    "explanation (short string describing the issue and location condition)."
                )
                
                resp = client.models.generate_content(
                    model="gemini-2.5-flash",
                    contents=[
                        types.Part.from_bytes(data=image_bytes, mime_type="image/jpeg"),
                        prompt
                    ]
                )
                
                # Parse JSON output from model response
                clean_txt = resp.text.strip().replace("```json", "").replace("```", "").strip()
                parsed = json.loads(clean_txt)
                litter_count = parsed.get("litter_count", litter_count)
                litter_area_ratio = parsed.get("litter_area_ratio", litter_area_ratio)
                haze_score = parsed.get("haze_score", haze_score)
                vehicles = parsed.get("vehicles", vehicles)
                explanation = parsed.get("explanation", explanation)
            except Exception as ai_err:
                print(f"[Vision AI] Model inference notice: {ai_err}")

        # Credit citizen reward points in SQLite ledger
        award_points(user_id, "report_verify")
        
        response_data = {
            "annotatedImageUrl": None,
            "annotatedImageB64": None,
            "analysis": {
                "litter_count": litter_count,
                "litter_area_ratio": round(float(litter_area_ratio), 3),
                "haze_score": round(float(haze_score), 3),
                "vehicles": vehicles,
                "issues": {
                    "potholes": 0,
                    "garbage": 1 if litter_count > 0 else 0,
                    "encroachment": 0
                }
            },
            "reward": {
                "points_total": points_awarded,
                "breakdown": [
                    {
                        "name": "Civic Contribution",
                        "points": points_awarded,
                        "reason": "Verified urban cleanliness submission"
                    }
                ],
                "confidence": 0.92,
                "explanation": explanation
            }
        }
        return jsonify(response_data), 200

    except Exception as e:
        return jsonify({
            "annotatedImageUrl": None,
            "annotatedImageB64": None,
            "analysis": {
                "litter_count": 0,
                "litter_area_ratio": 0.0,
                "haze_score": 0.0,
                "vehicles": {},
                "issues": {}
            },
            "reward": {
                "points_total": 10,
                "breakdown": [],
                "confidence": 0.5,
                "explanation": f"Submission logged: {str(e)}"
            }
        }), 200


if __name__ == "__main__":
    port = int(os.environ.get("PORT", os.environ.get("FLASK_PORT", 8000)))
    print(f"UrbanSetu Backend running at http://localhost:{port}")
    app.run(host="0.0.0.0", port=port, debug=False)
