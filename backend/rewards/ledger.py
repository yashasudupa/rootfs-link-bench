"""
UrbanSetu Rewards & Civic Ledger
Author: Kiran | Track: Citizen AI + Civic Participation + Rewards
"""
import uuid
from datetime import datetime
from database.db import get_conn

CATALOGUE = [
    {
        'reward_id': 'RWD001',
        'id': 'RWD001',
        'name': 'BigBasket Rs 50 Grocery Voucher',
        'category': 'grocery',
        'emoji': '??',
        'points_required': 30,
        'cost': 30,
        'is_demo': True
    },
    {
        'reward_id': 'RWD002',
        'id': 'RWD002',
        'name': 'MedPlus 10% Pharmacy Discount',
        'category': 'healthcare',
        'emoji': '??',
        'points_required': 40,
        'cost': 40,
        'is_demo': True
    },
    {
        'reward_id': 'RWD003',
        'id': 'RWD003',
        'name': 'Namma Metro 2 Free Commute Rides',
        'category': 'mobility',
        'emoji': '??',
        'points_required': 50,
        'cost': 50,
        'is_demo': True
    },
    {
        'reward_id': 'RWD004',
        'id': 'RWD004',
        'name': 'BESCOM Electricity Bill Rs 30 Off',
        'category': 'utility',
        'emoji': '?',
        'points_required': 25,
        'cost': 25,
        'is_demo': True
    },
    {
        'reward_id': 'RWD005',
        'id': 'RWD005',
        'name': 'Cafe Coffee Day Citizen Beverage Pass',
        'category': 'food',
        'emoji': '?',
        'points_required': 35,
        'cost': 35,
        'is_demo': True
    }
]

ACTION_POINTS = {
    'grievance_submit': 10,
    'grievance_verify_resolution': 20,
    'survey_participate': 5,
    'report_verify': 15
}

def get_user_points(user_id):
    conn = get_conn()
    row = conn.execute('SELECT points FROM users WHERE user_id=?', (user_id,)).fetchone()
    conn.close()
    return row['points'] if row else 0

def get_points_history(user_id):
    conn = get_conn()
    rows = conn.execute(
        'SELECT delta, reason, created_at FROM rewards_ledger WHERE user_id=? ORDER BY created_at DESC LIMIT 25',
        (user_id,)
    ).fetchall()
    conn.close()
    return [dict(r) for r in rows]

def award_points(user_id, action):
    pts = ACTION_POINTS.get(action, 10)
    now = datetime.now().isoformat()
    conn = get_conn()
    conn.execute('INSERT OR IGNORE INTO users (user_id, name) VALUES (?, ?)', (user_id, 'Citizen'))
    conn.execute('UPDATE users SET points = points + ? WHERE user_id = ?', (pts, user_id))
    conn.execute(
        'INSERT INTO rewards_ledger (user_id, delta, reason, created_at) VALUES (?, ?, ?, ?)',
        (user_id, pts, action.replace('_', ' ').title(), now)
    )
    total = conn.execute('SELECT points FROM users WHERE user_id=?', (user_id,)).fetchone()['points']
    conn.commit()
    conn.close()
    return {'points_awarded': pts, 'total_points': total}

def get_catalogue(user_id=None):
    up = get_user_points(user_id) if user_id else 0
    return {
        'user_points': up,
        'catalogue': [
            {
                **r,
                'can_redeem': up >= r['points_required'],
                'points_needed': max(0, r['points_required'] - up)
            }
            for r in CATALOGUE
        ],
        'demo_notice': 'DEMONSTRATION DATA: Mock partner rewards for civic contributions.'
    }

def redeem_reward(user_id, reward_id):
    r = next((x for x in CATALOGUE if x['reward_id'] == reward_id or x.get('id') == reward_id), None)
    if not r:
        return {'error': 'Reward not found'}

    up = get_user_points(user_id)
    req_pts = r['points_required']
    if up < req_pts:
        return {'error': f"Need {req_pts} points, but you have {up} points"}

    now = datetime.now().isoformat()
    rid = 'RDM-' + uuid.uuid4().hex[:6].upper()
    coupon = 'SETU-' + uuid.uuid4().hex[:8].upper()

    conn = get_conn()
    conn.execute('UPDATE users SET points = points - ? WHERE user_id = ?', (req_pts, user_id))
    conn.execute(
        'INSERT INTO rewards_ledger (user_id, delta, reason, created_at) VALUES (?, ?, ?, ?)',
        (user_id, -req_pts, f"Redeemed: {r['name']}", now)
    )
    conn.execute(
        'INSERT INTO redemptions (user_id, reward_id, reward_name, points_spent, status, created_at) VALUES (?, ?, ?, ?, ?, ?)',
        (user_id, r['reward_id'], r['name'], req_pts, 'confirmed', now)
    )
    remaining = conn.execute('SELECT points FROM users WHERE user_id=?', (user_id,)).fetchone()['points']
    conn.commit()
    conn.close()

    return {
        'status': 'success',
        'redemption_id': rid,
        'coupon_code': coupon,
        'reward': r['name'],
        'points_spent': req_pts,
        'remaining_points': remaining,
        'demo_notice': 'DEMO only: No real transaction executed.'
    }
