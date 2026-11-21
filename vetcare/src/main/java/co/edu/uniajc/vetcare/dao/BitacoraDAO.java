package co.edu.uniajc.vetcare.dao;

import co.edu.uniajc.vetcare.modelo.Bitacora;
import co.edu.uniajc.vetcare.modelo.Rol;
import co.edu.uniajc.vetcare.modelo.Usuario;
import co.edu.uniajc.vetcare.util.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BitacoraDAO {

    private static final String SQL_REGISTRAR = """
            INSERT INTO tbitacora (descaccion, fecha_accion, iduser)
            VALUES (?, SYSTIMESTAMP, ?)
            """;
    private static final String SQL_CONSULTAR = """
            SELECT b.idbitacora, b.fecha_accion, b.descaccion,
                   u.iduser, u.username, u.nomuser, u.apelluser,
                   r.idrol, r.nomrol, r.descrol
            FROM tbitacora b
            JOIN Tuser u ON u.iduser = b.iduser
            JOIN tRol  r ON r.idrol = u.idrol
            WHERE 1 = 1
            """;

    public void registrar(int idUsuario, String descripcion) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_REGISTRAR)) {
            ps.setString(1, descripcion);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        }
    }

    /**
     * Consulta la bitácora con filtros opcionales (RF-009): cada filtro que llega en null no se aplica.
     * Devuelve las acciones de la más reciente a la más antigua.
     */
    public List<Bitacora> consultar(Integer idUsuario, LocalDate desde, LocalDate hasta) throws SQLException {
        StringBuilder sql = new StringBuilder(SQL_CONSULTAR);
        List<Object> parametros = new ArrayList<>();
        if (idUsuario != null) {
            sql.append(" AND b.iduser = ?");
            parametros.add(idUsuario);
        }
        if (desde != null) {
            sql.append(" AND b.fecha_accion >= ?");
            parametros.add(Timestamp.valueOf(desde.atStartOfDay()));
        }
        if (hasta != null) {
            sql.append(" AND b.fecha_accion < ?");
            parametros.add(Timestamp.valueOf(hasta.plusDays(1).atStartOfDay()));
        }
        sql.append(" ORDER BY b.fecha_accion DESC, b.idbitacora DESC");

        List<Bitacora> registros = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametros.size(); i++) {
                ps.setObject(i + 1, parametros.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    registros.add(mapear(rs));
                }
            }
        }
        return registros;
    }

    private Bitacora mapear(ResultSet rs) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(rs.getInt("iduser"));
        usuario.setUsername(rs.getString("username"));
        usuario.setNombre(rs.getString("nomuser"));
        usuario.setApellido(rs.getString("apelluser"));
        usuario.setRol(new Rol(rs.getInt("idrol"), rs.getString("nomrol"), rs.getString("descrol")));

        Bitacora b = new Bitacora();
        b.setIdBitacora(rs.getInt("idbitacora"));
        b.setFechaAccion(rs.getTimestamp("fecha_accion").toLocalDateTime());
        b.setDescripcion(rs.getString("descaccion"));
        b.setUsuario(usuario);
        return b;
    }
}