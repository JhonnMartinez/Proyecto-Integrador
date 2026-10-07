package co.edu.uniajc.vetcare.servicio;

import co.edu.uniajc.vetcare.dao.EspecieDAO;
import co.edu.uniajc.vetcare.modelo.Especie;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class EspecieService {

    private static final int MAX_NOMBRE = 30;
    private static final int ORA_REGISTRO_HIJO = 2292;

    private final EspecieDAO especieDAO = new EspecieDAO();

    public List<Especie> listar() throws ServicioException {
        try {
            return especieDAO.listar();
        } catch (SQLException e) {
            throw new ServicioException("No fue posible consultar las especies", e);
        }
    }

    public void guardar(Especie especie) throws ServicioException {
        String nombre = especie.getNombre() == null ? "" : especie.getNombre().trim();
        if (nombre.isEmpty()) {
            throw new ServicioException("El nombre de la especie es obligatorio");
        }
        if (nombre.length() > MAX_NOMBRE) {
            throw new ServicioException("El nombre no puede tener más de " + MAX_NOMBRE + " caracteres");
        }
        especie.setNombre(nombre);

        try {
            Optional<Especie> existente = especieDAO.buscarPorNombre(nombre);
            if (existente.isPresent() && existente.get().getIdEspecie() != especie.getIdEspecie()) {
                throw new ServicioException("Ya existe una especie llamada \"" + nombre + "\"");
            }

            if (especie.getIdEspecie() == 0) {
                especieDAO.insertar(especie);
                Auditoria.registrar("Creó la especie " + nombre);
            } else {
                especieDAO.actualizar(especie);
                Auditoria.registrar("Modificó la especie " + nombre + " (ID " + especie.getIdEspecie() + ")");
            }
        } catch (SQLException e) {
            throw new ServicioException("No fue posible guardar la especie", e);
        }
    }

    public void eliminar(Especie especie) throws ServicioException {
        try {
            especieDAO.eliminar(especie.getIdEspecie());
            Auditoria.registrar("Eliminó la especie " + especie.getNombre());
        } catch (SQLException e) {
            if (e.getErrorCode() == ORA_REGISTRO_HIJO) {
                throw new ServicioException("No se puede eliminar \"" + especie.getNombre()
                        + "\" porque tiene razas registradas", e);
            }
            throw new ServicioException("No fue posible eliminar la especie", e);
        }
    }
}