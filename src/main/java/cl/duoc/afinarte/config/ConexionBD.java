package cl.duoc.afinarte.config;

import cl.duoc.afinarte.dao.PersistenciaException;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexionBD {
    private static final String archivoPropiedades = "database.properties";
    private static String url;
    private static String usuario;
    private static String clave;

    private ConexionBD() {
    }

    private static void cargarPropiedades() throws PersistenciaException {
        if (url != null) {
            return;
        }
        try (InputStream entrada = ConexionBD.class.getClassLoader().getResourceAsStream(archivoPropiedades)) {
            if (entrada == null) {
                throw new PersistenciaException("No se encontró el archivo " + archivoPropiedades + " en resources.");
            }
            Properties propiedades = new Properties();
            propiedades.load(entrada);
            url = propiedades.getProperty("db.url");
            usuario = propiedades.getProperty("db.user");
            clave = propiedades.getProperty("db.password", "");
        } catch (IOException e) {
            throw new PersistenciaException("Error al leer la configuración de base de datos.", e);
        }
    }

    public static Connection obtenerConexion() throws PersistenciaException {
        cargarPropiedades();
        try {
            return DriverManager.getConnection(url, usuario, clave);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo establecer conexión con MySQL.", e);
        }
    }
}
