package ba.unze.demo.controllers;

import ba.unze.demo.LoginApplication;
import ba.unze.demo.model.LoginModel;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

public class LoginController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Label messageLabel;

    private LoginModel loginModel;
    private LoginApplication application;

    public void setModel(LoginModel loginModel) {
        this.loginModel = loginModel;
    }

    public void setApplication(LoginApplication application) {
        this.application = application;
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText();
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
}
