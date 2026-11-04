package co.edu.uniajc.vetcare.dao;

import co.edu.uniajc.vetcare.modelo.Cliente;
import co.edu.uniajc.vetcare.util.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClienteDAO {

    private static final String SQL_SELECT = """
            SELECT id_cliente, num_documento, nombre_cliente, apellido_cliente,
                   tel_cliente, email, direccion
            FROM Cliente
            """;
    private static final String SQL_LISTAR =
            SQL_SELECT + " ORDER BY apellido_cliente, nombre_cliente";
    private static final String SQL_BUSCAR_POR_DOCUMENTO =
            SQL_SELECT + " WHERE num_documento = ?";
    private static final String SQL_INSERTAR = """
            INSERT INTO Cliente (num_documento, nombre_cliente, apellido_cliente,
                                 tel_cliente, email, direccion)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
    private static final String SQL_ACTUALIZAR = """
            UPDATE Cliente
            SET num_documento = ?, nombre_cliente = ?, apellido_cliente = ?,
                tel_cliente = ?, email = ?, direccion = ?
            WHERE id_cliente = ?
            """;

    public List<Cliente> listar() throws SQLException {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(mapear(rs));
            }
        }
        return clientes;
    }

    public Optional<Cliente> buscarPorDocumento(long numDocumento) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR_POR_DOCUMENTO)) {
            ps.setLong(1, numDocumento);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    public void insertar(Cliente cliente) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, new String[]{"id_cliente"})) {
            llenarParametros(ps, cliente);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    cliente.setIdCliente(keys.getInt(1));
                }
            }
        }
    }

    public void actualizar(Cliente cliente) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            llenarParametros(ps, cliente);
            ps.setInt(7, cliente.getIdCliente());
            ps.executeUpdate();
        }
    }

    private void llenarParametros(PreparedStatement ps, Cliente cliente) throws SQLException {
        ps.setLong(1, cliente.getNumDocumento());
        ps.setString(2, cliente.getNombre());
        ps.setString(3, cliente.getApellido());
        ps.setLong(4, cliente.getTelefono());
        ps.setString(5, cliente.getEmail());
        ps.setString(6, cliente.getDireccion());
    }

    private Cliente mapear(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente();
        cliente.setIdCliente(rs.getInt("id_cliente"));
        cliente.setNumDocumento(rs.getLong("num_documento"));
        cliente.setNombre(rs.getString("nombre_cliente"));
        cliente.setApellido(rs.getString("apellido_cliente"));
        cliente.setTelefono(rs.getLong("tel_cliente"));
        cliente.setEmail(rs.getString("email"));
        cliente.setDireccion(rs.getString("direccion"));
        return cliente;
    }
}