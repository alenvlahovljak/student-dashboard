# Student Dashboard

This snapshot adds the database connection and the first schema migration. Login still uses the classroom credentials admin / admin.

## Requirements

JDK 25, Maven, and a Neon PostgreSQL database. The Maven wrapper is included. The Java package remains ba.unze.demo.

## Database setup

Create a Neon project and open Connect. Select the branch, database, and role; turn Connection pooling off. Copy the full connection string into the private .env file as instructed by .env.example. Keep the string out of Git.

Copy .env.example to .env and paste the entire direct postgresql:// connection string from Neon Connect into DATABASE_URL. In macOS/Linux, run source .env. In Windows PowerShell, run . .\scripts\load-neon.ps1 to read the same .env file. In IntelliJ IDEA, set the derived DB_URL, DB_USER, and DB_PASSWORD in the run configuration.

Use the direct Neon host with ?sslmode=require in DB_URL; verify the remote connection before class.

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

Flyway creates the users table from V1__create_users_table.sql and records the version in flyway_schema_history. On a hosted service, the database usually exists already; this migration creates the table inside it.

## Run

Run ./mvnw javafx:run, or launch ba.unze.demo.Launcher from IntelliJ IDEA.
