package ba.unze.demo.service;

import ba.unze.demo.db.UserRepository;
import ba.unze.demo.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;
import java.util.Optional;

/** Service layer: coordinates user lookup and password hashing for the UI. */
public class AuthService {
    private final UserRepository users;

    public AuthService(UserRepository users) {
        this.users = users;
    }

    public Optional<User> authenticate(String username, String password) throws SQLException {
        // Load the stored hash, then check the entered password with BCrypt.
        Optional<UserRepository.StoredUser> stored = users.findByUsername(username);
        if (stored.isPresent() && BCrypt.checkpw(password, stored.get().passwordHash())) {
            return Optional.of(stored.get().user());
        }
        return Optional.empty();
    }

    public boolean registerStudent(String firstName, String lastName, String username, String indexNumber,
                                   String password)
            throws SQLException {
        // Save a one-way hash, never the entered password.
        String hash = BCrypt.hashpw(password, BCrypt.gensalt());
        // The repository returns false when the database rejects a duplicate username or index number.
        return users.insertStudent(firstName, lastName, username, indexNumber, hash);
    }
}
