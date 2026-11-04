package co.edu.uniajc.vetcare.servicio;

import co.edu.uniajc.vetcare.dao.RolDAO;
import co.edu.uniajc.vetcare.dao.UsuarioDAO;
import co.edu.uniajc.vetcare.modelo.Rol;
import co.edu.uniajc.vetcare.modelo.Usuario;
import co.edu.uniajc.vetcare.util.PasswordUtil;
import co.edu.uniajc.vetcare.util.Sesion;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class UsuarioService {

    private static final int MAX_TEXTO = 50;
    private static final int MIN_PASSWORD = 8;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final RolDAO rolDAO = new RolDAO();

    public List<Usuario> listar() throws ServicioException {
        try {
            return usuarioDAO.listar();
        } catch (SQLException e) {
            throw new ServicioException("No fue posible consultar los usuarios", e);
        }
    }

    public List<Rol> listarRoles() throws ServicioException {
        try {
            return rolDAO.listar();
        } catch (SQLException e) {
            throw new ServicioException("No fue posible consultar los roles", e);
        }
    }

    /**
     * Crea o modifica un usuario. Al crear, la contraseña es obligatoria;
     * al modificar, si viene vacía se conserva la anterior.
     */
    public void guardar(Usuario usuario, String password) throws ServicioException {
        boolean esNuevo = usuario.getIdUsuario() == 0;

        usuario.setNombre(validarTexto(usuario.getNombre(), "nombre"));
        usuario.setApellido(validarTexto(usuario.getApellido(), "apellido"));
        String username = validarTexto(usuario.getUsername(), "nombre de usuario");
        if (username.contains(" ")) {
            throw new ServicioException("El nombre de usuario no puede tener espacios");
        }
        usuario.setUsername(username);

        LocalDate fecha = usuario.getFechaNacimiento();
        if (fecha == null) {
            throw new ServicioException("La fecha de nacimiento es obligatoria");
        }
        if (fecha.isAfter(LocalDate.now())) {
            throw new ServicioException("La fecha de nacimiento no puede ser posterior a hoy");
        }
        if (usuario.getRol() == null) {
            throw new ServicioException("Debe seleccionar un rol");
        }

        String clave = password == null ? "" : password;
        if (esNuevo && clave.isEmpty()) {
            throw new ServicioException("La contraseña es obligatoria");
        }
        if (!clave.isEmpty() && clave.length() < MIN_PASSWORD) {
            throw new ServicioException("La contraseña debe tener al menos " + MIN_PASSWORD + " caracteres");
        }

        try {
            Optional<Usuario> existente = usuarioDAO.buscarPorUsername(username);
            if (existente.isPresent() && existente.get().getIdUsuario() != usuario.getIdUsuario()) {
                throw new ServicioException("El nombre de usuario \"" + username + "\" ya existe");
            }

            if (esNuevo) {
                usuario.setPasswordHash(PasswordUtil.hash(clave));
                usuario.setEstado(Usuario.ACTIVO);
                usuarioDAO.insertar(usuario);
                Auditoria.registrar("Creó el usuario " + username);
            } else {
                usuarioDAO.actualizar(usuario);
                if (!clave.isEmpty()) {
                    usuarioDAO.cambiarPassword(usuario.getIdUsuario(), PasswordUtil.hash(clave));
                }
                Auditoria.registrar("Modificó el usuario " + username);
            }
        } catch (SQLException e) {
            throw new ServicioException("No fue posible guardar el usuario", e);
        }
    }

    /** Activa o desactiva la cuenta. Los usuarios no se borran (RF-002, RN2). */
    public void cambiarEstado(Usuario usuario) throws ServicioException {
        Usuario actual = Sesion.getUsuarioActual();
        if (actual != null && actual.getIdUsuario() == usuario.getIdUsuario()) {
            throw new ServicioException("No puede desactivar su propia cuenta");
        }
        String nuevoEstado = usuario.isActivo() ? Usuario.INACTIVO : Usuario.ACTIVO;
        try {
            usuarioDAO.cambiarEstado(usuario.getIdUsuario(), nuevoEstado);
            usuario.setEstado(nuevoEstado);
            String accion = Usuario.ACTIVO.equals(nuevoEstado) ? "Activó" : "Desactivó";
            Auditoria.registrar(accion + " el usuario " + usuario.getUsername());
        } catch (SQLException e) {
            throw new ServicioException("No fue posible cambiar el estado del usuario", e);
        }
    }

    private String validarTexto(String valor, String campo) throws ServicioException {
        String texto = valor == null ? "" : valor.trim();
        if (texto.isEmpty()) {
            throw new ServicioException("El " + campo + " es obligatorio");
        }
        if (texto.length() > MAX_TEXTO) {
            throw new ServicioException("El " + campo + " no puede tener más de " + MAX_TEXTO + " caracteres");
        }
        return texto;
    }
}