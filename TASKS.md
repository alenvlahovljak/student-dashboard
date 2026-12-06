# Task 1: Add a student index number

Start from `step-5`, which has the working registration form from Step 4. Complete the migration and registration path yourself. Do not edit `V1__create_users_table.sql`, and do not look at the `step-6` solution until you have tried the task.

1. Create `src/main/resources/db/migration/V2__add_index_number_to_users.sql`. Add a nullable `index_number VARCHAR(20)` column to `users` and enforce uniqueness for non-null index numbers. The column stays nullable so accounts registered before V2 remain valid. An index number is text: it may contain leading zeroes or separators.
2. Run `flyway:info`, `flyway:migrate`, then `flyway:info` against your own Neon branch. Confirm that V2 is applied and that older rows have `NULL` in `index_number`.
3. In `register.fxml`, add an **Index number** label and a `TextField` with `fx:id="indexNumberField"`, matching the existing style.
4. In `RegisterController`, read and trim the new field, require it, reject values longer than 20 characters, and pass it to `AuthService.registerStudent()`.
5. Pass `indexNumber` through `AuthService` to `UserRepository.insertStudent()`. Add it to the INSERT columns and bind it with a prepared-statement placeholder. Update `User` and `findByUsername()` so the record also carries the value.
6. A duplicate username or index number violates a UNIQUE constraint (SQLSTATE `23505`). Keep the repository's `false` result and change the form message so it covers either duplicate.

Register one new student and inspect the `users` row in IntelliJ: it should contain the entered index number and a BCrypt password hash. Try a blank index number, a value longer than 20 characters, and a duplicate index number. The classroom `admin / admin` login is still unchanged in this exercise.

**macOS/Linux:** `source .env`, then `./mvnw flyway:info`, `./mvnw flyway:migrate`, and `./mvnw flyway:info`.

**Windows PowerShell:** `. .\scripts\load-neon.ps1`, then `.\mvnw.cmd flyway:info`, `.\mvnw.cmd flyway:migrate`, and `.\mvnw.cmd flyway:info`.
