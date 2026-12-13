package ba.unze.demo;

import ba.unze.demo.controllers.DashboardController;
import ba.unze.demo.controllers.LoginController;
import ba.unze.demo.controllers.RegisterController;
import ba.unze.demo.db.UserRepository;
import ba.unze.demo.db.HibernateUtil;
import ba.unze.demo.model.User;
import ba.unze.demo.service.AuthService;
import javafx.application.Application;
import javafx.stage.Stage;

import java.io.IOException;

public class StudentDashboardApplication extends Application {
    private final AuthService authService = new AuthService(new UserRepository());
    private SceneManager scenes;

    @Override
    public void init() {
        // JavaFX calls init() before start(), on its launcher thread.
        // Build the factory now: it connects to Neon and validates the Flyway-managed table.
        // A missing migration fails startup instead of waiting for the first login click.
        HibernateUtil.sessionFactory();
    }

    @Override
    public void start(Stage stage) throws IOException {
        scenes = new SceneManager(stage);
        showLogin();
        stage.show();
    }

    public void showLogin() throws IOException {
        scenes.show("views/login.fxml", "Student Dashboard - Login", (LoginController controller) -> {
            controller.setApplication(this);
            controller.setAuthService(authService);
        });
    }

    public void showRegister() throws IOException {
        scenes.show("views/register.fxml", "Student Dashboard - Register", (RegisterController controller) -> {
            controller.setApplication(this);
            controller.setAuthService(authService);
        });
    }

    public void showDashboard(User user) throws IOException {
        scenes.show("views/dashboard.fxml", "Student Dashboard", (DashboardController controller) -> {
            controller.setUser(user);
            controller.setApplication(this);
        });
    }

    @Override
    public void stop() {
        HibernateUtil.close();
    }
}
