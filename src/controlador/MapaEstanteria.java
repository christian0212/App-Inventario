package controlador;

import modelo.Producto;

/**
 * Administra la distribucion fisica de los productos en la estanteria de la bodega
 * mediante un arreglo bidimensional (Matriz 2D - Semanas 10 y 11).
 */
public class MapaEstanteria {

    public static final int FILAS = 4;    // Pasillos A, B, C, D
    public static final int COLUMNAS = 5; // Posiciones 1 a 5

    private final String[][] estanteria;

    public MapaEstanteria() {
        this.estanteria = new String[FILAS][COLUMNAS];
        limpiarMapa();
    }

    /**
     * Inicializa toda la matriz en null usando bucles anidados.
     */
    public void limpiarMapa() {
        for (int f = 0; f < FILAS; f++) {
            for (int c = 0; c < COLUMNAS; c++) {
                estanteria[f][c] = null;
            }
        }
    }

    public boolean esPosicionValida(int fila, int columna) {
        return fila >= 0 && fila < FILAS && columna >= 0 && columna < COLUMNAS;
    }

    public boolean estaOcupado(int fila, int columna) {
        if (!esPosicionValida(fila, columna)) {
            return false;
        }
        return estanteria[fila][columna] != null;
    }

    public String obtenerCodigo(int fila, int columna) {
        if (!esPosicionValida(fila, columna)) {
            return null;
        }
        return estanteria[fila][columna];
    }

    /**
     * Asigna un producto a una celda de la matriz. Si el producto ya estaba
     * en otra celda, primero libera su ubicacion anterior.
     */
    public boolean asignarProducto(int fila, int columna, String codigoProducto) {
        if (!esPosicionValida(fila, columna) || codigoProducto == null || codigoProducto.trim().isEmpty()) {
            return false;
        }
        liberarPorCodigo(codigoProducto);
        estanteria[fila][columna] = codigoProducto;
        return true;
    }

    public String liberarPosicion(int fila, int columna) {
        if (!esPosicionValida(fila, columna)) {
            return null;
        }
        String anterior = estanteria[fila][columna];
        estanteria[fila][columna] = null;
        return anterior;
    }

    /**
     * Recorre la matriz 2D para liberar la celda que contenga el codigo indicado.
     */
    public void liberarPorCodigo(String codigoProducto) {
        if (codigoProducto == null) {
            return;
        }
        for (int f = 0; f < FILAS; f++) {
            for (int c = 0; c < COLUMNAS; c++) {
                if (codigoProducto.equalsIgnoreCase(estanteria[f][c])) {
                    estanteria[f][c] = null;
                }
            }
        }
    }

    /**
     * Busca un producto en la matriz y retorna un arreglo {fila, columna} o null si no existe.
     */
    public int[] buscarUbicacion(String codigoProducto) {
        if (codigoProducto == null) {
            return null;
        }
        for (int f = 0; f < FILAS; f++) {
            for (int c = 0; c < COLUMNAS; c++) {
                if (codigoProducto.equalsIgnoreCase(estanteria[f][c])) {
                    return new int[]{f, c};
                }
            }
        }
        return null;
    }

    /**
     * Sincroniza la matriz 2D a partir del arreglo 1D de productos cargados.
     */
    public void sincronizarDesdeProductos(Producto[] productos, int cantidadProductos) {
        limpiarMapa();
        for (int i = 0; i < cantidadProductos; i++) {
            Producto p = productos[i];
            if (p != null && esPosicionValida(p.getFila(), p.getColumna())) {
                estanteria[p.getFila()][p.getColumna()] = p.getCodigo();
            }
        }
    }

    public int contarOcupados() {
        int ocupados = 0;
        for (int f = 0; f < FILAS; f++) {
            for (int c = 0; c < COLUMNAS; c++) {
                if (estanteria[f][c] != null) {
                    ocupados++;
                }
            }
        }
        return ocupados;
    }

    public int contarLibres() {
        return getTotalEspacios() - contarOcupados();
    }

    public int getTotalEspacios() {
        return FILAS * COLUMNAS;
    }

    public double calcularPorcentajeOcupacion() {
        return (contarOcupados() * 100.0) / getTotalEspacios();
    }

    public static String obtenerEtiqueta(int fila, int columna) {
        char letra = (char) ('A' + fila);
        return letra + String.valueOf(columna + 1);
    }
}
