package co.edu.uniajc.vetcare.controlador;

import co.edu.uniajc.vetcare.modelo.Cliente;
import co.edu.uniajc.vetcare.modelo.DetalleHistoria;
import co.edu.uniajc.vetcare.modelo.Diagnostico;
import co.edu.uniajc.vetcare.modelo.HistoriaClinica;
import co.edu.uniajc.vetcare.modelo.Mascota;
import co.edu.uniajc.vetcare.modelo.Medicamento;
import co.edu.uniajc.vetcare.modelo.Tratamiento;
import co.edu.uniajc.vetcare.servicio.ClienteService;
import co.edu.uniajc.vetcare.servicio.HistoriaClinicaService;
import co.edu.uniajc.vetcare.servicio.MascotaService;
import co.edu.uniajc.vetcare.servicio.ServicioException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class HistoriaClinicaController {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML
    private TextField txtDocumento;

    @FXML
    private ComboBox<Mascota> cmbMascota;

    @FXML
    private Label lblMascota;

    @FXML
    private Label lblDatos;

    @FXML
    private Label lblHistoria;

    @FXML
    private TableView<DetalleHistoria> tblAtenciones;

    @FXML
    private TableColumn<DetalleHistoria, String> colFecha;

    @FXML
    private TableColumn<DetalleHistoria, String> colVeterinario;

    @FXML
    private TableColumn<DetalleHistoria, String> colMotivo;

    @FXML
    private TextArea txtDetalle;

    @FXML
    private Label lblMensaje;

    private final HistoriaClinicaService historiaService = new HistoriaClinicaService();
    private final ClienteService clienteService = new ClienteService();
    private final MascotaService mascotaService = new MascotaService();

    @FXML
    private void initialize() {
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFecha().format(FORMATO_FECHA)));
        colVeterinario.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getVeterinario().getNombreCompleto()));
        colMotivo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCita().getMotivo()));

        // Al elegir otra mascota se carga su historia; al elegir una atención, su detalle
        cmbMascota.valueProperty().addListener((obs, anterior, mascota) -> cargarHistoria());
        tblAtenciones.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, detalle) -> mostrarDetalle(detalle));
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
            if (mascotas.isEmpty()) {
                mostrarError(cliente.get().getNombreCompleto() + " no tiene mascotas registradas.");
                return;
            }
            cmbMascota.setItems(FXCollections.observableArrayList(mascotas));
            cmbMascota.setValue(mascotas.get(0));
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarHistoria() {
        Mascota mascota = cmbMascota.getValue();
        lblMensaje.setText("");
        tblAtenciones.getItems().clear();
        txtDetalle.clear();
        if (mascota == null) {
            lblMascota.setText("Seleccione una mascota para ver su historia clínica");
            lblDatos.setText("");
            lblHistoria.setText("");
            return;
        }

        lblMascota.setText(mascota.getNombre());
        lblDatos.setText(mascota.getRaza().getEspecie().getNombre() + " · " + mascota.getRaza().getNombre()
                + " · " + (Mascota.MACHO.equals(mascota.getSexo()) ? "Macho" : "Hembra")
                + " · " + mascota.getEdad() + " año(s)"
                + " · Dueño: " + mascota.getCliente().getNombreCompleto()
                + "\nEstado de salud: " + textoOGuion(mascota.getEstadoSalud()));
        try {
            HistoriaClinica historia = historiaService.consultar(mascota);
            lblHistoria.setText("Historia abierta el " + historia.getFechaInicio().format(FORMATO_FECHA)
                    + " · Última atención: " + historia.getFechaUltimaAtencion().format(FORMATO_FECHA)
                    + " · " + historia.getDetalles().size() + " atención(es)");
            tblAtenciones.setItems(FXCollections.observableArrayList(historia.getDetalles()));
            if (!historia.getDetalles().isEmpty()) {
                tblAtenciones.getSelectionModel().selectFirst();
            }
        } catch (ServicioException e) {
            lblHistoria.setText("");
            mostrarError(e.getMessage());
        }
    }

    /** Arma el texto con la atención y, debajo, cada diagnóstico con su tratamiento y medicamentos. */
    private void mostrarDetalle(DetalleHistoria detalle) {
        if (detalle == null) {
            txtDetalle.clear();
            return;
        }
        StringBuilder texto = new StringBuilder();
        texto.append("Atención del ").append(detalle.getFecha().format(FORMATO_FECHA_HORA)).append('\n');
        texto.append("Veterinario: ").append(detalle.getVeterinario().getNombreCompleto()).append('\n');
        texto.append("Cita: ").append(detalle.getCita().getFechaHora().format(FORMATO_FECHA_HORA))
                .append(" · ").append(detalle.getCita().getMotivo()).append("\n\n");
        texto.append("Observaciones:\n").append(textoOGuion(detalle.getDescripcion())).append('\n');

        if (detalle.getDiagnosticos().isEmpty()) {
            texto.append("\nSin diagnóstico registrado.");
        }
        int numero = 1;
        for (Diagnostico diagnostico : detalle.getDiagnosticos()) {
            texto.append("\nDiagnóstico ").append(numero++).append(": ")
                    .append(diagnostico.getEnfermedad().getNombre()).append('\n');
            texto.append(diagnostico.getDescripcion()).append('\n');

            Tratamiento tratamiento = diagnostico.getTratamiento();
            if (tratamiento != null) {
                texto.append("\nTratamiento desde el ").append(tratamiento.getFechaInicio().format(FORMATO_FECHA));
                if (tratamiento.getFechaFin() != null) {
                    texto.append(" hasta el ").append(tratamiento.getFechaFin().format(FORMATO_FECHA));
                }
                texto.append(":\n").append(tratamiento.getDescripcion()).append('\n');

                if (!tratamiento.getMedicamentos().isEmpty()) {
                    texto.append("\nMedicamentos:\n");
                    for (Medicamento medicamento : tratamiento.getMedicamentos()) {
                        texto.append("• ").append(medicamento.getNombre());
                        if (medicamento.getDosis() != null) {
                            texto.append(" (").append(medicamento.getDosis()).append(')');
                        }
                        texto.append(": ").append(medicamento.getDescripcion()).append('\n');
                    }
                }
            }
        }
        txtDetalle.setText(texto.toString());
        txtDetalle.positionCaret(0);
    }

    private static String textoOGuion(String texto) {
        return texto == null || texto.isBlank() ? "—" : texto;
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #c62828;");
        lblMensaje.setText(mensaje);
    }
}