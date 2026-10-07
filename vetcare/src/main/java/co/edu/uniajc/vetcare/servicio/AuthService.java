package co.edu.uniajc.vetcare.servicio;

import co.edu.uniajc.vetcare.dao.BitacoraDAO;
import co.edu.uniajc.vetcare.dao.UsuarioDAO;
import co.edu.uniajc.vetcare.modelo.Usuario;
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
            throw new ServicioException("No fue posible conectar con la base de datos", e);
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
}