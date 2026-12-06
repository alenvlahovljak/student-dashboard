# Student Dashboard

This is the completed Student Dashboard. Students can register with an index number, log in with a BCrypt-verified password, see a full-name welcome, and sign out. Registration uses Neon PostgreSQL and V1/V2 Flyway migrations. The logout exercise starts at `step-10`; `step-11` and `main` contain its solution.

## Setup

Use JDK 25. Create a Neon project and open Connect. Turn Connection pooling off, then paste the full connection string into DATABASE_URL in .env as shown in .env.example. On macOS/Linux run source .env; in Windows PowerShell run . .\scripts\load-neon.ps1. Configure the same DB_URL, DB_USER, and DB_PASSWORD in IntelliJ IDEA if launching there.

## View the Neon database in IntelliJ IDEA

The **Database** tool window is for inspecting data. Its connection does not set environment variables for the JavaFX app.

1. Open **Database**, click **+** > **Data Source** > **PostgreSQL**. In the dialog shown in class, click **Download** if the PostgreSQL driver says **Not downloaded**. Leave **Connection type** on **default**.
2. In Neon **Connect**, select the same branch, database, and role used in `.env`, with Connection pooling off. Read its direct URL as `postgresql://ROLE:PASSWORD@HOST/DATABASE?sslmode=require`.
3. Replace IntelliJ's local values:

| IntelliJ field | Value from Neon |
| --- | --- |
| Host | `HOST`, not `localhost` |
| Port | `5432`, unless Neon shows another port |
| User | `ROLE` |
| Password | `PASSWORD` |
| Database | `DATABASE`, not necessarily the project name |
| URL | `jdbc:postgresql://HOST:5432/DATABASE?sslmode=require` |

Keep the user and password in their own fields. The URL starts with `jdbc:`, contains no credentials, and must name the same host and database because IntelliJ's URL field overrides the fields above. Click **Test Connection**, then **OK**. After running Flyway, refresh the data source and look under `public` > **Tables** for `users` and `flyway_schema_history`.

To run the JavaFX app directly in IntelliJ, also open **Run** > **Edit Configurations** > **Launcher** > **Environment variables**. Set `DB_URL` to the same JDBC URL, `DB_USER` to the role, and `DB_PASSWORD` to the password. This Run Configuration is separate from the Database data source. [JetBrains PostgreSQL guide](https://www.jetbrains.com/help/idea/postgresql.html).

## Run database migrations

From the project directory, use the block for your terminal after adding your Neon connection string to `.env`.

macOS/Linux:

~~~sh
source .env
./mvnw flyway:info
./mvnw flyway:migrate
./mvnw flyway:info
~~~

Windows PowerShell:

~~~powershell
. .\scripts\load-neon.ps1
.\mvnw.cmd flyway:info
.\mvnw.cmd flyway:migrate
.\mvnw.cmd flyway:info
~~~

The first `flyway:info` shows pending migrations. `flyway:migrate` applies them; the final `flyway:info` confirms their status. Keep the same terminal open so Flyway can read the values loaded from `.env`.

V1 creates the users table, and V2 adds the student index-number column. Run `./mvnw javafx:run` to open the application. Register a student and inspect the new row in IntelliJ. Log in with the registered account after the migration and registration checks.

## Flow

`RegisterController` saves students through `AuthService`. `AuthService.authenticate()` loads the stored BCrypt hash through `UserRepository` and returns `Optional<User>`. `StudentDashboardApplication.showLogin()` passes the service to `LoginController`. A matching `User` opens the dashboard, which displays `user.fullName()`. The **Sign out** button calls `StudentDashboardApplication.showLogin()` through `DashboardController` and returns to a fresh login scene. `TASKS.md` contains the student assignment for the `step-10` starter.
