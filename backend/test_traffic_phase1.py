"""
Automated Unit & Integration Test Suite - Phase 1: Smart Traffic & Intersection Intelligence
Author: Kiran | Track: UrbanSetu Mobility Intelligence
Tests PRD Acceptance Criteria: AC-01, AC-02, AC-03, AC-04, AC-05, AC-06, AC-08, AC-09, AC-10
"""
import unittest
import json
import os
import sys

# Ensure backend path is on sys.path
sys.path.insert(0, os.path.dirname(__file__))

from app import app
from urban_intelligence.traffic_engine import traffic_engine

class TestTrafficIntelligencePhase1(unittest.TestCase):
    def setUp(self):
        self.app = app.test_client()
        self.app.testing = True

    # ----------------------------------------------------
    # AC-01: Admin can select an intersection and view queue estimates
    # ----------------------------------------------------
    def test_ac01_intersection_queue_estimates(self):
        response = self.app.get("/api/traffic/intersection")
        self.assertEqual(response.status_code, 200)
        data = json.loads(response.data)
        self.assertEqual(data["status"], "success")
        self.assertIn("approaches", data)
        self.assertIn("East", data["approaches"])
        self.assertIn("North", data["approaches"])
        # Verify queue numbers exist
        self.assertGreater(data["approaches"]["East"]["queue"], 0)
        print("[PASS] AC-01 PASS: 4-Way Intersection queue estimates verified.")

    # ----------------------------------------------------
    # AC-02: Candidate ordering and explainable rationale
    # ----------------------------------------------------
    def test_ac02_candidate_ordering_and_rationale(self):
        sc_a = traffic_engine.evaluate_scenario("A")
        self.assertIn("candidate_plan", sc_a)
        self.assertIn("rationale", sc_a["candidate_plan"])
        self.assertIn("phase", sc_a["candidate_plan"])
        # East should have higher green allocation due to demand
        allocs = sc_a["candidate_plan"]["green_allocations"]
        self.assertEqual(allocs["East/West"], 40)
        print("[PASS] AC-02 PASS: Candidate ordering with explainable rationale generated.")

    # ----------------------------------------------------
    # AC-03: Rider count influences arrivals but not total volume
    # ----------------------------------------------------
    def test_ac03_rider_count_influence(self):
        sc_d = traffic_engine.evaluate_scenario("D")
        # In Scenario D, East has 14 riders vs 6 on North, but total queues are symmetric (~22)
        # Verify the plan stays balanced and does not over-prioritize solely due to riders
        allocs = sc_d["candidate_plan"]["green_allocations"]
        self.assertEqual(allocs["East/West"], 30)
        self.assertEqual(allocs["North/South"], 30)
        print("[PASS] AC-03 PASS: Rider count does not distort symmetric traffic census.")

    # ----------------------------------------------------
    # AC-04: Blocked downstream segment suppresses unsafe release
    # ----------------------------------------------------
    def test_ac04_downstream_blockage_suppression(self):
        sc_c = traffic_engine.evaluate_scenario("C")
        # In Scenario C, East is blocked downstream
        allocs = sc_c["candidate_plan"]["green_allocations"]
        # Green time into blocked segment must be suppressed (15s minimum vs 45s diversion)
        self.assertEqual(allocs["East"], 15)
        self.assertEqual(allocs["North/South"], 45)
        self.assertFalse(sc_c["safety_audit"]["downstream_blockage_clear"])
        print("[PASS] AC-04 PASS: Downstream blockage suppresses unsafe green discharge.")

    # ----------------------------------------------------
    # AC-05: Stale data triggers fallback to approved static plan
    # ----------------------------------------------------
    def test_ac05_stale_data_fallback(self):
        sc_e = traffic_engine.evaluate_scenario("E")
        self.assertEqual(sc_e["candidate_plan"]["confidence"], "LOW")
        self.assertIn("FAIL-SAFE", sc_e["candidate_plan"]["phase"])
        self.assertGreater(sc_e["candidate_plan"]["data_freshness_seconds"], 180)
        print("[PASS] AC-05 PASS: Stale data forces fallback to approved static municipal timing.")

    # ----------------------------------------------------
    # AC-06 & AC-10: Virtual controller constraints & NO live actuation
    # ----------------------------------------------------
    def test_ac06_ac10_safety_constraints(self):
        audit = traffic_engine.check_safety_constraints(green_seconds=30, is_blocked=False)
        self.assertTrue(audit["all_passed"])
        self.assertTrue(audit["compatible_movements"])
        self.assertTrue(audit["min_green_satisfied"])
        self.assertTrue(audit["max_green_bounded"])
        self.assertTrue(audit["no_autonomous_live_actuation"]) # AC-10
        print("[PASS] AC-06 & AC-10 PASS: Virtual controller safety constraints enforced (Zero live actuation).")

    # ----------------------------------------------------
    # AC-08: Recommendations & operator decisions are logged
    # ----------------------------------------------------
    def test_ac08_operator_decision_logging(self):
        payload = {
            "plan_id": "PLAN-SCENARIO-A",
            "action": "APPROVED",
            "user": "John Jones (Controller)",
            "reason": "Queue surge on East corridor verified via camera."
        }
        response = self.app.post("/api/traffic/decision", 
                                 data=json.dumps(payload), 
                                 content_type="application/json")
        self.assertEqual(response.status_code, 200)
        data = json.loads(response.data)
        self.assertEqual(data["status"], "success")
        self.assertEqual(data["audit_record"]["action"], "APPROVED")
        self.assertIn("audit_id", data["audit_record"])
        print("[PASS] AC-08 PASS: Operator decision successfully logged with audit metadata.")

    # ----------------------------------------------------
    # AC-09: Baseline vs Candidate evaluation report
    # ----------------------------------------------------
    def test_ac09_baseline_comparison_report(self):
        response = self.app.get("/api/traffic/report")
        self.assertEqual(response.status_code, 200)
        data = json.loads(response.data)
        metrics = data["metrics"]
        self.assertLess(metrics["average_delay_reduction_pct"], 0) # Delay reduced
        self.assertGreater(metrics["throughput_increase_pct"], 0)  # Throughput increased
        self.assertEqual(metrics["safety_constraint_violations"], 0) # 0 violations
        print("[PASS] AC-09 PASS: Baseline vs candidate comparison report benchmarked.")


if __name__ == "__main__":
    unittest.main()
