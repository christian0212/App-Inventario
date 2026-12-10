package controlador;

import modelo.Producto;

// Controlador dedicado solo a sumar, restar y consultar el stock del inventario
public class GestorStock {

    private GestorProductos gestorProductos;

    public GestorStock(GestorProductos gestorProductos) {
        this.gestorProductos = gestorProductos;
    }

    // Suma unidades al stock de un producto buscado por su codigo
    public boolean agregarStock(int codigo, int cantidad) {
        Producto producto = gestorProductos.buscarPorCodigo(codigo);
        if (producto == null || cantidad <= 0) {
            return false;
        }

        int nuevoStock = producto.getStock() + cantidad;
        producto.setStock(nuevoStock);
        return true;
    }

    // Resta unidades al stock verificando que alcance la cantidad disponible
    public boolean quitarStock(int codigo, int cantidad) {
        Producto producto = gestorProductos.buscarPorCodigo(codigo);
        if (producto == null || cantidad <= 0) {
            return false;
        }

        if (cantidad > producto.getStock()) {
            return false;
        }

        int nuevoStock = producto.getStock() - cantidad;
        producto.setStock(nuevoStock);
        return true;
    }

    // Suma el total de unidades que hay en todo el inventario usando un acumulador
    public int calcularTotalUnidades() {
        int suma = 0;
        for (int i = 0; i < gestorProductos.getTotalProductos(); i++) {
            Producto producto = gestorProductos.obtenerProductoEn(i);
            suma = suma + producto.getStock();
        }
        return suma;
    }
}
