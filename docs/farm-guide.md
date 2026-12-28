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
