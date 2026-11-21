package co.edu.uniajc.vetcare.servicio;

import co.edu.uniajc.vetcare.dao.BitacoraDAO;
import co.edu.uniajc.vetcare.modelo.Bitacora;
import co.edu.uniajc.vetcare.modelo.Usuario;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/** Consulta de la bitácora (RF-009). Solo lectura: los registros no se modifican ni se borran (RN1). */
public class BitacoraService {

    private final BitacoraDAO bitacoraDAO = new BitacoraDAO();

    public List<Bitacora> consultar(Usuario usuario, LocalDate desde, LocalDate hasta) throws ServicioException {
        if (desde != null && hasta != null && hasta.isBefore(desde)) {
            throw new ServicioException("La fecha \"hasta\" no puede ser anterior a la fecha \"desde\"");
        }
        try {
            Integer idUsuario = usuario == null ? null : usuario.getIdUsuario();
            return bitacoraDAO.consultar(idUsuario, desde, hasta);
        } catch (SQLException e) {
            throw new ServicioException("No fue posible consultar la bitácora", e);
        }
    }
}