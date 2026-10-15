package co.edu.uniajc.vetcare.controlador;

import co.edu.uniajc.vetcare.modelo.Especialidad;
import co.edu.uniajc.vetcare.servicio.EspecialidadService;
import co.edu.uniajc.vetcare.servicio.ServicioException;
import java.util.Optional;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class EspecialidadController {

    @FXML
    private TableView<Especialidad> tblEspecialidades;

    @FXML
    private TableColumn<Especialidad, Integer> colId;

    @FXML
    private TableColumn<Especialidad, String> colNombre;

    @FXML
    private TableColumn<Especialidad, String> colDescripcion;

    @FXML
    private TextField txtNombre;

    @FXML
    private TextArea txtDescripcion;

    @FXML
    private Label lblMensaje;

    private final EspecialidadService especialidadService = new EspecialidadService();

    @FXML
    private void initialize() {
        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getIdEspecialidad()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colDescripcion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescripcion()));

        tblEspecialidades.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionada) -> {
            if (seleccionada != null) {
                txtNombre.setText(seleccionada.getNombre());
                txtDescripcion.setText(seleccionada.getDescripcion());
                lblMensaje.setText("");
            }
        });

        cargarEspecialidades();
    }

    private void cargarEspecialidades() {
        try {
            tblEspecialidades.setItems(FXCollections.observableArrayList(especialidadService.listar()));
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onNuevo() {
        tblEspecialidades.getSelectionModel().clearSelection();
        txtNombre.clear();
        txtDescripcion.clear();
        lblMensaje.setText("");
        txtNombre.requestFocus();
    }

    @FXML
    private void onGuardar() {
        Especialidad seleccionada = tblEspecialidades.getSelectionModel().getSelectedItem();
        Especialidad especialidad = new Especialidad();
        if (seleccionada != null) {
            especialidad.setIdEspecialidad(seleccionada.getIdEspecialidad());
        }
        especialidad.setNombre(txtNombre.getText());
        especialidad.setDescripcion(txtDescripcion.getText());

        try {
            especialidadService.guardar(especialidad);
            cargarEspecialidades();
            seleccionarPorId(especialidad.getIdEspecialidad());
            mostrarExito("Especialidad \"" + especialidad.getNombre() + "\" guardada correctamente");
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Especialidad seleccionada = tblEspecialidades.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione en la tabla la especialidad que desea eliminar");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Desea eliminar la especialidad \"" + seleccionada.getNombre() + "\"?",
                ButtonType.YES, ButtonType.NO);
        confirmacion.setHeaderText(null);
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.YES) {
            return;
        }

        try {
            especialidadService.eliminar(seleccionada);
            cargarEspecialidades();
            onNuevo();
            mostrarExito("Especialidad \"" + seleccionada.getNombre() + "\" eliminada");
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    private void seleccionarPorId(int idEspecialidad) {
        tblEspecialidades.getItems().stream()
                .filter(v -> v.getIdEspecialidad() == idEspecialidad)
                .findFirst()
                .ifPresent(v -> tblEspecialidades.getSelectionModel().select(v));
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