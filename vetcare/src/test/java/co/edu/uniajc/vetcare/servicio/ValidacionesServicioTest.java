package co.edu.uniajc.vetcare.servicio;

import static org.junit.jupiter.api.Assertions.*;

import co.edu.uniajc.vetcare.modelo.*;
import co.edu.uniajc.vetcare.util.Sesion;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias de las reglas de validación de la capa de servicio.
 * Cada caso es rechazado antes de llegar a la base de datos, por eso no requieren Oracle.
 */
class ValidacionesServicioTest {

    @AfterEach
    void limpiarSesion() {
        Sesion.cerrar();
    }

    private static void assertRechazo(String mensajeEsperado, org.junit.jupiter.api.function.Executable accion) {
        ServicioException e = assertThrows(ServicioException.class, accion);
        assertEquals(mensajeEsperado, e.getMessage());
    }

    // ---------- RF-001 Iniciar sesión ----------
    @Test
    @DisplayName("PU-06 Login con usuario y contraseña vacíos")
    void loginVacio() {
        assertRechazo("Ingrese el usuario y la contraseña", () -> new AuthService().login("", ""));
    }

    // ---------- RF-002 Gestionar usuarios ----------
    private Usuario usuarioValido() {
        Usuario u = new Usuario();
        u.setNombre("Ana");
        u.setApellido("Gómez");
        u.setUsername("agomez");
        u.setFechaNacimiento(LocalDate.of(1995, 5, 10));
        u.setRol(new Rol(2, Rol.RECEPCIONISTA, "Recepción"));
        return u;
    }

    @Test
    @DisplayName("PU-07 Usuario con espacios en el nombre de usuario")
    void usernameConEspacios() {
        Usuario u = usuarioValido();
        u.setUsername("ana gomez");
        assertRechazo("El nombre de usuario no puede tener espacios", () -> new UsuarioService().guardar(u, "Clave2026*"));
    }

    @Test
    @DisplayName("PU-08 Usuario nuevo con contraseña de menos de 8 caracteres")
    void claveCorta() {
        assertRechazo("La contraseña debe tener al menos 8 caracteres",
                () -> new UsuarioService().guardar(usuarioValido(), "abc12"));
    }

    @Test
    @DisplayName("PU-09 Usuario nuevo sin rol")
    void usuarioSinRol() {
        Usuario u = usuarioValido();
        u.setRol(null);
        assertRechazo("Debe seleccionar un rol", () -> new UsuarioService().guardar(u, "Clave2026*"));
    }

    @Test
    @DisplayName("PU-10 El administrador no puede desactivar su propia cuenta")
    void noDesactivarPropiaCuenta() {
        Usuario admin = usuarioValido();
        admin.setIdUsuario(1);
        admin.setEstado(Usuario.ACTIVO);
        Sesion.iniciar(admin);
        assertRechazo("No puede desactivar su propia cuenta", () -> new UsuarioService().cambiarEstado(admin));
    }

    // ---------- RF-003 Registrar clientes ----------
    private Cliente clienteValido() {
        Cliente c = new Cliente();
        c.setNombre("Carlos");
        c.setApellido("Ruiz");
        c.setDireccion("Calle 5 # 10-20, Cali");
        return c;
    }

    @Test
    @DisplayName("PU-11 Cliente con documento que contiene puntos")
    void documentoConPuntos() {
        assertRechazo("El número de documento solo puede tener números, sin puntos ni espacios",
                () -> new ClienteService().guardar(clienteValido(), "1.144.000", "3001234567"));
    }

    @Test
    @DisplayName("PU-12 Cliente con teléfono de longitud inválida")
    void telefonoCorto() {
        assertRechazo("El teléfono debe tener entre 7 y 10 dígitos",
                () -> new ClienteService().guardar(clienteValido(), "1144000123", "12345"));
    }

    @Test
    @DisplayName("PU-13 Cliente con correo electrónico mal escrito")
    void correoInvalido() {
        Cliente c = clienteValido();
        c.setEmail("carlos.ruiz@");
        assertRechazo("El correo no tiene un formato válido",
                () -> new ClienteService().guardar(c, "1144000123", "3001234567"));
    }

    // ---------- RF-004 Registrar mascotas ----------
    private Mascota mascotaValida() {
        Mascota m = new Mascota();
        m.setCliente(clienteValido());
        m.setNombre("Luna");
        m.setSexo(Mascota.HEMBRA);
        m.setFechaNacimiento(LocalDate.of(2022, 3, 1));
        m.setRaza(new Raza());
        m.setEstadoSalud("Sana");
        return m;
    }

    @Test
    @DisplayName("PU-14 Mascota sin cliente dueño")
    void mascotaSinDueno() {
        Mascota m = mascotaValida();
        m.setCliente(null);
        assertRechazo("Primero seleccione el cliente dueño de la mascota", () -> new MascotaService().guardar(m));
    }

