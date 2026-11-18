package co.edu.uniajc.vetcare.modelo;

import java.time.LocalDateTime;

public class Cita {

    public static final String PROGRAMADA = "PROGRAMADA";
    public static final String CONFIRMADA = "CONFIRMADA";
    public static final String EN_ATENCION = "EN_ATENCION";
    public static final String ATENDIDA = "ATENDIDA";
    public static final String CANCELADA = "CANCELADA";

    private int idCita;
    private LocalDateTime fechaHora;
    private String motivo;
    private String estado;
    private Mascota mascota;
    private Veterinario veterinario;

    public Cita() {
    }

    /** Una cita está pendiente mientras no se haya atendido ni cancelado. */
    public boolean isPendiente() {
        return PROGRAMADA.equals(estado) || CONFIRMADA.equals(estado);
    }

    public int getIdCita() {
        return idCita;
    }

    public void setIdCita(int idCita) {
        this.idCita = idCita;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Mascota getMascota() {
        return mascota;
    }

    public void setMascota(Mascota mascota) {
        this.mascota = mascota;
    }

    public Veterinario getVeterinario() {
        return veterinario;
    }

    public void setVeterinario(Veterinario veterinario) {
        this.veterinario = veterinario;
    }
}