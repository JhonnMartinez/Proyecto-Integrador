package co.edu.uniajc.vetcare.modelo;

import java.time.LocalDateTime;

/** Una acción registrada en la bitácora: quién la hizo, qué hizo y cuándo (RF-009). */
public class Bitacora {

    private int idBitacora;
    private LocalDateTime fechaAccion;
    private String descripcion;
    private Usuario usuario;

    public Bitacora() {
    }

    public int getIdBitacora() {
        return idBitacora;
    }

    public void setIdBitacora(int idBitacora) {
        this.idBitacora = idBitacora;
    }

    public LocalDateTime getFechaAccion() {
        return fechaAccion;
    }

    public void setFechaAccion(LocalDateTime fechaAccion) {
        this.fechaAccion = fechaAccion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
}