package co.edu.uniajc.vetcare.controlador;

import co.edu.uniajc.vetcare.modelo.Especie;
import co.edu.uniajc.vetcare.servicio.EspecieService;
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
import javafx.scene.control.TextField;

public class EspecieController {

    @FXML
    private TableView<Especie> tblEspecies;

    @FXML
    private TableColumn<Especie, Integer> colId;

    @FXML
    private TableColumn<Especie, String> colNombre;

    @FXML
    private TextField txtNombre;

    @FXML
    private Label lblMensaje;

    private final EspecieService especieService = new EspecieService();

    @FXML
    private void initialize() {
        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getIdEspecie()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));

        tblEspecies.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionada) -> {
            if (seleccionada != null) {
                txtNombre.setText(seleccionada.getNombre());
                lblMensaje.setText("");
            }
        });

        cargarEspecies();
    }

    private void cargarEspecies() {
        try {
            tblEspecies.setItems(FXCollections.observableArrayList(especieService.listar()));
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onNuevo() {
        tblEspecies.getSelectionModel().clearSelection();
        txtNombre.clear();
        lblMensaje.setText("");
        txtNombre.requestFocus();
    }

    @FXML
    private void onGuardar() {
        Especie seleccionada = tblEspecies.getSelectionModel().getSelectedItem();
        Especie especie = new Especie();
        if (seleccionada != null) {
            especie.setIdEspecie(seleccionada.getIdEspecie());
        }
        especie.setNombre(txtNombre.getText());

        try {
            especieService.guardar(especie);
            cargarEspecies();
            seleccionarPorId(especie.getIdEspecie());
            mostrarExito("Especie \"" + especie.getNombre() + "\" guardada correctamente");
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Especie seleccionada = tblEspecies.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione en la tabla la especie que desea eliminar");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Desea eliminar la especie \"" + seleccionada.getNombre() + "\"?",
                ButtonType.YES, ButtonType.NO);
        confirmacion.setHeaderText(null);
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.YES) {
            return;
        }

        try {
            especieService.eliminar(seleccionada);
            cargarEspecies();
            onNuevo();
            mostrarExito("Especie \"" + seleccionada.getNombre() + "\" eliminada");
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    private void seleccionarPorId(int idEspecie) {
        tblEspecies.getItems().stream()
                .filter(e -> e.getIdEspecie() == idEspecie)
                .findFirst()
                .ifPresent(e -> tblEspecies.getSelectionModel().select(e));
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