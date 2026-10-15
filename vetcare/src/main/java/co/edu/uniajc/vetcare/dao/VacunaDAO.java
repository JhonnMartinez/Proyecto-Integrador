package co.edu.uniajc.vetcare.dao;

import co.edu.uniajc.vetcare.modelo.Vacuna;
import co.edu.uniajc.vetcare.util.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class VacunaDAO {

    private static final String SQL_LISTAR =
            "SELECT id_vacuna, nom_vacuna, descr_vacuna FROM Vacuna ORDER BY nom_vacuna";
    private static final String SQL_BUSCAR_POR_NOMBRE =
            "SELECT id_vacuna, nom_vacuna, descr_vacuna FROM Vacuna WHERE UPPER(nom_vacuna) = UPPER(?)";
    private static final String SQL_INSERTAR =
            "INSERT INTO Vacuna (nom_vacuna, descr_vacuna) VALUES (?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE Vacuna SET nom_vacuna = ?, descr_vacuna = ? WHERE id_vacuna = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM Vacuna WHERE id_vacuna = ?";

    public List<Vacuna> listar() throws SQLException {
        List<Vacuna> vacunas = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                vacunas.add(mapear(rs));
            }
        }
        return vacunas;
    }

    public Optional<Vacuna> buscarPorNombre(String nombre) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR_POR_NOMBRE)) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    public void insertar(Vacuna vacuna) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, new String[]{"id_vacuna"})) {
            ps.setString(1, vacuna.getNombre());
            ps.setString(2, vacuna.getDescripcion());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    vacuna.setIdVacuna(keys.getInt(1));
                }
            }
        }
    }

    public void actualizar(Vacuna vacuna) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, vacuna.getNombre());
            ps.setString(2, vacuna.getDescripcion());
            ps.setInt(3, vacuna.getIdVacuna());
            ps.executeUpdate();
        }
    }

    public void eliminar(int idVacuna) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, idVacuna);
            ps.executeUpdate();
        }
    }

    private Vacuna mapear(ResultSet rs) throws SQLException {
        return new Vacuna(rs.getInt("id_vacuna"), rs.getString("nom_vacuna"), rs.getString("descr_vacuna"));
    }
}