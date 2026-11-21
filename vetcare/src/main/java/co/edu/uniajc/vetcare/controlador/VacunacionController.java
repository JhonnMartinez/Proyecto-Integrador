package co.edu.uniajc.vetcare.controlador;

import co.edu.uniajc.vetcare.modelo.AplicacionVacuna;
import co.edu.uniajc.vetcare.modelo.Cliente;
import co.edu.uniajc.vetcare.modelo.Mascota;
import co.edu.uniajc.vetcare.modelo.Vacuna;
import co.edu.uniajc.vetcare.modelo.Veterinario;
import co.edu.uniajc.vetcare.servicio.AtencionService;
import co.edu.uniajc.vetcare.servicio.ClienteService;
import co.edu.uniajc.vetcare.servicio.MascotaService;
import co.edu.uniajc.vetcare.servicio.ServicioException;
import co.edu.uniajc.vetcare.servicio.VacunaService;
import co.edu.uniajc.vetcare.servicio.VacunacionService;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class VacunacionController {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    private TextField txtDocumento;

    @FXML
    private ComboBox<Mascota> cmbMascota;

    @FXML
    private Label lblCarne;

    @FXML
    private TableView<AplicacionVacuna> tblCarne;

    @FXML
    private TableColumn<AplicacionVacuna, String> colVacuna;

    @FXML
    private TableColumn<AplicacionVacuna, String> colAplicada;

    @FXML
    private TableColumn<AplicacionVacuna, String> colProxima;

    @FXML
    private TableColumn<AplicacionVacuna, String> colVeterinario;

    @FXML
    private ComboBox<Vacuna> cmbVacuna;

    @FXML
    private DatePicker dpAplicacion;

    @FXML
    private DatePicker dpProxima;

    @FXML
    private Button btnGuardar;

    @FXML
    private Label lblMensaje;

    private final VacunacionService vacunacionService = new VacunacionService();
    private final VacunaService vacunaService = new VacunaService();
    private final ClienteService clienteService = new ClienteService();
    private final MascotaService mascotaService = new MascotaService();
    private final AtencionService atencionService = new AtencionService();
    private Veterinario veterinario;

    @FXML
    private void initialize() {
        colVacuna.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getVacuna().getNombre()));
        colAplicada.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFechaAplicacion().format(FORMATO_FECHA)));
        colProxima.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProximaDosis().format(FORMATO_FECHA)));
        colVeterinario.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getVeterinario().getNombreCompleto()));

        // Al elegir otra mascota se muestra su carné
        cmbMascota.valueProperty().addListener((obs, anterior, mascota) -> cargarCarne());

        try {
            cmbVacuna.setItems(FXCollections.observableArrayList(vacunaService.listar()));
            veterinario = atencionService.obtenerVeterinarioActual().orElse(null);
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
        if (veterinario == null) {
            mostrarError("Su usuario no está asociado a un veterinario. Pida al administrador que lo asigne en la opción Veterinarios.");
        }
        btnGuardar.setDisable(true);
        limpiarFormulario();
    }

    @FXML
    private void onBuscarCliente() {
        cmbMascota.getItems().clear();
        try {
            Optional<Cliente> cliente = clienteService.buscarPorDocumento(txtDocumento.getText());
            if (cliente.isEmpty()) {
                mostrarError("No existe un cliente con ese documento.");
                return;
            }
            List<Mascota> mascotas = mascotaService.listarPorCliente(cliente.get());
            cmbMascota.setItems(FXCollections.observableArrayList(mascotas));
            if (mascotas.isEmpty()) {
                mostrarError(cliente.get().getNombreCompleto() + " no tiene mascotas registradas.");
            } else {
                cmbMascota.setValue(mascotas.get(0));
            }
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarCarne() {
        Mascota mascota = cmbMascota.getValue();
        lblMensaje.setText("");
        btnGuardar.setDisable(mascota == null || veterinario == null);
        if (mascota == null) {
            lblCarne.setText("Carné de vacunación");
            tblCarne.getItems().clear();
            return;
        }
        lblCarne.setText("Carné de vacunación de " + mascota.getNombre());
        try {
            tblCarne.setItems(FXCollections.observableArrayList(vacunacionService.consultarCarne(mascota)));
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onNuevo() {
        limpiarFormulario();
        lblMensaje.setText("");
    }

    private void limpiarFormulario() {
        cmbVacuna.setValue(null);
        dpAplicacion.setValue(LocalDate.now());
        dpProxima.setValue(null);
    }

    @FXML
    private void onGuardar() {
        AplicacionVacuna aplicacion = new AplicacionVacuna();
        aplicacion.setMascota(cmbMascota.getValue());
        aplicacion.setVacuna(cmbVacuna.getValue());
        aplicacion.setFechaAplicacion(dpAplicacion.getValue());
        aplicacion.setProximaDosis(dpProxima.getValue());
        aplicacion.setVeterinario(veterinario);

        try {
            vacunacionService.registrar(aplicacion);
            cargarCarne();
            limpiarFormulario();
            mostrarExito("Vacuna " + aplicacion.getVacuna().getNombre() + " registrada en el carné de "
                    + aplicacion.getMascota().getNombre() + ". Próxima dosis: "
                    + aplicacion.getProximaDosis().format(FORMATO_FECHA));
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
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