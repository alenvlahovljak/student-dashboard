package ba.unze.demo.db;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A database row for Hibernate; the screen-facing User record stays separate. */
// @Entity makes this class persistent; @Table names the existing SQL table.
@Entity
@Table(name = "users")
public class UserEntity {
    // @Id marks the primary key; PostgreSQL generates it when a row is inserted.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @Column links camelCase fields to Flyway columns; lengths match V1 and V2.
    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "username", nullable = false, unique = true, length = 100)
    private String username;

    @Column(name = "index_number", unique = true, length = 20)
    private String indexNumber;

    // Only this database entity holds the hash; the User passed to screens does not.
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "role", nullable = false, length = 20)
    private String role;

    protected UserEntity() {
        // Hibernate calls this constructor when loading a row.
    }

    public UserEntity(String firstName, String lastName, String username, String indexNumber,
                      String passwordHash, String role) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.indexNumber = indexNumber;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public Long getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getUsername() { return username; }
    public String getIndexNumber() { return indexNumber; }
    public String getPasswordHash() { return passwordHash; }
    public String getRole() { return role; }
}
