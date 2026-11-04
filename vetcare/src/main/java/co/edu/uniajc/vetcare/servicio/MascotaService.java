package co.edu.uniajc.vetcare.servicio;

import co.edu.uniajc.vetcare.dao.MascotaDAO;
import co.edu.uniajc.vetcare.modelo.Cliente;
import co.edu.uniajc.vetcare.modelo.Mascota;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class MascotaService {

    private static final int MAX_NOMBRE = 50;
    private static final int MAX_ESTADO_SALUD = 300;

    private final MascotaDAO mascotaDAO = new MascotaDAO();

    public List<Mascota> listarPorCliente(Cliente cliente) throws ServicioException {
        if (cliente == null) {
            return List.of();
        }
        try {
            return mascotaDAO.listarPorCliente(cliente);
        } catch (SQLException e) {
            throw new ServicioException("No fue posible consultar las mascotas del cliente", e);
        }
    }

    public void guardar(Mascota mascota) throws ServicioException {
        if (mascota.getCliente() == null) {
            throw new ServicioException("Primero seleccione el cliente dueño de la mascota");
        }

        String nombre = mascota.getNombre() == null ? "" : mascota.getNombre().trim();
        if (nombre.isEmpty()) {
            throw new ServicioException("El nombre de la mascota es obligatorio");
        }
        if (nombre.length() > MAX_NOMBRE) {
            throw new ServicioException("El nombre no puede tener más de " + MAX_NOMBRE + " caracteres");
        }
        mascota.setNombre(nombre);

        if (!Mascota.MACHO.equals(mascota.getSexo()) && !Mascota.HEMBRA.equals(mascota.getSexo())) {
            throw new ServicioException("Seleccione el sexo de la mascota");
        }

        LocalDate fecha = mascota.getFechaNacimiento();
        if (fecha == null) {
            throw new ServicioException("La fecha de nacimiento es obligatoria");
        }
        if (fecha.isAfter(LocalDate.now())) {
            throw new ServicioException("La fecha de nacimiento no puede ser posterior a hoy");
        }

        if (mascota.getRaza() == null) {
            throw new ServicioException("Seleccione la especie y la raza");
        }

        String estado = mascota.getEstadoSalud() == null ? "" : mascota.getEstadoSalud().trim();
        if (estado.isEmpty()) {
            throw new ServicioException("El estado de salud es obligatorio");
        }
        if (estado.length() > MAX_ESTADO_SALUD) {
            throw new ServicioException("El estado de salud no puede tener más de "
                    + MAX_ESTADO_SALUD + " caracteres");
        }
        mascota.setEstadoSalud(estado);

        try {
            if (mascota.getIdMascota() == 0) {
                mascotaDAO.insertar(mascota);
                Auditoria.registrar("Registró la mascota " + nombre
                        + " del cliente " + mascota.getCliente().getNumDocumento());
            } else {
                mascotaDAO.actualizar(mascota);
                Auditoria.registrar("Modificó la mascota " + nombre + " (ID " + mascota.getIdMascota() + ")");
            }
        } catch (SQLException e) {
            throw new ServicioException("No fue posible guardar la mascota", e);
        }
    }
}