"""
Grievance Intake, Urban Intelligence Routing & Lifecycle Tracking
Author: Kiran | Track: Citizen AI + Citizen Services + Civic Participation
"""
import uuid, json, os
from datetime import datetime
from database.db import get_conn
from civic.verification import validate_civic_action
from urban_intelligence.client import UrbanIntelligenceClient

STATUS_FLOW = ['Draft', 'Submitted', 'Assigned', 'In Progress', 'Resolved', 'Citizen Verified']
ui_client = UrbanIntelligenceClient()

def create_grievance(user_id, description, category, location, ward, session_id=None, evidence_path=None):
    # Step 1: Run through Civic Participation Verification Engine (anti-spam, duplicate check)
    verification = validate_civic_action(
        user_id=user_id,
        action_type='grievance_submission',
        description=description,
        category=category,
        location=location,
        evidence_path=evidence_path
    )

    if verification['status'] == 'REJECTED':
        return {
            'error': verification['reason'],
            'verification_status': 'REJECTED',
            'points_awarded': 0
        }

    # Step 2: Consume Pavitra's Urban Intelligence layer for classification & department routing
    ui_result = ui_client.classify_observation(
        description=description,
        category=category,
        image_path=evidence_path,
        location=location
    )

    final_cat = ui_result.get('category', category)
    final_dept = ui_result.get('department', 'BBMP General')
    final_severity = ui_result.get('severity', 'medium')
    points = verification.get('points', 10)

    gid = 'GRV-' + uuid.uuid4().hex[:8].upper()
    now = datetime.now().isoformat()
    conn = get_conn()

    conn.execute(
        'INSERT INTO grievances VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)',
        (gid, user_id, session_id, final_cat, description, location, ward,
         final_severity, final_dept, 'Submitted', evidence_path, now, now)
    )

    # Initial timeline entry
    note = f"Grievance routed to {final_dept} via Urban Intelligence AI ({ui_result.get('source', 'Contract v1')})"
    if verification.get('is_corroboration'):
        note += f". Corroborates prior report {verification.get('linked_grievance_id')}."

    conn.execute(
        'INSERT INTO grievance_timeline (grievance_id, status, note, updated_at) VALUES (?,?,?,?)',
        (gid, 'Submitted', note, now)
    )

    # Credit verified points to ledger
    conn.execute(
        'INSERT INTO rewards_ledger (user_id, delta, reason, created_at) VALUES (?,?,?,?)',
        (user_id, points, f"Verified civic grievance submission ({gid})", now)
    )
    conn.execute('UPDATE users SET points = points + ? WHERE user_id = ?', (points, user_id))

    conn.commit()
    conn.close()

    return {
        'grievance_id': gid,
        'status': 'Submitted',
        'category': final_cat,
        'severity': final_severity,
        'department': final_dept,
        'urban_intelligence': ui_result,
        'verification': verification,
        'points_awarded': points,
        'message': f"Grievance {gid} submitted! Routed to {final_dept}. You earned +{points} Karma Points!"
    }

def get_grievance_status(grievance_id):
    conn = get_conn()
    row = conn.execute('SELECT * FROM grievances WHERE grievance_id=?', (grievance_id,)).fetchone()
    if not row:
        conn.close()
        return {'error': 'Grievance not found'}

    tl = conn.execute(
        'SELECT status, note, updated_at FROM grievance_timeline WHERE grievance_id=? ORDER BY updated_at ASC',
        (grievance_id,)
    ).fetchall()
    conn.close()

    return {
        'grievance_id': grievance_id,
        'category': row['category'],
        'description': row['description'],
        'location': row['location'],
        'department': row['department'],
        'severity': row['severity'],
        'current_status': row['status'],
        'status_flow': STATUS_FLOW,
        'timeline': [{'status': t['status'], 'note': t['note'], 'at': t['updated_at']} for t in tl],
        'created_at': row['created_at']
    }

def get_user_grievances(user_id):
    conn = get_conn()
    rows = conn.execute(
        'SELECT grievance_id, category, description, location, status, severity, department, created_at FROM grievances WHERE user_id=? ORDER BY created_at DESC',
        (user_id,)
    ).fetchall()
    conn.close()
    return [dict(r) for r in rows]
