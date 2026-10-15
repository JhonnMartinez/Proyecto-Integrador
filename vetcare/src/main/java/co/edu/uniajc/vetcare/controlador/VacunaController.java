package co.edu.uniajc.vetcare.controlador;

import co.edu.uniajc.vetcare.modelo.Vacuna;
import co.edu.uniajc.vetcare.servicio.ServicioException;
import co.edu.uniajc.vetcare.servicio.VacunaService;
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

public class VacunaController {

    @FXML
    private TableView<Vacuna> tblVacunas;

    @FXML
    private TableColumn<Vacuna, Integer> colId;

    @FXML
    private TableColumn<Vacuna, String> colNombre;

    @FXML
    private TableColumn<Vacuna, String> colDescripcion;

    @FXML
    private TextField txtNombre;

    @FXML
    private TextArea txtDescripcion;

    @FXML
    private Label lblMensaje;

    private final VacunaService vacunaService = new VacunaService();

    @FXML
    private void initialize() {
        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getIdVacuna()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colDescripcion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescripcion()));

        tblVacunas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionada) -> {
            if (seleccionada != null) {
                txtNombre.setText(seleccionada.getNombre());
                txtDescripcion.setText(seleccionada.getDescripcion());
                lblMensaje.setText("");
            }
        });

        cargarVacunas();
    }

    private void cargarVacunas() {
        try {
            tblVacunas.setItems(FXCollections.observableArrayList(vacunaService.listar()));
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onNuevo() {
        tblVacunas.getSelectionModel().clearSelection();
        txtNombre.clear();
        txtDescripcion.clear();
        lblMensaje.setText("");
        txtNombre.requestFocus();
    }

    @FXML
    private void onGuardar() {
        Vacuna seleccionada = tblVacunas.getSelectionModel().getSelectedItem();
        Vacuna vacuna = new Vacuna();
        if (seleccionada != null) {
            vacuna.setIdVacuna(seleccionada.getIdVacuna());
        }
        vacuna.setNombre(txtNombre.getText());
        vacuna.setDescripcion(txtDescripcion.getText());

        try {
            vacunaService.guardar(vacuna);
            cargarVacunas();
            seleccionarPorId(vacuna.getIdVacuna());
            mostrarExito("Vacuna \"" + vacuna.getNombre() + "\" guardada correctamente");
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Vacuna seleccionada = tblVacunas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione en la tabla la vacuna que desea eliminar");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Desea eliminar la vacuna \"" + seleccionada.getNombre() + "\"?",
                ButtonType.YES, ButtonType.NO);
        confirmacion.setHeaderText(null);
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.YES) {
            return;
        }

        try {
            vacunaService.eliminar(seleccionada);
            cargarVacunas();
            onNuevo();
            mostrarExito("Vacuna \"" + seleccionada.getNombre() + "\" eliminada");
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    private void seleccionarPorId(int idVacuna) {
        tblVacunas.getItems().stream()
                .filter(v -> v.getIdVacuna() == idVacuna)
                .findFirst()
                .ifPresent(v -> tblVacunas.getSelectionModel().select(v));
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