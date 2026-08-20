# EduLink

EduLink is a modern Android application designed to facilitate peer-to-peer learning among students. It provides a platform for sharing study materials, finding tutoring, and testing knowledge through interactive quizzes.

## 🚀 Features

### 📚 Digital Library (Materials)
*   **Share & Discover**: Upload and browse study materials shared by fellow students.
*   **Document Scanner**: Built-in functionality to scan physical documents, crop pages, and automatically convert them into high-quality PDFs.
*   **File Support**: Support for PDF and image formats with integrated preview capabilities.

### 🤝 Tutoring & Collaboration
*   **Offers & Requests**: Create tutoring offers if you want to teach, or post requests if you need help.
*   **Smart Filtering**: Filter by subject, price, date range, and whether the session is online or in-person.
*   **Booking System**: Direct booking of tutoring sessions with built-in calendar support.

### 🧠 Interactive Quizzes
*   **Knowledge Testing**: Take quizzes across various categories and difficulty levels.
*   **Quiz Creator**: Build your own quizzes to help others learn.
*   **Performance Tracking**: Detailed history and score analysis to track your learning progress.

### 👤 Profile & Analytics
*   **Activity Dashboard**: Overview of your uploaded materials, tutoring history, and quiz results.
*   **Reputation System**: Build your profile as a trusted tutor or contributor.

---

## 🛠 Tech Stack

*   **UI**: [Jetpack Compose](https://developer.android.com/jetpack/compose) - Modern declarative UI toolkit.
*   **Architecture**: Clean Architecture principles with a feature-based structure.
*   **Dependency Injection**: [Hilt](https://developer.android.com/training/dependency-injection/hilt-android).
*   **Backend**: [Firebase](https://firebase.google.com/) (Authentication & Firestore).
*   **Concurrency**: Kotlin Coroutines & Flow.
*   **Navigation**: Jetpack Compose Navigation.
*   **Build System**: Kotlin DSL Gradle Files.

---

## 📂 Project Structure

The project follows a feature-based organization to ensure scalability and maintainability:

```text
cz.muni.fi.pv239
├── core            # Shared logic, DI modules, and common utilities
├── features        # Feature-specific modules
│   ├── auth        # Login, Registration, and Session management
│   ├── home        # Dashboard and app overview
│   ├── materials   # Digital library and scanning logic
│   ├── tutoring    # Tutoring marketplace and booking
│   └── quizzes     # Quiz management and execution
└── ui              # Shared UI components, theme, and styling
```

---

## ⚙️ Getting Started

### Prerequisites
*   Android Studio Ladybug or newer.
*   JDK 17+.
*   A `google-services.json` file in the `app/` directory (for Firebase features).

### Installation
1.  Clone the repository:
    ```bash
    git clone https://github.com/xborcov/edulink.git
    ```
2.  Open the project in Android Studio.
3.  Sync Gradle and run the `:app` module.

---

## 📝 License

This project is developed as part of a university course (PV239). All rights reserved to the authors.
