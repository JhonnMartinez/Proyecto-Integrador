package co.edu.uniajc.vetcare.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public final class ConexionBD {

    private static final String ARCHIVO = "db.properties";
    private static String origen = "src/main/resources (dentro del programa)";
    private static final Properties PROPS = cargarPropiedades();

    private ConexionBD() {
    }

    /**
     * Busca la configuración primero afuera del programa, para poder cambiar el servidor
     * sin volver a compilar, y si no la encuentra usa la que viene dentro (src/main/resources):
     *   1. junto al VetCare.exe (versión portátil)
     *   2. en la carpeta VetCare del usuario, por ejemplo C:\Users\Ana\VetCare (versión instalada)
     *   3. la de src/main/resources (al ejecutar desde IntelliJ)
     */
    private static Properties cargarPropiedades() {
        Properties props = new Properties();
        for (Path archivo : archivosExternos()) {
            if (Files.isRegularFile(archivo)) {
                try (InputStream in = Files.newInputStream(archivo)) {
                    props.load(in);
                    origen = archivo.toString();
                    return props;
                } catch (IOException e) {
                    throw new IllegalStateException("Error leyendo " + archivo, e);
                }
            }
        }
        try (InputStream in = ConexionBD.class.getResourceAsStream("/" + ARCHIVO)) {
            if (in == null) {
                throw new IllegalStateException("No se encontró db.properties en src/main/resources");
            }
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Error leyendo db.properties", e);
        }
        return props;
    }

    private static List<Path> archivosExternos() {
        List<Path> rutas = new ArrayList<>();
        // jpackage pone en esta propiedad la ruta del VetCare.exe que se está ejecutando
        String ejecutable = System.getProperty("jpackage.app-path");
        if (ejecutable != null) {
            rutas.add(Path.of(ejecutable).getParent().resolve(ARCHIVO));
        }
        rutas.add(Path.of(System.getProperty("user.home"), "VetCare", ARCHIVO));
        return rutas;
    }

    /** Servidor al que se intenta conectar, por ejemplo "localhost:1521/FREEPDB1". */
    public static String getServidor() {
        String url = PROPS.getProperty("db.url", "");
        int arroba = url.lastIndexOf('@');
        return arroba >= 0 ? url.substring(arroba + 1) : url;
    }

    /** Archivo db.properties del que se leyó la configuración. */
    public static String getOrigen() {
        return origen;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                PROPS.getProperty("db.url"),
                PROPS.getProperty("db.user"),
                PROPS.getProperty("db.password"));
    }
}