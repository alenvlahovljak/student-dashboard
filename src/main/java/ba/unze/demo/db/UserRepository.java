package ba.unze.demo.db;

import ba.unze.demo.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/** Repository pattern: keeps the SQL for user records in one place. */
public class UserRepository {
    public Optional<StoredUser> findByUsername(String username) throws SQLException {
        String sql = "SELECT id, first_name, last_name, username, index_number, password_hash, role "
                + "FROM users WHERE username = ?";
        try (Connection connection = DBConnection.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            // Bind the username as a value instead of joining it into the SQL.
            statement.setString(1, username);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    return Optional.empty();
                }
                // Keep the password hash separate from the User shown on screen.
                User user = new User(
                        rows.getLong("id"),
                        rows.getString("first_name"),
                        rows.getString("last_name"),
                        rows.getString("username"),
                        rows.getString("index_number"),
                        rows.getString("role"));
                return Optional.of(new StoredUser(user, rows.getString("password_hash")));
            }
        }
    }

    public boolean insertStudent(String firstName, String lastName, String username, String indexNumber,
                                 String passwordHash)
            throws SQLException {
        String sql = "INSERT INTO users (first_name, last_name, username, index_number, password_hash, role) "
                + "VALUES (?, ?, ?, ?, ?, 'STUDENT')";
        try (Connection connection = DBConnection.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, firstName);
            statement.setString(2, lastName);
            statement.setString(3, username);
            statement.setString(4, indexNumber);
            statement.setString(5, passwordHash);
            statement.executeUpdate();
            return true;
        } catch (SQLException exception) {
            // PostgreSQL uses SQLSTATE 23505 for either unique constraint.
            if ("23505".equals(exception.getSQLState())) {
                return false;
            }
            throw exception;
        }
    }

    /** Data needed by authentication: a public user and its private password hash. */
    public record StoredUser(User user, String passwordHash) {
    }
}
