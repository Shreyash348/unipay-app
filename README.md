# UniPay Payment App

> Kotlin + Jetpack Compose payment/wallet app with QR scanner, wallet, currency converter, analytics and OTP login screens, plus a Node.js wallet backend.

**Project type:** College Hackathon Project - **Platform:** Android - **Author:** [Shreyash Patil](https://github.com/Shreyash348)

## Features
- Wallet with balance, transactions and transaction history
- QR scanner and QR-based payments, receive flow
- Currency converter and wallet exchange screens
- Spending analytics screen
- OTP-based login / registration flow, profile completion
- Linked cards, notifications and privacy settings screens
- Node.js/Express backend in backend/ (Ethers.js, Polygon Amoy testnet mock-token flow) - configure from backend/.env.example

## Tech Stack
Kotlin, Jetpack Compose, Android Studio, Coil, MVVM-style ViewModels, Node.js, Express, Ethers.js

## How to Run
1. Clone this repository and open the project root in **Android Studio**.
2. Let Gradle sync finish, then run the app on an emulator or physical device.
3. Android: place your Firebase google-services.json in app/ if your build needs it. Backend: copy backend/.env.example to backend/.env and add your own RPC URL / private key / token contract - never commit a real private key. This is a hackathon/demo build: payments are simulated/testnet, not real-money processing.

## Project Structure
- app/ - Android application module (source, resources, manifest)
- Gradle wrapper and build scripts are at the repository root


- Built for a college hackathon.

## Author
**Shreyash Patil** - Android Developer (Java / Kotlin), B.E. Information Technology student.
GitHub: [@Shreyash348](https://github.com/Shreyash348) - Email: patilshreyash0701@gmail.com

---
*Part of my GitHub portfolio - main projects are pinned on my profile; small apps are labelled Side Project / Self Learning.*
