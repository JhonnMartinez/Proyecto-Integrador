package co.edu.uniajc.vetcare.dao;

import co.edu.uniajc.vetcare.modelo.Especialidad;
import co.edu.uniajc.vetcare.modelo.Usuario;
import co.edu.uniajc.vetcare.modelo.Veterinario;
import co.edu.uniajc.vetcare.util.ConexionBD;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class VeterinarioDAO {

    private static final String SQL_SELECT = """
            SELECT v.id_veteri, v.nom_veteri, v.apell_veteri, v.fechanaci_veteri, v.genero_veteri,
                   v.tel_veteri, v.email_veteri, v.direcci_veteri,
                   e.idespec_veteri, e.nom_especialidad, e.desc_veteri,
                   u.iduser, u.username, u.nomuser, u.apelluser
            FROM tveterinario v
            JOIN espec_veterinario e ON e.idespec_veteri = v.idespec_veteri
            LEFT JOIN Tuser u        ON u.iduser = v.iduser
            """;
    private static final String SQL_LISTAR =
            SQL_SELECT + " ORDER BY v.apell_veteri, v.nom_veteri";
    private static final String SQL_BUSCAR_POR_USUARIO =
            SQL_SELECT + " WHERE v.iduser = ?";
    private static final String SQL_USUARIOS_DISPONIBLES = """
            SELECT u.iduser, u.username, u.nomuser, u.apelluser
            FROM Tuser u
            JOIN tRol r ON r.idrol = u.idrol
            WHERE r.nomrol = 'VETERINARIO'
            AND   u.estado = 'ACTIVO'
            AND   (NOT EXISTS (SELECT 1 FROM tveterinario v WHERE v.iduser = u.iduser)
                   OR u.iduser = ?)
            ORDER BY u.username
            """;
    private static final String SQL_INSERTAR = """
            INSERT INTO tveterinario (nom_veteri, apell_veteri, fechanaci_veteri, edad_veteri,
                                      genero_veteri, tel_veteri, email_veteri, direcci_veteri,
                                      idespec_veteri, iduser)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
    private static final String SQL_ACTUALIZAR = """
            UPDATE tveterinario
            SET nom_veteri = ?, apell_veteri = ?, fechanaci_veteri = ?, edad_veteri = ?,
                genero_veteri = ?, tel_veteri = ?, email_veteri = ?, direcci_veteri = ?,
                idespec_veteri = ?, iduser = ?
            WHERE id_veteri = ?
            """;

    public List<Veterinario> listar() throws SQLException {
        List<Veterinario> veterinarios = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                veterinarios.add(mapear(rs));
            }
        }
        return veterinarios;
    }

    /** Veterinario asociado a un usuario del sistema (para saber de quién es la agenda). */
    public Optional<Veterinario> buscarPorUsuario(int idUsuario) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR_POR_USUARIO)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    /**
     * Usuarios activos con rol VETERINARIO que aún no están unidos a un veterinario.
     * Incluye el usuario del veterinario que se está editando (idUsuarioActual).
     */
    public List<Usuario> listarUsuariosDisponibles(int idUsuarioActual) throws SQLException {
        List<Usuario> usuarios = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_USUARIOS_DISPONIBLES)) {
            ps.setInt(1, idUsuarioActual);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    usuarios.add(mapearUsuario(rs));
                }
            }
        }
        return usuarios;
    }

    public void insertar(Veterinario veterinario) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, new String[]{"id_veteri"})) {
            llenarParametros(ps, veterinario);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    veterinario.setIdVeterinario(keys.getInt(1));
                }
            }
        }
    }

    public void actualizar(Veterinario veterinario) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            llenarParametros(ps, veterinario);
            ps.setInt(11, veterinario.getIdVeterinario());
            ps.executeUpdate();
        }
    }

    private void llenarParametros(PreparedStatement ps, Veterinario v) throws SQLException {
        ps.setString(1, v.getNombre());
        ps.setString(2, v.getApellido());
        ps.setDate(3, Date.valueOf(v.getFechaNacimiento()));
        ps.setInt(4, v.getEdad());
        ps.setString(5, v.getGenero());
        ps.setLong(6, v.getTelefono());
        ps.setString(7, v.getEmail());
        ps.setString(8, v.getDireccion());
        ps.setInt(9, v.getEspecialidad().getIdEspecialidad());
        if (v.getUsuario() != null) {
            ps.setInt(10, v.getUsuario().getIdUsuario());
        } else {
            ps.setNull(10, Types.INTEGER);
        }
    }

    private Veterinario mapear(ResultSet rs) throws SQLException {
        Veterinario v = new Veterinario();
        v.setIdVeterinario(rs.getInt("id_veteri"));
        v.setNombre(rs.getString("nom_veteri"));
        v.setApellido(rs.getString("apell_veteri"));
        v.setFechaNacimiento(rs.getDate("fechanaci_veteri").toLocalDate());
        v.setGenero(rs.getString("genero_veteri"));
        v.setTelefono(rs.getLong("tel_veteri"));
        v.setEmail(rs.getString("email_veteri"));
        v.setDireccion(rs.getString("direcci_veteri"));
        v.setEspecialidad(new Especialidad(
                rs.getInt("idespec_veteri"),
                rs.getString("nom_especialidad"),
                rs.getString("desc_veteri")));
        rs.getInt("iduser");
        if (!rs.wasNull()) {
            v.setUsuario(mapearUsuario(rs));
        }
        return v;
    }

    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setIdUsuario(rs.getInt("iduser"));
        u.setUsername(rs.getString("username"));
        u.setNombre(rs.getString("nomuser"));
        u.setApellido(rs.getString("apelluser"));
        return u;
    }
}