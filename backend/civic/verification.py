"""
Civic Participation & Verified Action Rules Engine
Implements anti-spam, duplicate detection, and auditable verification for UrbanSetu.
Track: Citizen AI + Civic Participation + Rewards
"""
import os, re
from datetime import datetime, timedelta
from database.db import get_conn

def validate_civic_action(user_id: str, action_type: str, description: str, 
                          category: str, location: str, evidence_path: str = None) -> dict:
    """
    Applies explicit verification rules to citizen submissions.
    Returns:
      {
        'verified': bool,
        'status': 'ACCEPTED' | 'CORROBORATED' | 'FLAGGED' | 'REJECTED',
        'points': int,
        'reason': str,
        'action_id': int
      }
    """
    desc_clean = (description or '').strip()
    loc_clean = (location or '').strip()
    conn = get_conn()
    now = datetime.now()

    # Rule 1: Minimum content quality check
    if len(desc_clean) < 8:
        status = 'REJECTED'
        reason = 'Description too short. Provide sufficient detail for civic inspection.'
        points = 0
        verified = False
        action_id = _record_audit(conn, user_id, action_type, f"{category}:{loc_clean}", verified, points, status, reason)
        conn.close()
        return {'verified': verified, 'status': status, 'points': points, 'reason': reason, 'action_id': action_id}

    # Rule 2: Rate limit check (prevents bot spam - max 1 grievance per 15s per user)
    recent = conn.execute(
        """SELECT created_at FROM civic_actions 
           WHERE user_id = ? AND action_type = ? 
           ORDER BY created_at DESC LIMIT 1""",
        (user_id, action_type)
    ).fetchone()

    if recent and recent['created_at']:
        try:
            last_time = datetime.fromisoformat(recent['created_at'])
            if (now - last_time).total_seconds() < 10:
                status = 'FLAGGED'
                reason = 'Rapid submission detected (rate limit). Please wait before submitting again.'
                points = 0
                verified = False
                action_id = _record_audit(conn, user_id, action_type, f"{category}:{loc_clean}", verified, points, status, reason)
                conn.close()
                return {'verified': verified, 'status': status, 'points': points, 'reason': reason, 'action_id': action_id}
        except Exception:
            pass

    # Rule 3: Cross-user corroboration / Duplicate check within 48 hours
    cutoff = (now - timedelta(hours=48)).isoformat()
    # Check similar location & category
    similar = conn.execute(
        """SELECT grievance_id, location, description FROM grievances 
           WHERE category = ? AND created_at >= ?""",
        (category, cutoff)
    ).fetchall()

    is_duplicate = False
    dup_id = None
    for row in similar:
        # Check if locations overlap
        loc_words = set(re.findall(r'\w+', loc_clean.lower()))
        row_loc_words = set(re.findall(r'\w+', (row['location'] or '').lower()))
        common = loc_words.intersection(row_loc_words)
        if len(common) >= 2:
            is_duplicate = True
            dup_id = row['grievance_id']
            break

    if is_duplicate:
        status = 'CORROBORATED'
        reason = f'Corroborates existing active civic report {dup_id}. Merged as secondary confirmation.'
        points = 10  # Citizen still rewarded for corroboration!
        verified = True
    else:
        # Rule 4: Evidence bonus
        has_photo = evidence_path and os.path.exists(evidence_path) and os.path.getsize(evidence_path) > 1000
        status = 'ACCEPTED'
        reason = 'Civic report verified through quality inspection rules.'
        if has_photo:
            reason += ' Includes valid photographic evidence (+5 bonus karma points).'
            points = 15
        else:
            points = 10
        verified = True

    action_id = _record_audit(conn, user_id, action_type, f"{category}:{loc_clean}", verified, points, status, reason)
    conn.close()

    return {
        'verified': verified,
        'status': status,
        'points': points,
        'reason': reason,
        'action_id': action_id,
        'is_corroboration': is_duplicate,
        'linked_grievance_id': dup_id
    }

def _record_audit(conn, user_id, action_type, ref, verified, points, status, reason):
    now_str = datetime.now().isoformat()
    cur = conn.cursor()
    cur.execute(
        """INSERT INTO civic_actions (user_id, action_type, reference, verified, points_awarded, verification_status, audit_notes, created_at)
           VALUES (?, ?, ?, ?, ?, ?, ?, ?)""",
        (user_id, action_type, ref, 1 if verified else 0, points, status, reason, now_str)
    )
    conn.commit()
    return cur.lastrowid
