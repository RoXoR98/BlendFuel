"""
Reference math verification tests mirroring app/src/main/java/com/blendfuel/app/data/BlendCalculator.kt.
Runs with Python 3 standard library only (zero external dependencies).
"""

import math
import unittest

E0_FRAC = 0.00
E20_FRAC = 0.20


def blended_unit_price(target_frac: float, p0: float, p20: float) -> float:
    alpha20 = max(0.0, min(1.0, target_frac / E20_FRAC))
    alpha0 = 1.0 - alpha20
    return alpha0 * p0 + alpha20 * p20


def calculate_by_budget(
    budget: float,
    target_frac: float,
    p0: float,
    p20: float,
    v_rem: float = 0.0,
    e_rem: float = 0.0,
):
    target = max(E0_FRAC, min(E20_FRAC, target_frac))
    if v_rem <= 0.05:
        alpha20 = max(0.0, min(1.0, target / E20_FRAC))
        alpha0 = 1.0 - alpha20
        p_blend = alpha0 * p0 + alpha20 * p20
        total_v = budget / p_blend
        v0 = total_v * alpha0
        v20 = total_v * alpha20
    else:
        num = p0 * (target - e_rem) * v_rem + target * budget
        den = p0 * (E20_FRAC - target) + target * p20
        raw_v20 = 0.0 if abs(den) < 1e-9 else num / den
        max_v20 = budget / p20
        if raw_v20 < 0.0:
            v20, v0 = 0.0, budget / p0
        elif raw_v20 > max_v20:
            v20, v0 = max_v20, 0.0
        else:
            v20 = raw_v20
            v0 = max(0.0, (budget - p20 * v20) / p0)

    total_after = v_rem + v0 + v20
    achieved = (e_rem * v_rem + E20_FRAC * v20) / total_after if total_after > 0 else target
    return {
        "v0": v0,
        "v20": v20,
        "a0": v0 * p0,
        "a20": v20 * p20,
        "total_v": v0 + v20,
        "achieved": achieved,
    }


class TestBlendCalculator(unittest.TestCase):
    P0 = 167.35   # Bangalore XP100 (E0)
    P20 = 111.68  # Bangalore Regular (E20)

    def test_e10_bangalore_unit_price_spread(self):
        p_e10 = blended_unit_price(0.10, self.P0, self.P20)
        self.assertAlmostEqual(p_e10, 139.515, places=3)
        self.assertAlmostEqual(p_e10 - self.P20, 27.835, places=3)

    def test_e10_budget_500_is_equal_volume_not_equal_money(self):
        res = calculate_by_budget(500.0, 0.10, self.P0, self.P20)
        self.assertAlmostEqual(res["v0"], res["v20"], places=4)
        self.assertAlmostEqual(res["a0"] + res["a20"], 500.0, places=4)
        self.assertAlmostEqual(res["achieved"], 0.10, places=4)
        self.assertAlmostEqual(res["a0"], 299.88, places=2)
        self.assertAlmostEqual(res["a20"], 200.12, places=2)

    def test_pure_e0_budget(self):
        res = calculate_by_budget(500.0, 0.0, self.P0, self.P20)
        self.assertAlmostEqual(res["v20"], 0.0, places=5)
        self.assertAlmostEqual(res["a0"], 500.0, places=4)
        self.assertAlmostEqual(res["achieved"], 0.0, places=5)

    def test_tank_memory_clamping_when_budget_too_small(self):
        # 4L of E20 left, adding only ₹100 of E0 cannot reach E10
        res = calculate_by_budget(100.0, 0.10, self.P0, self.P20, v_rem=4.0, e_rem=0.20)
        self.assertAlmostEqual(res["v20"], 0.0, places=5)
        self.assertAlmostEqual(res["a0"], 100.0, places=4)
        self.assertGreater(res["achieved"], 0.10)


if __name__ == "__main__":
    unittest.main()
