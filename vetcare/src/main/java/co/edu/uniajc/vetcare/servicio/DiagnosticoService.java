package co.edu.uniajc.vetcare.servicio;

import co.edu.uniajc.vetcare.dao.DiagnosticoDAO;
import co.edu.uniajc.vetcare.modelo.Cita;
import co.edu.uniajc.vetcare.modelo.Diagnostico;
import co.edu.uniajc.vetcare.modelo.Medicamento;
import co.edu.uniajc.vetcare.modelo.Tratamiento;
import co.edu.uniajc.vetcare.modelo.Veterinario;
import java.sql.SQLException;

public class DiagnosticoService {

    private static final int MAX_DESCRIPCION = 500;
    private static final int MAX_NOMBRE_MEDICAMENTO = 100;
    private static final int MAX_DESCRIPCION_MEDICAMENTO = 300;
    private static final int MAX_DOSIS = 100;

    private final DiagnosticoDAO diagnosticoDAO = new DiagnosticoDAO();

    /** Valida un medicamento antes de agregarlo a la lista del tratamiento. */
    public Medicamento crearMedicamento(String nombre, String descripcion, String dosis) throws ServicioException {
        return new Medicamento(
                texto(nombre, "nombre del medicamento", MAX_NOMBRE_MEDICAMENTO),
                texto(descripcion, "descripción del medicamento", MAX_DESCRIPCION_MEDICAMENTO),
                texto(dosis, "dosis", MAX_DOSIS));
    }

    /** Registra el diagnóstico, el tratamiento y sus medicamentos de una cita atendida (RF-007). */
    public void registrar(Cita cita, Veterinario veterinario, Diagnostico diagnostico) throws ServicioException {
        if (cita == null || veterinario == null) {
            throw new ServicioException("Seleccione una cita de su agenda");
        }
        if (!Cita.ATENDIDA.equals(cita.getEstado())) {
            throw new ServicioException("Primero registre la atención de la cita");
        }
        if (diagnostico.getEnfermedad() == null) {
            throw new ServicioException("Seleccione la enfermedad de la lista");
        }
        diagnostico.setDescripcion(texto(diagnostico.getDescripcion(), "descripción del diagnóstico", MAX_DESCRIPCION));

        Tratamiento tratamiento = diagnostico.getTratamiento();
        if (tratamiento.getFechaInicio() == null) {
            throw new ServicioException("Seleccione la fecha de inicio del tratamiento");
        }
        if (tratamiento.getFechaFin() != null && tratamiento.getFechaFin().isBefore(tratamiento.getFechaInicio())) {
            throw new ServicioException("La fecha de fin no puede ser anterior a la fecha de inicio");
        }
        tratamiento.setDescripcion(texto(tratamiento.getDescripcion(), "descripción del tratamiento", MAX_DESCRIPCION));

        try {
            if (!diagnosticoDAO.registrar(cita.getIdCita(), veterinario.getIdVeterinario(), diagnostico)) {
                throw new ServicioException("Esta cita no tiene una atención registrada por usted");
            }
            Auditoria.registrar("Registró el diagnóstico " + diagnostico.getEnfermedad().getNombre()
                    + " con " + tratamiento.getMedicamentos().size() + " medicamento(s) en la cita "
                    + cita.getIdCita());
        } catch (SQLException e) {
            throw new ServicioException("No fue posible guardar el diagnóstico", e);
        }
    }

    private String texto(String valor, String campo, int maximo) throws ServicioException {
        String t = valor == null ? "" : valor.trim();
        if (t.isEmpty()) {
            throw new ServicioException("El campo " + campo + " es obligatorio");
        }
        if (t.length() > maximo) {
            throw new ServicioException("El campo " + campo + " no puede tener más de " + maximo + " caracteres");
        }
        return t;
    }
}