    @Test
    @DisplayName("PU-15 Mascota con fecha de nacimiento futura")
    void mascotaFechaFutura() {
        Mascota m = mascotaValida();
        m.setFechaNacimiento(LocalDate.now().plusDays(1));
        assertRechazo("La fecha de nacimiento no puede ser posterior a hoy", () -> new MascotaService().guardar(m));
    }

    @Test
    @DisplayName("PU-16 Mascota sin sexo seleccionado")
    void mascotaSinSexo() {
        Mascota m = mascotaValida();
        m.setSexo(null);
        assertRechazo("Seleccione el sexo de la mascota", () -> new MascotaService().guardar(m));
    }

    // ---------- RF-005 Agendar citas ----------
    private Cita citaValida() {
        Cita c = new Cita();
        c.setMascota(mascotaValida());
        c.setVeterinario(new Veterinario());
        c.setMotivo("Control general");
        return c;
    }

    @Test
    @DisplayName("PU-17 Cita en una fecha y hora que ya pasaron")
    void citaEnElPasado() {
        assertRechazo("La fecha y hora de la cita ya pasaron",
                () -> new CitaService().agendar(citaValida(), LocalDate.now().minusDays(1), LocalTime.of(9, 0)));
    }

    @Test
    @DisplayName("PU-18 Cita sin motivo")
    void citaSinMotivo() {
        Cita c = citaValida();
        c.setMotivo("   ");
        assertRechazo("Escriba el motivo de la cita",
                () -> new CitaService().agendar(c, LocalDate.now().plusDays(1), LocalTime.of(9, 0)));
    }

    @Test
    @DisplayName("PU-19 Solo se confirman citas PROGRAMADAS")
    void confirmarCitaCancelada() {
        Cita c = citaValida();
        c.setEstado(Cita.CANCELADA);
        assertRechazo("Solo se pueden confirmar citas en estado PROGRAMADA", () -> new CitaService().confirmar(c));
    }

    @Test
    @DisplayName("PU-20 No se cancela una cita ya ATENDIDA")
    void cancelarCitaAtendida() {
        Cita c = citaValida();
        c.setEstado(Cita.ATENDIDA);
        assertRechazo("Solo se pueden cancelar citas programadas o confirmadas", () -> new CitaService().cancelar(c));
    }

    @Test
    @DisplayName("PU-21 El horario de atención va de 8:00 a 17:30 cada 30 minutos")
    void horarioAtencion() {
        assertEquals(20, CitaService.HORAS.size());
        assertEquals(LocalTime.of(8, 0), CitaService.HORAS.get(0));
        assertEquals(LocalTime.of(17, 30), CitaService.HORAS.get(CitaService.HORAS.size() - 1));
    }

    // ---------- RF-008 Registrar vacunas ----------
    private AplicacionVacuna aplicacionValida() {
        AplicacionVacuna a = new AplicacionVacuna();
        a.setVeterinario(new Veterinario());
        a.setMascota(mascotaValida());
        a.setVacuna(new Vacuna());
        a.setFechaAplicacion(LocalDate.now());
        a.setProximaDosis(LocalDate.now().plusMonths(12));
        return a;
    }

    @Test
    @DisplayName("PU-22 Próxima dosis anterior a la fecha de aplicación")
    void proximaDosisAnterior() {
        AplicacionVacuna a = aplicacionValida();
        a.setProximaDosis(LocalDate.now().minusDays(1));
        assertRechazo("La próxima dosis no puede ser anterior a la fecha de aplicación",
                () -> new VacunacionService().registrar(a));
    }

    @Test
    @DisplayName("PU-23 Vacuna aplicada con fecha futura")
    void aplicacionFutura() {
        AplicacionVacuna a = aplicacionValida();
        a.setFechaAplicacion(LocalDate.now().plusDays(2));
        a.setProximaDosis(LocalDate.now().plusDays(30));
        assertRechazo("La fecha de aplicación no puede ser posterior a hoy",
                () -> new VacunacionService().registrar(a));
    }

    // ---------- RF-009 Consultar la bitácora ----------
    @Test
    @DisplayName("PU-24 Rango de fechas invertido en la bitácora")
    void rangoBitacoraInvertido() {
        assertRechazo("La fecha \"hasta\" no puede ser anterior a la fecha \"desde\"",
                () -> new BitacoraService().consultar(null, LocalDate.of(2026, 11, 20), LocalDate.of(2026, 11, 1)));
    }

    // ---------- Catálogos ----------
    @Test
    @DisplayName("PU-25 Especie con nombre vacío")
    void especieVacia() {
        Especie e = new Especie();
        e.setNombre("   ");
        assertRechazo("El nombre de la especie es obligatorio", () -> new EspecieService().guardar(e));
    }

    @Test
    @DisplayName("PU-26 Especie con más de 30 caracteres")
    void especieLarga() {
        Especie e = new Especie();
        e.setNombre("Un nombre de especie demasiado largo");
        assertRechazo("El nombre no puede tener más de 30 caracteres", () -> new EspecieService().guardar(e));
    }
}
