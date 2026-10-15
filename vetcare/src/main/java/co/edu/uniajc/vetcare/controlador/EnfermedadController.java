package co.edu.uniajc.vetcare.controlador;

import co.edu.uniajc.vetcare.modelo.Enfermedad;
import co.edu.uniajc.vetcare.servicio.EnfermedadService;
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

public class EnfermedadController {

    @FXML
    private TableView<Enfermedad> tblEnfermedades;

    @FXML
    private TableColumn<Enfermedad, Integer> colId;

    @FXML
    private TableColumn<Enfermedad, String> colNombre;

    @FXML
    private TableColumn<Enfermedad, String> colDescripcion;

    @FXML
    private TextField txtNombre;

    @FXML
    private TextArea txtDescripcion;

    @FXML
    private Label lblMensaje;

    private final EnfermedadService enfermedadService = new EnfermedadService();

    @FXML
    private void initialize() {
        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getIdEnfermedad()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colDescripcion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescripcion()));

        tblEnfermedades.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionada) -> {
            if (seleccionada != null) {
                txtNombre.setText(seleccionada.getNombre());
                txtDescripcion.setText(seleccionada.getDescripcion());
                lblMensaje.setText("");
            }
        });

        cargarEnfermedades();
    }

    private void cargarEnfermedades() {
        try {
            tblEnfermedades.setItems(FXCollections.observableArrayList(enfermedadService.listar()));
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onNuevo() {
        tblEnfermedades.getSelectionModel().clearSelection();
        txtNombre.clear();
        txtDescripcion.clear();
        lblMensaje.setText("");
        txtNombre.requestFocus();
    }

    @FXML
    private void onGuardar() {
        Enfermedad seleccionada = tblEnfermedades.getSelectionModel().getSelectedItem();
        Enfermedad enfermedad = new Enfermedad();
        if (seleccionada != null) {
            enfermedad.setIdEnfermedad(seleccionada.getIdEnfermedad());
        }
        enfermedad.setNombre(txtNombre.getText());
        enfermedad.setDescripcion(txtDescripcion.getText());

        try {
            enfermedadService.guardar(enfermedad);
            cargarEnfermedades();
            seleccionarPorId(enfermedad.getIdEnfermedad());
            mostrarExito("Enfermedad \"" + enfermedad.getNombre() + "\" guardada correctamente");
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Enfermedad seleccionada = tblEnfermedades.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione en la tabla la enfermedad que desea eliminar");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Desea eliminar la enfermedad \"" + seleccionada.getNombre() + "\"?",
                ButtonType.YES, ButtonType.NO);
        confirmacion.setHeaderText(null);
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.YES) {
            return;
        }

        try {
            enfermedadService.eliminar(seleccionada);
            cargarEnfermedades();
            onNuevo();
            mostrarExito("Enfermedad \"" + seleccionada.getNombre() + "\" eliminada");
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    private void seleccionarPorId(int idEnfermedad) {
        tblEnfermedades.getItems().stream()
                .filter(v -> v.getIdEnfermedad() == idEnfermedad)
                .findFirst()
                .ifPresent(v -> tblEnfermedades.getSelectionModel().select(v));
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