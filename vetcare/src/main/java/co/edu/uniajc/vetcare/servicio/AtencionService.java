package co.edu.uniajc.vetcare.servicio;

import co.edu.uniajc.vetcare.dao.DetalleHistoriaDAO;
import co.edu.uniajc.vetcare.dao.VeterinarioDAO;
import co.edu.uniajc.vetcare.modelo.Cita;
import co.edu.uniajc.vetcare.modelo.DetalleHistoria;
import co.edu.uniajc.vetcare.modelo.Usuario;
import co.edu.uniajc.vetcare.modelo.Veterinario;
import co.edu.uniajc.vetcare.util.Sesion;
import java.sql.SQLException;
import java.util.Optional;

public class AtencionService {

    private static final int MAX_DESCRIPCION = 300;

    private final VeterinarioDAO veterinarioDAO = new VeterinarioDAO();
    private final DetalleHistoriaDAO detalleHistoriaDAO = new DetalleHistoriaDAO();

    /** Veterinario unido al usuario que inició sesión (vacío si el usuario no tiene veterinario). */
    public Optional<Veterinario> obtenerVeterinarioActual() throws ServicioException {
        Usuario usuario = Sesion.getUsuarioActual();
        if (usuario == null) {
            return Optional.empty();
        }
        try {
            return veterinarioDAO.buscarPorUsuario(usuario.getIdUsuario());
        } catch (SQLException e) {
            throw new ServicioException("No fue posible consultar sus datos de veterinario", e);
        }
    }

    /** Una cita se puede atender mientras no esté atendida ni cancelada. */
    public boolean sePuedeAtender(Cita cita) {
        return cita != null && (cita.isPendiente() || Cita.EN_ATENCION.equals(cita.getEstado()));
    }

    /** Registra lo observado en la consulta y deja la cita ATENDIDA (RF-006). */
    public void registrarAtencion(Cita cita, Veterinario veterinario, String descripcion) throws ServicioException {
        if (veterinario == null) {
            throw new ServicioException("Su usuario no está asociado a un veterinario. Contacte al administrador");
        }
        if (cita == null) {
            throw new ServicioException("Seleccione una cita de su agenda");
        }
        if (cita.getVeterinario().getIdVeterinario() != veterinario.getIdVeterinario()) {
            throw new ServicioException("Esta cita está asignada a otro veterinario");
        }
        if (!sePuedeAtender(cita)) {
            throw new ServicioException("Esta cita ya fue atendida o cancelada");
        }

        String texto = descripcion == null ? "" : descripcion.trim();
        if (texto.isEmpty()) {
            throw new ServicioException("Escriba lo que observó en la consulta");
        }
        if (texto.length() > MAX_DESCRIPCION) {
            throw new ServicioException("La descripción no puede tener más de " + MAX_DESCRIPCION + " caracteres");
        }

        DetalleHistoria detalle = new DetalleHistoria();
        detalle.setCita(cita);
        detalle.setVeterinario(veterinario);
        detalle.setDescripcion(texto);

        try {
            if (!detalleHistoriaDAO.registrarAtencion(detalle)) {
                throw new ServicioException("La cita ya no está pendiente o no está asignada a usted");
            }
            cita.setEstado(Cita.ATENDIDA);
            Auditoria.registrar("Registró la atención de la cita " + cita.getIdCita()
                    + " (mascota " + cita.getMascota().getNombre() + ")");
        } catch (SQLException e) {
            throw new ServicioException("No fue posible registrar la atención", e);
        }
    }
}