---
description: Steps to set up and develop the backend for Local Foodies
---

# Local Foodies Backend Development Workflow

Follow these steps to build a robust backend that connects seamlessly with your Android application.

## 1. Environment Initialization
1. Create a new directory `local-foodies-backend` outside the Android project.
2. Initialize Node.js: `npm init -y`.
3. Install NestJS: `npm i -g @nestjs/cli` then `nest new src`.
4. Setup Git and a `.gitignore` specifically for Node.js.

## 2. Database Setup
1. Standardize on **PostgreSQL**.
2. Run a migration for the following tables:
   - `users`: id, email, password, role (customer/cook).
   - `chefs`: id, userId, name, rating, cuisines, status.
   - `meals`: id, chefId, name, price, rating, imageUrl, category.
   - `orders`: id, customerId, status, totalAmount, timestamp.
   - `wallet`: userId, balance, transactions_json.

## 3. API Implementation Order
// turbo
1. **Auth API**: Implement `/auth/signup`, `/auth/login`, and `/auth/verify-otp`.
2. **Profile API**: Implement `/profile/update` and `/profile/addresses`.
3. **Food API**: Implement `/chefs` (GET), `/meals` (GET), and `/search` (GET).
4. **Order API**: Implement `/order/create` (Check wallet balance first) and `/order/history`.

## 4. Android Integration
1. Define a `Retrofit` service for each of the above modules.
2. Replace mock repositories (`OrderRepository`, `WalletRepository`) with actual API calls.
3. Use a library like `Hilt` for dependency injection of the network layer.

## 5. Security Checklist
1. All sensitive endpoints MUST be protected by a `Bearer JWT`.
2. Encrypt passwords using `bcrypt`.
3. Disable CORS only for your production domain.
