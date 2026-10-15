package co.edu.uniajc.vetcare.servicio;

import co.edu.uniajc.vetcare.dao.EspecialidadDAO;
import co.edu.uniajc.vetcare.modelo.Especialidad;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class EspecialidadService {

    private static final int MAX_NOMBRE = 100;
    private static final int MAX_DESCRIPCION = 300;
    private static final int ORA_REGISTRO_HIJO = 2292;

    private final EspecialidadDAO especialidadDAO = new EspecialidadDAO();

    public List<Especialidad> listar() throws ServicioException {
        try {
            return especialidadDAO.listar();
        } catch (SQLException e) {
            throw new ServicioException("No fue posible consultar las especialidades", e);
        }
    }

    public void guardar(Especialidad especialidad) throws ServicioException {
        String nombre = especialidad.getNombre() == null ? "" : especialidad.getNombre().trim();
        String descripcion = especialidad.getDescripcion() == null ? "" : especialidad.getDescripcion().trim();
        if (nombre.isEmpty()) {
            throw new ServicioException("El nombre de la especialidad es obligatorio");
        }
        if (nombre.length() > MAX_NOMBRE) {
            throw new ServicioException("El nombre no puede tener más de " + MAX_NOMBRE + " caracteres");
        }
        if (descripcion.isEmpty()) {
            throw new ServicioException("La descripción de la especialidad es obligatoria");
        }
        if (descripcion.length() > MAX_DESCRIPCION) {
            throw new ServicioException("La descripción no puede tener más de " + MAX_DESCRIPCION + " caracteres");
        }
        especialidad.setNombre(nombre);
        especialidad.setDescripcion(descripcion);

        try {
            Optional<Especialidad> existente = especialidadDAO.buscarPorNombre(nombre);
            if (existente.isPresent() && existente.get().getIdEspecialidad() != especialidad.getIdEspecialidad()) {
                throw new ServicioException("Ya existe una especialidad llamada \"" + nombre + "\"");
            }

            if (especialidad.getIdEspecialidad() == 0) {
                especialidadDAO.insertar(especialidad);
                Auditoria.registrar("Creó la especialidad " + nombre);
            } else {
                especialidadDAO.actualizar(especialidad);
                Auditoria.registrar("Modificó la especialidad " + nombre + " (ID " + especialidad.getIdEspecialidad() + ")");
            }
        } catch (SQLException e) {
            throw new ServicioException("No fue posible guardar la especialidad", e);
        }
    }

    public void eliminar(Especialidad especialidad) throws ServicioException {
        try {
            especialidadDAO.eliminar(especialidad.getIdEspecialidad());
            Auditoria.registrar("Eliminó la especialidad " + especialidad.getNombre());
        } catch (SQLException e) {
            if (e.getErrorCode() == ORA_REGISTRO_HIJO) {
                throw new ServicioException("No se puede eliminar \"" + especialidad.getNombre()
                        + "\" porque tiene veterinarios asignados", e);
            }
            throw new ServicioException("No fue posible eliminar la especialidad", e);
        }
    }
}