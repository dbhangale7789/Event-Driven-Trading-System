-- check for DB "tradingdb"
-- \i 'D:/Devesh/Projects/LiveTradingSimulation/src/main/java/com/trading/simulator/persistence/schema/schema.sql'

CREATE TABLE simulations (
    simulation_id UUID NOT NULL PRIMARY KEY,
    start_time TIMESTAMPTZ NOT NULL,
    end_time TIMESTAMPTZ,
    initial_capital NUMERIC(18, 8) NOT NULL CONSTRAINT simulation_capital_chk CHECK (initial_capital > 0.00),
    simulation_status VARCHAR(20) NOT NULL CONSTRAINT simulation_status_chk CHECK (simulation_status IN ('RUNNING', 'COMPLETED', 'FAILED'))
);

CREATE TABLE symbols (
    symbol VARCHAR(10) PRIMARY KEY,
    symbol_description VARCHAR(100),
    tick_rate INT NOT NULL CONSTRAINT symbol_tick_rate_chk CHECK (tick_rate > 0)
);

CREATE TABLE strategies (
    strategy_id UUID NOT NULL PRIMARY KEY,
    simulation_id UUID NOT NULL,
    strategy_name VARCHAR(50) NOT NULL,
    UNIQUE(simulation_id, strategy_name),
    FOREIGN KEY (simulation_id) REFERENCES simulations(simulation_id) ON DELETE CASCADE
);

CREATE TABLE strategy_symbols (
    strategy_id UUID NOT NULL,
    symbol VARCHAR(10) NOT NULL,
    PRIMARY KEY (strategy_id, symbol),
    FOREIGN KEY (strategy_id) REFERENCES strategies(strategy_id) ON DELETE CASCADE,
    FOREIGN KEY (symbol) REFERENCES symbols(symbol) ON DELETE CASCADE
);

CREATE TABLE signals (
    signal_id UUID NOT NULL PRIMARY KEY,
    simulation_id UUID NOT NULL,
    strategy_id UUID NOT NULL,
    symbol VARCHAR(10) NOT NULL,
    signal_type VARCHAR(10) NOT NULL CONSTRAINT signal_type_chk CHECK (signal_type IN ('BUY', 'SELL', 'HOLD')),
    created_at TIMESTAMPTZ NOT NULL,
    FOREIGN KEY (simulation_id) REFERENCES simulations(simulation_id) ON DELETE CASCADE,
    FOREIGN KEY (strategy_id) REFERENCES strategies(strategy_id) ON DELETE CASCADE,
    FOREIGN KEY (symbol) REFERENCES symbols(symbol) ON DELETE CASCADE
);

CREATE TABLE orders (
    order_id UUID NOT NULL PRIMARY KEY,
    simulation_id UUID NOT NULL,
    client_order_id UUID NOT NULL UNIQUE,
    symbol VARCHAR(10) NOT NULL,
    side VARCHAR(5) NOT NULL CONSTRAINT order_side_chk CHECK (side = 'BUY' OR side = 'SELL'),
    quantity INT NOT NULL CONSTRAINT order_quantity_chk CHECK (quantity > 0),
    order_status VARCHAR(10) NOT NULL CONSTRAINT order_status_chk CHECK (order_status IN ('PLACED', 'EXECUTED', 'REJECTED')),
    created_at TIMESTAMPTZ NOT NULL,
    FOREIGN KEY (simulation_id) REFERENCES simulations(simulation_id) ON DELETE CASCADE,
    FOREIGN KEY (symbol) REFERENCES symbols(symbol) ON DELETE CASCADE
);

CREATE TABLE trades (
    trade_id UUID NOT NULL PRIMARY KEY,
    order_id UUID NOT NULL,
    simulation_id UUID NOT NULL,
    symbol VARCHAR(10) NOT NULL,
    side VARCHAR(5) NOT NULL CONSTRAINT trade_side_chk CHECK (side = 'BUY' OR side = 'SELL'),
    executed_price NUMERIC(18, 8) NOT NULL,
    executed_quantity INT NOT NULL CONSTRAINT trade_executed_quantity_chk CHECK (executed_quantity > 0),
    executed_at TIMESTAMPTZ NOT NULL,
    FOREIGN KEY (simulation_id) REFERENCES simulations(simulation_id) ON DELETE CASCADE,
    FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
    FOREIGN KEY (symbol) REFERENCES symbols(symbol) ON DELETE CASCADE
);

CREATE TABLE account_ledger (
    ledger_id UUID NOT NULL PRIMARY KEY,
    simulation_id UUID NOT NULL,
    event_type VARCHAR(7) NOT NULL CONSTRAINT account_event_type_chk CHECK (event_type = 'DEBIT' OR event_type = 'CREDIT'),
    amount NUMERIC(18, 8) NOT NULL,
    balance NUMERIC(18, 8) NOT NULL,
    reference_id UUID NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    FOREIGN KEY (simulation_id) REFERENCES simulations(simulation_id) ON DELETE CASCADE,
    FOREIGN KEY (reference_id) REFERENCES trades(trade_id) ON DELETE CASCADE
);

CREATE TABLE positions (
    simulation_id UUID NOT NULL,
    symbol VARCHAR(10) NOT NULL,
    quantity INT NOT NULL,
    avg_price NUMERIC(18, 8) NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    PRIMARY KEY (simulation_id, symbol),
    FOREIGN KEY (simulation_id) REFERENCES simulations(simulation_id) ON DELETE CASCADE,
    FOREIGN KEY (symbol) REFERENCES symbols(symbol) ON DELETE CASCADE
);
