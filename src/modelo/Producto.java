package modelo;

/**
 * Representa un producto dentro del inventario de la bodega.
 * Aplica los conceptos de Programacion Orientada a Objetos (Semanas 12 y 13):
 * encapsulamiento, atributos privados, sobrecarga de constructores y metodos de instancia.
 */
public class Producto {

    public static final String ESTADO_OPTIMO = "OPTIMO";
    public static final String ESTADO_BAJO = "STOCK BAJO";
    public static final String ESTADO_AGOTADO = "AGOTADO";

    private String codigo;
    private String nombre;
    private String categoria;
    private double precio;
    private int stock;
    private int stockMinimo;
    private String proveedor;
    private int fila;
    private int columna;

    public Producto(String codigo, String nombre, String categoria, double precio,
                    int stock, int stockMinimo, String proveedor, int fila, int columna) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
        this.stock = stock;
        this.stockMinimo = stockMinimo;
        this.proveedor = proveedor;
        this.fila = fila;
        this.columna = columna;
    }

    /**
     * Constructor sobrecargado para crear productos sin ubicacion asignada en estanteria.
     */
    public Producto(String codigo, String nombre, String categoria, double precio,
                    int stock, int stockMinimo, String proveedor) {
        this(codigo, nombre, categoria, precio, stock, stockMinimo, proveedor, -1, -1);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public int getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(int stockMinimo) {
        this.stockMinimo = stockMinimo;
    }

    public String getProveedor() {
        return proveedor;
    }

    public void setProveedor(String proveedor) {
        this.proveedor = proveedor;
    }

    public int getFila() {
        return fila;
    }

    public void setFila(int fila) {
        this.fila = fila;
    }

    public int getColumna() {
        return columna;
    }

    public void setColumna(int columna) {
        this.columna = columna;
    }

    public boolean estaAgotado() {
        return stock <= 0;
    }

    public boolean necesitaReposicion() {
        return stock <= stockMinimo;
    }

    public String obtenerEstadoStock() {
        if (stock <= 0) {
            return ESTADO_AGOTADO;
        } else if (stock <= stockMinimo) {
            return ESTADO_BAJO;
        } else {
            return ESTADO_OPTIMO;
        }
    }

    public double calcularValorTotal() {
        return precio * stock;
    }

    /**
     * Calcula la cantidad sugerida a pedir para alcanzar el doble del stock minimo.
     */
    public int calcularCantidadSugeridaPedido() {
        int objetivo = stockMinimo * 2;
        if (objetivo < 5) {
            objetivo = 5;
        }
        int faltante = objetivo - stock;
        return faltante > 0 ? faltante : 0;
    }

    public boolean tieneUbicacion() {
        return fila >= 0 && columna >= 0;
    }

    public String obtenerCodigoUbicacion() {
        if (!tieneUbicacion()) {
            return "Sin asignar";
        }
        char letraFila = (char) ('A' + fila);
        return letraFila + String.valueOf(columna + 1);
    }

    /**
     * Serializa el producto a una linea separada por punto y coma ";" para archivo TXT.
     */
    public String aLineaArchivo() {
        return codigo + ";" + nombre + ";" + categoria + ";" + precio + ";"
                + stock + ";" + stockMinimo + ";" + proveedor + ";" + fila + ";" + columna;
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre + " (Stock: " + stock + ")";
    }
}
