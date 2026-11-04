package co.edu.uniajc.vetcare.controlador;

import co.edu.uniajc.vetcare.modelo.Rol;
import co.edu.uniajc.vetcare.modelo.Usuario;
import co.edu.uniajc.vetcare.servicio.ServicioException;
import co.edu.uniajc.vetcare.servicio.UsuarioService;
import java.util.Optional;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class UsuarioController {

    @FXML
    private TextField txtBuscar;

    @FXML
    private TableView<Usuario> tblUsuarios;

    @FXML
    private TableColumn<Usuario, String> colUsuario;

    @FXML
    private TableColumn<Usuario, String> colNombre;

    @FXML
    private TableColumn<Usuario, String> colRol;

    @FXML
    private TableColumn<Usuario, String> colEstado;

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtApellido;

    @FXML
    private DatePicker dpFechaNacimiento;

    @FXML
    private TextField txtUsername;

    @FXML
    private Label lblPassword;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private ComboBox<Rol> cmbRol;

    @FXML
    private Label lblEstado;

    @FXML
    private Button btnEstado;

    @FXML
    private Label lblMensaje;

    private final UsuarioService usuarioService = new UsuarioService();
    private FilteredList<Usuario> usuariosFiltrados;

    @FXML
    private void initialize() {
        colUsuario.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUsername()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCompleto()));
        colRol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRol().getNombre()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));

        tblUsuarios.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null) {
                mostrarUsuario(seleccionado);
            }
        });

        // Filtra la tabla mientras se escribe en el buscador
        txtBuscar.textProperty().addListener((obs, anterior, texto) -> aplicarFiltro(texto));

        cargarRoles();
        cargarUsuarios();
        onNuevo();
    }

    private void cargarRoles() {
        try {
            cmbRol.setItems(FXCollections.observableArrayList(usuarioService.listarRoles()));
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarUsuarios() {
        try {
            usuariosFiltrados = new FilteredList<>(FXCollections.observableArrayList(usuarioService.listar()));
            tblUsuarios.setItems(usuariosFiltrados);
            aplicarFiltro(txtBuscar.getText());
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    private void aplicarFiltro(String texto) {
        if (usuariosFiltrados == null) {
            return;
        }
        String filtro = texto == null ? "" : texto.trim().toLowerCase();
        usuariosFiltrados.setPredicate(u -> filtro.isEmpty()
                || u.getUsername().toLowerCase().contains(filtro)
                || u.getNombreCompleto().toLowerCase().contains(filtro));
    }

    private void mostrarUsuario(Usuario usuario) {
        txtNombre.setText(usuario.getNombre());
        txtApellido.setText(usuario.getApellido());
        dpFechaNacimiento.setValue(usuario.getFechaNacimiento());
        txtUsername.setText(usuario.getUsername());
        txtPassword.clear();
        txtPassword.setPromptText("Vacía = no cambiar");
        lblPassword.setText("Contraseña (opcional)");
        seleccionarRol(usuario.getRol().getIdRol());
        lblEstado.setText("Estado: " + usuario.getEstado());
        btnEstado.setText(usuario.isActivo() ? "Desactivar" : "Activar");
        btnEstado.setDisable(false);
        lblMensaje.setText("");
    }

    @FXML
    private void onNuevo() {
        tblUsuarios.getSelectionModel().clearSelection();
        txtNombre.clear();
        txtApellido.clear();
        dpFechaNacimiento.setValue(null);
        txtUsername.clear();
        txtPassword.clear();
        txtPassword.setPromptText("Mínimo 8 caracteres");
        lblPassword.setText("Contraseña *");
        cmbRol.setValue(null);
        lblEstado.setText("Estado: nuevo usuario");
        btnEstado.setText("Desactivar");
        btnEstado.setDisable(true);
        lblMensaje.setText("");
        txtNombre.requestFocus();
    }

    @FXML
    private void onGuardar() {
        Usuario seleccionado = tblUsuarios.getSelectionModel().getSelectedItem();
        Usuario usuario = new Usuario();
        if (seleccionado != null) {
            usuario.setIdUsuario(seleccionado.getIdUsuario());
            usuario.setEstado(seleccionado.getEstado());
        }
        usuario.setNombre(txtNombre.getText());
        usuario.setApellido(txtApellido.getText());
        usuario.setFechaNacimiento(dpFechaNacimiento.getValue());
        usuario.setUsername(txtUsername.getText());
        usuario.setRol(cmbRol.getValue());

        try {
            usuarioService.guardar(usuario, txtPassword.getText());
            cargarUsuarios();
            seleccionarPorId(usuario.getIdUsuario());
            mostrarExito("Usuario \"" + usuario.getUsername() + "\" guardado correctamente");
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCambiarEstado() {
        Usuario seleccionado = tblUsuarios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un usuario en la tabla");
            return;
        }

        String accion = seleccionado.isActivo() ? "desactivar" : "activar";
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Desea " + accion + " al usuario \"" + seleccionado.getUsername() + "\"?",
                ButtonType.YES, ButtonType.NO);
        confirmacion.setHeaderText(null);
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.YES) {
            return;
        }

        try {
            usuarioService.cambiarEstado(seleccionado);
            int id = seleccionado.getIdUsuario();
            cargarUsuarios();
            seleccionarPorId(id);
            mostrarExito("Usuario \"" + seleccionado.getUsername() + "\" ahora está " + seleccionado.getEstado());
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    private void seleccionarRol(int idRol) {
        cmbRol.getItems().stream()
                .filter(r -> r.getIdRol() == idRol)
                .findFirst()
                .ifPresent(cmbRol::setValue);
    }

    private void seleccionarPorId(int idUsuario) {
        tblUsuarios.getItems().stream()
                .filter(u -> u.getIdUsuario() == idUsuario)
                .findFirst()
                .ifPresent(u -> tblUsuarios.getSelectionModel().select(u));
    }

    private void mostrarExito(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #2e7d32;");
        lblMensaje.setText(mensaje);
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #c62828;");
        lblMensaje.setText(mensaje);
    }
}