# ADR 0005: Farm Module Formulas & Privacy

## Status
Accepted

## Context
Cal Pro Farm requires deterministic agricultural formulas, offline execution, and strict location privacy.

## Decision
1. Implement pure Kotlin domain logic in `com.bengalbytes.calpro.agro`.
2. Reference FAO-56 and Hargreaves-Samani formulas for irrigation and degree days.
3. Keep boundary coordinates strictly local and encrypted at rest.
4. Always label estimates with disclaimers pointing users to product label instructions and local extension advice.
