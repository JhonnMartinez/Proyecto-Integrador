package co.edu.uniajc.vetcare.servicio;

import co.edu.uniajc.vetcare.dao.RazaDAO;
import co.edu.uniajc.vetcare.modelo.Raza;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class RazaService {

    private static final int MAX_NOMBRE = 100;
    private static final int ORA_REGISTRO_HIJO = 2292;

    private final RazaDAO razaDAO = new RazaDAO();

    public List<Raza> listar() throws ServicioException {
        try {
            return razaDAO.listar();
        } catch (SQLException e) {
            throw new ServicioException("No fue posible consultar las razas", e);
        }
    }

    public void guardar(Raza raza) throws ServicioException {
        String nombre = raza.getNombre() == null ? "" : raza.getNombre().trim();
        if (nombre.isEmpty()) {
            throw new ServicioException("El nombre de la raza es obligatorio");
        }
        if (nombre.length() > MAX_NOMBRE) {
            throw new ServicioException("El nombre no puede tener más de " + MAX_NOMBRE + " caracteres");
        }
        if (raza.getEspecie() == null) {
            throw new ServicioException("Seleccione la especie a la que pertenece la raza");
        }
        raza.setNombre(nombre);

        try {
            Optional<Raza> existente = razaDAO.buscarPorNombre(nombre, raza.getEspecie().getIdEspecie());
            if (existente.isPresent() && existente.get().getIdRaza() != raza.getIdRaza()) {
                throw new ServicioException("La especie " + raza.getEspecie().getNombre()
                        + " ya tiene una raza llamada \"" + nombre + "\"");
            }

            if (raza.getIdRaza() == 0) {
                razaDAO.insertar(raza);
                Auditoria.registrar("Creó la raza " + nombre + " (" + raza.getEspecie().getNombre() + ")");
            } else {
                razaDAO.actualizar(raza);
                Auditoria.registrar("Modificó la raza " + nombre + " (ID " + raza.getIdRaza() + ")");
            }
        } catch (SQLException e) {
            throw new ServicioException("No fue posible guardar la raza", e);
        }
    }

    public void eliminar(Raza raza) throws ServicioException {
        try {
            razaDAO.eliminar(raza.getIdRaza());
            Auditoria.registrar("Eliminó la raza " + raza.getNombre());
        } catch (SQLException e) {
            if (e.getErrorCode() == ORA_REGISTRO_HIJO) {
                throw new ServicioException("No se puede eliminar \"" + raza.getNombre()
                        + "\" porque tiene mascotas registradas", e);
            }
            throw new ServicioException("No fue posible eliminar la raza", e);
        }
    }
}