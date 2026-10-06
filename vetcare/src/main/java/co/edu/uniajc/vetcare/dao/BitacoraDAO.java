package co.edu.uniajc.vetcare.dao;

import co.edu.uniajc.vetcare.util.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class BitacoraDAO {

    private static final String SQL_REGISTRAR = """
            INSERT INTO tbitacora (descaccion, fecha_accion, iduser)
            VALUES (?, SYSTIMESTAMP, ?)
            """;

    public void registrar(int idUsuario, String descripcion) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_REGISTRAR)) {
            ps.setString(1, descripcion);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        }
    }
}