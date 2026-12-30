# Smart Farming App

> Android app for AI crop-disease identification from a leaf photo, live weather, Blynk IoT pump/shelter control and a farm-input shopping mart. Published research-paper project.

**Project type:** Diploma Final-Year Project - **Platform:** Android - **Author:** [Shreyash Patil](https://github.com/Shreyash348)

## Features
- AI Mode: upload/capture a leaf photo and get disease identification with treatment advice through an AI chat interface (vision API)
- Live weather using OpenWeather API (city search + current-location weather)
- IoT control: Blynk-based water pump and shelter control with live data screens
- Shopping mart for farm inputs: cart, checkout and order history
- Firebase Authentication (login/register), SQLite local database
- English / Hindi / Marathi-friendly UI flow, settings screen

## Tech Stack
Java, Android Studio, Firebase Auth, Firestore, Realtime Database, Blynk IoT, OpenWeather API, AI Vision API, OkHttp, Volley, SQLite, Google Maps / Places, TensorFlow Lite, MPAndroidChart

## How to Run
1. Clone this repository and open the project root in **Android Studio**.
2. Let Gradle sync finish, then run the app on an emulator or physical device.
3. Add your own keys before building - search the code for YOUR_KEY_HERE: OpenRouter key in AIModeActivity, OpenWeather key in WeatherActivity / WelcomeActivity, Blynk token in PumpControlActivity / LiveDataActivity, Google Maps key in CheckoutActivity. Place your Firebase google-services.json in app/ (not committed). Root project folder is SmartFarmingApp/SmartFarmingApp in the original workspace; this repo contains that Android project at its root.

## Project Structure
- app/ - Android application module (source, resources, manifest)
- Gradle wrapper and build scripts are at the repository root


- Published paper: 'Smart Farming System: IoT-Based Farm Automation with Mobile Control', International Journal of Versatile Research and Analysis (IJVRA), Vol. 4 Issue 3, March 2026, Paper ID: IJVRA2603592 (Impact Factor 9.12 as stated on certificate).

## Author
**Shreyash Patil** - Android Developer (Java / Kotlin), B.E. Information Technology student.
GitHub: [@Shreyash348](https://github.com/Shreyash348) - Email: patilshreyash0701@gmail.com

---
*Part of my GitHub portfolio - main projects are pinned on my profile; small apps are labelled Side Project / Self Learning.*
