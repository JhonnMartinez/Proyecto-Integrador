package co.edu.uniajc.vetcare.servicio;

import co.edu.uniajc.vetcare.dao.AplicacionVacunaDAO;
import co.edu.uniajc.vetcare.modelo.AplicacionVacuna;
import co.edu.uniajc.vetcare.modelo.Mascota;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class VacunacionService {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final AplicacionVacunaDAO aplicacionVacunaDAO = new AplicacionVacunaDAO();

    /** Carné de vacunación de la mascota (RF-008). */
    public List<AplicacionVacuna> consultarCarne(Mascota mascota) throws ServicioException {
        if (mascota == null) {
            return List.of();
        }
        try {
            return aplicacionVacunaDAO.listarPorMascota(mascota);
        } catch (SQLException e) {
            throw new ServicioException("No fue posible consultar el carné de vacunación", e);
        }
    }

    /** Registra una vacuna aplicada. La misma vacuna se puede aplicar varias veces (RN1: refuerzos). */
    public void registrar(AplicacionVacuna aplicacion) throws ServicioException {
        if (aplicacion.getVeterinario() == null) {
            throw new ServicioException("Su usuario no está asociado a un veterinario. Contacte al administrador");
        }
        if (aplicacion.getMascota() == null) {
            throw new ServicioException("Busque al dueño y seleccione la mascota");
        }
        if (aplicacion.getVacuna() == null) {
            throw new ServicioException("Seleccione la vacuna de la lista");
        }

        LocalDate aplicada = aplicacion.getFechaAplicacion();
        LocalDate proxima = aplicacion.getProximaDosis();
        if (aplicada == null) {
            throw new ServicioException("Seleccione la fecha de aplicación");
        }
        if (aplicada.isAfter(LocalDate.now())) {
            throw new ServicioException("La fecha de aplicación no puede ser posterior a hoy");
        }
        if (proxima == null) {
            throw new ServicioException("Seleccione la fecha de la próxima dosis");
        }
        if (proxima.isBefore(aplicada)) {
            throw new ServicioException("La próxima dosis no puede ser anterior a la fecha de aplicación");
        }

        try {
            aplicacionVacunaDAO.insertar(aplicacion);
            Auditoria.registrar("Registró la vacuna " + aplicacion.getVacuna().getNombre()
                    + " a la mascota " + aplicacion.getMascota().getNombre()
                    + " (próxima dosis " + proxima.format(FORMATO_FECHA) + ")");
        } catch (SQLException e) {
            throw new ServicioException("No fue posible registrar la vacuna", e);
        }
    }
}