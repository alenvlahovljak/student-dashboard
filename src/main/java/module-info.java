module ba.unze.demo {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.postgresql.jdbc;
    requires jbcrypt;

    opens ba.unze.demo to javafx.fxml;
    opens ba.unze.demo.controllers to javafx.fxml;
    exports ba.unze.demo;
}
