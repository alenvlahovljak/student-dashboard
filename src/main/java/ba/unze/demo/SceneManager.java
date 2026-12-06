package ba.unze.demo;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.function.Consumer;

public class SceneManager {
    private final Stage stage;

    public SceneManager(Stage stage) {
        this.stage = stage;
    }

    public <T> void show(String resource, String title, Consumer<T> configure) throws IOException {
        FXMLLoader loader = new FXMLLoader(StudentDashboardApplication.class.getResource(resource));
        Parent root = loader.load();
        T controller = loader.getController();
        configure.accept(controller);
        stage.setTitle(title);
        stage.setScene(new Scene(root));
        stage.sizeToScene();
    }
}
