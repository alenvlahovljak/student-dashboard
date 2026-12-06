package ba.unze.demo.controllers;

import ba.unze.demo.StudentDashboardApplication;
import ba.unze.demo.model.LoginModel;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.io.IOException;

public class DashboardController {
    @FXML private Label welcomeLabel;
    @FXML private Label errorLabel;

    private LoginModel loginModel;
    private StudentDashboardApplication application;

    public void setModel(LoginModel loginModel) {
        this.loginModel = loginModel;
        welcomeLabel.setText("Welcome, " + loginModel.getCurrentUsername() + "!");
    }

    public void setApplication(StudentDashboardApplication application) {
        this.application = application;
    }

    @FXML
    private void handleLogout() {
        try {
            application.showLogin();
            loginModel.signOut();
        } catch (IOException exception) {
            errorLabel.setText("The login screen could not be opened.");
            exception.printStackTrace();
        }
    }
}
