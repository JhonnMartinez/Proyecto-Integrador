package co.edu.uniajc.vetcare.controlador;

import co.edu.uniajc.vetcare.modelo.Cliente;
import co.edu.uniajc.vetcare.servicio.ClienteService;
import co.edu.uniajc.vetcare.servicio.ServicioException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class ClienteController {

    @FXML
    private TextField txtBuscar;

    @FXML
    private TableView<Cliente> tblClientes;

    @FXML
    private TableColumn<Cliente, String> colDocumento;

    @FXML
    private TableColumn<Cliente, String> colNombre;

    @FXML
    private TableColumn<Cliente, String> colTelefono;

    @FXML
    private TableColumn<Cliente, String> colEmail;

    @FXML
    private TextField txtDocumento;

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtApellido;

    @FXML
    private TextField txtTelefono;

    @FXML
    private TextField txtEmail;

    @FXML
    private TextField txtDireccion;

    @FXML
    private Label lblMensaje;

    private final ClienteService clienteService = new ClienteService();
    private FilteredList<Cliente> clientesFiltrados;

    @FXML
    private void initialize() {
        colDocumento.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getNumDocumento())));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCompleto()));
        colTelefono.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getTelefono())));
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getEmail() == null ? "" : c.getValue().getEmail()));

        tblClientes.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null) {
                mostrarCliente(seleccionado);
            }
        });

        // Filtra la tabla mientras se escribe en el buscador (por documento o por nombre)
        txtBuscar.textProperty().addListener((obs, anterior, texto) -> aplicarFiltro(texto));

        cargarClientes();
        onNuevo();
    }

    private void cargarClientes() {
        try {
            clientesFiltrados = new FilteredList<>(FXCollections.observableArrayList(clienteService.listar()));
            tblClientes.setItems(clientesFiltrados);
            aplicarFiltro(txtBuscar.getText());
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    private void aplicarFiltro(String texto) {
        if (clientesFiltrados == null) {
            return;
        }
        String filtro = texto == null ? "" : texto.trim().toLowerCase();
        clientesFiltrados.setPredicate(c -> filtro.isEmpty()
                || String.valueOf(c.getNumDocumento()).contains(filtro)
                || c.getNombreCompleto().toLowerCase().contains(filtro));
    }

    private void mostrarCliente(Cliente cliente) {
        txtDocumento.setText(String.valueOf(cliente.getNumDocumento()));
        txtNombre.setText(cliente.getNombre());
        txtApellido.setText(cliente.getApellido());
        txtTelefono.setText(String.valueOf(cliente.getTelefono()));
        txtEmail.setText(cliente.getEmail() == null ? "" : cliente.getEmail());
        txtDireccion.setText(cliente.getDireccion());
        lblMensaje.setText("");
    }

    @FXML
    private void onNuevo() {
        tblClientes.getSelectionModel().clearSelection();
        txtDocumento.clear();
        txtNombre.clear();
        txtApellido.clear();
        txtTelefono.clear();
        txtEmail.clear();
        txtDireccion.clear();
        lblMensaje.setText("");
        txtDocumento.requestFocus();
    }

    @FXML
    private void onGuardar() {
        Cliente seleccionado = tblClientes.getSelectionModel().getSelectedItem();
        Cliente cliente = new Cliente();
        if (seleccionado != null) {
            cliente.setIdCliente(seleccionado.getIdCliente());
        }
        cliente.setNombre(txtNombre.getText());
        cliente.setApellido(txtApellido.getText());
        cliente.setEmail(txtEmail.getText());
        cliente.setDireccion(txtDireccion.getText());

        try {
            clienteService.guardar(cliente, txtDocumento.getText(), txtTelefono.getText());
            cargarClientes();
            seleccionarPorId(cliente.getIdCliente());
            mostrarExito("Cliente \"" + cliente.getNombreCompleto() + "\" guardado. Ya puede registrarle mascotas.");
        } catch (ServicioException e) {
            mostrarError(e.getMessage());
        }
    }

    private void seleccionarPorId(int idCliente) {
        tblClientes.getItems().stream()
                .filter(c -> c.getIdCliente() == idCliente)
                .findFirst()
                .ifPresent(c -> tblClientes.getSelectionModel().select(c));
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