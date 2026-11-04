package co.edu.uniajc.vetcare.dao;

import co.edu.uniajc.vetcare.modelo.Cliente;
import co.edu.uniajc.vetcare.modelo.Especie;
import co.edu.uniajc.vetcare.modelo.Mascota;
import co.edu.uniajc.vetcare.modelo.Raza;
import co.edu.uniajc.vetcare.util.ConexionBD;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MascotaDAO {

    private static final String SQL_LISTAR_POR_CLIENTE = """
            SELECT m.id_mascota, m.nom_mascota, m.sexo_mascota, m.fechanaci_mascota,
                   m.estadosani_mascota, m.id_cliente,
                   r.id_raza, r.nom_raza, e.id_especie, e.nom_especie
            FROM tmascota m
            JOIN traza r    ON r.id_raza = m.id_raza
            JOIN tespecie e ON e.id_especie = r.id_especie
            WHERE m.id_cliente = ?
            ORDER BY m.nom_mascota
            """;
    private static final String SQL_INSERTAR = """
            INSERT INTO tmascota (nom_mascota, edad_mascota, sexo_mascota, fechanaci_mascota,
                                  estadosani_mascota, id_cliente, id_raza)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
    private static final String SQL_ABRIR_HISTORIA =
            "INSERT INTO thistoria_clinica (fecha_inicio, fecha_ultimo, id_mascota) VALUES (SYSDATE, SYSDATE, ?)";
    private static final String SQL_ACTUALIZAR = """
            UPDATE tmascota
            SET nom_mascota = ?, edad_mascota = ?, sexo_mascota = ?, fechanaci_mascota = ?,
                estadosani_mascota = ?, id_cliente = ?, id_raza = ?
            WHERE id_mascota = ?
            """;

    public List<Mascota> listarPorCliente(Cliente cliente) throws SQLException {
        List<Mascota> mascotas = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR_POR_CLIENTE)) {
            ps.setInt(1, cliente.getIdCliente());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    mascotas.add(mapear(rs, cliente));
                }
            }
        }
        return mascotas;
    }

    /** Registra la mascota y le abre su historia clínica en una sola transacción (RF-004). */
    public void insertar(Mascota mascota) throws SQLException {
        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement psMascota = con.prepareStatement(SQL_INSERTAR, new String[]{"id_mascota"});
                 PreparedStatement psHistoria = con.prepareStatement(SQL_ABRIR_HISTORIA)) {

                llenarParametros(psMascota, mascota);
                psMascota.executeUpdate();
                try (ResultSet keys = psMascota.getGeneratedKeys()) {
                    if (keys.next()) {
                        mascota.setIdMascota(keys.getInt(1));
                    }
                }

                psHistoria.setInt(1, mascota.getIdMascota());
                psHistoria.executeUpdate();

                con.commit();
            } catch (SQLException e) {
                con.rollback();
                mascota.setIdMascota(0);
                throw e;
            }
        }
    }

    public void actualizar(Mascota mascota) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            llenarParametros(ps, mascota);
            ps.setInt(8, mascota.getIdMascota());
            ps.executeUpdate();
        }
    }

    private void llenarParametros(PreparedStatement ps, Mascota mascota) throws SQLException {
        ps.setString(1, mascota.getNombre());
        ps.setInt(2, mascota.getEdad());
        ps.setString(3, mascota.getSexo());
        ps.setDate(4, Date.valueOf(mascota.getFechaNacimiento()));
        ps.setString(5, mascota.getEstadoSalud());
        ps.setInt(6, mascota.getCliente().getIdCliente());
        ps.setInt(7, mascota.getRaza().getIdRaza());
    }

    private Mascota mapear(ResultSet rs, Cliente cliente) throws SQLException {
        Especie especie = new Especie(rs.getInt("id_especie"), rs.getString("nom_especie"));
        Raza raza = new Raza(rs.getInt("id_raza"), rs.getString("nom_raza"), especie);

        Mascota mascota = new Mascota();
        mascota.setIdMascota(rs.getInt("id_mascota"));
        mascota.setNombre(rs.getString("nom_mascota"));
        mascota.setSexo(rs.getString("sexo_mascota"));
        mascota.setFechaNacimiento(rs.getDate("fechanaci_mascota").toLocalDate());
        mascota.setEstadoSalud(rs.getString("estadosani_mascota"));
        mascota.setCliente(cliente);
        mascota.setRaza(raza);
        return mascota;
    }
}