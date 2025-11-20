package Config;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class ConfigLoader {
    private static final String CONFIG_FILE = "C:\\Users\\aranteguijimenez24\\Documents\\Oscar\\2DAM\\Acceso a Datos\\ProyectoUD1\\config.properties";

    /**
     * Lee el archivo config.properties y devuelve el valor de la clave "persistencia".
     *
     * @return El método de persistencia (ej: "XML", "CSV", "BINARIO")
     */
    public static String getMetodoPersistencia() {
        Properties prop = new Properties();
        try (FileInputStream fis = new FileInputStream(CONFIG_FILE)) {
            prop.load(fis);
            String metodo = prop.getProperty("persistencia");

            if (metodo == null || metodo.isEmpty()) {
                System.err.println("Advertencia: No se encontró la propiedad 'persistencia' en " + CONFIG_FILE + ". Usando 'BINARIO' por defecto.");
                return "BINARIO";
            }
            return metodo.toUpperCase(); // Convertir a mayúsculas para evitar errores

        } catch (IOException e) {
            System.err.println("Error: No se pudo encontrar el archivo " + CONFIG_FILE + ". Asegúrate de que está en la raíz del proyecto.");
            System.err.println("Usando 'BINARIO' como método de persistencia por defecto.");
            return "BINARIO"; // Un valor por defecto seguro si el archivo falla
        }
    }
}