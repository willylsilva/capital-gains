# 📈 Capital Gains Calculator – Java 21 (Hexagonal Architecture)

This project implements the **Capital Gains tax calculation challenge**, based on the well-known Nubank problem.

It calculates taxes on stock trade operations following Brazilian rules:
- **20% tax on net gains**
- **Exemption when total sell value ≤ R$ 20,000**
- **Loss compensation**
- **Weighted average cost**
- Precise financial rounding using `BigDecimal` scale(2)

The solution is fully **CLI-driven**, with **input via stdin** and **output via stdout**, formatted as JSON.

---

## 🧠 Why Hexagonal Architecture?

This solution follows **Hexagonal Architecture (Ports & Adapters)** to ensure:

| Benefit | Description |
|---|---|
Separation of concerns | Domain independent from IO & frameworks  
Testability | Each layer tested in isolation + E2E tests  
Extensibility | Easily add HTTP/Kafka adapter later  
Maintainability | Clear boundaries and responsibilities  

Layers implemented:

- **Domain** → core tax logic (`Processor`)
- **Application** → use case orchestration (`GainService`)
- **Inbound Adapter** → CLI (`CapitalGainsApplication`)
- **Outbound Adapter** → Console JSON output (`StdoutOutputAdapter`)

> No frameworks – clean, lightweight, and fully portable.

---

## 🧱 Technologies Used

- ✅ Java 21
- ✅ Maven
- ✅ Jackson for JSON
- ✅ JUnit + Mockito for tests
- ✅ Docker (optional execution)

---

## 📦 Requirements

| Tool | Version |
|---|---|
Java | 21+  
Maven | 3.9+ (wrapper included)  
Docker *(optional)* | latest  

---

## 🚀 How to Run

### Option 1 — Local execution

```bash
unzip capital-gains.zip
cd capital-gains
./mvnw clean package
```

Run with interactive input:

```bash
java -jar target/*-with-dependencies.jar
```

Paste your JSON and press **ENTER**.

---

### Option 2 — Docker execution

```bash
unzip capital-gains.zip
docker build -t capital-gains .
docker run -it capital-gains
```

Paste your JSON block(s) and press ENTER.

---

## 🖨️ Input & Output Format

### Input via `stdin`

One or more JSON arrays, e.g.:

```
[{"operation":"buy","unit-cost":10.00,"quantity":100},
 {"operation":"sell","unit-cost":15.00,"quantity":50}]
```

You may also provide multiple blocks sequentially:

```
[ ... ]
[ ... ]
```

### Output via `stdout`

One JSON line per input block:

```json
[{"tax":"0.00","error":null},{"tax":"0.00","error":null}]
```

---

## 💡 Example

### ✅ Input:

```
[{"operation":"buy", "unit-cost":10.00, "quantity": 10000},
 {"operation":"sell", "unit-cost":20.00, "quantity": 5000},
 {"operation":"sell", "unit-cost":5.00,  "quantity": 5000}]
```

### ✅ Output:

```
[{"tax":"0.00","error":null},{"tax":"10000.00","error":null},{"tax":"0.00","error":null}]
```

---

## 🧪 Testing Strategy

This project includes tests for each layer:

| Test Type | Target | Purpose |
|---|---|---|
Unit | Domain (`Processor`) | Tax rules & rounding  
Unit | Service (`GainService`) | Input → domain → output orchestration  
Unit | I/O Adapter | JSON output formatting  
Unit/E2E | CLI app | Parse stdin, produce stdout, full pipeline  

Run tests:

```bash
./mvnw test
```

---

## 📂 Architecture Overview

```
 .
 ├── domain
 │   └── Processor.java        # Pure business logic
 ├── application
 │   ├── GainService.java      # Use case orchestration
 │   ├── dto/*.java            # Input/Output DTOs
 │   └── port
 │       ├── in/*.java         # Input port (use case)
 │       └── out/*.java        # Output port
 ├── adapter
 │   └── out/StdoutOutputAdapter.java
 └── CapitalGainsApplication   # CLI entry point
```

---

## 📌 Assumptions

- Input always JSON via standard input
- Output always JSON via stdout
- Operations: `buy` & `sell`
- Monetary precision: `BigDecimal(2)` with `HALF_UP`
- Stateless per input batch (as expected in CLI battleship pattern)

---

## 🌱 Possible Extensions

- REST adapter (Spring Boot controller)
- Kafka input/output adapters
- Validation layer (`quantity > 0`, negative prices, etc.)
- CI pipeline with Jacoco coverage
- Mutation testing

---

## 👤 Author

**Willy**  
Software Engineer — Java • Distributed Systems • Fintech

---

## ✅ Summary

| Feature | Status |
|---|---|
Hexagonal architecture | ✅  
Business rules implemented | ✅  
CLI input/output | ✅  
Financial rounding | ✅  
Tests for each layer + E2E | ✅  
No frameworks required | ✅  

This project demonstrates:  
✔️ Strong architectural design  
✔️ Correct financial logic  
✔️ Effective test coverage  
✔️ Clean, production-ready code

---

**Ready for evaluation.**  
Paste your input and watch the magic happen ✨
