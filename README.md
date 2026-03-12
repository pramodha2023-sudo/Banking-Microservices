# Banking Microservices with Circuit Breaker

A microservices-based banking application demonstrating:
- Database per Service pattern
- Circuit Breaker pattern using Resilience4j
- REST communication between services
- JavaFX frontend

## Services

### Account Service (Port 8081)
- Manages account details
- Uses H2 database
- Calls Transaction Service with Circuit Breaker

### Transaction Service (Port 8082)
- Manages transaction history
- Uses separate H2 database
- Provides transaction data via REST API

### Frontend Application
- JavaFX-based UI
- Displays account balance and transactions
- Shows circuit breaker status

## Running the Application

1. Start Transaction Service:
   ```
   cd transaction-service
   mvnw.cmd spring-boot:run
   ```

2. Start Account Service:
   ```
   cd account-service
   mvnw.cmd spring-boot:run
   ```

3. Run Frontend:
   ```
   cd frontend
   mvnw.cmd clean javafx:run
   ```

## Testing Circuit Breaker

1. Stop Transaction Service
2. Refresh account details in frontend
3. After 3 failed attempts, circuit opens
4. Only basic account info is displayed

## Architecture

```
[JavaFX Frontend] 
       |
       v
[Account Service:8081] --REST--> [Transaction Service:8082]
       |                                |
   [H2 DB - Accounts]            [H2 DB - Transactions]
```
