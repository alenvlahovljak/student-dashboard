# Task 3: Add sign-out to the dashboard

Start from `step-10`. The student can register, log in with the stored BCrypt password hash, and see a welcome message with first and last name. The simplified dashboard has no sign-out button yet. Add it yourself:

1. In `dashboard.fxml`, add a **Sign out** button with `onAction="#handleLogout"`. Add a `Label` with `fx:id="messageLabel"` for navigation errors. Keep `global.css` and the existing layout style.
2. In `DashboardController`, add a `StudentDashboardApplication` field and a `setApplication(...)` method. Add an `@FXML handleLogout()` method that calls `application.showLogin()`. Handle `IOException` by setting `messageLabel` to a useful error and logging the exception, following the pattern in `RegisterController`.
3. In `StudentDashboardApplication.showDashboard(User user)`, pass `this` to the dashboard controller along with the `User`. The controller needs the application reference to change scenes.
4. Run the app, log in as a registered student, select **Sign out**, and confirm that the login screen appears. Log in again to confirm the flow still works.

There is no shared session manager in this exercise: replacing the dashboard scene discards that controller and its `User` reference. The password hash stays in the database and is never shown on the dashboard. This branch contains the task starter; students implement the solution in their own exercise branch.
