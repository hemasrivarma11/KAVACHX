# CyberQuest VAPT Interview Lab

An offline Android interview-practice app for the supplied VAPT question bank.

## Included

- 2,500 distinct interview prompts and answers across 13 VAPT and security categories.
- A step-by-step lesson for every topic, with an animated assessment flow, memory hook, and guided practice check.
- Category-based practice scenarios and Easy, Medium, and Hard quizzes.
- Flip flashcards with persistent "remembered" and "review again" tracking.
- Searchable, copyable study notes; an offline mentor that searches the question bank; and voice playback plus optional speech recognition.
- Login and registration for on-device profiles, XP, streaks, lesson progress, and a light/dark theme switch.
- The supplied CyberQuest logo and a dark violet interface with cyan accents.
- Local question data in `app/src/main/assets/questions.json`; the learning bank works offline.

The original document repeated a small set of question patterns and generic answers. The app keeps the 2,500-entry count while rewriting each prompt and answer. Foundational definitions retain the source meaning; practical guidance emphasizes authorization, safe validation, evidence handling, and retesting. Profiles are local to one device: Firebase, cloud authentication, and generative AI are not configured in this repository.

## Open in Android Studio

Open this folder as a project. Install the Android SDK Platform 37 and Android SDK Build-Tools through SDK Manager if prompted. The project includes the Gradle 9.3.1 wrapper and uses JDK 17, Android Gradle Plugin 9.1.1, and AGP's built-in Kotlin support with the Compose compiler plugin 2.2.10. Gradle sync will resolve the Android and Compose dependencies. The target SDK remains 35, so compiling against API 37 does not opt the app into API 37 runtime behavior.

The authoring environment has Android Studio installed, but no Android SDK, so an APK could not be built here. After installing the SDK, run `gradlew.bat assembleDebug` on Windows to build the debug APK.
