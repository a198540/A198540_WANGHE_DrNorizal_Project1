# FitPulse - Smart Hydration Tracker (Project 1)

- **Student Name:** Wang He
- **Matric Number:** A198540
- **Instructor:** Dr. Norizal
- **SDG Theme:** SDG 3: Good Health and Well-being

## Project Description
FitPulse is a Jetpack Compose Android application that helps users track their daily water intake against a personal daily goal. Project 1 focuses on a multi-screen UI where state is shared between screens through a ViewModel.

## Key Features
- 5 screens: Welcome, Input, Dashboard, History, and Advice.
- Navigation Compose routes with a top app bar and back navigation.
- ViewModel + StateFlow keeps the user's name and water logs alive across screens.
- Dynamic progress: the dashboard shows total water logged and whether the daily goal is reached.
- Material 3 dark theme with an SDG 3 green colour scheme.

## Setup Instructions
1. Clone this repository:
   `git clone https://github.com/a198540/A198540_WANGHE_DrNorizal_Project1.git`
2. Open the project in Android Studio (Ladybug or newer).
3. Sync Gradle and run the app on an emulator or a physical device (API 24+).
