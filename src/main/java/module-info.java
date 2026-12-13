module ba.unze.demo {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.naming;
    requires org.postgresql.jdbc;
    requires jbcrypt;
    // Jakarta Persistence supplies @Entity, @Id, and @Column; Hibernate implements them.
    requires jakarta.persistence;
    requires org.hibernate.orm.core;

    opens ba.unze.demo to javafx.fxml;
    opens ba.unze.demo.controllers to javafx.fxml;
    // Hibernate needs reflective access to the entity fields and constructor.
    opens ba.unze.demo.db to org.hibernate.orm.core;
    exports ba.unze.demo;
}
