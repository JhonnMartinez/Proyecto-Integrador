package co.edu.uniajc.vetcare.modelo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
/** Una atención registrada en la historia clínica de una mascota (tabla tdetalle_historia). */
public class DetalleHistoria {

    private int idDetalle;
    private LocalDateTime fecha;
    private String descripcion;
    private Cita cita;
    private Veterinario veterinario;
    private List<Diagnostico> diagnosticos = new ArrayList<>();

    public DetalleHistoria() {
    }

    public int getIdDetalle() {
        return idDetalle;
    }

    public void setIdDetalle(int idDetalle) {
        this.idDetalle = idDetalle;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Cita getCita() {
        return cita;
    }

    public void setCita(Cita cita) {
        this.cita = cita;
    }

    public Veterinario getVeterinario() {
        return veterinario;
    }

    public void setVeterinario(Veterinario veterinario) {
        this.veterinario = veterinario;
    }

    public List<Diagnostico> getDiagnosticos() {
        return diagnosticos;
    }

    public void setDiagnosticos(List<Diagnostico> diagnosticos) {
        this.diagnosticos = diagnosticos;
    }
}