package modelo;

public class Producto {
    private int stock ;
    private int stockMinimo;
    private int codigoBarras;
    private double precio;
    private String nombre;

    public Producto(int stock, int stockMinimo, int codigoBarras, double precio, String nombre) {
        this.stock = stock;
        this.stockMinimo = stockMinimo;
        this.codigoBarras = codigoBarras;
        this.precio = precio;
        this.nombre = nombre;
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

    public int getCodigoBarras() {
        return codigoBarras;
    }

    public void setCodigoBarras(int codigoBarras) {
        this.codigoBarras = codigoBarras;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
