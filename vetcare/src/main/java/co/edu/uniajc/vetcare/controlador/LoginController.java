package co.edu.uniajc.vetcare.controlador;

import co.edu.uniajc.vetcare.modelo.Usuario;
import co.edu.uniajc.vetcare.servicio.AuthService;
import co.edu.uniajc.vetcare.servicio.ServicioException;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML
    private TextField txtUsuario;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private Label lblMensaje;

    private final AuthService authService = new AuthService();

    @FXML
    private void onIngresar() {
        lblMensaje.setText("");
        try {
            Usuario usuario = authService.login(txtUsuario.getText(), txtPassword.getText());

            // Temporal: en el paso 3.8 esto se reemplaza por abrir el menú principal
            Alert alerta = new Alert(Alert.AlertType.INFORMATION);
            alerta.setTitle("VetCare");
            alerta.setHeaderText("Bienvenido, " + usuario.getNombreCompleto());
            alerta.setContentText("Rol: " + usuario.getRol().getNombre());
            alerta.showAndWait();
        } catch (ServicioException e) {
            lblMensaje.setText(e.getMessage());
            txtPassword.clear();
            txtPassword.requestFocus();
        }
    }
}