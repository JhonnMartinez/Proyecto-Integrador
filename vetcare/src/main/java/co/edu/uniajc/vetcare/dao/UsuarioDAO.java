package co.edu.uniajc.vetcare.dao;

import co.edu.uniajc.vetcare.modelo.Rol;
import co.edu.uniajc.vetcare.modelo.Usuario;
import co.edu.uniajc.vetcare.util.ConexionBD;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UsuarioDAO {

    private static final String SQL_SELECT = """
            SELECT u.iduser, u.nomuser, u.apelluser, u.fecha_naci, u.username,
                   u.password, u.estado,
                   r.idrol, r.nomrol, r.descrol
            FROM Tuser u
            JOIN tRol r ON r.idrol = u.idrol
            """;
    private static final String SQL_BUSCAR_POR_USERNAME =
            SQL_SELECT + " WHERE UPPER(u.username) = UPPER(?)";
    private static final String SQL_LISTAR =
            SQL_SELECT + " ORDER BY u.apelluser, u.nomuser";
    private static final String SQL_INSERTAR = """
            INSERT INTO Tuser (nomuser, apelluser, fecha_naci, edad_user,
                               username, password, estado, idrol)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;
    private static final String SQL_ACTUALIZAR = """
            UPDATE Tuser
            SET nomuser = ?, apelluser = ?, fecha_naci = ?, edad_user = ?,
                username = ?, idrol = ?
            WHERE iduser = ?
            """;
    private static final String SQL_CAMBIAR_PASSWORD =
            "UPDATE Tuser SET password = ? WHERE iduser = ?";
    private static final String SQL_CAMBIAR_ESTADO =
            "UPDATE Tuser SET estado = ? WHERE iduser = ?";

    public Optional<Usuario> buscarPorUsername(String username) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR_POR_USERNAME)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    public List<Usuario> listar() throws SQLException {
        List<Usuario> usuarios = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                usuarios.add(mapear(rs));
            }
        }
        return usuarios;
    }

    public void insertar(Usuario usuario) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, new String[]{"iduser"})) {
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getApellido());
            ps.setDate(3, Date.valueOf(usuario.getFechaNacimiento()));
            ps.setInt(4, usuario.getEdad());
            ps.setString(5, usuario.getUsername());
            ps.setString(6, usuario.getPasswordHash());
            ps.setString(7, usuario.getEstado());
            ps.setInt(8, usuario.getRol().getIdRol());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    usuario.setIdUsuario(keys.getInt(1));
                }
            }
        }
    }

    public void actualizar(Usuario usuario) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getApellido());
            ps.setDate(3, Date.valueOf(usuario.getFechaNacimiento()));
            ps.setInt(4, usuario.getEdad());
            ps.setString(5, usuario.getUsername());
            ps.setInt(6, usuario.getRol().getIdRol());
            ps.setInt(7, usuario.getIdUsuario());
            ps.executeUpdate();
        }
    }

    public void cambiarPassword(int idUsuario, String passwordHash) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_CAMBIAR_PASSWORD)) {
            ps.setString(1, passwordHash);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        }
    }

    public void cambiarEstado(int idUsuario, String estado) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_CAMBIAR_ESTADO)) {
            ps.setString(1, estado);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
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