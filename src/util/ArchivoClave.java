package util;

import controlador.GestorAcceso;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

// Clase dedicada solo a leer y guardar la clave en data/clave.txt
public class ArchivoClave {

    private static final String CARPETA_DATA = "data";
    private static final String RUTA_CLAVE = CARPETA_DATA + File.separator + "clave.txt";

    // Crea la carpeta data si todavia no existe
    private static void asegurarCarpeta() {
        File carpeta = new File(CARPETA_DATA);
        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }
    }

    // Carga la clave guardada desde data/clave.txt
    public static void cargar(GestorAcceso gestorAcceso) {
        asegurarCarpeta();
        File archivo = new File(RUTA_CLAVE);

        if (!archivo.exists()) {
            return;
        }

        BufferedReader lector = null;
        try {
            lector = new BufferedReader(new FileReader(archivo));
            String linea = lector.readLine();
            if (linea != null && !linea.trim().isEmpty()) {
                gestorAcceso.cargarClave(linea.trim());
            }
        } catch (IOException e) {
            System.out.println("Error al leer la clave: " + e.getMessage());
        } finally {
            if (lector != null) {
                try {
                    lector.close();
                } catch (IOException e) {
                    System.out.println("No se pudo cerrar el archivo de clave.");
                }
            }
        }
    }

    // Guarda la clave actual en data/clave.txt
    public static void guardar(GestorAcceso gestorAcceso) {
        asegurarCarpeta();
        File archivo = new File(RUTA_CLAVE);
        PrintWriter escritor = null;

        try {
            escritor = new PrintWriter(new FileWriter(archivo));
            escritor.println(gestorAcceso.getClaveActual());
        } catch (IOException e) {
            System.out.println("Error al guardar la clave: " + e.getMessage());
        } finally {
            if (escritor != null) {
                escritor.close();
            }
        }
    }
}
