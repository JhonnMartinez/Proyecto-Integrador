package co.edu.uniajc.vetcare.util;

import co.edu.uniajc.vetcare.modelo.Especie;
import co.edu.uniajc.vetcare.servicio.AuthService;
import co.edu.uniajc.vetcare.servicio.EspecieService;
import co.edu.uniajc.vetcare.servicio.ServicioException;

public class PruebaEspecieService {

    public static void main(String[] args) throws ServicioException {
        new AuthService().login("admin", "Adminvetcare");
        EspecieService service = new EspecieService();

        Especie prueba = new Especie();
        prueba.setNombre("  Prueba  ");
        probar("Crear '  Prueba  '", () -> service.guardar(prueba));
        System.out.println("   -> guardada como '" + prueba.getNombre() + "' con ID " + prueba.getIdEspecie());

        Especie repetida = new Especie();
        repetida.setNombre("PRUEBA");
        probar("Crear 'PRUEBA' (repetida)", () -> service.guardar(repetida));

        Especie vacia = new Especie();
        vacia.setNombre("   ");
        probar("Crear vacía", () -> service.guardar(vacia));

        Especie larga = new Especie();
        larga.setNombre("Un nombre de especie demasiado largo");
        probar("Crear con más de 30 caracteres", () -> service.guardar(larga));

        prueba.setNombre("Prueba editada");
        probar("Modificar a 'Prueba editada'", () -> service.guardar(prueba));

        probar("Eliminar", () -> service.eliminar(prueba));
        System.out.println("Especies actuales: " + service.listar());
    }

    private interface Accion {
        void ejecutar() throws ServicioException;
    }

    private static void probar(String descripcion, Accion accion) {
        try {
            accion.ejecutar();
            System.out.println("[OK] " + descripcion);
        } catch (ServicioException e) {
            System.out.println("[RECHAZADO] " + descripcion + " -> " + e.getMessage());
        }
    }
}