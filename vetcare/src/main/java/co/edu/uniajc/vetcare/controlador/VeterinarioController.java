package co.edu.uniajc.vetcare.controlador;

import co.edu.uniajc.vetcare.modelo.Especialidad;
import co.edu.uniajc.vetcare.modelo.Usuario;
import co.edu.uniajc.vetcare.modelo.Veterinario;
import co.edu.uniajc.vetcare.servicio.EspecialidadService;
import co.edu.uniajc.vetcare.servicio.ServicioException;
import co.edu.uniajc.vetcare.servicio.VeterinarioService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class VeterinarioController {

    @FXML
    private TextField txtBuscar;

    @FXML
    private TableView<Veterinario> tblVeterinarios;

    @FXML
    private TableColumn<Veterinario, String> colNombre;

    @FXML
    private TableColumn<Veterinario, String> colEspecialidad;

    @FXML
    private TableColumn<Veterinario, String> colTelefono;

    @FXML
    private TableColumn<Veterinario, String> colUsuario;

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtApellido;

    @FXML
    private DatePicker dpFechaNacimiento;

    @FXML
    private ComboBox<String> cmbGenero;

    @FXML
    private TextField txtTelefono;

    @FXML
    private TextField txtEmail;

    @FXML
    private TextField txtDireccion;

    @FXML
    private ComboBox<Especialidad> cmbEspecialidad;

    @FXML
    private ComboBox<Usuario> cmbUsuario;

    @FXML
    private Label lblMensaje;

    private final VeterinarioService veterinarioService = new VeterinarioService();
    private final EspecialidadService especialidadService = new EspecialidadService();
    private FilteredList<Veterinario> veterinariosFiltrados;

    @FXML
    private void initialize() {
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCompleto()));
        colEspecialidad.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEspecialidad().getNombre()));
        colTelefono.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getTelefono())));
        colUsuario.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getUsuario() == null ? "—" : c.getValue().getUsuario().getUsername()));

        cmbGenero.setItems(FXCollections.observableArrayList(VeterinarioService.GENEROS));

        tblVeterinarios.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null) {
                mostrarVeterinario(seleccionado);
            }
        });

        // Filtra la tabla mientras se escribe en el buscador
        txtBuscar.textProperty().addListener((obs, anterior, texto) -> aplicarFiltro(texto));

        cargarEspecialidades();
        cargarVeterinarios();
        onNuevo();
    }

    private void cargarEspecialidades() {
        try {
            cmbEspecialidad.setItems(FXCollections.observableArrayList(especialidadService.listar()));
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarUsuarios(Veterinario veterinario) {
        try {
            cmbUsuario.setItems(FXCollections.observableArrayList(
                    veterinarioService.listarUsuariosDisponibles(veterinario)));
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarVeterinarios() {
        try {
            veterinariosFiltrados = new FilteredList<>(FXCollections.observableArrayList(veterinarioService.listar()));
            tblVeterinarios.setItems(veterinariosFiltrados);
            aplicarFiltro(txtBuscar.getText());
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    private void aplicarFiltro(String texto) {
        if (veterinariosFiltrados == null) {
            return;
        }
        String filtro = texto == null ? "" : texto.trim().toLowerCase();
        veterinariosFiltrados.setPredicate(v -> filtro.isEmpty()
                || v.getNombreCompleto().toLowerCase().contains(filtro)
                || v.getEspecialidad().getNombre().toLowerCase().contains(filtro));
    }

    private void mostrarVeterinario(Veterinario v) {
        txtNombre.setText(v.getNombre());
        txtApellido.setText(v.getApellido());
        dpFechaNacimiento.setValue(v.getFechaNacimiento());
        cmbGenero.setValue(v.getGenero());
        txtTelefono.setText(String.valueOf(v.getTelefono()));
        txtEmail.setText(v.getEmail() == null ? "" : v.getEmail());
        txtDireccion.setText(v.getDireccion() == null ? "" : v.getDireccion());
        seleccionarEspecialidad(v.getEspecialidad().getIdEspecialidad());
        cargarUsuarios(v);
        seleccionarUsuario(v.getUsuario() == null ? 0 : v.getUsuario().getIdUsuario());
        lblMensaje.setText("");
    }

    @FXML
    private void onNuevo() {
        tblVeterinarios.getSelectionModel().clearSelection();
        txtNombre.clear();
        txtApellido.clear();
        dpFechaNacimiento.setValue(null);
        cmbGenero.setValue(null);
        txtTelefono.clear();
        txtEmail.clear();
        txtDireccion.clear();
        cmbEspecialidad.setValue(null);
        cargarUsuarios(null);
        cmbUsuario.setValue(null);
        lblMensaje.setText("");
        txtNombre.requestFocus();
    }

    @FXML
    private void onQuitarUsuario() {
        cmbUsuario.setValue(null);
    }

    @FXML
    private void onGuardar() {
        Veterinario seleccionado = tblVeterinarios.getSelectionModel().getSelectedItem();
        Veterinario veterinario = new Veterinario();
        if (seleccionado != null) {
            veterinario.setIdVeterinario(seleccionado.getIdVeterinario());
        }
        veterinario.setNombre(txtNombre.getText());
        veterinario.setApellido(txtApellido.getText());
        veterinario.setFechaNacimiento(dpFechaNacimiento.getValue());
        veterinario.setGenero(cmbGenero.getValue());
        veterinario.setEmail(txtEmail.getText());
        veterinario.setDireccion(txtDireccion.getText());
        veterinario.setEspecialidad(cmbEspecialidad.getValue());
        veterinario.setUsuario(cmbUsuario.getValue());

        try {
            veterinarioService.guardar(veterinario, txtTelefono.getText());
            cargarVeterinarios();
            seleccionarPorId(veterinario.getIdVeterinario());
            mostrarExito("Veterinario \"" + veterinario.getNombreCompleto() + "\" guardado correctamente");
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    private void seleccionarEspecialidad(int idEspecialidad) {
        cmbEspecialidad.getItems().stream()
                .filter(e -> e.getIdEspecialidad() == idEspecialidad)
                .findFirst()
                .ifPresent(cmbEspecialidad::setValue);
    }

    private void seleccionarUsuario(int idUsuario) {
        cmbUsuario.setValue(null);
        cmbUsuario.getItems().stream()
                .filter(u -> u.getIdUsuario() == idUsuario)
                .findFirst()
                .ifPresent(cmbUsuario::setValue);
    }

    private void seleccionarPorId(int idVeterinario) {
        tblVeterinarios.getItems().stream()
                .filter(v -> v.getIdVeterinario() == idVeterinario)
                .findFirst()
                .ifPresent(v -> tblVeterinarios.getSelectionModel().select(v));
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