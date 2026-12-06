package ba.unze.demo.controllers;

import ba.unze.demo.StudentDashboardApplication;
import ba.unze.demo.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.io.IOException;

public class DashboardController {
    @FXML private Label welcomeLabel;
    @FXML private Label messageLabel;

    private StudentDashboardApplication application;

    public void setUser(User user) {
        welcomeLabel.setText("Welcome, " + user.fullName() + "!");
    }

    public void setApplication(StudentDashboardApplication application) {
        this.application = application;
    }

    @FXML
    private void handleLogout() {
        try {
            application.showLogin();
        } catch (IOException exception) {
            messageLabel.setText("The login screen could not be opened.");
            exception.printStackTrace();
        }
    }
}
