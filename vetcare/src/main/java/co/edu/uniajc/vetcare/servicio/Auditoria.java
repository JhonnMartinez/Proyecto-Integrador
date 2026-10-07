package co.edu.uniajc.vetcare.servicio;

import co.edu.uniajc.vetcare.dao.BitacoraDAO;
import co.edu.uniajc.vetcare.modelo.Usuario;
import co.edu.uniajc.vetcare.util.Sesion;
import java.sql.SQLException;

public final class Auditoria {

    private static final BitacoraDAO BITACORA_DAO = new BitacoraDAO();

    private Auditoria() {
    }

    public static void registrar(String accion) throws SQLException {
        Usuario usuario = Sesion.getUsuarioActual();
        if (usuario != null) {
            BITACORA_DAO.registrar(usuario.getIdUsuario(), accion);
        }
    }
}