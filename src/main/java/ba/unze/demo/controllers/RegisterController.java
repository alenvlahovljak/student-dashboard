package ba.unze.demo.controllers;

import ba.unze.demo.StudentDashboardApplication;
import ba.unze.demo.service.AuthService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;
import org.hibernate.HibernateException;

public class RegisterController {
    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField usernameField;
    @FXML private TextField indexNumberField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label messageLabel;

    private StudentDashboardApplication application;
    private AuthService authService;

    public void setApplication(StudentDashboardApplication application) {
        this.application = application;
    }

    public void setAuthService(AuthService authService) {
        this.authService = authService;
    }

    @FXML
    private void handleRegister() {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String username = usernameField.getText().trim();
        String indexNumber = indexNumberField.getText().trim();
        String password = passwordField.getText();
        String confirmation = confirmPasswordField.getText();

        if (firstName.isBlank() || lastName.isBlank() || username.isBlank() || indexNumber.isBlank()
                || password.isBlank() || confirmation.isBlank()) {
            messageLabel.setText("Complete every field.");
            return;
        }
        if (indexNumber.length() > 20) {
            messageLabel.setText("Index number must be at most 20 characters.");
            return;
        }
        if (password.length() < 8) {
            messageLabel.setText("Password must contain at least 8 characters.");
            return;
        }
        if (!password.equals(confirmation)) {
            messageLabel.setText("Passwords do not match.");
            return;
        }
        try {
            if (!authService.registerStudent(firstName, lastName, username, indexNumber, password)) {
                messageLabel.setText("That username or index number is already taken.");
                return;
            }
            application.showLogin();
        } catch (HibernateException | IllegalStateException exception) {
            // Hibernate reports database errors; missing DB settings cause IllegalStateException.
            messageLabel.setText("The database is unavailable. Check your connection settings.");
            exception.printStackTrace();
        } catch (IOException exception) {
            messageLabel.setText("Account created, but the login screen could not be opened.");
            exception.printStackTrace();
        }
    }

    @FXML
    private void handleBack() {
        try {
            application.showLogin();
        } catch (IOException exception) {
            messageLabel.setText("The login screen could not be opened.");
            exception.printStackTrace();
        }
    }
}
