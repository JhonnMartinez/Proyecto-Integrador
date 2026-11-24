package co.edu.uniajc.vetcare.modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Historia clínica de una mascota: se abre al registrarla y guarda todas sus atenciones. */
public class HistoriaClinica {

    private int idHistoria;
    private LocalDate fechaInicio;
    private LocalDate fechaUltimaAtencion;
    private Mascota mascota;
    private List<DetalleHistoria> detalles = new ArrayList<>();

    public HistoriaClinica() {
    }

    public int getIdHistoria() {
        return idHistoria;
    }

    public void setIdHistoria(int idHistoria) {
        this.idHistoria = idHistoria;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaUltimaAtencion() {
        return fechaUltimaAtencion;
    }

    public void setFechaUltimaAtencion(LocalDate fechaUltimaAtencion) {
        this.fechaUltimaAtencion = fechaUltimaAtencion;
    }

    public Mascota getMascota() {
        return mascota;
    }

    public void setMascota(Mascota mascota) {
        this.mascota = mascota;
    }

    public List<DetalleHistoria> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetalleHistoria> detalles) {
        this.detalles = detalles;
    }
}