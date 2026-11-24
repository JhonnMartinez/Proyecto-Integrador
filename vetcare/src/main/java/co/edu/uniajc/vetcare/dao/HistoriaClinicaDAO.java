package co.edu.uniajc.vetcare.dao;

import co.edu.uniajc.vetcare.modelo.Cita;
import co.edu.uniajc.vetcare.modelo.DetalleHistoria;
import co.edu.uniajc.vetcare.modelo.Diagnostico;
import co.edu.uniajc.vetcare.modelo.Enfermedad;
import co.edu.uniajc.vetcare.modelo.HistoriaClinica;
import co.edu.uniajc.vetcare.modelo.Mascota;
import co.edu.uniajc.vetcare.modelo.Medicamento;
import co.edu.uniajc.vetcare.modelo.Tratamiento;
import co.edu.uniajc.vetcare.modelo.Veterinario;
import co.edu.uniajc.vetcare.util.ConexionBD;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class HistoriaClinicaDAO {

    private static final String SQL_HISTORIA = """
            SELECT id_histoclinica, fecha_inicio, fecha_ultimo
            FROM thistoria_clinica
            WHERE id_mascota = ?
            """;
    private static final String SQL_DETALLES = """
            SELECT d.id_detahistoria, d.fechadeta_historia, d.descrdeta_historia,
                   ci.id_cita, ci.fecha_cita, ci.motivo_cita, ci.estado,
                   v.id_veteri, v.nom_veteri, v.apell_veteri
            FROM tdetalle_historia d
            JOIN cita ci        ON ci.id_cita = d.id_cita
            JOIN tveterinario v ON v.id_veteri = d.id_veteri
            WHERE d.id_histoclinica = ?
            ORDER BY d.fechadeta_historia DESC, d.id_detahistoria DESC
            """;
    private static final String SQL_DIAGNOSTICOS = """
            SELECT dg.id_diagnostico, dg.descr_diagnos, dg.id_detahistoria,
                   e.id_enfermedad, e.nom_enfermedad, e.desc_enfermedad,
                   t.id_tratamiento, t.fechainicio_trata, t.fechafin_trata, t.descr_trata
            FROM tdiagnostico dg
            JOIN tdetalle_historia d ON d.id_detahistoria = dg.id_detahistoria
            JOIN tenfermedad e       ON e.id_enfermedad = dg.id_enfermedad
            LEFT JOIN tratamiento t  ON t.id_diagnostico = dg.id_diagnostico
            WHERE d.id_histoclinica = ?
            ORDER BY dg.id_diagnostico
            """;
    private static final String SQL_MEDICAMENTOS = """
            SELECT m.id_medicamento, m.nom_medicamento, m.descr_medicamento, m.dosis, m.id_tratamiento
            FROM tmedicamento m
            JOIN tratamiento t       ON t.id_tratamiento = m.id_tratamiento
            JOIN tdiagnostico dg     ON dg.id_diagnostico = t.id_diagnostico
            JOIN tdetalle_historia d ON d.id_detahistoria = dg.id_detahistoria
            WHERE d.id_histoclinica = ?
            ORDER BY m.id_medicamento
            """;


    public Optional<HistoriaClinica> buscarPorMascota(Mascota mascota) throws SQLException {
        try (Connection con = ConexionBD.getConnection()) {
            HistoriaClinica historia;
            try (PreparedStatement ps = con.prepareStatement(SQL_HISTORIA)) {
                ps.setInt(1, mascota.getIdMascota());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return Optional.empty();
                    }
                    historia = new HistoriaClinica();
                    historia.setIdHistoria(rs.getInt("id_histoclinica"));
                    historia.setFechaInicio(rs.getDate("fecha_inicio").toLocalDate());
                    historia.setFechaUltimaAtencion(rs.getDate("fecha_ultimo").toLocalDate());
                    historia.setMascota(mascota);
                }
            }

            // 1. Atenciones de la historia
            Map<Integer, DetalleHistoria> detalles = new HashMap<>();
            try (PreparedStatement ps = con.prepareStatement(SQL_DETALLES)) {
                ps.setInt(1, historia.getIdHistoria());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        DetalleHistoria detalle = mapearDetalle(rs, mascota);
                        historia.getDetalles().add(detalle);
                        detalles.put(detalle.getIdDetalle(), detalle);
                    }
                }
            }

            // 2. Diagnósticos de cada atención, con su tratamiento
            Map<Integer, Tratamiento> tratamientos = new HashMap<>();
            try (PreparedStatement ps = con.prepareStatement(SQL_DIAGNOSTICOS)) {
                ps.setInt(1, historia.getIdHistoria());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Diagnostico diagnostico = mapearDiagnostico(rs);
                        detalles.get(rs.getInt("id_detahistoria")).getDiagnosticos().add(diagnostico);
                        if (diagnostico.getTratamiento() != null) {
                            tratamientos.put(diagnostico.getTratamiento().getIdTratamiento(), diagnostico.getTratamiento());
                        }
                    }
                }
            }

            // 3. Medicamentos de cada tratamiento
            try (PreparedStatement ps = con.prepareStatement(SQL_MEDICAMENTOS)) {
                ps.setInt(1, historia.getIdHistoria());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Medicamento medicamento = new Medicamento();
                        medicamento.setIdMedicamento(rs.getInt("id_medicamento"));
                        medicamento.setNombre(rs.getString("nom_medicamento"));
                        medicamento.setDescripcion(rs.getString("descr_medicamento"));
                        medicamento.setDosis(rs.getString("dosis"));
                        tratamientos.get(rs.getInt("id_tratamiento")).getMedicamentos().add(medicamento);
                    }
                }
            }
            return Optional.of(historia);
        }
    }

    private DetalleHistoria mapearDetalle(ResultSet rs, Mascota mascota) throws SQLException {
        Veterinario veterinario = new Veterinario();
        veterinario.setIdVeterinario(rs.getInt("id_veteri"));
        veterinario.setNombre(rs.getString("nom_veteri"));
        veterinario.setApellido(rs.getString("apell_veteri"));

        Cita cita = new Cita();
        cita.setIdCita(rs.getInt("id_cita"));
        cita.setFechaHora(rs.getTimestamp("fecha_cita").toLocalDateTime());
        cita.setMotivo(rs.getString("motivo_cita"));
        cita.setEstado(rs.getString("estado"));
        cita.setMascota(mascota);
        cita.setVeterinario(veterinario);

        DetalleHistoria detalle = new DetalleHistoria();
        detalle.setIdDetalle(rs.getInt("id_detahistoria"));
        detalle.setFecha(rs.getTimestamp("fechadeta_historia").toLocalDateTime());
        detalle.setDescripcion(rs.getString("descrdeta_historia"));
        detalle.setCita(cita);
        detalle.setVeterinario(veterinario);
        return detalle;
    }

    private Diagnostico mapearDiagnostico(ResultSet rs) throws SQLException {
        Diagnostico diagnostico = new Diagnostico();
        diagnostico.setIdDiagnostico(rs.getInt("id_diagnostico"));
        diagnostico.setDescripcion(rs.getString("descr_diagnos"));
        diagnostico.setEnfermedad(new Enfermedad(rs.getInt("id_enfermedad"),
                rs.getString("nom_enfermedad"), rs.getString("desc_enfermedad")));

        int idTratamiento = rs.getInt("id_tratamiento");
        if (!rs.wasNull()) {
            Tratamiento tratamiento = new Tratamiento();
            tratamiento.setIdTratamiento(idTratamiento);
            tratamiento.setFechaInicio(rs.getDate("fechainicio_trata").toLocalDate());
            Date fin = rs.getDate("fechafin_trata");
            tratamiento.setFechaFin(fin == null ? null : fin.toLocalDate());
            tratamiento.setDescripcion(rs.getString("descr_trata"));
            diagnostico.setTratamiento(tratamiento);
        }
        return diagnostico;
    }
}