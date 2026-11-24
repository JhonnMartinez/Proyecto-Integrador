package co.edu.uniajc.vetcare.servicio;

import co.edu.uniajc.vetcare.dao.HistoriaClinicaDAO;
import co.edu.uniajc.vetcare.modelo.HistoriaClinica;
import co.edu.uniajc.vetcare.modelo.Mascota;
import java.sql.SQLException;


public class HistoriaClinicaService {

    private final HistoriaClinicaDAO historiaDAO = new HistoriaClinicaDAO();

    public HistoriaClinica consultar(Mascota mascota) throws ServicioException {
        if (mascota == null) {
            throw new ServicioException("Busque al dueño y seleccione la mascota");
        }
        try {
            HistoriaClinica historia = historiaDAO.buscarPorMascota(mascota)
                    .orElseThrow(() -> new ServicioException(
                            "La mascota " + mascota.getNombre() + " no tiene historia clínica"));
            // La historia tiene datos de salud: se deja constancia de quién la consultó
            Auditoria.registrar("Consultó la historia clínica de la mascota " + mascota.getNombre());
            return historia;
        } catch (SQLException e) {
            throw new ServicioException("No fue posible consultar la historia clínica", e);
        }
    }
}