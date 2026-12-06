package ba.unze.demo.controllers;

import ba.unze.demo.StudentDashboardApplication;
import ba.unze.demo.model.LoginModel;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

public class LoginController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;

    private LoginModel loginModel;
    private StudentDashboardApplication application;

    public void setModel(LoginModel loginModel) {
        this.loginModel = loginModel;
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
        if (loginModel.authenticate(username, password)) {
            try {
                application.showDashboard();
            } catch (IOException exception) {
                loginModel.signOut();
                messageLabel.setText("The dashboard could not be opened.");
                exception.printStackTrace();
            }
        } else {
            messageLabel.setText("Incorrect username or password.");
        }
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
