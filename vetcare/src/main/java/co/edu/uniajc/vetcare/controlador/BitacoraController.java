package co.edu.uniajc.vetcare.controlador;

import co.edu.uniajc.vetcare.modelo.Bitacora;
import co.edu.uniajc.vetcare.modelo.Usuario;
import co.edu.uniajc.vetcare.servicio.BitacoraService;
import co.edu.uniajc.vetcare.servicio.ServicioException;
import co.edu.uniajc.vetcare.servicio.UsuarioService;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

public class BitacoraController {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML
    private ComboBox<Usuario> cmbUsuario;

    @FXML
    private DatePicker dpDesde;

    @FXML
    private DatePicker dpHasta;

    @FXML
    private TableView<Bitacora> tblBitacora;

    @FXML
    private TableColumn<Bitacora, String> colFecha;

    @FXML
    private TableColumn<Bitacora, String> colUsuario;

    @FXML
    private TableColumn<Bitacora, String> colRol;

    @FXML
    private TableColumn<Bitacora, String> colAccion;

    @FXML
    private Label lblMensaje;

    private final BitacoraService bitacoraService = new BitacoraService();
    private final UsuarioService usuarioService = new UsuarioService();

    @FXML
    private void initialize() {
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFechaAccion().format(FORMATO)));
        colUsuario.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUsuario().getUsername()));
        colRol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUsuario().getRol().getNombre()));
        colAccion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescripcion()));

        try {
            cmbUsuario.setItems(FXCollections.observableArrayList(usuarioService.listar()));
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
        onConsultar();
    }

    @FXML
    private void onConsultar() {
        try {
            List<Bitacora> registros = bitacoraService.consultar(
                    cmbUsuario.getValue(), dpDesde.getValue(), dpHasta.getValue());
            tblBitacora.setItems(FXCollections.observableArrayList(registros));
            lblMensaje.setStyle("-fx-text-fill: #555555;");
            lblMensaje.setText(registros.isEmpty()
                    ? "No hay resultados con esos filtros"
                    : registros.size() + " registro(s)");
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onLimpiar() {
        cmbUsuario.setValue(null);
        dpDesde.setValue(null);
        dpHasta.setValue(null);
        onConsultar();
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #c62828;");
        lblMensaje.setText(mensaje);
    }
}