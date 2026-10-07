package co.edu.uniajc.vetcare;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class VetCareApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(VetCareApp.class.getResource("vista/login-view.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setTitle("VetCare - Iniciar sesión");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }
}