# PQ Blockchain

PQ Blockchain is a full-stack blockchain application that demonstrates Post-Quantum Digital Signatures using ML-DSA and blockchain integrity using SHA-256.

## Features

- Create Users
- Create Transactions
- Generate Blockchain
- Verify Blockchain
- Digital Signature Verification

## Tech Stack

- Java 17
- Spring Boot
- React (Vite)
- MySQL
- Bouncy Castle PQC

## Cryptography

- ML-DSA (Dilithium)
- SHA-256

## Setup

1. Configure your MySQL database in `application.properties`.
2. Create the required database before running the application.
3. Install frontend dependencies:

```bash
cd frontend
npm install
```

4. Start the Spring Boot backend.
5. Start the React frontend:

```bash
npm run dev
```

> **Note:** If you change the backend port, update the API URLs in the React frontend accordingly.

## Author

Debanga Das