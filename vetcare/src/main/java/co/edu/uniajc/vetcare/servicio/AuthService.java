package co.edu.uniajc.vetcare.servicio;

import co.edu.uniajc.vetcare.dao.BitacoraDAO;
import co.edu.uniajc.vetcare.dao.UsuarioDAO;
import co.edu.uniajc.vetcare.modelo.Usuario;
import co.edu.uniajc.vetcare.util.ConexionBD;
import co.edu.uniajc.vetcare.util.PasswordUtil;
import co.edu.uniajc.vetcare.util.Sesion;
import java.sql.SQLException;
import java.util.Optional;

public class AuthService {

    private static final String MSG_CREDENCIALES = "Usuario o contraseña incorrectos";

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final BitacoraDAO bitacoraDAO = new BitacoraDAO();

    public Usuario login(String username, String password) throws ServicioException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new ServicioException("Ingrese el usuario y la contraseña");
        }

        try {
            Optional<Usuario> resultado = usuarioDAO.buscarPorUsername(username.trim());
            if (resultado.isEmpty()) {
                throw new ServicioException(MSG_CREDENCIALES);
            }

            Usuario usuario = resultado.get();
            if (!PasswordUtil.verificar(password, usuario.getPasswordHash())) {
                bitacoraDAO.registrar(usuario.getIdUsuario(), "Intento de inicio de sesión fallido");
                throw new ServicioException(MSG_CREDENCIALES);
            }

            if (!usuario.isActivo()) {
                bitacoraDAO.registrar(usuario.getIdUsuario(), "Intento de inicio de sesión de usuario inactivo");
                throw new ServicioException("El usuario está inactivo. Contacte al administrador");
            }

            Sesion.iniciar(usuario);
            bitacoraDAO.registrar(usuario.getIdUsuario(), "Inicio de sesión");
            return usuario;
        } catch (SQLException e) {
            throw new ServicioException("No fue posible conectar con la base de datos en "
                    + ConexionBD.getServidor() + " (" + motivo(e) + ").\n"
                    + "Configuración leída de: " + ConexionBD.getOrigen(), e);
        }
    }

    public void logout() throws ServicioException {
        Usuario usuario = Sesion.getUsuarioActual();
        if (usuario == null) {
            return;
        }
        try {
            bitacoraDAO.registrar(usuario.getIdUsuario(), "Cierre de sesión");
        } catch (SQLException e) {
            throw new ServicioException("No fue posible registrar el cierre de sesión", e);
        } finally {
            Sesion.cerrar();
        }
    }

    /** Traduce los errores de conexión más comunes de Oracle a un texto entendible. */
    private static String motivo(SQLException e) {
        String texto = String.valueOf(e.getMessage());
        if (texto.contains("ORA-17868") || texto.contains("ORA-17002") || texto.contains("IO Error")
                || texto.contains("refused") || texto.contains("rechazada")) {
            return "el servidor no responde: verifique que Oracle esté encendido y que la dirección sea correcta";
        }
        if (texto.contains("ORA-01017")) {
            return "usuario o contraseña de la base de datos incorrectos";
        }
        if (texto.contains("ORA-12514")) {
            return "el servicio indicado no existe en el servidor";
        }
        if (texto.contains("ORA-00942")) {
            return "faltan las tablas: ejecute los scripts de la carpeta database";
        }
        return texto;
    }
}
