package ba.unze.demo.db;

import ba.unze.demo.model.User;
import org.hibernate.Session;
import org.hibernate.Transaction;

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
                                 String passwordHash) {
        // The entity represents the new row; Hibernate maps its fields to SQL columns.
        UserEntity student = new UserEntity(firstName, lastName, username, indexNumber, passwordHash, "STUDENT");
        try (Session session = HibernateUtil.sessionFactory().openSession()) {
            // Writes need a transaction so the change can be committed or rolled back.
            Transaction transaction = session.beginTransaction();
            try {
                // persist saves the entity; commit makes the change permanent.
                session.persist(student);
                transaction.commit();
                return true;
            } catch (RuntimeException exception) {
                // Do not leave a failed write transaction open.
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                // PostgreSQL reports a duplicate username or index number as SQLSTATE 23505.
                if (isDuplicate(exception)) {
                    return false;
                }
                throw exception;
            }
        }
    }

    private boolean isDuplicate(Throwable exception) {
        // Hibernate wraps the JDBC error, so inspect its causes for PostgreSQL's code.
        for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sql && "23505".equals(sql.getSQLState())) {
                return true;
            }
        }
        return false;
    }

    /** Data needed by authentication: a public user and its private password hash. */
    public record StoredUser(User user, String passwordHash) {
    }
}
