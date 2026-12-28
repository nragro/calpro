# Cal Pro Farm: Agriculture Feature Guide

A farming module for Cal Pro that solves everyday farm math offline.

## Formulas & Math

### 1. Field Area
- **Shoelace formula** on local flat projection for GPS walked boundary.
- Area (ha) = Square Metres ÷ 10,000.

### 2. Seed Rate
- `Seeds / ha = Plants / m² × 10,000`
- `Seed kg/ha = Seeds / ha × (TKW / 1,000) ÷ 1,000 ÷ (Germination × Purity)`
- Total purchase rounded up to whole units.

### 3. Fertilizer Blend
- `Product kg/ha = Nutrient Needed ÷ Element Fraction`
- Oxide conversions: `P = P₂O₅ × 0.436`, `K = K₂O × 0.830`.
- Bags to order rounded up to whole bags (`ceil(Total kg ÷ Bag size)`).

### 4. Spray Tank Mix
- `Product / Tank = Rate / ha × Tank Litres ÷ Spray Volume (L/ha)`

### 5. Irrigation & ET₀ (Hargreaves-Samani & FAO-56)
- `ET₀ = 0.0023 × (Ra / 2.45) × (Tmean + 17.8) × √(Tmax − Tmin)`
- `Gross m³/ha = Net mm × 10 ÷ Efficiency`

### 6. Growing Degree Days
- `GDD = ((Clamped Tmin + Clamped Tmax) ÷ 2) − Base Temp`

### 7. Pre-Harvest Interval (Safe Harvest Date)
- `Safe Harvest Date = Application Date + Label Interval Days`

### 8. Yield & Gross Margin
- `Yield kg/ha = Plants/ha × Ears/Plant × Kernels/Ear × g/Kernel ÷ 1,000`
- `Gross Margin / ha = (Yield × Price/kg) − Input Costs / ha`

## Land Units Used in Bangladesh

Cal Pro uses the **Dhaka standard** so results match land office (khatian) figures.
All factors are defined exactly from 1 sq ft = 0.09290304 m².

| Unit | Equivalent |
| --- | --- |
| 1 ojutangsho | 4.356 sq ft |
| 1 chatak / chotak (area) | 45 sq ft = 1/16 katha |
| 1 katha | 720 sq ft = 80 sq yd = 16 chotak = 1.6529 decimal |
| 1 bigha | 20 katha = 14,400 sq ft = 33.0579 decimal (statutory 33) |
| 1 decimal / shotangsho / shatak | 435.6 sq ft = 1/100 acre |
| 1 acre | 100 decimal = 43,560 sq ft = 3.025 bigha = 4,046.86 m² |
| 1 hectare | 2.4711 acre = 7.4749 bigha |

Notes
- `kani`, `gonda` and `kora` differ between districts (kani is quoted as 30, 36, 39 or 40
  decimals), so Cal Pro does not convert them silently — confirm locally before quoting a price.
- Weights use the metric seer: 1 maund = 40 kg, 1 seer = 1 kg, 1 chatak = 62.5 g, 1 quintal = 100 kg.
- In the app: type `1 bigha in katha`, `1 decimal in sqft` or open **Solve → Convert any unit**.
