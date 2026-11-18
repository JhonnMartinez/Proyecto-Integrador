package co.edu.uniajc.vetcare.controlador;

import co.edu.uniajc.vetcare.VetCareApp;
import co.edu.uniajc.vetcare.modelo.Cita;
import co.edu.uniajc.vetcare.modelo.Veterinario;
import co.edu.uniajc.vetcare.servicio.AtencionService;
import co.edu.uniajc.vetcare.servicio.CitaService;
import co.edu.uniajc.vetcare.servicio.ServicioException;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class AgendaController {

    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final int MAX_DESCRIPCION = 300;

    @FXML
    private Label lblVeterinario;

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
    private Label lblCita;

    @FXML
    private Label lblDetalleCita;

    @FXML
    private TextArea txtObservaciones;

    @FXML
    private Label lblContador;

    @FXML
    private Button btnGuardar;

    @FXML
    private Button btnDiagnostico;

    @FXML
    private Label lblMensaje;

    private final AtencionService atencionService = new AtencionService();
    private final CitaService citaService = new CitaService();
    private Veterinario veterinario;

    @FXML
    private void initialize() {
        colHora.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFechaHora().format(FORMATO_HORA)));
        colMascota.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMascota().getNombre()));
        colDueno.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getMascota().getCliente().getNombreCompleto()));
        colMotivo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMotivo()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));

        tblCitas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, cita) -> mostrarCita(cita));
        dpDia.valueProperty().addListener((obs, anterior, dia) -> cargarAgenda());
        txtObservaciones.textProperty().addListener((obs, anterior, texto) ->
                lblContador.setText(texto.length() + " / " + MAX_DESCRIPCION + " caracteres"));

        try {
            veterinario = atencionService.obtenerVeterinarioActual().orElse(null);
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }

        if (veterinario == null) {
            lblVeterinario.setText("Su usuario no está asociado a un veterinario. Pida al administrador que lo asigne en la opción Veterinarios.");
            lblVeterinario.setStyle("-fx-text-fill: #c62828; -fx-font-weight: bold;");
            dpDia.setDisable(true);
            mostrarCita(null);
            return;
        }

        lblVeterinario.setText(veterinario.toString());
        dpDia.setValue(LocalDate.now());
        mostrarCita(null);
    }

    private void cargarAgenda() {
        try {
            tblCitas.setItems(FXCollections.observableArrayList(
                    citaService.listarAgenda(veterinario, dpDia.getValue())));
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    private void mostrarCita(Cita cita) {
        txtObservaciones.clear();
        lblMensaje.setText("");
        if (cita == null) {
            lblCita.setText("Seleccione una cita de la agenda");
            lblDetalleCita.setText("");
            txtObservaciones.setDisable(true);
            btnGuardar.setDisable(true);
            btnDiagnostico.setDisable(true);
            return;
        }
        lblCita.setText(cita.getMascota().getNombre() + " · " + cita.getFechaHora().format(FORMATO_FECHA)
                + " " + cita.getFechaHora().format(FORMATO_HORA));
        lblDetalleCita.setText("Dueño: " + cita.getMascota().getCliente().getNombreCompleto()
                + " · Tel. " + cita.getMascota().getCliente().getTelefono()
                + "\nMotivo: " + cita.getMotivo()
                + "\nEstado: " + cita.getEstado());

        boolean atendible = atencionService.sePuedeAtender(cita);
        txtObservaciones.setDisable(!atendible);
        btnGuardar.setDisable(!atendible);
        btnDiagnostico.setDisable(!Cita.ATENDIDA.equals(cita.getEstado()));
        if (!atendible) {
            lblMensaje.setStyle("-fx-text-fill: #777777;");
            lblMensaje.setText(Cita.ATENDIDA.equals(cita.getEstado())
                    ? "Cita atendida. Puede registrar su diagnóstico y tratamiento."
                    : "Esta cita fue cancelada.");
        }
    }

    @FXML
    private void onGuardar() {
        Cita cita = tblCitas.getSelectionModel().getSelectedItem();
        try {
            atencionService.registrarAtencion(cita, veterinario, txtObservaciones.getText());
            tblCitas.refresh();
            mostrarCita(cita);
            mostrarExito("Atención registrada en la historia clínica de " + cita.getMascota().getNombre()
                    + ". La cita pasó a ATENDIDA.");
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onDiagnostico() {
        Cita cita = tblCitas.getSelectionModel().getSelectedItem();
        if (cita == null) {
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(VetCareApp.class.getResource("vista/diagnostico-view.fxml"));
            Parent vista = loader.load();
            DiagnosticoController controlador = loader.getController();
            controlador.iniciar(cita, veterinario);

            Stage ventana = new Stage();
            ventana.setTitle("Diagnóstico y tratamiento - " + cita.getMascota().getNombre());
            ventana.initOwner(tblCitas.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setScene(new Scene(vista));
            ventana.showAndWait();

            if (controlador.isGuardado()) {
                mostrarExito("Diagnóstico y tratamiento de " + cita.getMascota().getNombre() + " guardados.");
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir la ventana de diagnóstico");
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