package ba.unze.demo.db;

import ba.unze.demo.model.User;
import org.hibernate.Session;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Optional;

/** Repository pattern: keeps database access for user records in one place. */
public class UserRepository {
    public Optional<StoredUser> findByUsername(String username) {
        // A Session is one short database interaction; try-with-resources closes it.
        try (Session session = HibernateUtil.sessionFactory().openSession()) {
            // HQL names the Java entity and field, not the SQL table and column.
            return session.createQuery("from UserEntity where username = :username", UserEntity.class)
                    // Binding a parameter keeps the username out of the HQL text.
                    .setParameter("username", username)
                    .uniqueResultOptional()
                    .map(entity -> {
                        // Convert the database entity to a User without its password hash.
                        User user = new User(entity.getId(), entity.getFirstName(), entity.getLastName(),
                                entity.getUsername(), entity.getIndexNumber(), entity.getRole());
                        return new StoredUser(user, entity.getPasswordHash());
                    });
        }
    }

    public boolean insertStudent(String firstName, String lastName, String username, String indexNumber,
                                 String passwordHash)
            throws SQLException {
        // Student task: migrate this remaining JDBC write to a Hibernate Session and transaction.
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
