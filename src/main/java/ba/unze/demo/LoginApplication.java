package ba.unze.demo;

import ba.unze.demo.controllers.DashboardController;
import ba.unze.demo.controllers.LoginController;
import ba.unze.demo.model.LoginModel;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginApplication extends Application {
    private final LoginModel loginModel = new LoginModel();
    private Stage stage;

    @Override
    public void start(Stage stage) throws IOException {
        this.stage = stage;
        showLogin();
        stage.show();
    }

    public void showLogin() throws IOException {
        FXMLLoader loader = new FXMLLoader(LoginApplication.class.getResource("views/login.fxml"));
        Scene scene = new Scene(loader.load(), 480, 342);
        LoginController controller = loader.getController();
        controller.setModel(loginModel);
        controller.setApplication(this);
        stage.setTitle("Student Dashboard - Login");
        stage.setScene(scene);
    }

    public void showDashboard() throws IOException {
        FXMLLoader loader = new FXMLLoader(LoginApplication.class.getResource("views/dashboard.fxml"));
        Scene scene = new Scene(loader.load(), 480, 342);
        DashboardController controller = loader.getController();
        controller.setModel(loginModel);
        controller.setApplication(this);
        stage.setTitle("Student Dashboard");
        stage.setScene(scene);
    }
}
