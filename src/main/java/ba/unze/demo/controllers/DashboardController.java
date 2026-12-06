package ba.unze.demo.controllers;

import ba.unze.demo.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class DashboardController {
    @FXML private Label welcomeLabel;

    public void setUser(User user) {
        welcomeLabel.setText("Welcome, " + user.fullName() + "!");
    }
}
