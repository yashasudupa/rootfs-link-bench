import os
from google import genai
from google.genai import types
from dotenv import load_dotenv
load_dotenv()

FACILITIES = [
    {'name':'Victoria Hospital','type':'Govt Hospital','ward':'Shivajinagar','city':'Bengaluru','services':['OPD','Emergency'],'contact':'080-22975001'},
    {'name':'Bowring Hospital','type':'Govt Hospital','ward':'Shivajinagar','city':'Bengaluru','services':['OPD','Casualty'],'contact':'080-25590022'},
    {'name':'Yelahanka PHC','type':'PHC','ward':'Yelahanka','city':'Bengaluru','services':['OPD','Vaccination'],'contact':'080-28560234'},
    {'name':'BBMP PHC Jayanagar','type':'PHC','ward':'Jayanagar','city':'Bengaluru','services':['OPD','Vaccination'],'contact':'080-26636789'},
]

class HealthNavigator:
    def __init__(self):
        self.client = genai.Client(api_key=os.environ['GEMINI_API_KEY'])
        self.model = 'gemini-3.8-flash'

    def navigate(self, query, user_info, language='en'):
        lang = {'kn':'Kannada','hi':'Hindi','en':'English'}.get(language,'English')
        ward = user_info.get('ward','')
        nearby = [f for f in FACILITIES if ward.lower() in f['ward'].lower() or not ward][:3]
        prompt = (f'Health service navigator (NO medical advice or diagnosis). '
                  f'Query: {query}. User: {user_info}. Language: {lang}. Nearby: {nearby}. '
                  f'Guide to right facility and health schemes in simple {lang}. '
                  f'End with: Please visit a doctor for medical advice. Emergency: 108')
        resp = self.client.models.generate_content(model=self.model,
            contents=[types.Content(role='user',parts=[types.Part(text=prompt)])],
            config=types.GenerateContentConfig(temperature=0.3,max_output_tokens=600))
        return {'response': resp.text.strip(), 'nearby_facilities': nearby[:2],
                'disclaimer': 'Health SERVICE navigation only. See a doctor for medical advice.',
                'emergency': '108 (Ambulance) | 104 (Health Helpline)'}

    def get_facilities(self, ward=None, city='Bengaluru'):
        if ward: return [f for f in FACILITIES if ward.lower() in f['ward'].lower()]
        return [f for f in FACILITIES if city.lower() in f['city'].lower()]
