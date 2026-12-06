# Student Dashboard

This classroom app uses Neon PostgreSQL for student registration, BCrypt for password hashes, and Flyway for schema changes. The login still uses the classroom `admin / admin` check through Step 6. Step 5 gives students an index-number exercise; Step 6 shows its solution.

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

The V1 migration creates the users table, and V2 adds the student index-number column. Run ./mvnw javafx:run to open the application. No default student account is inserted. Register a student and inspect the new row in IntelliJ. The classroom `admin / admin` login still works.

## Flow

`LoginController` keeps the classroom `admin / admin` check. The **Create an account** link opens `register.fxml`; `RegisterController` validates fields and uses `AuthService.registerStudent()` to save a BCrypt hash in Neon. The form returns to login after success. The registered account is saved, but the classroom login still accepts only `admin / admin`. `SceneManager` centralizes scene loading. This branch contains the completed index-number exercise from `step-5`.

## Index-number solution

Run Flyway again to apply `V2__add_index_number_to_users.sql` before registering students with this branch. V2 adds a nullable, unique `index_number` column, so earlier rows remain valid. The form requires an index number for new registrations; `RegisterController` passes it through `AuthService` to `UserRepository`, and `User` carries it when read back. The duplicate message covers either unique field. The classroom login remains `admin / admin`.
