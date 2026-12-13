# Exercise: Complete the Hibernate migration

Login already reads users through Hibernate. Registration still saves them with JDBC. Make registration use Hibernate while keeping the same behavior for the student.

Your result should satisfy these checks:

- A new student is saved in the existing `users` table and can log in afterward.
- The stored password is a BCrypt hash; it is never included in the `User` shown on screen.
- A duplicate username or index number shows the existing duplicate message. An unrelated database failure is reported as an error.
- No direct JDBC connection code is needed by the finished application.

Use `UserEntity`, `HibernateUtil`, and the existing repository as your starting points. Decide how a database write should be completed safely. Keep the V1 and V2 Flyway migrations unchanged.

Try a new registration, a correct and incorrect login, and both duplicate cases. When you are done, compare your approach with `step-14`.
