package controlador;

import modelo.Producto;

// Clase que maneja toda la logica del inventario usando un arreglo unidimensional
public class GestorInventario {

    // Capacidad maxima del arreglo de productos
    public static final int CAPACIDAD_MAXIMA = 100;

    // Tipos disponibles para el combo de registro y edicion
    public static final String[] TIPOS_PRODUCTO = {
            "CONSUMO", "ABARROTES", "BEBIDAS", "LIMPIEZA", "OTROS"
    };

    // Arreglo de objetos Producto y contador de cuantos hay guardados
    private Producto[] listaProductos;
    private int totalProductos;
    private int siguienteCodigo;

    // Clave de acceso al sistema (por defecto 1234)
    private String claveSistema;

    // Constructor: inicializa el arreglo vacio y la clave inicial
    public GestorInventario() {
        listaProductos = new Producto[CAPACIDAD_MAXIMA];
        totalProductos = 0;
        siguienteCodigo = 1;
        claveSistema = "1234";
    }

    // Agrega un nuevo producto al final del arreglo con stock inicial 0
    public boolean agregarProducto(String nombre, String descripcion, String proveedor, String tipo) {
        if (totalProductos >= CAPACIDAD_MAXIMA) {
            return false;
        }

        Producto nuevoProducto = new Producto(siguienteCodigo, nombre, descripcion, proveedor, tipo, 0);
        listaProductos[totalProductos] = nuevoProducto;
        totalProductos = totalProductos + 1;
        siguienteCodigo = siguienteCodigo + 1;
        return true;
    }

    // Carga un producto leido desde el archivo txt al arreglo
    public void cargarProductoDesdeArchivo(Producto producto) {
        if (totalProductos < CAPACIDAD_MAXIMA) {
            listaProductos[totalProductos] = producto;
            totalProductos = totalProductos + 1;

            // Aseguramos que el siguiente codigo siempre sea mayor al ultimo cargado
            if (producto.getCodigo() >= siguienteCodigo) {
                siguienteCodigo = producto.getCodigo() + 1;
            }
        }
    }

    // Devuelve cuantos productos hay actualmente en el arreglo
    public int getTotalProductos() {
        return totalProductos;
    }

    // Obtiene un producto segun su posicion en el arreglo
    public Producto obtenerProductoEn(int posicion) {
        if (posicion >= 0 && posicion < totalProductos) {
            return listaProductos[posicion];
        }
        return null;
    }

    // Busca la posicion de un producto en el arreglo usando su codigo
    public int buscarPosicionPorCodigo(int codigoBuscado) {
        for (int i = 0; i < totalProductos; i++) {
            if (listaProductos[i].getCodigo() == codigoBuscado) {
                return i;
            }
        }
        return -1;
    }

    // Busca productos cuyo nombre contenga el texto escrito por el usuario
    public Producto[] buscarPorNombre(String textoBuscado) {
        String filtro = textoBuscado.trim().toLowerCase();

        // Primero contamos cuantas coincidencias hay para crear el arreglo del tamano exacto
        int cantidadEncontrados = 0;
        for (int i = 0; i < totalProductos; i++) {
            String nombreActual = listaProductos[i].getNombre().toLowerCase();
            if (filtro.isEmpty() || nombreActual.contains(filtro)) {
                cantidadEncontrados = cantidadEncontrados + 1;
            }
        }

        // Luego llenamos el arreglo resultado con los productos que coinciden
        Producto[] encontrados = new Producto[cantidadEncontrados];
        int indice = 0;
        for (int i = 0; i < totalProductos; i++) {
            String nombreActual = listaProductos[i].getNombre().toLowerCase();
            if (filtro.isEmpty() || nombreActual.contains(filtro)) {
                encontrados[indice] = listaProductos[i];
                indice = indice + 1;
            }
        }
        return encontrados;
    }

    // Edita los datos de un producto existente segun su codigo
    public boolean editarProducto(int codigo, String nuevoNombre, String nuevaDescripcion,
                                  String nuevoProveedor, String nuevoTipo) {
        int posicion = buscarPosicionPorCodigo(codigo);
        if (posicion == -1) {
            return false;
        }

        Producto producto = listaProductos[posicion];
        producto.setNombre(nuevoNombre);
        producto.setDescripcion(nuevaDescripcion);
        producto.setProveedor(nuevoProveedor);
        producto.setTipo(nuevoTipo);
        return true;
    }

    // Suma unidades al stock de un producto
    public boolean agregarStock(int codigo, int cantidad) {
        int posicion = buscarPosicionPorCodigo(codigo);
        if (posicion == -1 || cantidad <= 0) {
            return false;
        }

        int stockActual = listaProductos[posicion].getStock();
        listaProductos[posicion].setStock(stockActual + cantidad);
        return true;
    }

    // Resta unidades al stock verificando que no quede en negativo
    public boolean quitarStock(int codigo, int cantidad) {
        int posicion = buscarPosicionPorCodigo(codigo);
        if (posicion == -1 || cantidad <= 0) {
            return false;
        }

        int stockActual = listaProductos[posicion].getStock();
        if (cantidad > stockActual) {
            return false;
        }

        listaProductos[posicion].setStock(stockActual - cantidad);
        return true;
    }

    // Elimina un producto del arreglo corriendo los elementos siguientes hacia la izquierda
    public boolean eliminarProducto(int codigo) {
        int posicion = buscarPosicionPorCodigo(codigo);
        if (posicion == -1) {
            return false;
        }

        // Desplazamos los productos para no dejar espacios vacios en medio del arreglo
        for (int i = posicion; i < totalProductos - 1; i++) {
            listaProductos[i] = listaProductos[i + 1];
        }

        listaProductos[totalProductos - 1] = null;
        totalProductos = totalProductos - 1;
        return true;
    }

    // Devuelve la clave actual del sistema
    public String getClaveSistema() {
        return claveSistema;
    }

    // Cambia la clave directamente al cargar desde archivo
    public void setClaveSistema(String claveCargada) {
        if (claveCargada != null && !claveCargada.trim().isEmpty()) {
            claveSistema = claveCargada.trim();
        }
    }

    // Comprueba si la clave escrita coincide con la guardada
    public boolean verificarClave(String claveIngresada) {
        return claveSistema.equals(claveIngresada);
    }

    // Cambia la clave si la clave actual es correcta
    public boolean cambiarClave(String claveActual, String claveNueva) {
        if (!verificarClave(claveActual)) {
            return false;
        }
        claveSistema = claveNueva.trim();
        return true;
    }
}
