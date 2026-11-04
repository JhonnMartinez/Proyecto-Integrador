package co.edu.uniajc.vetcare.dao;

import co.edu.uniajc.vetcare.modelo.Rol;
import co.edu.uniajc.vetcare.util.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RolDAO {

    private static final String SQL_LISTAR =
            "SELECT idrol, nomrol, descrol FROM tRol ORDER BY nomrol";

    public List<Rol> listar() throws SQLException {
        List<Rol> roles = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                roles.add(new Rol(rs.getInt("idrol"), rs.getString("nomrol"), rs.getString("descrol")));
            }
        }
        return roles;
    }
}