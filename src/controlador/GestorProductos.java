package controlador;

import modelo.Producto;

// Controlador que maneja el arreglo de productos: crear, buscar, editar y eliminar
public class GestorProductos {

    // Limite de productos que puede guardar el arreglo
    public static final int CAPACIDAD_MAXIMA = 100;

    // Opciones de tipo que aparecen en los formularios
    public static final String[] TIPOS_PRODUCTO = {
            "CONSUMO", "ABARROTES", "BEBIDAS", "LIMPIEZA", "OTROS"
    };

    // Arreglo principal donde se guardan los productos
    private Producto[] listaProductos;
    private int totalProductos;
    private int siguienteCodigo;

    public GestorProductos() {
        listaProductos = new Producto[CAPACIDAD_MAXIMA];
        totalProductos = 0;
        siguienteCodigo = 1;
    }

    // Registra un producto nuevo con stock inicial en 0
    public boolean agregarProducto(String nombre, String descripcion, String proveedor, String tipo) {
        if (totalProductos >= CAPACIDAD_MAXIMA) {
            return false;
        }

        Producto nuevo = new Producto(siguienteCodigo, nombre, descripcion, proveedor, tipo, 0);
        listaProductos[totalProductos] = nuevo;
        totalProductos = totalProductos + 1;
        siguienteCodigo = siguienteCodigo + 1;
        return true;
    }

    // Inserta un producto ya leido desde el archivo txt
    public void cargarProducto(Producto producto) {
        if (totalProductos < CAPACIDAD_MAXIMA) {
            listaProductos[totalProductos] = producto;
            totalProductos = totalProductos + 1;

            if (producto.getCodigo() >= siguienteCodigo) {
                siguienteCodigo = producto.getCodigo() + 1;
            }
        }
    }

    public int getTotalProductos() {
        return totalProductos;
    }

    // Devuelve el producto que esta en una posicion especifica del arreglo
    public Producto obtenerProductoEn(int posicion) {
        if (posicion >= 0 && posicion < totalProductos) {
            return listaProductos[posicion];
        }
        return null;
    }

    // Busqueda secuencial para encontrar la posicion de un producto por su codigo
    public int buscarPosicionPorCodigo(int codigoBuscado) {
        for (int i = 0; i < totalProductos; i++) {
            if (listaProductos[i].getCodigo() == codigoBuscado) {
                return i;
            }
        }
        return -1;
    }

    // Devuelve directamente el objeto Producto segun su codigo
    public Producto buscarPorCodigo(int codigoBuscado) {
        int posicion = buscarPosicionPorCodigo(codigoBuscado);
        if (posicion == -1) {
            return null;
        }
        return listaProductos[posicion];
    }

    // Filtra productos cuyo nombre contenga el texto escrito por el usuario
    public Producto[] buscarPorNombre(String textoBuscado) {
        String filtro = textoBuscado.trim().toLowerCase();

        // Contamos cuantas coincidencias existen para crear un arreglo exacto
        int encontrados = 0;
        for (int i = 0; i < totalProductos; i++) {
            String nombreActual = listaProductos[i].getNombre().toLowerCase();
            if (filtro.isEmpty() || nombreActual.contains(filtro)) {
                encontrados = encontrados + 1;
            }
        }

        Producto[] resultado = new Producto[encontrados];
        int indice = 0;
        for (int i = 0; i < totalProductos; i++) {
            String nombreActual = listaProductos[i].getNombre().toLowerCase();
            if (filtro.isEmpty() || nombreActual.contains(filtro)) {
                resultado[indice] = listaProductos[i];
                indice = indice + 1;
            }
        }
        return resultado;
    }

    // Actualiza los datos basicos de un producto existente
    public boolean editarProducto(int codigo, String nuevoNombre, String nuevaDescripcion,
                                  String nuevoProveedor, String nuevoTipo) {
        Producto producto = buscarPorCodigo(codigo);
        if (producto == null) {
            return false;
        }

        producto.setNombre(nuevoNombre);
        producto.setDescripcion(nuevaDescripcion);
        producto.setProveedor(nuevoProveedor);
        producto.setTipo(nuevoTipo);
        return true;
    }

    // Elimina un producto del arreglo desplazando los elementos siguientes
    public boolean eliminarProducto(int codigo) {
        int posicion = buscarPosicionPorCodigo(codigo);
        if (posicion == -1) {
            return false;
        }

        for (int i = posicion; i < totalProductos - 1; i++) {
            listaProductos[i] = listaProductos[i + 1];
        }

        listaProductos[totalProductos - 1] = null;
        totalProductos = totalProductos - 1;
        return true;
    }
}
