package co.edu.uniajc.vetcare.controlador;

import co.edu.uniajc.vetcare.modelo.Cita;
import co.edu.uniajc.vetcare.modelo.Cliente;
import co.edu.uniajc.vetcare.modelo.Mascota;
import co.edu.uniajc.vetcare.modelo.Veterinario;
import co.edu.uniajc.vetcare.servicio.CitaService;
import co.edu.uniajc.vetcare.servicio.ClienteService;
import co.edu.uniajc.vetcare.servicio.MascotaService;
import co.edu.uniajc.vetcare.servicio.ServicioException;
import co.edu.uniajc.vetcare.servicio.VeterinarioService;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class CitaController {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    private ComboBox<Veterinario> cmbVetAgenda;

    @FXML
    private DatePicker dpDia;

    @FXML
    private TableView<Cita> tblCitas;

    @FXML
    private TableColumn<Cita, String> colHora;

    @FXML
    private TableColumn<Cita, String> colMascota;

    @FXML
    private TableColumn<Cita, String> colDueno;

    @FXML
    private TableColumn<Cita, String> colMotivo;

    @FXML
    private TableColumn<Cita, String> colEstado;

    @FXML
    private Button btnConfirmar;

    @FXML
    private Button btnCancelar;

    @FXML
    private TextField txtDocumento;

    @FXML
    private Label lblCliente;

    @FXML
    private ComboBox<Mascota> cmbMascota;

    @FXML
    private ComboBox<Veterinario> cmbVeterinario;

    @FXML
    private DatePicker dpFecha;

    @FXML
    private ComboBox<LocalTime> cmbHora;

    @FXML
    private TextArea txtMotivo;

    @FXML
    private Label lblMensaje;

    private final CitaService citaService = new CitaService();
    private final VeterinarioService veterinarioService = new VeterinarioService();
    private final ClienteService clienteService = new ClienteService();
    private final MascotaService mascotaService = new MascotaService();

    @FXML
    private void initialize() {
        colHora.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFechaHora().format(FORMATO_HORA)));
        colMascota.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMascota().getNombre()));
        colDueno.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getMascota().getCliente().getNombreCompleto()));
        colMotivo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMotivo()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));

        cmbHora.setItems(FXCollections.observableArrayList(CitaService.HORAS));
        cargarVeterinarios();

        // Al cambiar el veterinario o el día se recarga la agenda
        cmbVetAgenda.valueProperty().addListener((obs, anterior, nuevo) -> cargarAgenda());
        dpDia.valueProperty().addListener((obs, anterior, nuevo) -> cargarAgenda());

        tblCitas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, cita) -> actualizarBotones());

        if (!cmbVetAgenda.getItems().isEmpty()) {
            cmbVetAgenda.setValue(cmbVetAgenda.getItems().get(0));
        }
        dpDia.setValue(LocalDate.now());
        actualizarBotones();
        onNuevo();
    }

    private void cargarVeterinarios() {
        try {
            // La misma lista para los dos combos: así un veterinario es el mismo objeto en ambos
            ObservableList<Veterinario> veterinarios = FXCollections.observableArrayList(veterinarioService.listar());
            cmbVetAgenda.setItems(veterinarios);
            cmbVeterinario.setItems(veterinarios);
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarAgenda() {
        try {
            tblCitas.setItems(FXCollections.observableArrayList(
                    citaService.listarAgenda(cmbVetAgenda.getValue(), dpDia.getValue())));
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
        actualizarBotones();
    }

    private void actualizarBotones() {
        Cita cita = tblCitas.getSelectionModel().getSelectedItem();
        btnConfirmar.setDisable(cita == null || !Cita.PROGRAMADA.equals(cita.getEstado()));
        btnCancelar.setDisable(cita == null || !cita.isPendiente());
    }

    @FXML
    private void onBuscarCliente() {
        cmbMascota.getItems().clear();
        lblCliente.setText("");
        try {
            Optional<Cliente> cliente = clienteService.buscarPorDocumento(txtDocumento.getText());
            if (cliente.isEmpty()) {
                mostrarError("No existe un cliente con ese documento. Regístrelo primero en la opción Clientes.");
                return;
            }
            List<Mascota> mascotas = mascotaService.listarPorCliente(cliente.get());
            lblCliente.setText("Dueño: " + cliente.get().getNombreCompleto());
            cmbMascota.setItems(FXCollections.observableArrayList(mascotas));
            if (mascotas.isEmpty()) {
                mostrarError("El cliente no tiene mascotas. Regístrelas primero en la opción Mascotas.");
            } else {
                cmbMascota.setValue(mascotas.get(0));
                lblMensaje.setText("");
            }
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onNuevo() {
        txtDocumento.clear();
        lblCliente.setText("");
        cmbMascota.getItems().clear();
        cmbVeterinario.setValue(cmbVetAgenda.getValue());
        dpFecha.setValue(dpDia.getValue());
        cmbHora.setValue(null);
        txtMotivo.clear();
        lblMensaje.setText("");
        txtDocumento.requestFocus();
    }

    @FXML
    private void onAgendar() {
        Cita cita = new Cita();
        cita.setMascota(cmbMascota.getValue());
        cita.setVeterinario(cmbVeterinario.getValue());
        cita.setMotivo(txtMotivo.getText());

        try {
            citaService.agendar(cita, dpFecha.getValue(), cmbHora.getValue());
            // Mostrar en la agenda el veterinario y el día de la cita nueva
            cmbVetAgenda.setValue(cita.getVeterinario());
            dpDia.setValue(dpFecha.getValue());
            cargarAgenda();
            seleccionarPorId(cita.getIdCita());
            mostrarExito("Cita agendada para " + cita.getMascota().getNombre() + " el "
                    + cita.getFechaHora().format(FORMATO_FECHA) + " a las "
                    + cita.getFechaHora().format(FORMATO_HORA) + " (PROGRAMADA)");
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onConfirmar() {
        Cita cita = tblCitas.getSelectionModel().getSelectedItem();
        if (cita == null) {
            return;
        }
        try {
            citaService.confirmar(cita);
            tblCitas.refresh();
            actualizarBotones();
            mostrarExito("Cita de " + cita.getMascota().getNombre() + " confirmada");
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        Cita cita = tblCitas.getSelectionModel().getSelectedItem();
        if (cita == null) {
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Desea cancelar la cita de " + cita.getMascota().getNombre() + " a las "
                        + cita.getFechaHora().format(FORMATO_HORA) + "?",
                ButtonType.YES, ButtonType.NO);
        confirmacion.setHeaderText(null);
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.YES) {
            return;
        }
        try {
            citaService.cancelar(cita);
            tblCitas.refresh();
            actualizarBotones();
            mostrarExito("Cita de " + cita.getMascota().getNombre() + " cancelada");
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    private void seleccionarPorId(int idCita) {
        tblCitas.getItems().stream()
                .filter(c -> c.getIdCita() == idCita)
                .findFirst()
                .ifPresent(c -> tblCitas.getSelectionModel().select(c));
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