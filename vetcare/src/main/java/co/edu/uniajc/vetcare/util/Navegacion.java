package co.edu.uniajc.vetcare.util;

import co.edu.uniajc.vetcare.VetCareApp;
import java.io.IOException;
import java.io.UncheckedIOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public final class Navegacion {

    private static Stage stage;

    private Navegacion() {
    }

    public static void setStage(Stage stagePrincipal) {
        stage = stagePrincipal;
    }

    public static void mostrarLogin() {
        cambiarVista("login-view.fxml", "VetCare - Iniciar sesión", false);
    }

    public static void mostrarPrincipal() {
        cambiarVista("main-view.fxml", "VetCare - Clínica Veterinaria Los Almendogs", true);
    }

    private static void cambiarVista(String fxml, String titulo, boolean redimensionable) {
        try {
            FXMLLoader loader = new FXMLLoader(VetCareApp.class.getResource("vista/" + fxml));
            Parent root = loader.load();
            stage.setScene(new Scene(root));
            stage.setTitle(titulo);
            stage.setResizable(redimensionable);
            stage.sizeToScene();
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo cargar la vista " + fxml, e);
        }
    }
}