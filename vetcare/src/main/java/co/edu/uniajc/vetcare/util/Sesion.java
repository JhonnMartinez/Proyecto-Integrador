package co.edu.uniajc.vetcare.util;

import co.edu.uniajc.vetcare.modelo.Usuario;

public final class Sesion {

    private static Usuario usuarioActual;

    private Sesion() {
    }

    public static void iniciar(Usuario usuario) {
        usuarioActual = usuario;
    }

    public static Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public static boolean haySesion() {
        return usuarioActual != null;
    }

    public static void cerrar() {
        usuarioActual = null;
    }
}