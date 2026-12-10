package util;

import controlador.GestorProductos;
import modelo.Producto;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

// Clase dedicada solo a leer y guardar los productos en data/inventario_productos.txt
public class ArchivoProductos {

    private static final String CARPETA_DATA = "data";
    private static final String RUTA_PRODUCTOS = CARPETA_DATA + File.separator + "inventario_productos.txt";

    // Crea la carpeta data si todavia no existe
    private static void asegurarCarpeta() {
        File carpeta = new File(CARPETA_DATA);
        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }
    }

    // Lee las lineas del archivo txt y carga cada producto en el arreglo
    public static void cargar(GestorProductos gestorProductos) {
        asegurarCarpeta();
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

                String[] datos = linea.split(";");
                if (datos.length == 6) {
                    int codigo = Integer.parseInt(datos[0].trim());
                    String nombre = datos[1].trim();
                    String descripcion = datos[2].trim();
                    String proveedor = datos[3].trim();
                    String tipo = datos[4].trim();
                    int stock = Integer.parseInt(datos[5].trim());

                    Producto producto = new Producto(codigo, nombre, descripcion, proveedor, tipo, stock);
                    gestorProductos.cargarProducto(producto);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error al cargar productos: " + e.getMessage());
        } finally {
            if (lector != null) {
                try {
                    lector.close();
                } catch (IOException e) {
                    System.out.println("No se pudo cerrar el archivo de productos.");
                }
            }
        }
    }

    // Escribe todos los productos del arreglo en el archivo txt separados por ";"
    public static void guardar(GestorProductos gestorProductos) {
        asegurarCarpeta();
        File archivo = new File(RUTA_PRODUCTOS);
        PrintWriter escritor = null;

        try {
            escritor = new PrintWriter(new FileWriter(archivo));

            for (int i = 0; i < gestorProductos.getTotalProductos(); i++) {
                Producto producto = gestorProductos.obtenerProductoEn(i);
                escritor.println(producto.convertirALinea());
            }
        } catch (IOException e) {
            System.out.println("Error al guardar productos: " + e.getMessage());
        } finally {
            if (escritor != null) {
                escritor.close();
            }
        }
    }
}
