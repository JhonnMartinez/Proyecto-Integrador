package co.edu.uniajc.vetcare.dao;

import co.edu.uniajc.vetcare.modelo.Diagnostico;
import co.edu.uniajc.vetcare.modelo.Medicamento;
import co.edu.uniajc.vetcare.modelo.Tratamiento;
import co.edu.uniajc.vetcare.util.ConexionBD;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

public class DiagnosticoDAO {

    private static final String SQL_ATENCION_DE_CITA = """
            SELECT id_detahistoria FROM tdetalle_historia
            WHERE id_cita = ? AND id_veteri = ?
            """;
    private static final String SQL_INSERTAR_DIAGNOSTICO = """
            INSERT INTO tdiagnostico (fecha_diagnos, descr_diagnos, id_detahistoria, id_enfermedad)
            VALUES (SYSDATE, ?, ?, ?)
            """;
    private static final String SQL_INSERTAR_TRATAMIENTO = """
            INSERT INTO tratamiento (fechainicio_trata, fechafin_trata, descr_trata, id_diagnostico)
            VALUES (?, ?, ?, ?)
            """;
    private static final String SQL_INSERTAR_MEDICAMENTO = """
            INSERT INTO tmedicamento (nom_medicamento, descr_medicamento, dosis, id_tratamiento)
            VALUES (?, ?, ?, ?)
            """;

    /**
     * Guarda el diagnóstico, su tratamiento y los medicamentos en una sola transacción (RF-007).
     * Devuelve false si la cita no tiene una atención registrada por ese veterinario.
     */
    public boolean registrar(int idCita, int idVeterinario, Diagnostico diagnostico) throws SQLException {
        Tratamiento tratamiento = diagnostico.getTratamiento();

        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement psAtencion = con.prepareStatement(SQL_ATENCION_DE_CITA);
                 PreparedStatement psDiagnostico = con.prepareStatement(SQL_INSERTAR_DIAGNOSTICO, new String[]{"id_diagnostico"});
                 PreparedStatement psTratamiento = con.prepareStatement(SQL_INSERTAR_TRATAMIENTO, new String[]{"id_tratamiento"});
                 PreparedStatement psMedicamento = con.prepareStatement(SQL_INSERTAR_MEDICAMENTO)) {

                int idDetalle;
                psAtencion.setInt(1, idCita);
                psAtencion.setInt(2, idVeterinario);
                try (ResultSet rs = psAtencion.executeQuery()) {
                    if (!rs.next()) {
                        con.rollback();
                        return false;
                    }
                    idDetalle = rs.getInt(1);
                }

                psDiagnostico.setString(1, diagnostico.getDescripcion());
                psDiagnostico.setInt(2, idDetalle);
                psDiagnostico.setInt(3, diagnostico.getEnfermedad().getIdEnfermedad());
                psDiagnostico.executeUpdate();
                diagnostico.setIdDiagnostico(llaveGenerada(psDiagnostico));

                psTratamiento.setDate(1, Date.valueOf(tratamiento.getFechaInicio()));
                if (tratamiento.getFechaFin() != null) {
                    psTratamiento.setDate(2, Date.valueOf(tratamiento.getFechaFin()));
                } else {
                    psTratamiento.setNull(2, Types.DATE);
                }
                psTratamiento.setString(3, tratamiento.getDescripcion());
                psTratamiento.setInt(4, diagnostico.getIdDiagnostico());
                psTratamiento.executeUpdate();
                tratamiento.setIdTratamiento(llaveGenerada(psTratamiento));

                for (Medicamento m : tratamiento.getMedicamentos()) {
                    psMedicamento.setString(1, m.getNombre());
                    psMedicamento.setString(2, m.getDescripcion());
                    psMedicamento.setString(3, m.getDosis());
                    psMedicamento.setInt(4, tratamiento.getIdTratamiento());
                    psMedicamento.addBatch();
                }
                psMedicamento.executeBatch();

                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    private int llaveGenerada(PreparedStatement ps) throws SQLException {
        try (ResultSet keys = ps.getGeneratedKeys()) {
            if (!keys.next()) {
                throw new SQLException("Oracle no devolvió el ID generado");
            }
            return keys.getInt(1);
        }
    }
}