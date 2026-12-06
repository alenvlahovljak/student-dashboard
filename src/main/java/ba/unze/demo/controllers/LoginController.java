package ba.unze.demo.controllers;

import ba.unze.demo.StudentDashboardApplication;
import ba.unze.demo.model.User;
import ba.unze.demo.service.AuthService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

public class LoginController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;

    private AuthService authService;
    private StudentDashboardApplication application;

    public void setAuthService(AuthService authService) {
        this.authService = authService;
    }

    public void setApplication(StudentDashboardApplication application) {
        this.application = application;
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        if (username.isBlank() || password.isBlank()) {
            messageLabel.setText("Enter both username and password.");
            return;
        }
        try {
            Optional<User> user = authenticateStudent(username, password);
            if (user.isPresent()) {
                application.showDashboard(user.get());
            } else {
                messageLabel.setText("Incorrect username or password.");
            }
        } catch (SQLException | IllegalStateException exception) {
            messageLabel.setText("The database is unavailable. Check your connection settings.");
            exception.printStackTrace();
        } catch (IOException exception) {
            messageLabel.setText("The dashboard could not be opened.");
            exception.printStackTrace();
        }
    }

    private Optional<User> authenticateStudent(String username, String password) throws SQLException {
        // TODO Step 7: ask authService to check the username and password in Neon.
        return Optional.empty();
    }

    @FXML
    private void handleRegister() {
        try {
            application.showRegister();
        } catch (IOException exception) {
            messageLabel.setText("The registration screen could not be opened.");
            exception.printStackTrace();
        }
    }
}
