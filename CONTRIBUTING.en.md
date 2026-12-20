# Contributing to UNS App

We welcome and appreciate contributions to **UNS App**! Please follow these guidelines to ensure smooth review and integration.

---

## 🛠 1. Development Setup
1. Clone the repository.
2. Open the project in **Android Studio** (Narwhal / Jellyfish or newer with KMP support).
3. Ensure **JDK 17** or newer is installed.
4. Run a successful **Gradle Sync**.

---

## 🌿 2. Git Workflow
1. Create a feature or bugfix branch from `main`:
   ```bash
   git checkout -b feature/your-feature-name
   or
   git checkout -b fix/issue-description
   ```
2. Write clean, documented code following the project's Clean Architecture & MVI patterns.
3. Verify that the project builds successfully without errors:
   ```bash
   ./gradlew build
   ```

---

## 💬 3. Pull Requests
1. Clearly describe the changes introduced in your PR.
2. Reference any related issues or feature specifications.
3. Request a code review from the maintenance team.
