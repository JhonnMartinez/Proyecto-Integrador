package co.edu.uniajc.vetcare.servicio;

import co.edu.uniajc.vetcare.dao.VacunaDAO;
import co.edu.uniajc.vetcare.modelo.Vacuna;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class VacunaService {

    private static final int MAX_NOMBRE = 100;
    private static final int MAX_DESCRIPCION = 200;
    private static final int ORA_REGISTRO_HIJO = 2292;

    private final VacunaDAO vacunaDAO = new VacunaDAO();

    public List<Vacuna> listar() throws ServicioException {
        try {
            return vacunaDAO.listar();
        } catch (SQLException e) {
            throw new ServicioException("No fue posible consultar las vacunas", e);
        }
    }

    public void guardar(Vacuna vacuna) throws ServicioException {
        String nombre = vacuna.getNombre() == null ? "" : vacuna.getNombre().trim();
        String descripcion = vacuna.getDescripcion() == null ? "" : vacuna.getDescripcion().trim();
        if (nombre.isEmpty()) {
            throw new ServicioException("El nombre de la vacuna es obligatorio");
        }
        if (nombre.length() > MAX_NOMBRE) {
            throw new ServicioException("El nombre no puede tener más de " + MAX_NOMBRE + " caracteres");
        }
        if (descripcion.length() > MAX_DESCRIPCION) {
            throw new ServicioException("La descripción no puede tener más de " + MAX_DESCRIPCION + " caracteres");
        }
        vacuna.setNombre(nombre);
        vacuna.setDescripcion(descripcion.isEmpty() ? null : descripcion);

        try {
            Optional<Vacuna> existente = vacunaDAO.buscarPorNombre(nombre);
            if (existente.isPresent() && existente.get().getIdVacuna() != vacuna.getIdVacuna()) {
                throw new ServicioException("Ya existe una vacuna llamada \"" + nombre + "\"");
            }

            if (vacuna.getIdVacuna() == 0) {
                vacunaDAO.insertar(vacuna);
                Auditoria.registrar("Creó la vacuna " + nombre);
            } else {
                vacunaDAO.actualizar(vacuna);
                Auditoria.registrar("Modificó la vacuna " + nombre + " (ID " + vacuna.getIdVacuna() + ")");
            }
        } catch (SQLException e) {
            throw new ServicioException("No fue posible guardar la vacuna", e);
        }
    }

    public void eliminar(Vacuna vacuna) throws ServicioException {
        try {
            vacunaDAO.eliminar(vacuna.getIdVacuna());
            Auditoria.registrar("Eliminó la vacuna " + vacuna.getNombre());
        } catch (SQLException e) {
            if (e.getErrorCode() == ORA_REGISTRO_HIJO) {
                throw new ServicioException("No se puede eliminar \"" + vacuna.getNombre()
                        + "\" porque ya fue aplicada a mascotas", e);
            }
            throw new ServicioException("No fue posible eliminar la vacuna", e);
        }
    }
}