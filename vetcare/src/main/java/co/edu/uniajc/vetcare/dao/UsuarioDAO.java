package co.edu.uniajc.vetcare.dao;

import co.edu.uniajc.vetcare.modelo.Rol;
import co.edu.uniajc.vetcare.modelo.Usuario;
import co.edu.uniajc.vetcare.util.ConexionBD;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UsuarioDAO {

    private static final String SQL_BUSCAR_POR_USERNAME = """
            SELECT u.iduser, u.nomuser, u.apelluser, u.fecha_naci, u.username,
                   u.password, u.estado,
                   r.idrol, r.nomrol, r.descrol
            FROM Tuser u
            JOIN tRol r ON r.idrol = u.idrol
            WHERE u.username = ?
            """;

    public Optional<Usuario> buscarPorUsername(String username) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR_POR_USERNAME)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
                return Optional.empty();
            }
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        Rol rol = new Rol(
                rs.getInt("idrol"),
                rs.getString("nomrol"),
                rs.getString("descrol"));

        Usuario usuario = new Usuario();
        usuario.setIdUsuario(rs.getInt("iduser"));
        usuario.setNombre(rs.getString("nomuser"));
        usuario.setApellido(rs.getString("apelluser"));
        Date fecha = rs.getDate("fecha_naci");
        usuario.setFechaNacimiento(fecha != null ? fecha.toLocalDate() : null);
        usuario.setUsername(rs.getString("username"));
        usuario.setPasswordHash(rs.getString("password"));
        usuario.setEstado(rs.getString("estado"));
        usuario.setRol(rol);
        return usuario;
    }
}