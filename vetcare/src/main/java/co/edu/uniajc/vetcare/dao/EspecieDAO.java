package co.edu.uniajc.vetcare.dao;

import co.edu.uniajc.vetcare.modelo.Especie;
import co.edu.uniajc.vetcare.util.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EspecieDAO {

    private static final String SQL_LISTAR =
            "SELECT id_especie, nom_especie FROM tespecie ORDER BY nom_especie";
    private static final String SQL_BUSCAR_POR_NOMBRE =
            "SELECT id_especie, nom_especie FROM tespecie WHERE UPPER(nom_especie) = UPPER(?)";
    private static final String SQL_INSERTAR =
            "INSERT INTO tespecie (nom_especie) VALUES (?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE tespecie SET nom_especie = ? WHERE id_especie = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM tespecie WHERE id_especie = ?";

    public List<Especie> listar() throws SQLException {
        List<Especie> especies = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                especies.add(mapear(rs));
            }
        }
        return especies;
    }

    public Optional<Especie> buscarPorNombre(String nombre) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR_POR_NOMBRE)) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    public void insertar(Especie especie) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, new String[]{"id_especie"})) {
            ps.setString(1, especie.getNombre());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    especie.setIdEspecie(keys.getInt(1));
                }
            }
        }
    }

    public void actualizar(Especie especie) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, especie.getNombre());
            ps.setInt(2, especie.getIdEspecie());
            ps.executeUpdate();
        }
    }

    public void eliminar(int idEspecie) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, idEspecie);
            ps.executeUpdate();
        }
    }

    private Especie mapear(ResultSet rs) throws SQLException {
        return new Especie(rs.getInt("id_especie"), rs.getString("nom_especie"));
    }
}