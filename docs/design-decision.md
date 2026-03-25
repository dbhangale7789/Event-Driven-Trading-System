# Key Design Decisions

## Why Event-Driven?

Event-driven architecture:
- Eliminates tight coupling
- Simplifies reasoning about state transitions
- Makes future extensions easier (e.g., Kafka)

---

## Why Not Use Spring Initially?

The core trading engine is framework-agnostic.
This ensures:
- Clean separation of domain logic
- Easier testing
- No framework-driven design decisions

---

## Why Immutable Events?

Immutable events:
- Prevent accidental state mutation
- Simplify debugging
- Improve concurrency safety

---

## Why Structural Risk Enforcement?

Risk rules are embedded in decision logic to:
- Prevent invalid position states
- Maintain invariant integrity
- Avoid runtime inconsistencies
