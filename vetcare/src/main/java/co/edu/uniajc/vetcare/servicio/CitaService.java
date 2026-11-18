package co.edu.uniajc.vetcare.servicio;

import co.edu.uniajc.vetcare.dao.CitaDAO;
import co.edu.uniajc.vetcare.modelo.Cita;
import co.edu.uniajc.vetcare.modelo.Veterinario;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class CitaService {

    /** Horario de atención de la clínica: de 8:00 a 17:30, cada 30 minutos. */
    public static final List<LocalTime> HORAS = crearHorario();

    private static final int MAX_MOTIVO = 200;
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final CitaDAO citaDAO = new CitaDAO();

    private static List<LocalTime> crearHorario() {
        List<LocalTime> horas = new ArrayList<>();
        for (LocalTime h = LocalTime.of(8, 0); h.isBefore(LocalTime.of(18, 0)); h = h.plusMinutes(30)) {
            horas.add(h);
        }
        return List.copyOf(horas);
    }

    /** Agenda de un veterinario en un día. */
    public List<Cita> listarAgenda(Veterinario veterinario, LocalDate dia) throws ServicioException {
        if (veterinario == null || dia == null) {
            return List.of();
        }
        try {
            return citaDAO.listarPorVeterinarioYDia(veterinario.getIdVeterinario(), dia);
        } catch (SQLException e) {
            throw new ServicioException("No fue posible consultar la agenda", e);
        }
    }

    /** Agenda una cita nueva en estado PROGRAMADA (RF-005). */
    public void agendar(Cita cita, LocalDate fecha, LocalTime hora) throws ServicioException {
        if (cita.getMascota() == null) {
            throw new ServicioException("Busque el cliente y seleccione la mascota");
        }
        if (cita.getVeterinario() == null) {
            throw new ServicioException("Seleccione el veterinario");
        }
        if (fecha == null || hora == null) {
            throw new ServicioException("Seleccione la fecha y la hora de la cita");
        }
        LocalDateTime fechaHora = LocalDateTime.of(fecha, hora);
        if (!fechaHora.isAfter(LocalDateTime.now())) {
            throw new ServicioException("La fecha y hora de la cita ya pasaron");
        }

        String motivo = cita.getMotivo() == null ? "" : cita.getMotivo().trim();
        if (motivo.isEmpty()) {
            throw new ServicioException("Escriba el motivo de la cita");
        }
        if (motivo.length() > MAX_MOTIVO) {
            throw new ServicioException("El motivo no puede tener más de " + MAX_MOTIVO + " caracteres");
        }

        cita.setFechaHora(fechaHora);
        cita.setMotivo(motivo);
        cita.setEstado(Cita.PROGRAMADA);

        try {
            int ocupadas = citaDAO.contarCitasEnHorario(cita.getVeterinario().getIdVeterinario(), fechaHora);
            if (ocupadas > 0) {
                throw new ServicioException("El veterinario " + cita.getVeterinario().getNombreCompleto()
                        + " ya tiene una cita el " + fecha.format(FORMATO_FECHA) + " a las " + hora);
            }
            citaDAO.insertar(cita);
            Auditoria.registrar("Agendó la cita " + cita.getIdCita() + " de la mascota "
                    + cita.getMascota().getNombre() + " para el " + fecha.format(FORMATO_FECHA) + " " + hora);
        } catch (SQLException e) {
            throw new ServicioException("No fue posible agendar la cita", e);
        }
    }

    /** Pasa una cita PROGRAMADA a CONFIRMADA. */
    public void confirmar(Cita cita) throws ServicioException {
        if (!Cita.PROGRAMADA.equals(cita.getEstado())) {
            throw new ServicioException("Solo se pueden confirmar citas en estado PROGRAMADA");
        }
        cambiarEstado(cita, Cita.CONFIRMADA, "Confirmó");
    }

    /** Cancela una cita que todavía no ha sido atendida. */
    public void cancelar(Cita cita) throws ServicioException {
        if (!cita.isPendiente()) {
            throw new ServicioException("Solo se pueden cancelar citas programadas o confirmadas");
        }
        cambiarEstado(cita, Cita.CANCELADA, "Canceló");
    }

    private void cambiarEstado(Cita cita, String nuevoEstado, String accion) throws ServicioException {
        try {
            citaDAO.cambiarEstado(cita.getIdCita(), nuevoEstado);
            cita.setEstado(nuevoEstado);
            Auditoria.registrar(accion + " la cita " + cita.getIdCita());
        } catch (SQLException e) {
            throw new ServicioException("No fue posible actualizar la cita", e);
        }
    }
}