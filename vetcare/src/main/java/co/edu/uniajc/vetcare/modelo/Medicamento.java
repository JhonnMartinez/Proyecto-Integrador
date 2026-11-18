package co.edu.uniajc.vetcare.modelo;

public class Medicamento {

    private int idMedicamento;
    private String nombre;
    private String descripcion;
    private String dosis;

    public Medicamento() {
    }

    public Medicamento(String nombre, String descripcion, String dosis) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.dosis = dosis;
    }

    public int getIdMedicamento() {
        return idMedicamento;
    }

    public void setIdMedicamento(int idMedicamento) {
        this.idMedicamento = idMedicamento;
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

    public String getDosis() {
        return dosis;
    }

    public void setDosis(String dosis) {
        this.dosis = dosis;
    }
}