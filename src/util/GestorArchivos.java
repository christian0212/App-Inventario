package util;

import controlador.GestorInventario;
import modelo.Producto;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

// Clase encargada de leer y guardar los datos en archivos de texto (Clase File)
public class GestorArchivos {

    private static final String CARPETA_DATA = "data";
    private static final String RUTA_PRODUCTOS = CARPETA_DATA + File.separator + "inventario_productos.txt";
    private static final String RUTA_CLAVE = CARPETA_DATA + File.separator + "clave.txt";

    // Crea la carpeta data si todavia no existe
    public static void crearCarpetaSiNoExiste() {
        File carpeta = new File(CARPETA_DATA);
        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }
    }

    // Lee los productos guardados en inventario_productos.txt y los mete al arreglo
    public static void cargarProductos(GestorInventario gestor) {
        crearCarpetaSiNoExiste();
        File archivo = new File(RUTA_PRODUCTOS);

        if (!archivo.exists()) {
            return;
        }

        BufferedReader lector = null;
        try {
            lector = new BufferedReader(new FileReader(archivo));
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                // Separamos cada dato usando el punto y coma
                String[] partes = linea.split(";");
                if (partes.length == 6) {
                    int codigo = Integer.parseInt(partes[0].trim());
                    String nombre = partes[1].trim();
                    String descripcion = partes[2].trim();
                    String proveedor = partes[3].trim();
                    String tipo = partes[4].trim();
                    int stock = Integer.parseInt(partes[5].trim());

                    Producto producto = new Producto(codigo, nombre, descripcion, proveedor, tipo, stock);
                    gestor.cargarProductoDesdeArchivo(producto);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error al leer el archivo de productos: " + e.getMessage());
        } finally {
            // Cerramos el lector al terminar
            if (lector != null) {
                try {
                    lector.close();
                } catch (IOException e) {
                    System.out.println("No se pudo cerrar el archivo.");
                }
            }
        }
    }

    // Guarda todos los productos del arreglo en inventario_productos.txt
    public static void guardarProductos(GestorInventario gestor) {
        crearCarpetaSiNoExiste();
        File archivo = new File(RUTA_PRODUCTOS);
        PrintWriter escritor = null;

        try {
            escritor = new PrintWriter(new FileWriter(archivo));

            // Recorremos el arreglo y escribimos una linea por cada producto
            for (int i = 0; i < gestor.getTotalProductos(); i++) {
                Producto producto = gestor.obtenerProductoEn(i);
                escritor.println(producto.convertirALinea());
            }
        } catch (IOException e) {
            System.out.println("Error al guardar los productos: " + e.getMessage());
        } finally {
            if (escritor != null) {
                escritor.close();
            }
        }
    }

    // Lee la clave guardada en data/clave.txt si existe
    public static void cargarClave(GestorInventario gestor) {
        crearCarpetaSiNoExiste();
        File archivo = new File(RUTA_CLAVE);

        if (!archivo.exists()) {
            return;
        }

        BufferedReader lector = null;
        try {
            lector = new BufferedReader(new FileReader(archivo));
            String linea = lector.readLine();
            if (linea != null && !linea.trim().isEmpty()) {
                gestor.setClaveSistema(linea.trim());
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
    public static void guardarClave(GestorInventario gestor) {
        crearCarpetaSiNoExiste();
        File archivo = new File(RUTA_CLAVE);
        PrintWriter escritor = null;

        try {
            escritor = new PrintWriter(new FileWriter(archivo));
            escritor.println(gestor.getClaveSistema());
        } catch (IOException e) {
            System.out.println("Error al guardar la clave: " + e.getMessage());
        } finally {
            if (escritor != null) {
                escritor.close();
            }
        }
    }
}
