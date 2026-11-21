package co.edu.uniajc.vetcare.dao;

import co.edu.uniajc.vetcare.modelo.AplicacionVacuna;
import co.edu.uniajc.vetcare.modelo.Mascota;
import co.edu.uniajc.vetcare.modelo.Vacuna;
import co.edu.uniajc.vetcare.modelo.Veterinario;
import co.edu.uniajc.vetcare.util.ConexionBD;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AplicacionVacunaDAO {

    private static final String SQL_CARNE = """
            SELECT mv.id_mascota_vacuna, mv.fecha_aplicacion, mv.proxima_dosis,
                   va.id_vacuna, va.nom_vacuna, va.descr_vacuna,
                   v.id_veteri, v.nom_veteri, v.apell_veteri
            FROM tMascota_vacuna mv
            JOIN Vacuna va      ON va.id_vacuna = mv.id_vacuna
            JOIN tveterinario v ON v.id_veteri = mv.id_veteri
            WHERE mv.id_mascota = ?
            ORDER BY mv.fecha_aplicacion DESC, mv.id_mascota_vacuna DESC
            """;
    private static final String SQL_INSERTAR = """
            INSERT INTO tMascota_vacuna (fecha_aplicacion, proxima_dosis, id_mascota, id_vacuna, id_veteri)
            VALUES (?, ?, ?, ?, ?)
            """;

    /** Carné de vacunación: todas las vacunas aplicadas a una mascota, la más reciente primero. */
    public List<AplicacionVacuna> listarPorMascota(Mascota mascota) throws SQLException {
        List<AplicacionVacuna> carne = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_CARNE)) {
            ps.setInt(1, mascota.getIdMascota());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    carne.add(mapear(rs, mascota));
                }
            }
        }
        return carne;
    }

    public void insertar(AplicacionVacuna aplicacion) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, new String[]{"id_mascota_vacuna"})) {
            ps.setDate(1, Date.valueOf(aplicacion.getFechaAplicacion()));
            ps.setDate(2, Date.valueOf(aplicacion.getProximaDosis()));
            ps.setInt(3, aplicacion.getMascota().getIdMascota());
            ps.setInt(4, aplicacion.getVacuna().getIdVacuna());
            ps.setInt(5, aplicacion.getVeterinario().getIdVeterinario());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    aplicacion.setIdAplicacion(keys.getInt(1));
                }
            }
        }
    }

    private AplicacionVacuna mapear(ResultSet rs, Mascota mascota) throws SQLException {
        Veterinario veterinario = new Veterinario();
        veterinario.setIdVeterinario(rs.getInt("id_veteri"));
        veterinario.setNombre(rs.getString("nom_veteri"));
        veterinario.setApellido(rs.getString("apell_veteri"));

        AplicacionVacuna a = new AplicacionVacuna();
        a.setIdAplicacion(rs.getInt("id_mascota_vacuna"));
        a.setFechaAplicacion(rs.getDate("fecha_aplicacion").toLocalDate());
        a.setProximaDosis(rs.getDate("proxima_dosis").toLocalDate());
        a.setMascota(mascota);
        a.setVacuna(new Vacuna(rs.getInt("id_vacuna"), rs.getString("nom_vacuna"), rs.getString("descr_vacuna")));
        a.setVeterinario(veterinario);
        return a;
    }
}