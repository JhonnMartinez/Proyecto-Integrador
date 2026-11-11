package co.edu.uniajc.vetcare;

import co.edu.uniajc.vetcare.servicio.AuthService;
import co.edu.uniajc.vetcare.servicio.ServicioException;
import co.edu.uniajc.vetcare.util.Navegacion;
import co.edu.uniajc.vetcare.util.Sesion;
import javafx.application.Application;
import javafx.stage.Stage;
import java.util.Locale;
public class VetCareApp extends Application {

    @Override
    public void start(Stage stage) {
        Locale.setDefault(Locale.of("es", "CO"));
        Navegacion.setStage(stage);
        Navegacion.mostrarLogin();
    }

    @Override
    public void stop() {
        if (Sesion.haySesion()) {
            try {
                new AuthService().logout();
            } catch (ServicioException e) {
                System.err.println(e.getMessage());
            }
        }
    }
}