# Fuel Blend Calculations

All formulas live in `app/src/main/java/com/blendfuel/app/data/BlendCalculator.kt`.

## Constants
- Pure petrol (`E0` / XP100): $e_0 = 0.00$
- Regular petrol (`E20`): $e_{20} = 0.20$
- Target ethanol fraction: $e_t \in [0.00, 0.20]$

## 1. Fresh Blend by Rupee Budget ($A$)
1. Volume fractions:
   $$\alpha_{20} = \frac{e_t}{0.20}, \qquad \alpha_0 = 1 - \alpha_{20}$$
2. Blended unit price (₹/L):
   $$P_{\text{blend}} = \alpha_0 P_0 + \alpha_{20} P_{20}$$
3. Total litres and exact nozzle split:
   $$V = \frac{A}{P_{\text{blend}}}, \quad V_0 = \alpha_0 V, \quad V_{20} = \alpha_{20} V$$
   $$A_0 = V_0 P_0, \quad A_{20} = V_{20} P_{20}$$

### Worked Example (Bangalore Reference Prices)
Given $P_0 = ₹167.35/\text{L}$ (XP100), $P_{20} = ₹111.68/\text{L}$ (Regular E20), target **E10** ($e_t = 0.10$), budget $A = ₹500$:
- $P_{\text{E10}} = 0.5 \times 167.35 + 0.5 \times 111.68 = ₹139.515/\text{L}$ (**+₹27.84/L** vs E20)
- $V = 500 / 139.515 = 3.5838\text{ L}$
- **XP100 (E0):** $1.7919\text{ L}$ = **₹299.88**
- **E20 Regular:** $1.7919\text{ L}$ = **₹200.12**

## 2. Tank Memory (Existing Fuel in Tank)
Given remaining fuel $V_{\text{rem}}$ at ethanol fraction $e_{\text{rem}}$:
$$e_{\text{rem}} V_{\text{rem}} + 0.20 V_{20} = e_t (V_{\text{rem}} + V_0 + V_{20}), \qquad P_0 V_0 + P_{20} V_{20} = A$$
Solving gives:
$$V_{20} = \frac{P_0 (e_t - e_{\text{rem}}) V_{\text{rem}} + e_t A}{P_0 (0.20 - e_t) + e_t P_{20}}, \qquad V_0 = \frac{A - P_{20} V_{20}}{P_0}$$
Results are clamped to $[0, A/P_{20}]$ when budget alone cannot reach the target, displaying the closest achievable blend.

## 3. Mileage & Cost per km
Between consecutive saved fill-ups sorted by odometer (`odo_prev`, `odo_curr`):
- Distance $\Delta d = \text{odo}_{\text{curr}} - \text{odo}_{\text{prev}}$
- `avgKmpl` $= \sum \Delta d / \sum V$
- `costPerKmInr` $= \sum A / \sum \Delta d$
