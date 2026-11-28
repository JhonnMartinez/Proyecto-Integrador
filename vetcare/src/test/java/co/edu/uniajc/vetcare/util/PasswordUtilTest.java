package co.edu.uniajc.vetcare.util;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Pruebas unitarias del cifrado de contraseñas (RNF-001). No requieren base de datos. */
class PasswordUtilTest {

    @Test
    @DisplayName("PU-01 El hash no guarda la contraseña en texto plano y tiene el formato iteraciones:sal:hash")
    void hashNoContieneLaClave() {
        String hash = PasswordUtil.hash("Adminvetcare");
        assertFalse(hash.contains("Adminvetcare"));
        assertEquals(3, hash.split(":").length);
        assertEquals("210000", hash.split(":")[0]);
    }

    @Test
    @DisplayName("PU-02 La contraseña correcta se verifica contra su hash")
    void verificaClaveCorrecta() {
        String hash = PasswordUtil.hash("Clave2026*");
        assertTrue(PasswordUtil.verificar("Clave2026*", hash));
    }

    @Test
    @DisplayName("PU-03 Una contraseña incorrecta es rechazada")
    void rechazaClaveIncorrecta() {
        String hash = PasswordUtil.hash("Clave2026*");
        assertFalse(PasswordUtil.verificar("clave2026*", hash));
    }

    @Test
    @DisplayName("PU-04 Dos hashes de la misma contraseña son distintos (sal aleatoria)")
    void salAleatoria() {
        assertNotEquals(PasswordUtil.hash("MismaClave1"), PasswordUtil.hash("MismaClave1"));
    }

    @Test
    @DisplayName("PU-05 Un valor almacenado con formato inválido no se acepta")
    void formatoInvalido() {
        assertFalse(PasswordUtil.verificar("cualquiera", "texto-sin-formato"));
    }
}
