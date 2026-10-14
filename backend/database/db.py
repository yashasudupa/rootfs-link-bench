"""
UrbanSetu - Database layer (SQLite)
"""
import sqlite3, os

DB_PATH = os.path.join(os.path.dirname(__file__), "..", "urbansetu.db")

def get_conn():
    conn = sqlite3.connect(DB_PATH, check_same_thread=False)
    conn.row_factory = sqlite3.Row
    conn.execute("PRAGMA journal_mode=WAL")
    return conn

def init_db():
    conn = get_conn()
    cur = conn.cursor()
    cur.execute("""CREATE TABLE IF NOT EXISTS chat_sessions (session_id TEXT PRIMARY KEY, user_id TEXT, language TEXT DEFAULT 'en', context TEXT DEFAULT '', created_at TEXT DEFAULT (datetime('now')), updated_at TEXT DEFAULT (datetime('now')))""")
    cur.execute("""CREATE TABLE IF NOT EXISTS chat_messages (id INTEGER PRIMARY KEY AUTOINCREMENT, session_id TEXT, role TEXT, content TEXT, intent TEXT, created_at TEXT DEFAULT (datetime('now')))""")
    cur.execute("""CREATE TABLE IF NOT EXISTS grievances (grievance_id TEXT PRIMARY KEY, user_id TEXT, session_id TEXT, category TEXT, description TEXT, location TEXT, ward TEXT, severity TEXT DEFAULT 'medium', department TEXT, status TEXT DEFAULT 'Draft', evidence_path TEXT, created_at TEXT DEFAULT (datetime('now')), updated_at TEXT DEFAULT (datetime('now')))""")
    cur.execute("""CREATE TABLE IF NOT EXISTS grievance_timeline (id INTEGER PRIMARY KEY AUTOINCREMENT, grievance_id TEXT, status TEXT, note TEXT, updated_at TEXT DEFAULT (datetime('now')))""")
    cur.execute("""CREATE TABLE IF NOT EXISTS users (user_id TEXT PRIMARY KEY, name TEXT, language TEXT DEFAULT 'en', city TEXT DEFAULT 'Bengaluru', ward TEXT, points INTEGER DEFAULT 0, created_at TEXT DEFAULT (datetime('now')))""")
    cur.execute("""CREATE TABLE IF NOT EXISTS civic_actions (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id TEXT, action_type TEXT, reference TEXT, verified INTEGER DEFAULT 0, points_awarded INTEGER DEFAULT 0, created_at TEXT DEFAULT (datetime('now')))""")
    cur.execute("""CREATE TABLE IF NOT EXISTS rewards_ledger (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id TEXT, delta INTEGER, reason TEXT, created_at TEXT DEFAULT (datetime('now')))""")
    cur.execute("""CREATE TABLE IF NOT EXISTS redemptions (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id TEXT, reward_id TEXT, reward_name TEXT, points_spent INTEGER, status TEXT DEFAULT 'pending', created_at TEXT DEFAULT (datetime('now')))""")
    conn.commit()
    conn.close()
    print("[DB] Initialized")
