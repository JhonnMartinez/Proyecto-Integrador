package co.edu.uniajc.vetcare.dao;

import co.edu.uniajc.vetcare.modelo.Especialidad;
import co.edu.uniajc.vetcare.util.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EspecialidadDAO {

    private static final String SQL_LISTAR =
            "SELECT idespec_veteri, nom_especialidad, desc_veteri FROM espec_veterinario ORDER BY nom_especialidad";
    private static final String SQL_BUSCAR_POR_NOMBRE =
            "SELECT idespec_veteri, nom_especialidad, desc_veteri FROM espec_veterinario WHERE UPPER(nom_especialidad) = UPPER(?)";
    private static final String SQL_INSERTAR =
            "INSERT INTO espec_veterinario (nom_especialidad, desc_veteri) VALUES (?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE espec_veterinario SET nom_especialidad = ?, desc_veteri = ? WHERE idespec_veteri = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM espec_veterinario WHERE idespec_veteri = ?";

    public List<Especialidad> listar() throws SQLException {
        List<Especialidad> especialidades = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                especialidades.add(mapear(rs));
            }
        }
        return especialidades;
    }

    public Optional<Especialidad> buscarPorNombre(String nombre) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR_POR_NOMBRE)) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    public void insertar(Especialidad especialidad) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, new String[]{"idespec_veteri"})) {
            ps.setString(1, especialidad.getNombre());
            ps.setString(2, especialidad.getDescripcion());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    especialidad.setIdEspecialidad(keys.getInt(1));
                }
            }
        }
    }

    public void actualizar(Especialidad especialidad) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, especialidad.getNombre());
            ps.setString(2, especialidad.getDescripcion());
            ps.setInt(3, especialidad.getIdEspecialidad());
            ps.executeUpdate();
        }
    }

    public void eliminar(int idEspecialidad) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, idEspecialidad);
            ps.executeUpdate();
        }
    }

    private Especialidad mapear(ResultSet rs) throws SQLException {
        return new Especialidad(rs.getInt("idespec_veteri"), rs.getString("nom_especialidad"), rs.getString("desc_veteri"));
    }
}