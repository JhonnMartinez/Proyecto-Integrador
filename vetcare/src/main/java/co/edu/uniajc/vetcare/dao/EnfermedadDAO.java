package co.edu.uniajc.vetcare.dao;

import co.edu.uniajc.vetcare.modelo.Enfermedad;
import co.edu.uniajc.vetcare.util.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EnfermedadDAO {

    private static final String SQL_LISTAR =
            "SELECT id_enfermedad, nom_enfermedad, desc_enfermedad FROM tenfermedad ORDER BY nom_enfermedad";
    private static final String SQL_BUSCAR_POR_NOMBRE =
            "SELECT id_enfermedad, nom_enfermedad, desc_enfermedad FROM tenfermedad WHERE UPPER(nom_enfermedad) = UPPER(?)";
    private static final String SQL_INSERTAR =
            "INSERT INTO tenfermedad (nom_enfermedad, desc_enfermedad) VALUES (?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE tenfermedad SET nom_enfermedad = ?, desc_enfermedad = ? WHERE id_enfermedad = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM tenfermedad WHERE id_enfermedad = ?";

    public List<Enfermedad> listar() throws SQLException {
        List<Enfermedad> enfermedades = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                enfermedades.add(mapear(rs));
            }
        }
        return enfermedades;
    }

    public Optional<Enfermedad> buscarPorNombre(String nombre) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR_POR_NOMBRE)) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    public void insertar(Enfermedad enfermedad) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, new String[]{"id_enfermedad"})) {
            ps.setString(1, enfermedad.getNombre());
            ps.setString(2, enfermedad.getDescripcion());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    enfermedad.setIdEnfermedad(keys.getInt(1));
                }
            }
        }
    }

    public void actualizar(Enfermedad enfermedad) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, enfermedad.getNombre());
            ps.setString(2, enfermedad.getDescripcion());
            ps.setInt(3, enfermedad.getIdEnfermedad());
            ps.executeUpdate();
        }
    }

    public void eliminar(int idEnfermedad) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, idEnfermedad);
            ps.executeUpdate();
        }
    }

    private Enfermedad mapear(ResultSet rs) throws SQLException {
        return new Enfermedad(rs.getInt("id_enfermedad"), rs.getString("nom_enfermedad"), rs.getString("desc_enfermedad"));
    }
}