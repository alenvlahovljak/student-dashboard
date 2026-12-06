package ba.unze.demo.model;

/** Immutable user model passed to screens; it never contains a password hash. */
public record User(long id, String firstName, String lastName, String username, String indexNumber, String role) {
    public String fullName() {
        return firstName + " " + lastName;
    }
}
