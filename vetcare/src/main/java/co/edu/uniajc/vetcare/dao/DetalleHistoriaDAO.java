package co.edu.uniajc.vetcare.dao;

import co.edu.uniajc.vetcare.modelo.DetalleHistoria;
import co.edu.uniajc.vetcare.util.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DetalleHistoriaDAO {

    private static final String SQL_ATENDER_CITA = """
            UPDATE cita SET estado = 'ATENDIDA'
            WHERE id_cita = ?
            AND   id_veteri = ?
            AND   estado IN ('PROGRAMADA', 'CONFIRMADA', 'EN_ATENCION')
            """;
    private static final String SQL_HISTORIA_DE_MASCOTA =
            "SELECT id_histoclinica FROM thistoria_clinica WHERE id_mascota = ?";
    private static final String SQL_INSERTAR = """
            INSERT INTO tdetalle_historia (fechadeta_historia, descrdeta_historia,
                                           id_histoclinica, id_veteri, id_cita)
            VALUES (SYSDATE, ?, ?, ?, ?)
            """;
    private static final String SQL_ACTUALIZAR_HISTORIA =
            "UPDATE thistoria_clinica SET fecha_ultimo = SYSDATE WHERE id_histoclinica = ?";

    /**
     * Registra la atención de una cita en una sola transacción (RF-006):
     * pasa la cita a ATENDIDA, agrega el detalle a la historia clínica y actualiza
     * la fecha de la última atención. Devuelve false si la cita ya no estaba pendiente
     * o no es del veterinario; en ese caso no se guarda nada.
     */
    public boolean registrarAtencion(DetalleHistoria detalle) throws SQLException {
        int idCita = detalle.getCita().getIdCita();
        int idVeterinario = detalle.getVeterinario().getIdVeterinario();
        int idMascota = detalle.getCita().getMascota().getIdMascota();

        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement psCita = con.prepareStatement(SQL_ATENDER_CITA);
                 PreparedStatement psHistoria = con.prepareStatement(SQL_HISTORIA_DE_MASCOTA);
                 PreparedStatement psInsertar = con.prepareStatement(SQL_INSERTAR, new String[]{"id_detahistoria"});
                 PreparedStatement psActualizar = con.prepareStatement(SQL_ACTUALIZAR_HISTORIA)) {

                psCita.setInt(1, idCita);
                psCita.setInt(2, idVeterinario);
                if (psCita.executeUpdate() == 0) {
                    con.rollback();
                    return false;
                }

                int idHistoria;
                psHistoria.setInt(1, idMascota);
                try (ResultSet rs = psHistoria.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("La mascota no tiene historia clínica");
                    }
                    idHistoria = rs.getInt(1);
                }

                psInsertar.setString(1, detalle.getDescripcion());
                psInsertar.setInt(2, idHistoria);
                psInsertar.setInt(3, idVeterinario);
                psInsertar.setInt(4, idCita);
                psInsertar.executeUpdate();
                try (ResultSet keys = psInsertar.getGeneratedKeys()) {
                    if (keys.next()) {
                        detalle.setIdDetalle(keys.getInt(1));
                    }
                }

                psActualizar.setInt(1, idHistoria);
                psActualizar.executeUpdate();

                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }
}