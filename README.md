# capital-gains
Calculate 20% tax rate after selling more than 20000 in operations.

# Technologies
- Java 21
- Hexagonal architecture

# Requirements
- Maven
- Java 21
- git
# How to Execute
```
0 - unzip the capital-gains.zip
1 - ./mvnw clean package
2 - docker build -t capital-gains .
3 - docker run -it capital-gains
4 - insert your Json
```

# Assumptions
- Input data as Json via stdin
- Example
```
Input:
[{"operation":"buy", "unit-cost":10.00, "quantity": 10000},{"operation":"sell", "unit-cost":20.00, "quantity": 5000},{"operation":"sell", "unit-cost":5.00, "quantity": 5000}]
or
[{"operation":"buy", "unit-cost":10.00, "quantity": 10000},
{"operation":"sell", "unit-cost":20.00, "quantity": 5000},
{"operation":"sell", "unit-cost":5.00, "quantity": 5000}]

Output:
[{"tax":0.00},{"tax":10000.00},{"tax":0.00}]
```
