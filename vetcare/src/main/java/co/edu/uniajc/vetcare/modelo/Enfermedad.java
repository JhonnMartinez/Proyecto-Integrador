package co.edu.uniajc.vetcare.modelo;

public class Enfermedad {

    private int idEnfermedad;
    private String nombre;
    private String descripcion;

    public Enfermedad() {
    }

    public Enfermedad(int idEnfermedad, String nombre, String descripcion) {
        this.idEnfermedad = idEnfermedad;
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    public int getIdEnfermedad() {
        return idEnfermedad;
    }

    public void setIdEnfermedad(int idEnfermedad) {
        this.idEnfermedad = idEnfermedad;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public String toString() {
        return nombre;
    }
}