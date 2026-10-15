package co.edu.uniajc.vetcare.servicio;

import co.edu.uniajc.vetcare.dao.EnfermedadDAO;
import co.edu.uniajc.vetcare.modelo.Enfermedad;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class EnfermedadService {

    private static final int MAX_NOMBRE = 100;
    private static final int MAX_DESCRIPCION = 300;
    private static final int ORA_REGISTRO_HIJO = 2292;

    private final EnfermedadDAO enfermedadDAO = new EnfermedadDAO();

    public List<Enfermedad> listar() throws ServicioException {
        try {
            return enfermedadDAO.listar();
        } catch (SQLException e) {
            throw new ServicioException("No fue posible consultar las enfermedades", e);
        }
    }

    public void guardar(Enfermedad enfermedad) throws ServicioException {
        String nombre = enfermedad.getNombre() == null ? "" : enfermedad.getNombre().trim();
        String descripcion = enfermedad.getDescripcion() == null ? "" : enfermedad.getDescripcion().trim();
        if (nombre.isEmpty()) {
            throw new ServicioException("El nombre de la enfermedad es obligatorio");
        }
        if (nombre.length() > MAX_NOMBRE) {
            throw new ServicioException("El nombre no puede tener más de " + MAX_NOMBRE + " caracteres");
        }
        if (descripcion.isEmpty()) {
            throw new ServicioException("La descripción de la enfermedad es obligatoria");
        }
        if (descripcion.length() > MAX_DESCRIPCION) {
            throw new ServicioException("La descripción no puede tener más de " + MAX_DESCRIPCION + " caracteres");
        }
        enfermedad.setNombre(nombre);
        enfermedad.setDescripcion(descripcion);

        try {
            Optional<Enfermedad> existente = enfermedadDAO.buscarPorNombre(nombre);
            if (existente.isPresent() && existente.get().getIdEnfermedad() != enfermedad.getIdEnfermedad()) {
                throw new ServicioException("Ya existe una enfermedad llamada \"" + nombre + "\"");
            }

            if (enfermedad.getIdEnfermedad() == 0) {
                enfermedadDAO.insertar(enfermedad);
                Auditoria.registrar("Creó la enfermedad " + nombre);
            } else {
                enfermedadDAO.actualizar(enfermedad);
                Auditoria.registrar("Modificó la enfermedad " + nombre + " (ID " + enfermedad.getIdEnfermedad() + ")");
            }
        } catch (SQLException e) {
            throw new ServicioException("No fue posible guardar la enfermedad", e);
        }
    }

    public void eliminar(Enfermedad enfermedad) throws ServicioException {
        try {
            enfermedadDAO.eliminar(enfermedad.getIdEnfermedad());
            Auditoria.registrar("Eliminó la enfermedad " + enfermedad.getNombre());
        } catch (SQLException e) {
            if (e.getErrorCode() == ORA_REGISTRO_HIJO) {
                throw new ServicioException("No se puede eliminar \"" + enfermedad.getNombre()
                        + "\" porque tiene diagnósticos registrados", e);
            }
            throw new ServicioException("No fue posible eliminar la enfermedad", e);
        }
    }
}