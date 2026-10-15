package co.edu.uniajc.vetcare.dao;

import co.edu.uniajc.vetcare.modelo.Especie;
import co.edu.uniajc.vetcare.modelo.Raza;
import co.edu.uniajc.vetcare.util.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RazaDAO {

    private static final String SQL_SELECT = """
            SELECT r.id_raza, r.nom_raza, e.id_especie, e.nom_especie
            FROM traza r
            JOIN tespecie e ON e.id_especie = r.id_especie
            """;
    private static final String SQL_LISTAR =
            SQL_SELECT + " ORDER BY e.nom_especie, r.nom_raza";
    private static final String SQL_BUSCAR_POR_NOMBRE =
            SQL_SELECT + " WHERE UPPER(r.nom_raza) = UPPER(?) AND r.id_especie = ?";
    private static final String SQL_INSERTAR =
            "INSERT INTO traza (nom_raza, id_especie) VALUES (?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE traza SET nom_raza = ?, id_especie = ? WHERE id_raza = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM traza WHERE id_raza = ?";

    public List<Raza> listar() throws SQLException {
        List<Raza> razas = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                razas.add(mapear(rs));
            }
        }
        return razas;
    }

    public Optional<Raza> buscarPorNombre(String nombre, int idEspecie) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR_POR_NOMBRE)) {
            ps.setString(1, nombre);
            ps.setInt(2, idEspecie);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    public void insertar(Raza raza) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, new String[]{"id_raza"})) {
            ps.setString(1, raza.getNombre());
            ps.setInt(2, raza.getEspecie().getIdEspecie());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    raza.setIdRaza(keys.getInt(1));
                }
            }
        }
    }

    public void actualizar(Raza raza) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, raza.getNombre());
            ps.setInt(2, raza.getEspecie().getIdEspecie());
            ps.setInt(3, raza.getIdRaza());
            ps.executeUpdate();
        }
    }

    public void eliminar(int idRaza) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, idRaza);
            ps.executeUpdate();
        }
    }

    private Raza mapear(ResultSet rs) throws SQLException {
        Especie especie = new Especie(rs.getInt("id_especie"), rs.getString("nom_especie"));
        return new Raza(rs.getInt("id_raza"), rs.getString("nom_raza"), especie);
    }
}