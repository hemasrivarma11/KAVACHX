# CyberQuest VAPT Interview Lab

An offline Android interview-practice app for the supplied VAPT question bank.

## Included

- 2,500 distinct interview prompts, categorized across 13 VAPT and security areas.
- Revised concise answers, with category-aware validation, evidence, reporting, and remediation guidance.
- Search across prompts, answers, topics, and categories.
- Expand-to-reveal answer cards, saved questions, and shuffled practice order.
- Local question data in `app/src/main/assets/questions.json`; the app works without a backend or network connection.

The original document repeated a small set of question patterns and generic answers. The app keeps the 2,500-entry count while rewriting each prompt and answer. Foundational definitions retain the source meaning; practical guidance emphasizes authorization, safe validation, evidence handling, and retesting.

## Open in Android Studio

Open this folder as a project. Install the Android SDK Platform 37 and Android SDK Build-Tools through SDK Manager if prompted. The project includes the Gradle 9.3.1 wrapper and uses JDK 17, Android Gradle Plugin 9.1.1, and AGP's built-in Kotlin support with the Compose compiler plugin 2.2.10. Gradle sync will resolve the Android and Compose dependencies. The target SDK remains 35, so compiling against API 37 does not opt the app into API 37 runtime behavior.

The authoring environment has Android Studio installed, but no Android SDK, so an APK could not be built here. After installing the SDK, run `gradlew.bat assembleDebug` on Windows to build the debug APK.
