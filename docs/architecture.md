# Cal Pro Technical Architecture

## Module Structure
- `com.bengalbytes.calpro.engine`: Pure Kotlin Pratt parser, Lexer, Evaluator, BigDecimal math, Rational fractions, Units.
- `com.bengalbytes.calpro.agro`: Pure Kotlin agriculture math formulas and tests.
- `com.bengalbytes.calpro.database`: Room Database, DAOs, Entities.
- `com.bengalbytes.calpro.datastore`: Preferences DataStore & Settings.
- `com.bengalbytes.calpro.security`: CryptoUtils & SecurityManager.
- `com.bengalbytes.calpro.ui`: Jetpack Compose UI screens, Navigation, Solutions & Farm tools.
- `com.bengalbytes.calpro.widget`: Native Android Glance Home Screen Widgets.

## Math Engine Semantics
- **Parser:** Pratt parser. Precedence: `in` conversion (1) < `+ -` (2) < `* / % of` (4) < implicit multiplication (5) < `^` (6, right-associative) < postfix `!` and `%` (7) < unary `+ -`.
- **Percent:** `%` is postfix percent (divide by 100) when it is not followed by an operand; with an operand (`10 % 3`, `10 mod 3`) it is the remainder operator. `of` multiplies (`15% of 200`).
- **Numbers:** `BigDecimal` with `MathContext.DECIMAL128`; exact `Rational` fractions are tracked for `+ - * /` on literals so `3/8 + 1/6` reports `13/24`.
- **Display:** exact terminating decimals print in full, repeating values round to 12 decimals, and magnitudes outside `1e-10 … 1e15` use engineering notation.
- **Units:** `UnitsRegistry` holds every unit as `UnitRef(symbol, name, dimension, baseFactor, offset)`; conversions are dimension-checked, temperatures use the offset form. Land units follow the Dhaka standard (decimal 435.6 sq ft, katha 720 sq ft, bigha 14,400 sq ft).
- **Evaluation entry points:** `evaluate`/`evaluateOrNull` commit variables and `_` (used by `=`); `previewOrNull` is side-effect free (used by the live preview).
- **Safety:** recursion depth, step count, exponent size and factorial size are bounded by `SafetyBudget`; domain errors (`asin` out of range, `ln` of a non-positive value, fractional powers of negatives, division by zero) surface as `CalError`.

## Dates & Holidays
- `DateEngine` derives public holidays from rules per year instead of a fixed list: US federal holidays (nth-weekday/last-Monday rules), UK bank holidays including Good Friday and Easter Monday from the Gregorian computus, and Bangladesh national days. `isWorkingDay` is shared by the working-days counter.
