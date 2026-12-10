package modelo;

// Clase que representa a un producto del inventario (POO)
public class Producto {

    // Atributos privados del producto
    private int codigo;
    private String nombre;
    private String descripcion;
    private String proveedor;
    private String tipo;
    private int stock;

    // Constructor para crear un producto con todos sus datos
    public Producto(int codigo, String nombre, String descripcion, String proveedor, String tipo, int stock) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.proveedor = proveedor;
        this.tipo = tipo;
        this.stock = stock;
    }

    // Metodos get y set para leer y modificar cada atributo
    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getProveedor() {
        return proveedor;
    }

    public void setProveedor(String proveedor) {
        this.proveedor = proveedor;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    // Junta los datos separados por punto y coma para guardarlos en el archivo txt
    public String convertirALinea() {
        return codigo + ";" + nombre + ";" + descripcion + ";" + proveedor + ";" + tipo + ";" + stock;
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
