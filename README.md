# Student Dashboard

A JavaFX application for registering students, signing in, viewing a personal welcome, and signing out. It uses JDK 25, Maven, FXML, Neon PostgreSQL, Flyway, Hibernate ORM, and BCrypt. The `main` branch contains the completed Step 15 application.

## Teaching steps

Each `step-N` branch is a cumulative snapshot. Exercise starters deliberately leave work for students; compare them with the following solution branch after trying the task.

| Branch | What changes |
| --- | --- |
| `step-1` | Start with the JavaFX login and dashboard screens and classroom test credentials. |
| `step-2` | Configure Neon PostgreSQL and add V1, which creates the `users` table. |
| `step-3` | Add a JDBC connection, a user repository, a screen-facing `User` record, and BCrypt authentication logic. |
| `step-4` | Add the registration screen, validation, and database insert. Login still uses the classroom check. |
| `step-5` | Exercise starter: add a student index number. |
| `step-6` | Add V2 and complete the index-number field through the registration layers. |
| `step-7` | Exercise starter: connect the prepared database authentication service to Login. |
| `step-8` | Complete database login; hardcoded credentials are no longer accepted. |
| `step-9` | Greet the signed-in student by first and last name. |
| `step-10` | Exercise starter: add dashboard sign-out. |
| `step-11` | Complete sign-out to a fresh Login screen. |
| `step-12` | Introduce Hibernate for the login lookup; registration still uses JDBC. |
| `step-13` | Exercise starter: migrate registration to Hibernate. |
| `step-14` | Complete Hibernate registration and remove the remaining JDBC connection class. |
| `step-15` | Build and validate Hibernate during application startup, before showing Login. |

## Set up Neon and environment variables

1. Use **JDK 25**. The project includes `mvnw`, `mvnw.cmd`, and `.mvn/wrapper` so everyone uses the Maven version selected by the project. Keep these wrapper files in Git; they are build tools, not generated output.
2. Create a Neon PostgreSQL project. In **Connect**, choose the database and role and turn **Connection pooling off** for a direct connection. Copy the full URL in this shape: `postgresql://ROLE:PASSWORD@HOST/DATABASE?sslmode=require`.
3. Copy `.env.example` to `.env` beside `pom.xml`. Replace the `DATABASE_URL` example with your own Neon URL. Keep the quotes. `.env` is ignored by Git because it contains your password; never commit or share it. `.env.example` is safe to commit.
4. The `.env` file derives `DB_URL`, `DB_USER`, and `DB_PASSWORD` for the application. It also sets `FLYWAY_URL`, `FLYWAY_USER`, and `FLYWAY_PASSWORD` to the same database for migrations. A JDBC URL starts with `jdbc:postgresql://`; the original Neon URL starts with `postgresql://`.

The IntelliJ **Database** window is a separate connection for inspecting tables. It does not set the JavaFX application's environment variables. To add that data source, choose **Database → + → Data Source → PostgreSQL**, download the driver if prompted, and enter the host, port, database, role, and password from Neon. Use `jdbc:postgresql://HOST:5432/DATABASE?sslmode=require` in its URL field. Test the connection and inspect `public.users` and `public.flyway_schema_history` after migrating. [JetBrains PostgreSQL guide](https://www.jetbrains.com/help/idea/postgresql.html).

To run from IntelliJ, open **Run → Edit Configurations → Launcher → Environment variables** and set the same `DB_URL`, `DB_USER`, and `DB_PASSWORD` derived from your Neon URL. The Run Configuration and Flyway must point to the same Neon branch and database.

## Apply database migrations

V1 creates `users` with the student's name, unique username, password hash, and role. V2 adds a unique `index_number` column; it is nullable so older rows remain valid. Flyway records applied versions in `flyway_schema_history`. Do not edit a migration that has already been applied.

From the project directory on macOS/Linux:

~~~sh
source .env
./mvnw flyway:info
./mvnw flyway:migrate
./mvnw flyway:info
./mvnw javafx:run
~~~

On Windows PowerShell:

~~~powershell
. .\scripts\load-neon.ps1
.\mvnw.cmd flyway:info
.\mvnw.cmd flyway:migrate
.\mvnw.cmd flyway:info
.\mvnw.cmd javafx:run
~~~

The first `flyway:info` shows pending scripts; `flyway:migrate` applies them; the final `flyway:info` confirms the result. Keep the same terminal open for these commands. Hibernate uses `validate`: it checks the existing table at startup but does not create it or apply migrations. Run V1 and V2 before launching the completed app.

## How the completed app works

### Startup

`Launcher` starts `StudentDashboardApplication`. Its `init()` calls `HibernateUtil.sessionFactory()` before the JavaFX window opens. The shared `SessionFactory` reads the `DB_` variables, connects to Neon, and validates the `UserEntity` mapping against `users`. A missing column such as `index_number`, or an unavailable database, stops startup with an error. `start()` then opens Login; `stop()` closes the factory. This moves the first connection wait to application launch rather than making the connection faster.

### Registration

`register.fxml` sends input to `RegisterController`. It rejects blank fields, index numbers longer than 20 characters, passwords shorter than eight characters, and mismatched password confirmation. `AuthService.registerStudent()` hashes the password with BCrypt. `UserRepository.insertStudent()` saves a `UserEntity` inside a Hibernate transaction. A duplicate username or index number returns `false` so the controller can show the duplicate message; other database errors remain errors. Successful registration returns to Login.

### Login and dashboard

`LoginController` rejects empty username or password, then calls `AuthService.authenticate()`. The service asks `UserRepository.findByUsername()` for the matching row. The repository opens a short-lived Hibernate `Session` and runs a parameterized HQL query. It returns `StoredUser`: a `User` for the screen plus a separate password hash for verification. The hash is never part of the screen-facing `User` record.

`AuthService` uses `BCrypt.checkpw(enteredPassword, storedHash)`. A match returns `Optional<User>`; an unknown username or wrong password returns an empty optional and the same generic error message. The app passes the authenticated `User` to `DashboardController`, which shows `user.fullName()`. **Sign out** replaces the dashboard with a fresh Login scene. There is no global `UserSession` in this lesson.

## Where to look in the code

| File | Responsibility |
| --- | --- |
| `src/main/java/ba/unze/demo/StudentDashboardApplication.java` | JavaFX lifecycle and scene entry points. |
| `src/main/java/ba/unze/demo/SceneManager.java` | Reusable FXML loading and scene switching. |
| `src/main/java/ba/unze/demo/controllers/` | Login, registration, and dashboard actions and messages. |
| `src/main/java/ba/unze/demo/service/AuthService.java` | Coordinates password hashing/checking and repository calls. |
| `src/main/java/ba/unze/demo/db/UserRepository.java` | Repository boundary for finding and saving users through Hibernate. |
| `src/main/java/ba/unze/demo/db/UserEntity.java` | Hibernate mapping to the Flyway-managed `users` table, including the private hash. |
| `src/main/java/ba/unze/demo/model/User.java` | Immutable, password-free data passed to the dashboard. |
| `src/main/resources/db/migration/` | V1 and V2 SQL migrations owned by Flyway. |

The repository pattern still separates database access from controllers. Hibernate replaces hand-written JDBC operations inside the repository; it does not replace the repository's role in the design.
