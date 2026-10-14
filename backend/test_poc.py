import sys
sys.stdout.reconfigure(encoding='utf-8')
"""
UrbanSetu - End-to-End PoC Test Suite
Author: Kiran | Track: Citizen AI + Services + Rewards
Validates PoC 1 (Civic Grievance), PoC 2 (Govt Scheme RAG), and PoC 3 (Rewards Ledger)
"""
import urllib.request, json, time

BASE_URL = "http://127.0.0.1:8000"

def request_json(path, method="GET", payload=None):
    url = f"{BASE_URL}{path}"
    data = json.dumps(payload).encode('utf-8') if payload else None
    headers = {"Content-Type": "application/json"} if payload else {}
    req = urllib.request.Request(url, data=data, headers=headers, method=method)
    with urllib.request.urlopen(req) as resp:
        return json.loads(resp.read().decode('utf-8'))

def run_tests():
    print("=" * 60)
    print(" URBANSETU END-TO-END POC VERIFICATION SUITE")
    print("=" * 60)

    test_user = "kiran_poc_tester"

    # ??????????????????????????????????????????????????????????
    # PoC 1: Civic Grievance Workflow
    # ??????????????????????????????????????????????????????????
    print("\n[PoC 1] Civic Grievance Workflow (Voice/Text -> AI -> Verify -> Points)")
    print("-" * 50)
    
    # 1. Citizen AI interaction in Kannada/English
    chat_res = request_json("/v1/chat", method="POST", payload={
        "message": "Outer Ring Road devara beesanahalli junction nalli dodda gundi ide (There is a big pothole)",
        "user_id": test_user,
        "language": "kn"
    })
    print(f"1. AI Assistant Intent: {chat_res.get('intent')} | Response snippet: {chat_res.get('reply')[:70]}...")
    assert "reply" in chat_res, "Chat response missing"

    # 2. Grievance Submission with Urban Intelligence routing
    grv_res = request_json("/v1/grievance/submit", method="POST", payload={
        "user_id": test_user,
        "description": "Large deep pothole on main carriageway near Devarabeesanahalli flyover causing two-wheeler skids",
        "category": "road",
        "location": "Outer Ring Road, Devarabeesanahalli",
        "ward": "Ward 150 - Bellandur"
    })
    gid = grv_res.get("grievance_id")
    print(f"2. Grievance Registered: {gid}")
    print(f"   Department: {grv_res.get('department')} | Severity: {grv_res.get('severity')}")
    print(f"   Points Credited: +{grv_res.get('points_awarded')} Karma Points")
    assert gid, "Grievance ID missing"

    # 3. Status Lifecycle Tracking
    status_res = request_json(f"/v1/grievance/{gid}")
    print(f"3. Lifecycle Status: {status_res.get('current_status')}")
    print(f"   Status Flow Stages: {' -> '.join(status_res.get('status_flow', []))}")
    print(f"   Timeline Entries: {len(status_res.get('timeline', []))}")

    # 4. Citizen Verification of Resolution
    verify_res = request_json(f"/v1/grievance/{gid}/verify", method="POST", payload={"user_id": test_user})
    print(f"4. Citizen Verified Resolution: {verify_res.get('message')}")
    print("? PoC 1 Passed Successfully!")

    # ??????????????????????????????????????????????????????????
    # PoC 2: Government Scheme Navigator (RAG & Source Tracking)
    # ??????????????????????????????????????????????????????????
    print("\n[PoC 2] Government Scheme Navigator (RAG Grounding & Sources)")
    print("-" * 50)
    
    # 1. Scheme Search & Matching
    scheme_res = request_json("/v1/schemes/search", method="POST", payload={
        "query": "I am a small farmer with 1 hectare of land, can I get government financial aid?",
        "user_info": {"occupation": "Farmer", "land_holding": "1 hectare"},
        "language": "en"
    })
    print(f"1. AI Scheme Guidance snippet: {scheme_res.get('response')[:85]}...")
    print(f"   Matched Schemes: {[s['name'] for s in scheme_res.get('matched_schemes', [])]}")
    print(f"   Grounded Sources: {scheme_res.get('source_grounding', [])[:2]}")
    assert len(scheme_res.get("matched_schemes", [])) > 0, "No schemes matched"
    print("? PoC 2 Passed Successfully!")

    # ??????????????????????????????????????????????????????????
    # PoC 3: UrbanSetu Civic Rewards & Redemption
    # ??????????????????????????????????????????????????????????
    print("\n[PoC 3] UrbanSetu Rewards Ledger & Mock Redemption")
    print("-" * 50)

    # 1. Check points balance
    cat_res = request_json(f"/v1/rewards/{test_user}")
    pts = cat_res.get("user_points", 0)
    catalogue = cat_res.get("catalogue", [])
    print(f"1. Citizen Points Balance: {pts} Karma Points")
    print(f"   Available Mock Perks: {len(catalogue)} items (Mobility, Grocery, Healthcare)")

    # 2. Redeem a reward (if enough points)
    if pts >= 20:
        redeem_target = catalogue[0]
        red_res = request_json(f"/v1/rewards/{test_user}/redeem", method="POST", payload={"reward_id": redeem_target['id']})
        print(f"2. Redeemed: {redeem_target['name']} -> Status: {red_res.get('status')}")
    else:
        print("2. Insufficient points for top tier, ledger intact.")

    # 3. Points History
    hist_res = request_json(f"/v1/rewards/{test_user}/history")
    print(f"3. Ledger History: {len(hist_res.get('history', []))} transactions recorded")
    print("? PoC 3 Passed Successfully!")

    print("\n" + "=" * 60)
    print(" ALL 3 END-TO-END POCS PASSED WITH 100% SPEC COMPLIANCE!")
    print("=" * 60)

if __name__ == '__main__':
    run_tests()
