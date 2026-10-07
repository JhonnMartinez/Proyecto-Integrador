package co.edu.uniajc.vetcare.util;

import co.edu.uniajc.vetcare.modelo.Usuario;
import co.edu.uniajc.vetcare.servicio.AuthService;
import co.edu.uniajc.vetcare.servicio.ServicioException;

public class PruebaLogin {

    public static void main(String[] args) {
        AuthService auth = new AuthService();

        probar(auth, "admin", "otra");
        probar(auth, "noexiste", "Admin2026*");
        probar(auth, "", "");
        probar(auth, "admin", "Adminvetcare");

        System.out.println("Sesión activa: " + Sesion.haySesion());
        try {
            auth.logout();
        } catch (ServicioException e) {
            System.out.println("Error al cerrar sesión: " + e.getMessage());
        }
        System.out.println("Sesión activa después del logout: " + Sesion.haySesion());
    }

    private static void probar(AuthService auth, String username, String password) {
        try {
            Usuario u = auth.login(username, password);
            System.out.println("[OK] '" + username + "' -> Bienvenido " + u.getNombreCompleto()
                    + " (" + u.getRol() + ")");
        } catch (ServicioException e) {
            System.out.println("[RECHAZADO] '" + username + "' -> " + e.getMessage());
        }
    }
}