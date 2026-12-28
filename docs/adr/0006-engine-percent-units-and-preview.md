# ADR 0006: Percent, Units, Numeric Display & Live Preview

## Status
Accepted

## Context
The original engine treated `%` only as the binary modulo operator and offered no other
percent syntax. Everywhere else (phone calculators, Google Calculator, Excel) people type
`50%` expecting `0.5` and `200 * 10%` expecting `20`. At the same time existing tests and
expressions relied on `%` meaning remainder. Units also lacked the land units (katha, bigha,
decimal) that Bangladeshi users use daily, and the live preview called the same API as `=`,
so typing `x = 5` silently stored `x`.

## Decision
1. **`%` is postfix percent when no operand follows, modulo when an operand follows.**
   - `50%` -> `0.5`, `15% of 200` -> `30`, `200 * 10%` -> `20`.
   - `10 % 3` and `10 mod 3` -> `1` (unchanged; existing tests still pass).
   - `mod` is accepted as an explicit spelling of the modulo operator.
2. **Percent-of for `+`/`-` follows phone calculators:** when the right operand is a bare
   percent (`200 + 10%`, `200 - 10%`) the percent applies to the left operand, giving
   `220` and `180`. When both sides are plain percents (`5% + 5%`) they add as numbers
   (`0.1`), and `of` remains available as the explicit spelling (`15% of 200`).
3. **Numeric display** keeps exact terminating decimals, rounds only repeating results
   (> 12 decimal places) and switches to engineering notation outside `1e-10 … 1e15`.
4. **Bangladesh land units** are registered on the Dhaka standard
   (1 decimal = 435.6 sq ft, 1 katha = 720 sq ft, 1 bigha = 14,400 sq ft) and documented
   alongside the district-dependent kani/gonda caveat.
5. **Two evaluation entry points:** `CalEngine.evaluate(...)` / `evaluateOrNull(...)` commit
   variables and the `_` last answer (used by `=`), while `CalEngine.previewOrNull(...)`
   never mutates state (used for live previews).
6. **Errors are errors:** unknown characters and trailing tokens now fail instead of being
   silently dropped, and factorial / power inputs are validated against safety budgets.

## Consequences
- Old modulo expressions keep working; new percent syntax is available everywhere.
- Live previews can no longer create phantom variables, so `x * 2` after a preview of
  `x = 5` correctly reports an unknown symbol until `=` is pressed.
- Units registry is the single source of truth for both the calculator and the
  Unit Converter solution screen.
