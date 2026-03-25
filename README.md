# Event_Driven Trading System (Java Backend Architecture)

A deterministic, event-driven trading backend build in pure Java.

This project simulates a multi-symbol market, trading strategies, derives structured trade decisions with risk constraints, 
executes orders and maintain real-time PnL accounting.

The system is designed with strict separation of concerns and production-style architecture principles.

---

## Architecture Overview

The system follows a fully event-driven pipepline:

Market Engine
-> Strategy Engine
-> Trade Decision Engine
-> Execution Engine
-> PnL Engine

Each component communicates strictly via immutable events.
No engine directly calls another engine.

---

## Architecture Diagram
![Architecture Diagram](docs/Architecture.png)

---

## Core Design Principles

- Fully event-driven architecture
- Strict separation of concerns
- Deterministic under fixed configuration
- Immutable event contracts
- No circular dependencies
- Structural risk enforcement
- Backpressure using bounded queues
- Framework-agnostic core (Pure Java)

---

## Key Components

### Market Engine
- Multi-symbol synthetic market simulation
- Symbol specific drift, volatility and tick rate
- Multi-threaded exeution

### Strategy Engine
- Threshold
- Momentum

### Trade Decision Engine
- Signal aggregation
- Conflict resolution
- Position state enforcement
- Cooldown logic
- Structural risk management

### Execution Engine
- Convert trade actions to order intents
- Handle fills and rejection of orders
- Deterministic simulation exchange

### PnL Engine
- Accounting
- Capital tracking
- Fee application

---

## Technology Stack
- Java (Core)
- Concurrency (Executors, Blocking Queues)
- immutable Records
- Event-driven design

---

## Project Structure

src/main/java/com/trading/simulator

  - bootstrap/          # Application entry point, system builder, lifecycle control
  - market/             # Market simulation and price generation
  - strategy/           # Strategy implementations and routing
  - decision/           # Trade decision and risk management
  - execution/          # Order execution and exchange simulation
  - pnl/                # Profit & loss tracking and logging
  - events/             # Event definitions and contracts
  - util/               # Utility classes

---

## How to Run

 - Compile: javac -d out (Get-ChildItem -Recurse -Filter *.java src/main/java | ForEach-Object { $_.FullName })
 - Run: java -cp out com.trading.simulator.bootstrap.TradingSimulatorApplication

---

## Future Enhancements

- Partitioned concurrency
- PostgreSQL persistence layer
- REST API integration
- UI dashboard

---

## Author

Devesh Bhangale
