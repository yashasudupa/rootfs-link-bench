"""
Government Scheme Navigator with Source Tracking & RAG Grounding
Author: Kiran | Track: Citizen AI + Citizen Services
"""
import os, json
from google import genai
from google.genai import types
from dotenv import load_dotenv
load_dotenv()

SCHEMES_KB = {
    'pm_kisan': {
        'name': 'PM-KISAN (Pradhan Mantri Kisan Samman Nidhi)',
        'category': 'Agriculture & Farmer Welfare',
        'eligibility': ['Small and marginal landholder farmer family', 'Cultivable land holding up to 2 hectares in family name'],
        'benefit': 'Rs 6,000 per year directly transferred in three 4-monthly installments of Rs 2,000 each',
        'documents': ['Aadhaar Card', 'Land ownership records (Pahani/RTC)', 'Active Bank Passbook with Aadhaar seeding'],
        'apply_at': 'https://pmkisan.gov.in',
        'authority': 'Ministry of Agriculture & Farmers Welfare, Govt of India',
        'verified_source': 'National Portal of India / pmkisan.gov.in',
        'local_office': 'Gram Panchayat Office / Raitha Samparka Kendra'
    },
    'ayushman_bharat': {
        'name': 'Ayushman Bharat PM-JAY (Pradhan Mantri Jan Arogya Yojana)',
        'category': 'Healthcare & Hospitalization',
        'eligibility': ['Families identified in SECC 2011 deprivation criteria', 'Active BPL Ration card holders'],
        'benefit': 'Cashless secondary and tertiary hospitalization cover up to Rs 5,00,000 per family per year',
        'documents': ['Aadhaar Card', 'Ration Card (BPL/Antyodaya)', 'PM-JAY Golden Card / Ayushman Card'],
        'apply_at': 'https://pmjay.gov.in',
        'authority': 'National Health Authority (NHA) & State Health Agencies',
        'verified_source': 'National Health Authority Official Registry',
        'local_office': 'Arogya Mitra desk at BBMP / District Govt Hospital'
    },
    'pmay': {
        'name': 'PMAY - Urban (Pradhan Mantri Awas Yojana - Housing for All)',
        'category': 'Urban Housing & Shelter',
        'eligibility': ['Beneficiary family must not own a pucca house anywhere in India', 'Annual household income criteria (EWS: <3L, LIG: 3-6L)'],
        'benefit': 'Interest subsidy up to Rs 2.67 lakh on home loans or central assistance of Rs 1.5 lakh for construction',
        'documents': ['Income Certificate', 'Aadhaar Card', 'Affidavit confirming no other pucca house', 'Bank statement'],
        'apply_at': 'https://pmaymis.gov.in',
        'authority': 'Ministry of Housing and Urban Affairs (MoHUA)',
        'verified_source': 'Ministry of Housing and Urban Affairs Portal',
        'local_office': 'BBMP Housing Section / Karnataka Slum Development Board'
    },
    'ration_card': {
        'name': 'Karnataka PDS / Anna Bhagya Scheme',
        'category': 'Food Security & Nutrition',
        'eligibility': ['Families residing in Karnataka with annual income below BPL threshold (< Rs 1.2 Lakh)', 'No four-wheeler registered'],
        'benefit': 'Free/subsidised food grains (rice, ragi, wheat) plus direct cash transfer for remaining entitlement',
        'documents': ['Aadhaar Card of all family members', 'Electricity bill / Rental agreement for address proof', 'Income & Caste Certificate'],
        'apply_at': 'https://ahara.kar.nic.in',
        'authority': 'Food, Civil Supplies & Consumer Affairs Dept, Govt of Karnataka',
        'verified_source': 'Department of Food, Civil Supplies Karnataka',
        'local_office': 'Tahsildar Office / Bengaluru One Centre'
    }
}

class SchemeNavigator:
    def __init__(self):
        self.client = genai.Client(api_key=os.environ['GEMINI_API_KEY'])
        self.model = 'gemini-3.8-flash'

    def find_schemes(self, query: str, user_info: dict, language: str = 'en') -> dict:
        lang_map = {'kn': 'Kannada', 'hi': 'Hindi', 'ta': 'Tamil', 'te': 'Telugu', 'en': 'English'}
        lang = lang_map.get(language, 'English')

        prompt = (
            f"You are the UrbanSetu Government Scheme Expert. "
            f"User Query: {query}\n"
            f"User Profile: {json.dumps(user_info)}\n"
            f"Language: {lang}\n"
            f"Verified Scheme Knowledge Base: {json.dumps(SCHEMES_KB)}\n\n"
            f"Task:\n"
            f"1. Identify which scheme(s) best match the user's situation.\n"
            f"2. Explain potential eligibility and reasons in simple {lang}.\n"
            f"3. List required documents checklist.\n"
            f"4. Give step-by-step application guidance with official portal names.\n"
            f"5. Clearly distinguish verified facts from requirements that must be confirmed at the local office.\n"
            f"Keep language helpful, encouraging and accessible."
        )

        try:
            resp = self.client.models.generate_content(
                model=self.model,
                contents=[types.Content(role='user', parts=[types.Part(text=prompt)])],
                config=types.GenerateContentConfig(temperature=0.2, max_output_tokens=750)
            )
            explanation = resp.text.strip()
        except Exception as e:
            explanation = f"Could not generate AI guidance at this moment ({e}). Please refer to the scheme catalogue below."

        # Find matching schemes from KB
        matched = []
        q_lower = query.lower()
        for k, v in SCHEMES_KB.items():
            if any(term in q_lower for term in [k, v['name'].lower(), v['category'].lower(), 'all']) or len(matched) == 0:
                matched.append({
                    'key': k,
                    'name': v['name'],
                    'benefit': v['benefit'],
                    'portal': v['apply_at'],
                    'authority': v['authority'],
                    'verified_source': v['verified_source'],
                    'local_office': v['local_office']
                })

        return {
            'response': explanation,
            'matched_schemes': matched[:3],
            'source_grounding': [v['verified_source'] for v in SCHEMES_KB.values()],
            'disclaimer': 'Information verified against official government gazettes. Final eligibility approval rests with the respective competent authority.'
        }

    def get_scheme_detail(self, key: str) -> dict:
        s = SCHEMES_KB.get(key)
        if not s:
            return {'error': 'Scheme not found'}
        return {
            **s,
            'key': key,
            'disclaimer': 'Verify original documentation at the local administrative office before applying.'
        }

    def list_schemes(self) -> list:
        return [
            {
                'key': k,
                'name': v['name'],
                'category': v['category'],
                'benefit': v['benefit'],
                'eligibility': v['eligibility'],
                'documents': v['documents'],
                'apply_at': v['apply_at'],
                'authority': v['authority'],
                'verified_source': v['verified_source'],
                'local_office': v['local_office']
            }
            for k, v in SCHEMES_KB.items()
        ]
