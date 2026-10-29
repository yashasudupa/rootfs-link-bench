# -*- coding: utf-8 -*-
"""
AnnotX & UrbanSetu Real-Time Token Metering & Cost Tracking Engine
Logs prompt tokens, completion tokens, cached tokens, and exact cost in Paise (INR).
"""
import os
import sqlite3
from datetime import datetime

# Institutional Rates (Per 1 Million Tokens in INR)
# Conversion baseline: $1.00 USD = Rs 83.00 INR
RATES_INR = {
    "gemini-2.5-flash": {"input": 8.30, "output": 33.20, "cached": 2.08},
    "gemini-2.5-flash-lite": {"input": 6.20, "output": 24.90, "cached": 1.50},
    "gemini-2.0-flash": {"input": 8.30, "output": 33.20, "cached": 2.08},
    "gemini-3.8-flash": {"input": 8.30, "output": 33.20, "cached": 2.08},
    "gemini-1.5-pro": {"input": 103.75, "output": 415.00, "cached": 25.90},
}

class TokenMeter:
    def __init__(self, db_path=None):
        if not db_path:
            base_dir = os.path.dirname(os.path.abspath(__file__))
            db_path = os.path.join(base_dir, "annotx_saas_local.db")
        self.db_path = db_path
        self._init_db()

    def _init_db(self):
        try:
            with sqlite3.connect(self.db_path) as conn:
                conn.execute("""
                    CREATE TABLE IF NOT EXISTS token_ledger (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        timestamp TEXT NOT NULL,
                        service_name TEXT NOT NULL,
                        model_name TEXT NOT NULL,
                        input_tokens INTEGER NOT NULL,
                        output_tokens INTEGER NOT NULL,
                        cached_tokens INTEGER DEFAULT 0,
                        cost_inr REAL NOT NULL,
                        user_or_tenant_id TEXT
                    )
                """)
        except Exception as e:
            print(f"[TokenMeter] DB Init Warning: {e}")

    def track_call(self, service_name: str, model_name: str, usage_metadata, user_id: str = "system") -> float:
        """
        Extracts token counts from Google GenAI response.usage_metadata and persists cost.
        Returns: float cost in INR (Rupees).
        """
        in_tokens = getattr(usage_metadata, "prompt_token_count", 0) or 0
        out_tokens = getattr(usage_metadata, "candidates_token_count", 0) or 0
        cached_tokens = getattr(usage_metadata, "cached_content_token_count", 0) or 0

        rates = RATES_INR.get(model_name, RATES_INR["gemini-2.5-flash"])
        cost_inr = (
            ((in_tokens - cached_tokens) / 1_000_000.0 * rates["input"]) +
            (cached_tokens / 1_000_000.0 * rates["cached"]) +
            (out_tokens / 1_000_000.0 * rates["output"])
        )

        try:
            with sqlite3.connect(self.db_path) as conn:
                conn.execute(
                    """
                    INSERT INTO token_ledger (
                        timestamp, service_name, model_name, input_tokens, output_tokens, cached_tokens, cost_inr, user_or_tenant_id
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                    """,
                    (datetime.utcnow().isoformat(), service_name, model_name, in_tokens, out_tokens, cached_tokens, round(cost_inr, 5), user_id)
                )
        except Exception as e:
            print(f"[TokenMeter] Write error: {e}")

        return cost_inr

    def get_summary(self):
        try:
            with sqlite3.connect(self.db_path) as conn:
                cur = conn.cursor()
                cur.execute("""
                    SELECT 
                        service_name,
                        COUNT(*) as total_calls,
                        COALESCE(SUM(input_tokens), 0) as total_in,
                        COALESCE(SUM(output_tokens), 0) as total_out,
                        COALESCE(SUM(cost_inr), 0) as total_inr
                    FROM token_ledger
                    GROUP BY service_name
                """)
                rows = cur.fetchall()
                return [
                    {
                        "service": r[0],
                        "calls": r[1],
                        "input_tokens": r[2],
                        "output_tokens": r[3],
                        "total_cost_inr": round(r[4], 2)
                    }
                    for r in rows
                ]
        except Exception:
            return []

# Singleton instance
token_meter = TokenMeter()
