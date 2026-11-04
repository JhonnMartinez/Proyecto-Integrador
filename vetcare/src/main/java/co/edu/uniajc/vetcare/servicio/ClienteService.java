package co.edu.uniajc.vetcare.servicio;

import co.edu.uniajc.vetcare.dao.ClienteDAO;
import co.edu.uniajc.vetcare.modelo.Cliente;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ClienteService {

    private static final int MAX_NOMBRE = 40;
    private static final int MAX_TEXTO_LARGO = 100;
    private static final int ORA_VALOR_DUPLICADO = 1;
    private static final String PATRON_EMAIL = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$";

    private final ClienteDAO clienteDAO = new ClienteDAO();

    public List<Cliente> listar() throws ServicioException {
        try {
            return clienteDAO.listar();
        } catch (SQLException e) {
            throw new ServicioException("No fue posible consultar los clientes", e);
        }
    }
    /** Busca un cliente por su documento (escrito como texto en la pantalla). */
    public Optional<Cliente> buscarPorDocumento(String documento) throws ServicioException {
        String texto = documento == null ? "" : documento.trim();
        if (!texto.matches("\\d{1,15}")) {
            throw new ServicioException("Escriba el documento solo con números, sin puntos ni espacios");
        }
        try {
            return clienteDAO.buscarPorDocumento(Long.parseLong(texto));
        } catch (SQLException e) {
            throw new ServicioException("No fue posible buscar el cliente", e);
        }
    }
    /**
     * Registra o modifica un cliente. El documento y el teléfono llegan como texto
     * desde la pantalla y aquí se validan y convierten a número.
     */
    public void guardar(Cliente cliente, String documento, String telefono) throws ServicioException {
        long numDocumento = validarNumero(documento, "número de documento", 5, 15);
        long numTelefono = validarNumero(telefono, "teléfono", 7, 10);

        cliente.setNumDocumento(numDocumento);
        cliente.setTelefono(numTelefono);
        cliente.setNombre(validarTexto(cliente.getNombre(), "nombre", MAX_NOMBRE));
        cliente.setApellido(validarTexto(cliente.getApellido(), "apellido", MAX_NOMBRE));
        cliente.setDireccion(validarTexto(cliente.getDireccion(), "dirección", MAX_TEXTO_LARGO));

        String email = cliente.getEmail() == null ? "" : cliente.getEmail().trim();
        if (email.isEmpty()) {
            cliente.setEmail(null);
        } else if (email.length() > MAX_TEXTO_LARGO || !email.matches(PATRON_EMAIL)) {
            throw new ServicioException("El correo no tiene un formato válido");
        } else {
            cliente.setEmail(email);
        }

        try {
            Optional<Cliente> existente = clienteDAO.buscarPorDocumento(numDocumento);
            if (existente.isPresent() && existente.get().getIdCliente() != cliente.getIdCliente()) {
                throw new ServicioException("Ya existe un cliente con el documento " + numDocumento
                        + " (" + existente.get().getNombreCompleto() + ")");
            }

            if (cliente.getIdCliente() == 0) {
                clienteDAO.insertar(cliente);
                Auditoria.registrar("Registró el cliente " + numDocumento);
            } else {
                clienteDAO.actualizar(cliente);
                Auditoria.registrar("Modificó el cliente " + numDocumento);
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == ORA_VALOR_DUPLICADO) {
                throw new ServicioException("Ya existe un cliente con el documento " + numDocumento, e);
            }
            throw new ServicioException("No fue posible guardar el cliente", e);
        }
    }

    private long validarNumero(String valor, String campo, int minDigitos, int maxDigitos)
            throws ServicioException {
        String texto = valor == null ? "" : valor.trim();
        if (texto.isEmpty()) {
            throw new ServicioException("El " + campo + " es obligatorio");
        }
        if (!texto.matches("\\d+")) {
            throw new ServicioException("El " + campo + " solo puede tener números, sin puntos ni espacios");
        }
        if (texto.length() < minDigitos || texto.length() > maxDigitos) {
            throw new ServicioException("El " + campo + " debe tener entre " + minDigitos
                    + " y " + maxDigitos + " dígitos");
        }
        return Long.parseLong(texto);
    }

    private String validarTexto(String valor, String campo, int maximo) throws ServicioException {
        String texto = valor == null ? "" : valor.trim();
        if (texto.isEmpty()) {
            throw new ServicioException("El campo " + campo + " es obligatorio");
        }
        if (texto.length() > maximo) {
            throw new ServicioException("El campo " + campo + " no puede tener más de " + maximo + " caracteres");
        }
        return texto;
    }
}