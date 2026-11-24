package co.edu.uniajc.vetcare.controlador;

import co.edu.uniajc.vetcare.modelo.Rol;
import co.edu.uniajc.vetcare.modelo.Usuario;
import co.edu.uniajc.vetcare.servicio.AuthService;
import co.edu.uniajc.vetcare.servicio.ServicioException;
import co.edu.uniajc.vetcare.util.Navegacion;
import co.edu.uniajc.vetcare.util.Sesion;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class MainController {

    @FXML
    private Label lblUsuario;

    @FXML
    private Label lblContenido;

    @FXML
    private StackPane contenedor;

    @FXML
    private Button btnClientes;

    @FXML
    private Button btnMascotas;

    @FXML
    private Button btnCitas;

    @FXML
    private Button btnHistorias;

    @FXML
    private Button btnVacunas;

    @FXML
    private Button btnVeterinarios;

    @FXML
    private Button btnCatalogos;

    @FXML
    private Button btnUsuarios;

    @FXML
    private Button btnBitacora;

    private final AuthService authService = new AuthService();

    @FXML
    private void initialize() {
        Usuario usuario = Sesion.getUsuarioActual();
        lblUsuario.setText(usuario.getNombreCompleto() + "  |  " + usuario.getRol().getNombre());

        boolean admin = usuario.tieneRol(Rol.ADMINISTRADOR);
        boolean veterinario = usuario.tieneRol(Rol.VETERINARIO);
        boolean recepcionista = usuario.tieneRol(Rol.RECEPCIONISTA);

        mostrar(btnClientes, recepcionista);
        mostrar(btnMascotas, recepcionista);
        mostrar(btnCitas, recepcionista || veterinario);
        if (veterinario) {
            btnCitas.setText("Mi agenda");
        }
        mostrar(btnHistorias, veterinario);
        mostrar(btnVacunas, veterinario);
        mostrar(btnVeterinarios, admin);
        mostrar(btnCatalogos, admin);
        mostrar(btnUsuarios, admin);
        mostrar(btnBitacora, admin);
    }

    private void mostrar(Button boton, boolean visible) {
        boton.setVisible(visible);
        boton.setManaged(visible);
    }

    @FXML
    private void onMenu(ActionEvent event) {
        Button boton = (Button) event.getSource();
        lblContenido.setText("Módulo \"" + boton.getText() + "\" en construcción");
    }
    @FXML
    private void onCatalogos() {

        contenedor.getChildren().setAll(Navegacion.cargarVista("catalogos-view.fxml"));
    }
    @FXML
    private void onVeterinarios() {
        contenedor.getChildren().setAll(Navegacion.cargarVista("veterinarios-view.fxml"));
    }
    @FXML
    private void onUsuarios() {
        contenedor.getChildren().setAll(Navegacion.cargarVista("usuarios-view.fxml"));
    }
    @FXML
    private void onClientes() {
        contenedor.getChildren().setAll(Navegacion.cargarVista("clientes-view.fxml"));
    }
    @FXML
    private void onMascotas() {
        contenedor.getChildren().setAll(Navegacion.cargarVista("mascotas-view.fxml"));
    }
    @FXML
    private void onCitas(ActionEvent event) {
        if (Sesion.getUsuarioActual().tieneRol(Rol.RECEPCIONISTA)) {
            contenedor.getChildren().setAll(Navegacion.cargarVista("citas-view.fxml"));
        } else if (Sesion.getUsuarioActual().tieneRol(Rol.VETERINARIO)) {
            contenedor.getChildren().setAll(Navegacion.cargarVista("agenda-view.fxml"));
        } else {
            onMenu(event);
        }
    }
    @FXML
    private void onHistorias() {
        contenedor.getChildren().setAll(Navegacion.cargarVista("historias-view.fxml"));
    }
    @FXML
    private void onVacunas() {
        contenedor.getChildren().setAll(Navegacion.cargarVista("vacunacion-view.fxml"));
    }
    @FXML
    private void onBitacora() {
        contenedor.getChildren().setAll(Navegacion.cargarVista("bitacora-view.fxml"));
    }
    @FXML
    private void onCerrarSesion() {
        try {
            authService.logout();
        } catch (ServicioException e) {
            Alert alerta = new Alert(Alert.AlertType.WARNING, e.getMessage());
            alerta.setHeaderText(null);
            alerta.showAndWait();
        }
        Navegacion.mostrarLogin();
    }
}