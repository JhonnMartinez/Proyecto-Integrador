package co.edu.uniajc.vetcare.controlador;

import co.edu.uniajc.vetcare.modelo.Cita;
import co.edu.uniajc.vetcare.modelo.Diagnostico;
import co.edu.uniajc.vetcare.modelo.Enfermedad;
import co.edu.uniajc.vetcare.modelo.Medicamento;
import co.edu.uniajc.vetcare.modelo.Tratamiento;
import co.edu.uniajc.vetcare.modelo.Veterinario;
import co.edu.uniajc.vetcare.servicio.DiagnosticoService;
import co.edu.uniajc.vetcare.servicio.EnfermedadService;
import co.edu.uniajc.vetcare.servicio.ServicioException;
import java.time.LocalDate;
import java.util.ArrayList;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/** Ventana para registrar el diagnóstico y el tratamiento de una cita atendida (RF-007). */
public class DiagnosticoController {

    @FXML
    private Label lblCita;

    @FXML
    private ComboBox<Enfermedad> cmbEnfermedad;

    @FXML
    private TextArea txtDiagnostico;

    @FXML
    private DatePicker dpInicio;

    @FXML
    private DatePicker dpFin;

    @FXML
    private TextArea txtTratamiento;

    @FXML
    private TextField txtMedicamento;

    @FXML
    private TextField txtDescMedicamento;

    @FXML
    private TextField txtDosis;

    @FXML
    private Button btnQuitar;

    @FXML
    private TableView<Medicamento> tblMedicamentos;

    @FXML
    private TableColumn<Medicamento, String> colNombre;

    @FXML
    private TableColumn<Medicamento, String> colDosis;

    @FXML
    private Label lblMensaje;

    private final DiagnosticoService diagnosticoService = new DiagnosticoService();
    private final EnfermedadService enfermedadService = new EnfermedadService();

    private Cita cita;
    private Veterinario veterinario;
    private boolean guardado;

    @FXML
    private void initialize() {
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colDosis.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDosis()));
        btnQuitar.disableProperty().bind(tblMedicamentos.getSelectionModel().selectedItemProperty().isNull());
        dpInicio.setValue(LocalDate.now());

        try {
            cmbEnfermedad.setItems(FXCollections.observableArrayList(enfermedadService.listar()));
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    /** La agenda le pasa a esta ventana la cita atendida y el veterinario de la sesión. */
    public void iniciar(Cita cita, Veterinario veterinario) {
        this.cita = cita;
        this.veterinario = veterinario;
        lblCita.setText("Mascota: " + cita.getMascota().getNombre()
                + "  ·  Dueño: " + cita.getMascota().getCliente().getNombreCompleto()
                + "  ·  Motivo: " + cita.getMotivo());
    }

    /** Indica a la agenda si el diagnóstico se guardó. */
    public boolean isGuardado() {
        return guardado;
    }

    @FXML
    private void onAgregarMedicamento() {
        try {
            Medicamento medicamento = diagnosticoService.crearMedicamento(
                    txtMedicamento.getText(), txtDescMedicamento.getText(), txtDosis.getText());
            tblMedicamentos.getItems().add(medicamento);
            txtMedicamento.clear();
            txtDescMedicamento.clear();
            txtDosis.clear();
            lblMensaje.setText("");
            txtMedicamento.requestFocus();
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onQuitarMedicamento() {
        tblMedicamentos.getItems().remove(tblMedicamentos.getSelectionModel().getSelectedItem());
    }

    @FXML
    private void onGuardar() {
        Tratamiento tratamiento = new Tratamiento();
        tratamiento.setFechaInicio(dpInicio.getValue());
        tratamiento.setFechaFin(dpFin.getValue());
        tratamiento.setDescripcion(txtTratamiento.getText());
        tratamiento.setMedicamentos(new ArrayList<>(tblMedicamentos.getItems()));

        Diagnostico diagnostico = new Diagnostico();
        diagnostico.setEnfermedad(cmbEnfermedad.getValue());
        diagnostico.setDescripcion(txtDiagnostico.getText());
        diagnostico.setTratamiento(tratamiento);

        try {
            diagnosticoService.registrar(cita, veterinario, diagnostico);
            guardado = true;
            cerrar();
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) lblCita.getScene().getWindow()).close();
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #c62828;");
        lblMensaje.setText(mensaje);
    }
}