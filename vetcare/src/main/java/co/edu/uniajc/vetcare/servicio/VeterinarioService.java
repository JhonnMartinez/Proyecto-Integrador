package co.edu.uniajc.vetcare.servicio;

import co.edu.uniajc.vetcare.dao.VeterinarioDAO;
import co.edu.uniajc.vetcare.modelo.Usuario;
import co.edu.uniajc.vetcare.modelo.Veterinario;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class VeterinarioService {

    public static final List<String> GENEROS = List.of("MASCULINO", "FEMENINO", "OTRO");

    private static final int MAX_TEXTO = 100;
    private static final int EDAD_MINIMA = 18;
    private static final int ORA_VALOR_DUPLICADO = 1;
    private static final String PATRON_EMAIL = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$";

    private final VeterinarioDAO veterinarioDAO = new VeterinarioDAO();

    public List<Veterinario> listar() throws ServicioException {
        try {
            return veterinarioDAO.listar();
        } catch (SQLException e) {
            throw new ServicioException("No fue posible consultar los veterinarios", e);
        }
    }

    /** Usuarios con rol VETERINARIO que se le pueden asignar (incluye el que ya tiene). */
    public List<Usuario> listarUsuariosDisponibles(Veterinario veterinario) throws ServicioException {
        int idActual = (veterinario != null && veterinario.getUsuario() != null)
                ? veterinario.getUsuario().getIdUsuario() : 0;
        try {
            return veterinarioDAO.listarUsuariosDisponibles(idActual);
        } catch (SQLException e) {
            throw new ServicioException("No fue posible consultar los usuarios veterinarios", e);
        }
    }

    /** Registra o modifica un veterinario. El teléfono llega como texto desde la pantalla. */
    public void guardar(Veterinario veterinario, String telefono) throws ServicioException {
        veterinario.setNombre(validarTexto(veterinario.getNombre(), "nombre", true));
        veterinario.setApellido(validarTexto(veterinario.getApellido(), "apellido", true));
        veterinario.setDireccion(validarTexto(veterinario.getDireccion(), "dirección", false));

        LocalDate fecha = veterinario.getFechaNacimiento();
        if (fecha == null) {
            throw new ServicioException("La fecha de nacimiento es obligatoria");
        }
        if (fecha.isAfter(LocalDate.now())) {
            throw new ServicioException("La fecha de nacimiento no puede ser posterior a hoy");
        }
        if (veterinario.getEdad() < EDAD_MINIMA) {
            throw new ServicioException("El veterinario debe ser mayor de edad");
        }

        if (!GENEROS.contains(veterinario.getGenero())) {
            throw new ServicioException("Seleccione el género");
        }

        String tel = telefono == null ? "" : telefono.trim();
        if (!tel.matches("\\d{7,10}")) {
            throw new ServicioException("El teléfono es obligatorio y debe tener entre 7 y 10 números");
        }
        veterinario.setTelefono(Long.parseLong(tel));

        String email = veterinario.getEmail() == null ? "" : veterinario.getEmail().trim();
        if (email.isEmpty()) {
            veterinario.setEmail(null);
        } else if (email.length() > MAX_TEXTO || !email.matches(PATRON_EMAIL)) {
            throw new ServicioException("El correo no tiene un formato válido");
        } else {
            veterinario.setEmail(email);
        }

        if (veterinario.getEspecialidad() == null) {
            throw new ServicioException("Seleccione la especialidad");
        }

        try {
            if (veterinario.getIdVeterinario() == 0) {
                veterinarioDAO.insertar(veterinario);
                Auditoria.registrar("Registró el veterinario " + veterinario.getNombreCompleto());
            } else {
                veterinarioDAO.actualizar(veterinario);
                Auditoria.registrar("Modificó el veterinario " + veterinario.getNombreCompleto()
                        + " (ID " + veterinario.getIdVeterinario() + ")");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == ORA_VALOR_DUPLICADO) {
                throw new ServicioException("Ese usuario del sistema ya está asignado a otro veterinario", e);
            }
            throw new ServicioException("No fue posible guardar el veterinario", e);
        }
    }

    /** Valida un texto: lo recorta y revisa que no supere el máximo. Si es opcional y está vacío, devuelve null. */
    private String validarTexto(String valor, String campo, boolean obligatorio) throws ServicioException {
        String texto = valor == null ? "" : valor.trim();
        if (texto.isEmpty()) {
            if (obligatorio) {
                throw new ServicioException("El campo " + campo + " es obligatorio");
            }
            return null;
        }
        if (texto.length() > MAX_TEXTO) {
            throw new ServicioException("El campo " + campo + " no puede tener más de " + MAX_TEXTO + " caracteres");
        }
        return texto;
    }
}