package cl.duoc.afinarte;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class App extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("/cl/duoc/afinarte/view/main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1120, 650);
        scene.getStylesheets().add(Objects.requireNonNull(
                App.class.getResource("/cl/duoc/afinarte/css/style.css")).toExternalForm());

        stage.setTitle("Afinarte — Sistema de Gestión de Reparaciones Musicales");
        stage.setMinWidth(980);
        stage.setMinHeight(580);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}