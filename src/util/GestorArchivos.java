package util;

import controlador.GestorInventario;
import modelo.Movimiento;
import modelo.Producto;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

/**
 * Gestiona la persistencia del inventario y movimientos en archivos de texto (.txt)
 * separados por punto y coma ";".
 * Aplica los temas del silabo (Semanas 16 a 18): Excepciones (try-catch-finally)
 * y manejo de archivos con la clase File, BufferedReader y PrintWriter.
 */
public class GestorArchivos {

    public static final String CARPETA_DATA = "data";
    public static final String ARCHIVO_PRODUCTOS = CARPETA_DATA + File.separator + "inventario_productos.txt";
    public static final String ARCHIVO_MOVIMIENTOS = CARPETA_DATA + File.separator + "historial_movimientos.txt";
    public static final String ARCHIVO_REPORTE_FALTANTES = CARPETA_DATA + File.separator + "reporte_faltantes.txt";

    /**
     * Verifica la existencia de la carpeta data/ usando la clase File y la crea si no existe.
     */
    public static void asegurarCarpetaDatos() {
        File carpeta = new File(CARPETA_DATA);
        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }
    }

    /**
     * Carga el catalogo de productos desde data/inventario_productos.txt hacia arreglos 1D.
     */
    public static int cargarProductos(GestorInventario gestor) {
        asegurarCarpetaDatos();
        File archivo = new File(ARCHIVO_PRODUCTOS);
        if (!archivo.exists() || !archivo.isFile()) {
            return 0;
        }

        Producto[] temporal = new Producto[GestorInventario.MAX_PRODUCTOS];
        int contador = 0;
        BufferedReader lector = null;

        try {
            lector = new BufferedReader(new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8));
            String linea;
            while ((linea = lector.readLine()) != null && contador < GestorInventario.MAX_PRODUCTOS) {
                String limpia = linea.trim();
                if (limpia.isEmpty() || limpia.startsWith("#")) {
                    continue;
                }
                String[] partes = limpia.split(";");
                if (partes.length >= 7) {
                    try {
                        String codigo = partes[0].trim();
                        String nombre = partes[1].trim();
                        String categoria = partes[2].trim();
                        double precio = Double.parseDouble(partes[3].trim());
                        int stock = Integer.parseInt(partes[4].trim());
                        int stockMinimo = Integer.parseInt(partes[5].trim());
                        String proveedor = partes[6].trim();
                        int fila = partes.length >= 9 ? Integer.parseInt(partes[7].trim()) : -1;
                        int columna = partes.length >= 9 ? Integer.parseInt(partes[8].trim()) : -1;

                        temporal[contador] = new Producto(
                                codigo, nombre, categoria, precio, stock, stockMinimo, proveedor, fila, columna
                        );
                        contador++;
                    } catch (NumberFormatException ex) {
                        System.err.println("Linea de producto ignorada por formato invalido: " + limpia);
                    }
                }
            }
            gestor.cargarProductos(temporal, contador);
        } catch (IOException e) {
            throw new RuntimeException("Error al leer " + ARCHIVO_PRODUCTOS + ": " + e.getMessage(), e);
        } finally {
            if (lector != null) {
                try {
                    lector.close();
                } catch (IOException ignored) {
                }
            }
        }
        return contador;
    }

    /**
     * Guarda el catalogo de productos en data/inventario_productos.txt separado por ";".
     */
    public static void guardarProductos(GestorInventario gestor) {
        asegurarCarpetaDatos();
        File archivo = new File(ARCHIVO_PRODUCTOS);
        PrintWriter escritor = null;

        try {
            escritor = new PrintWriter(new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8));
            escritor.println("# codigo;nombre;categoria;precio;stock;stockMinimo;proveedor;fila;columna");
            Producto[] lista = gestor.obtenerProductos();
            for (int i = 0; i < lista.length; i++) {
                escritor.println(lista[i].aLineaArchivo());
            }
        } catch (IOException e) {
            throw new RuntimeException("Error al guardar " + ARCHIVO_PRODUCTOS + ": " + e.getMessage(), e);
        } finally {
            if (escritor != null) {
                escritor.close();
            }
        }
    }

    /**
     * Carga el historial de movimientos desde data/historial_movimientos.txt.
     */
    public static int cargarMovimientos(GestorInventario gestor) {
        asegurarCarpetaDatos();
        File archivo = new File(ARCHIVO_MOVIMIENTOS);
        if (!archivo.exists() || !archivo.isFile()) {
            return 0;
        }

        Movimiento[] temporal = new Movimiento[GestorInventario.MAX_MOVIMIENTOS];
        int contador = 0;
        BufferedReader lector = null;

        try {
            lector = new BufferedReader(new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8));
            String linea;
            while ((linea = lector.readLine()) != null && contador < GestorInventario.MAX_MOVIMIENTOS) {
                String limpia = linea.trim();
                if (limpia.isEmpty() || limpia.startsWith("#")) {
                    continue;
                }
                String[] partes = limpia.split(";");
                if (partes.length >= 6) {
                    try {
                        int id = Integer.parseInt(partes[0].trim());
                        String fecha = partes[1].trim();
                        String tipo = partes[2].trim();
                        String codigoProducto = partes[3].trim();
                        String nombreProducto = partes[4].trim();
                        int cantidad = Integer.parseInt(partes[5].trim());
                        String observacion = partes.length >= 7 ? partes[6].trim() : "";

                        temporal[contador] = new Movimiento(
                                id, fecha, tipo, codigoProducto, nombreProducto, cantidad, observacion
                        );
                        contador++;
                    } catch (NumberFormatException ex) {
                        System.err.println("Linea de movimiento ignorada por formato invalido: " + limpia);
                    }
                }
            }
            gestor.cargarMovimientos(temporal, contador);
        } catch (IOException e) {
            throw new RuntimeException("Error al leer " + ARCHIVO_MOVIMIENTOS + ": " + e.getMessage(), e);
        } finally {
            if (lector != null) {
                try {
                    lector.close();
                } catch (IOException ignored) {
                }
            }
        }
        return contador;
    }

    /**
     * Guarda el historial de movimientos en data/historial_movimientos.txt.
     */
    public static void guardarMovimientos(GestorInventario gestor) {
        asegurarCarpetaDatos();
        File archivo = new File(ARCHIVO_MOVIMIENTOS);
        PrintWriter escritor = null;

        try {
            escritor = new PrintWriter(new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8));
            escritor.println("# id;fecha;tipo;codigoProducto;nombreProducto;cantidad;observacion");
            Movimiento[] lista = gestor.obtenerMovimientos();
            for (int i = 0; i < lista.length; i++) {
                escritor.println(lista[i].aLineaArchivo());
            }
        } catch (IOException e) {
            throw new RuntimeException("Error al guardar " + ARCHIVO_MOVIMIENTOS + ": " + e.getMessage(), e);
        } finally {
            if (escritor != null) {
                escritor.close();
            }
        }
    }

    public static void cargarTodo(GestorInventario gestor) {
        cargarProductos(gestor);
        cargarMovimientos(gestor);
    }

    public static void guardarTodo(GestorInventario gestor) {
        guardarProductos(gestor);
        guardarMovimientos(gestor);
    }
}
