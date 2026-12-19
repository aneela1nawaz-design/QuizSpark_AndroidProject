markdown
# QuizSpark
A trivia quiz app for Android. Questions come live from the Open Trivia
Database API;
scores are saved to Firebase Cloud Firestore and shown in a personal history.
## Features
- Choose a category (loaded from the API), difficulty and number of questions
- Answer multiple-choice questions with instant right/wrong feedback
- Save your score to the cloud and view or delete past results
- Loading indicators, error messages with retry, empty states, name
  validation
## Tech
Kotlin, Jetpack Compose, Navigation Compose, MVVM (ViewModel + Repository),
Coroutines + StateFlow, Retrofit + Gson, Firebase Cloud Firestore, Firebase
Anonymous Auth
## API
Open Trivia Database - https://opentdb.com (no API key needed)
- GET https://opentdb.com/api
  _
  category.php
- GET https://opentdb.com/api.php?
  amount=10&category=9&difficulty=easy&type=multiple
## Setup
1. Clone the repo and open it in Android Studio.
2. Create a Firebase project and add an Android app with package
   `
   com.example.quizspark`
   .
3. Download `
google-services.json
` into the
   `
   app/` folder.
4. In Firebase Console enable Firestore Database and Authentication >
   Anonymous.
   Page 36 of 37
5. Paste the rules from
   `firestore.rules
   ` into Firestore > Rules and publish.
6. Sync Gradle and run on an emulator or device with internet.
## Architecture
UI (Compose screens) -> ViewModel (StateFlow) -> Repository -> Retrofit /
Firestore