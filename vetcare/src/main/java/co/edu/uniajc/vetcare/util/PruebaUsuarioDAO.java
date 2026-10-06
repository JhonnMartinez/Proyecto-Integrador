package co.edu.uniajc.vetcare.util;

import co.edu.uniajc.vetcare.dao.UsuarioDAO;
import co.edu.uniajc.vetcare.modelo.Usuario;
import java.sql.SQLException;
import java.util.Optional;

public class PruebaUsuarioDAO {

    public static void main(String[] args) {
        UsuarioDAO dao = new UsuarioDAO();
        try {
            Optional<Usuario> resultado = dao.buscarPorUsername("admin");
            if (resultado.isPresent()) {
                Usuario u = resultado.get();
                System.out.println("Encontrado: " + u);
                System.out.println("Rol: " + u.getRol());
                System.out.println("Activo: " + u.isActivo());
                System.out.println("Edad: " + u.getEdad());
                System.out.println("Contraseña 'Admin2026*' correcta: "
                        + PasswordUtil.verificar("Adminvetcare", u.getPasswordHash()));
                System.out.println("Contraseña 'otra' correcta: "
                        + PasswordUtil.verificar("otra", u.getPasswordHash()));
            } else {
                System.out.println("No se encontró el usuario 'admin'");
            }

            System.out.println("Usuario 'noexiste' encontrado: "
                    + dao.buscarPorUsername("noexiste").isPresent());
        } catch (SQLException e) {
            System.out.println("Error de base de datos: " + e.getMessage());
        }
    }
}