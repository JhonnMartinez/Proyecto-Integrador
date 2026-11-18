package co.edu.uniajc.vetcare.dao;

import co.edu.uniajc.vetcare.modelo.Cita;
import co.edu.uniajc.vetcare.modelo.Cliente;
import co.edu.uniajc.vetcare.modelo.Mascota;
import co.edu.uniajc.vetcare.modelo.Veterinario;
import co.edu.uniajc.vetcare.util.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CitaDAO {

    private static final String SQL_AGENDA = """
            SELECT ci.id_cita, ci.fecha_cita, ci.motivo_cita, ci.estado,
                   m.id_mascota, m.nom_mascota,
                   c.id_cliente, c.num_documento, c.nombre_cliente, c.apellido_cliente, c.tel_cliente,
                   v.id_veteri, v.nom_veteri, v.apell_veteri
            FROM cita ci
            JOIN tmascota m     ON m.id_mascota = ci.id_mascota
            JOIN Cliente c      ON c.id_cliente = m.id_cliente
            JOIN tveterinario v ON v.id_veteri = ci.id_veteri
            WHERE ci.id_veteri = ?
            AND   ci.fecha_cita >= ?
            AND   ci.fecha_cita <  ?
            ORDER BY ci.fecha_cita
            """;
    private static final String SQL_CONTAR_EN_HORARIO = """
            SELECT COUNT(*)
            FROM cita
            WHERE id_veteri = ?
            AND   fecha_cita = ?
            AND   estado <> 'CANCELADA'
            """;
    private static final String SQL_INSERTAR = """
            INSERT INTO cita (fecha_cita, motivo_cita, estado, id_mascota, id_veteri)
            VALUES (?, ?, ?, ?, ?)
            """;
    private static final String SQL_CAMBIAR_ESTADO =
            "UPDATE cita SET estado = ? WHERE id_cita = ?";

    /** Citas de un veterinario en un día, ordenadas por hora. */
    public List<Cita> listarPorVeterinarioYDia(int idVeterinario, LocalDate dia) throws SQLException {
        List<Cita> citas = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_AGENDA)) {
            ps.setInt(1, idVeterinario);
            ps.setTimestamp(2, Timestamp.valueOf(dia.atStartOfDay()));
            ps.setTimestamp(3, Timestamp.valueOf(dia.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    citas.add(mapear(rs));
                }
            }
        }
        return citas;
    }

    /** Cuántas citas activas (no canceladas) tiene el veterinario en esa fecha y hora. */
    public int contarCitasEnHorario(int idVeterinario, LocalDateTime fechaHora) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_CONTAR_EN_HORARIO)) {
            ps.setInt(1, idVeterinario);
            ps.setTimestamp(2, Timestamp.valueOf(fechaHora));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public void insertar(Cita cita) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, new String[]{"id_cita"})) {
            ps.setTimestamp(1, Timestamp.valueOf(cita.getFechaHora()));
            ps.setString(2, cita.getMotivo());
            ps.setString(3, cita.getEstado());
            ps.setInt(4, cita.getMascota().getIdMascota());
            ps.setInt(5, cita.getVeterinario().getIdVeterinario());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    cita.setIdCita(keys.getInt(1));
                }
            }
        }
    }

    public void cambiarEstado(int idCita, String estado) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_CAMBIAR_ESTADO)) {
            ps.setString(1, estado);
            ps.setInt(2, idCita);
            ps.executeUpdate();
        }
    }

    private Cita mapear(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente();
        cliente.setIdCliente(rs.getInt("id_cliente"));
        cliente.setNumDocumento(rs.getLong("num_documento"));
        cliente.setNombre(rs.getString("nombre_cliente"));
        cliente.setApellido(rs.getString("apellido_cliente"));
        cliente.setTelefono(rs.getLong("tel_cliente"));

        Mascota mascota = new Mascota();
        mascota.setIdMascota(rs.getInt("id_mascota"));
        mascota.setNombre(rs.getString("nom_mascota"));
        mascota.setCliente(cliente);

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
        return cita;
    }
}