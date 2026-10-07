package co.edu.uniajc.vetcare.controlador;

import co.edu.uniajc.vetcare.servicio.AuthService;
import co.edu.uniajc.vetcare.servicio.ServicioException;
import co.edu.uniajc.vetcare.util.Navegacion;
import javafx.fxml.FXML;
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
            authService.login(txtUsuario.getText(), txtPassword.getText());
            Navegacion.mostrarPrincipal();
        } catch (ServicioException e) {
            lblMensaje.setText(e.getMessage());
            txtPassword.clear();
            txtPassword.requestFocus();
        }
    }
}