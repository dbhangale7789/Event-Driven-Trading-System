# Java Classpath Understanding

## Compilation Phase
javac converts .java → .class

## Runtime Phase
java loads classes from:
- out/ directory
- jars in libs/

Classpath resolution order:
1. Local classes
2. External jars

---

## Observations
- If class not found → ClassNotFoundException
- If wrong jar version → NoSuchMethodError

---

## Learning
- Dependency graph resolution manually

---

## commands

Compile: 
    1. javac -cp "libs/*" -d out src/main/java/com/trading/simulator/**/*.java
    2. javac -d out src/main/java/com/trading/simulator/**/*.java (windows may fail)
    3. javac -d out (Get-ChildItem -Recurse -Filter *.java src/main/java | ForEach-Object { $_.FullName })
Run: 
    1. java -cp "out;libs/*" com.trading.simulator.bootstrap.TradingApplication
    2. java -cp out com.trading.simulator.bootstrap.TradingSimulatorApplication
