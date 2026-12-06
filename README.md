# Student Dashboard

This cumulative snapshot adds the database layer. The current UI still has its classroom test login. Step 4 connects registration; Steps 5 and 6 extend registration with a student index number.

## Requirements and connection

Use JDK 25, Maven, and a Neon PostgreSQL database. Copy .env.example to .env, paste the full direct Neon connection string into DATABASE_URL, and run source .env on macOS/Linux or . .\scripts\load-neon.ps1 in Windows PowerShell. In IntelliJ IDEA, set DB_URL, DB_USER, and DB_PASSWORD in the run configuration. Use the direct connection from Neon Console > Connect with ?sslmode=require. Keep the real values out of Git.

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

The V1 migration creates users and Flyway records it in flyway_schema_history.

## Backend

`DBConnection` reads the JDBC URL and credentials from the environment. `UserRepository` follows the Repository pattern: it keeps the SQL for finding and inserting users in one place. `AuthService` is the service layer: it uses the repository and BCrypt to register or authenticate a user. The database UNIQUE constraint rejects duplicate usernames, and the repository turns that case into `false` for the UI. `User` is an immutable Java record for screen data; a record is a Java language feature, not a design pattern. The Java package remains `ba.unze.demo`.
