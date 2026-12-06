# Task 2: Connect database login

Start from `step-7` after applying V1 and V2 to your own Neon database branch. Register a student first. The repository and `AuthService.authenticate()` already perform the database lookup and BCrypt password check. Connect those prepared pieces to the login screen:

1. In `StudentDashboardApplication.showLogin()`, pass the existing `authService` to the new `LoginController` with `controller.setAuthService(authService)`.
2. In `LoginController.authenticateStudent()`, replace `Optional.empty()` with `authService.authenticate(username, password)`. Keep the existing `SQLException` handling and the `Optional<User>` success/invalid-credentials branches in `handleLogin()`.
3. Run the app. Log in with the student you registered and confirm that the dashboard greets that username. Try a wrong password and an unknown username; both should show the same invalid-credentials message. The old classroom `admin / admin` pair is no longer a built-in account.

Trace the path aloud: form -> `LoginController` -> `AuthService` -> `UserRepository` -> PostgreSQL, then `User` -> dashboard. The database stores only the BCrypt hash, and `User` does not contain it. Compare with `step-8` after your attempt.
