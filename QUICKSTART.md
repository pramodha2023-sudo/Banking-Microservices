# Banking Microservices - Quick Start Guide

## Prerequisites
- Java 17 or higher
- Maven 3.6+
- Internet connection (for first build)

## Quick Start

### Option 1: Automatic Start (Recommended)
Run the complete setup script:
```
start-all.bat
```

This will:
1. Build all services
2. Start Transaction Service (port 8082)
3. Start Account Service (port 8081)
4. Launch the Frontend application

### Option 2: Manual Start

1. **Build all services:**
   ```
   build.bat
   ```

2. **Start Transaction Service (in separate terminal):**
   ```
   start-transaction-service.bat
   ```

3. **Start Account Service (in separate terminal):**
   ```
   start-account-service.bat
   ```

4. **Launch Frontend:**
   ```
   start-frontend.bat
   ```

## Testing the Application

### Test Accounts
- ACC001 (John Doe) - Savings, $5,000.00
- ACC002 (Jane Smith) - Checking, $10,000.00
- ACC003 (Bob Johnson) - Savings, $7,500.50

### Testing Normal Operation
1. Launch the frontend
2. Enter account number: `ACC001`
3. Click "Load Account Details"
4. You should see:
   - Account holder name
   - Current balance
   - Account type
   - Transaction history
   - Status: "Transaction Service: AVAILABLE"

### Testing Circuit Breaker
1. Stop the Transaction Service (close its window or press Ctrl+C)
2. In the frontend, enter account number: `ACC001`
3. Click "Load Account Details"
4. After 3 failed attempts, you should see:
   - Basic account details (name, balance, type)
   - Status: "UNAVAILABLE - Circuit Breaker Active"
   - Empty transaction history

## Service Endpoints

### Account Service (Port 8081)
- GET `/api/accounts` - List all accounts
- GET `/api/accounts/{id}` - Get account by ID
- GET `/api/accounts/number/{accountNumber}` - Get account by number
- GET `/api/accounts/details/{accountNumber}` - Get account with transactions
- POST `/api/accounts` - Create new account
- H2 Console: http://localhost:8081/h2-console

### Transaction Service (Port 8082)
- GET `/api/transactions` - List all transactions
- GET `/api/transactions/{id}` - Get transaction by ID
- GET `/api/transactions/account/{accountNumber}` - Get transactions for account
- POST `/api/transactions` - Create new transaction
- H2 Console: http://localhost:8082/h2-console

### Circuit Breaker Monitoring
- Actuator: http://localhost:8081/actuator/health
- Circuit Breaker Status: http://localhost:8081/actuator/circuitbreakers

## Circuit Breaker Configuration

The circuit breaker is configured in `account-service/src/main/resources/application.yml`:

- **Sliding Window Size:** 10 calls
- **Minimum Calls:** 3 (before calculating failure rate)
- **Failure Threshold:** 50%
- **Wait Duration (Open State):** 10 seconds
- **Half-Open Calls:** 2

When Transaction Service is down:
1. First 3 calls fail
2. Circuit opens (failure rate > 50%)
3. Fallback method returns basic account info
4. After 10 seconds, circuit moves to half-open
5. 2 test calls attempted
6. If successful, circuit closes; if failed, stays open

## Architecture

```
┌──────────────────┐
│ JavaFX Frontend  │
└────────┬─────────┘
         │ HTTP
         v
┌─────────────────────────┐        REST API        ┌──────────────────────┐
│  Account Service:8081   │◄─────────────────────►│ Transaction Service  │
│  - Account Management   │   (Circuit Breaker)    │      :8082          │
│  - Circuit Breaker      │                        │ - Transaction Mgmt   │
└───────────┬─────────────┘                        └──────────┬───────────┘
            │                                                 │
            v                                                 v
    ┌───────────────┐                                ┌───────────────┐
    │  H2 Database  │                                │  H2 Database  │
    │   (Accounts)  │                                │(Transactions) │
    └───────────────┘                                └───────────────┘
```

## Troubleshooting

### Services won't start
- Ensure Java 17+ is installed: `java -version`
- Check if ports 8081/8082 are available
- Run `build.bat` first to compile all services

### Circuit Breaker not working
- Check Account Service logs for Resilience4j messages
- Visit: http://localhost:8081/actuator/circuitbreakers
- Ensure Transaction Service is actually stopped

### Frontend connection errors
- Verify Account Service is running on port 8081
- Check firewall settings
- Try accessing: http://localhost:8081/api/accounts

## Project Structure

```
Banking-Microservices/
├── account-service/           # Account microservice
│   ├── src/main/java/         # Java source code
│   └── pom.xml                # Maven configuration
├── transaction-service/       # Transaction microservice
│   ├── src/main/java/         # Java source code
│   └── pom.xml                # Maven configuration
├── frontend/                  # JavaFX frontend
│   ├── src/main/java/         # Java source code
│   └── pom.xml                # Maven configuration
├── build.bat                  # Build all services
├── start-all.bat              # Start everything
├── start-account-service.bat  # Start account service only
├── start-transaction-service.bat # Start transaction service only
├── start-frontend.bat         # Start frontend only
└── README.md                  # Main documentation
```
