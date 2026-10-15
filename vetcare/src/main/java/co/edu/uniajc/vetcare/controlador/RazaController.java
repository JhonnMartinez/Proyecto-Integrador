package co.edu.uniajc.vetcare.controlador;

import co.edu.uniajc.vetcare.modelo.Especie;
import co.edu.uniajc.vetcare.modelo.Raza;
import co.edu.uniajc.vetcare.servicio.EspecieService;
import co.edu.uniajc.vetcare.servicio.RazaService;
import co.edu.uniajc.vetcare.servicio.ServicioException;
import java.util.Optional;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class RazaController {

    @FXML
    private TableView<Raza> tblRazas;

    @FXML
    private TableColumn<Raza, Integer> colId;

    @FXML
    private TableColumn<Raza, String> colNombre;

    @FXML
    private TableColumn<Raza, String> colEspecie;

    @FXML
    private ComboBox<Especie> cmbEspecie;

    @FXML
    private TextField txtNombre;

    @FXML
    private Label lblMensaje;

    private final RazaService razaService = new RazaService();
    private final EspecieService especieService = new EspecieService();

    @FXML
    private void initialize() {
        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getIdRaza()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colEspecie.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEspecie().getNombre()));

        tblRazas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionada) -> {
            if (seleccionada != null) {
                txtNombre.setText(seleccionada.getNombre());
                seleccionarEspecie(seleccionada.getEspecie().getIdEspecie());
                lblMensaje.setText("");
            }
        });

        // Recarga las especies cada vez que se abre la lista, por si se crearon en la otra pestaña
        cmbEspecie.setOnShowing(e -> cargarEspecies());

        cargarEspecies();
        cargarRazas();
    }

    private void cargarEspecies() {
        Especie actual = cmbEspecie.getValue();
        try {
            cmbEspecie.setItems(FXCollections.observableArrayList(especieService.listar()));
            if (actual != null) {
                seleccionarEspecie(actual.getIdEspecie());
            }
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarRazas() {
        try {
            tblRazas.setItems(FXCollections.observableArrayList(razaService.listar()));
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onNuevo() {
        tblRazas.getSelectionModel().clearSelection();
        txtNombre.clear();
        cmbEspecie.setValue(null);
        lblMensaje.setText("");
        cmbEspecie.requestFocus();
    }

    @FXML
    private void onGuardar() {
        Raza seleccionada = tblRazas.getSelectionModel().getSelectedItem();
        Raza raza = new Raza();
        if (seleccionada != null) {
            raza.setIdRaza(seleccionada.getIdRaza());
        }
        raza.setNombre(txtNombre.getText());
        raza.setEspecie(cmbEspecie.getValue());

        try {
            razaService.guardar(raza);
            cargarRazas();
            seleccionarPorId(raza.getIdRaza());
            mostrarExito("Raza \"" + raza.getNombre() + "\" guardada correctamente");
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Raza seleccionada = tblRazas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione en la tabla la raza que desea eliminar");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Desea eliminar la raza \"" + seleccionada.getNombre() + "\"?",
                ButtonType.YES, ButtonType.NO);
        confirmacion.setHeaderText(null);
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.YES) {
            return;
        }

        try {
            razaService.eliminar(seleccionada);
            cargarRazas();
            onNuevo();
            mostrarExito("Raza \"" + seleccionada.getNombre() + "\" eliminada");
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    private void seleccionarEspecie(int idEspecie) {
        cmbEspecie.getItems().stream()
                .filter(e -> e.getIdEspecie() == idEspecie)
                .findFirst()
                .ifPresent(cmbEspecie::setValue);
    }

    private void seleccionarPorId(int idRaza) {
        tblRazas.getItems().stream()
                .filter(r -> r.getIdRaza() == idRaza)
                .findFirst()
                .ifPresent(r -> tblRazas.getSelectionModel().select(r));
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