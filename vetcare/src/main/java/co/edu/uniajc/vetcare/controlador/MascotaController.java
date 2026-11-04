package co.edu.uniajc.vetcare.controlador;

import co.edu.uniajc.vetcare.modelo.Cliente;
import co.edu.uniajc.vetcare.modelo.Especie;
import co.edu.uniajc.vetcare.modelo.Mascota;
import co.edu.uniajc.vetcare.modelo.Raza;
import co.edu.uniajc.vetcare.servicio.ClienteService;
import co.edu.uniajc.vetcare.servicio.EspecieService;
import co.edu.uniajc.vetcare.servicio.MascotaService;
import co.edu.uniajc.vetcare.servicio.RazaService;
import co.edu.uniajc.vetcare.servicio.ServicioException;
import java.util.ArrayList;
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
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class MascotaController {

    @FXML
    private TextField txtDocumento;

    @FXML
    private Label lblCliente;

    @FXML
    private TableView<Mascota> tblMascotas;

    @FXML
    private TableColumn<Mascota, String> colNombre;

    @FXML
    private TableColumn<Mascota, String> colEspecie;

    @FXML
    private TableColumn<Mascota, String> colRaza;

    @FXML
    private TableColumn<Mascota, String> colSexo;

    @FXML
    private TableColumn<Mascota, String> colEdad;

    @FXML
    private TableColumn<Mascota, String> colEstado;

    @FXML
    private TextField txtNombre;

    @FXML
    private ComboBox<String> cmbSexo;

    @FXML
    private DatePicker dpFechaNacimiento;

    @FXML
    private ComboBox<Especie> cmbEspecie;

    @FXML
    private ComboBox<Raza> cmbRaza;

    @FXML
    private TextArea txtEstadoSalud;

    @FXML
    private Button btnGuardar;

    @FXML
    private Label lblMensaje;

    private final ClienteService clienteService = new ClienteService();
    private final MascotaService mascotaService = new MascotaService();
    private final EspecieService especieService = new EspecieService();
    private final RazaService razaService = new RazaService();

    private Cliente clienteActual;
    private List<Raza> todasLasRazas = new ArrayList<>();

    @FXML
    private void initialize() {
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colEspecie.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRaza().getEspecie().getNombre()));
        colRaza.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRaza().getNombre()));
        colSexo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSexo()));
        colEdad.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getEdad())));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstadoSalud()));

        cmbSexo.setItems(FXCollections.observableArrayList(Mascota.MACHO, Mascota.HEMBRA));

        // Listas encadenadas: al elegir la especie se muestran solo sus razas
        cmbEspecie.valueProperty().addListener((obs, anterior, especie) -> filtrarRazas(especie));

        tblMascotas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionada) -> {
            if (seleccionada != null) {
                mostrarMascota(seleccionada);
            }
        });

        cargarEspeciesYRazas();
        btnGuardar.setDisable(true);
    }

    private void cargarEspeciesYRazas() {
        try {
            cmbEspecie.setItems(FXCollections.observableArrayList(especieService.listar()));
            todasLasRazas = razaService.listar();
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    private void filtrarRazas(Especie especie) {
        cmbRaza.setValue(null);
        if (especie == null) {
            cmbRaza.setItems(FXCollections.observableArrayList());
            return;
        }
        cmbRaza.setItems(FXCollections.observableArrayList(todasLasRazas.stream()
                .filter(r -> r.getEspecie().getIdEspecie() == especie.getIdEspecie())
                .toList()));
    }

    @FXML
    private void onBuscarCliente() {
        try {
            Optional<Cliente> cliente = clienteService.buscarPorDocumento(txtDocumento.getText());
            if (cliente.isPresent()) {
                clienteActual = cliente.get();
                lblCliente.setText("Dueño: " + clienteActual.getNombreCompleto()
                        + "  ·  Tel. " + clienteActual.getTelefono());
                btnGuardar.setDisable(false);
                cargarMascotas();
                onNuevo();
            } else {
                limpiarCliente();
                mostrarError("No existe un cliente con ese documento. Regístrelo primero en la opción Clientes.");
            }
        } catch (ServicioException e) {
            limpiarCliente();
            mostrarError(e.getMessage());
        }
    }

    private void limpiarCliente() {
        clienteActual = null;
        lblCliente.setText("Ningún cliente seleccionado");
        tblMascotas.getItems().clear();
        btnGuardar.setDisable(true);
        onNuevo();
    }

    private void cargarMascotas() {
        try {
            tblMascotas.setItems(FXCollections.observableArrayList(mascotaService.listarPorCliente(clienteActual)));
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    private void mostrarMascota(Mascota mascota) {
        txtNombre.setText(mascota.getNombre());
        cmbSexo.setValue(mascota.getSexo());
        dpFechaNacimiento.setValue(mascota.getFechaNacimiento());
        seleccionarEspecie(mascota.getRaza().getEspecie().getIdEspecie());
        seleccionarRaza(mascota.getRaza().getIdRaza());
        txtEstadoSalud.setText(mascota.getEstadoSalud());
        lblMensaje.setText("");
    }

    @FXML
    private void onNuevo() {
        tblMascotas.getSelectionModel().clearSelection();
        txtNombre.clear();
        cmbSexo.setValue(null);
        dpFechaNacimiento.setValue(null);
        cmbEspecie.setValue(null);
        txtEstadoSalud.clear();
        lblMensaje.setText("");
        txtNombre.requestFocus();
    }

    @FXML
    private void onGuardar() {
        Mascota seleccionada = tblMascotas.getSelectionModel().getSelectedItem();
        Mascota mascota = new Mascota();
        if (seleccionada != null) {
            mascota.setIdMascota(seleccionada.getIdMascota());
        }
        boolean esNueva = mascota.getIdMascota() == 0;
        mascota.setCliente(clienteActual);
        mascota.setNombre(txtNombre.getText());
        mascota.setSexo(cmbSexo.getValue());
        mascota.setFechaNacimiento(dpFechaNacimiento.getValue());
        mascota.setRaza(cmbRaza.getValue());
        mascota.setEstadoSalud(txtEstadoSalud.getText());

        try {
            mascotaService.guardar(mascota);
            cargarMascotas();
            seleccionarPorId(mascota.getIdMascota());
            mostrarExito(esNueva
                    ? "Mascota \"" + mascota.getNombre() + "\" registrada y su historia clínica fue abierta"
                    : "Mascota \"" + mascota.getNombre() + "\" actualizada");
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

    private void seleccionarRaza(int idRaza) {
        cmbRaza.getItems().stream()
                .filter(r -> r.getIdRaza() == idRaza)
                .findFirst()
                .ifPresent(cmbRaza::setValue);
    }

    private void seleccionarPorId(int idMascota) {
        tblMascotas.getItems().stream()
                .filter(m -> m.getIdMascota() == idMascota)
                .findFirst()
                .ifPresent(m -> tblMascotas.getSelectionModel().select(m));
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