package co.edu.uniajc.vetcare.servicio;

public class ServicioException extends Exception {

    public ServicioException(String mensaje) {
        super(mensaje);
    }

    public ServicioException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}