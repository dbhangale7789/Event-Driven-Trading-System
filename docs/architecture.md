# System Architecture Overview

## High-Level Design

The system is structured as a deterministic, event-driven pipeline.

MarketEngine  
→ StrategyEngine  
→ TradeDecisionEngine  
→ ExecutionEngine  
→ PnLEngine  

Each component communicates exclusively via immutable event contracts.

No engine directly invokes another engine.

---

## Architecture Diagrame
![Architecture Diagram](Architecture.png)

---

## Design Principles

### 1. Event-Driven Communication
All cross-component communication occurs through immutable events.
This eliminates tight coupling and prevents circular dependencies.

### 2. Strict Separation of Concerns
Each engine has a single responsibility:

- MarketEngine: price simulation
- StrategyEngine: signal generation
- TradeDecisionEngine: intent derivation & risk enforcement
- ExecutionEngine: order lifecycle management
- PnLEngine: accounting and PnL tracking

### 3. Determinism
Under fixed configuration, runtime behavior is deterministic.
No randomness affects decision logic after configuration freeze.

### 4. Execution Isolation
Trade decisions are independent of execution outcomes.
PnL reacts only to fills.

---

## Concurrency Model

- Market simulation runs per-symbol threads
- Bounded queues enforce backpressure
- No blocking operations inside decision path
- Deterministic behavior under load
