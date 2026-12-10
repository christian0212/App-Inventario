package controlador;

import modelo.Movimiento;
import modelo.Producto;
import modelo.Proveedor;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Controlador principal de la logica de negocio del inventario de la bodega.
 * Implementa estrictamente los temas del silabo (Semanas 2 a 11):
 * condicionales (if-else, switch), bucles (for, while), contadores, acumuladores,
 * arreglos unidimensionales (1D), busqueda lineal y ordenamiento burbuja.
 */
public class GestorInventario {

    public static final int MAX_PRODUCTOS = 200;
    public static final int MAX_MOVIMIENTOS = 1000;
    public static final int MAX_PROVEEDORES = 50;

    public static final String[] CATEGORIAS = {
            "Abarrotes", "Bebidas", "Lacteos", "Limpieza", "Snacks", "Higiene"
    };

    public static final int ORDEN_CODIGO = 0;
    public static final int ORDEN_NOMBRE = 1;
    public static final int ORDEN_STOCK_ASC = 2;
    public static final int ORDEN_PRECIO_DESC = 3;

    private final Producto[] productos;
    private int cantidadProductos;

    private final Movimiento[] movimientos;
    private int cantidadMovimientos;
    private int siguienteIdMovimiento;

    private final Proveedor[] proveedores;
    private int cantidadProveedores;

    private final MapaEstanteria mapaEstanteria;

    public GestorInventario() {
        this.productos = new Producto[MAX_PRODUCTOS];
        this.cantidadProductos = 0;

        this.movimientos = new Movimiento[MAX_MOVIMIENTOS];
        this.cantidadMovimientos = 0;
        this.siguienteIdMovimiento = 1;

        this.proveedores = new Proveedor[MAX_PROVEEDORES];
        this.cantidadProveedores = 0;

        this.mapaEstanteria = new MapaEstanteria();
        cargarProveedoresIniciales();
    }

    private void cargarProveedoresIniciales() {
        agregarProveedorInterno(new Proveedor("20100055237", "Alicorp S.A.A.", "987654321", "pedidos@alicorp.com.pe", "Abarrotes"));
        agregarProveedorInterno(new Proveedor("20100190797", "Leche Gloria S.A.", "987112233", "ventas@gloria.com.pe", "Lacteos"));
        agregarProveedorInterno(new Proveedor("20100113610", "Corporacion Lindley", "984556677", "bodegas@lindley.pe", "Bebidas"));
        agregarProveedorInterno(new Proveedor("20504743307", "Distribuidora Lima Sur", "991223344", "contacto@limasur.pe", "Limpieza"));
        agregarProveedorInterno(new Proveedor("20451289631", "Comercial Andina SAC", "956778899", "comercial@andinasac.pe", "Snacks"));
    }

    private void agregarProveedorInterno(Proveedor proveedor) {
        if (cantidadProveedores < MAX_PROVEEDORES) {
            proveedores[cantidadProveedores] = proveedor;
            cantidadProveedores++;
        }
    }

    // ==================== GESTION DE PRODUCTOS (ARREGLO 1D) ====================

    public void agregarProducto(Producto producto) {
        if (cantidadProductos >= MAX_PRODUCTOS) {
            throw new IllegalStateException("Capacidad maxima de productos alcanzada (" + MAX_PRODUCTOS + ").");
        }
        if (buscarIndicePorCodigo(producto.getCodigo()) != -1) {
            throw new IllegalArgumentException("Ya existe un producto con el codigo: " + producto.getCodigo());
        }
        productos[cantidadProductos] = producto;
        cantidadProductos++;

        if (producto.tieneUbicacion()) {
            mapaEstanteria.asignarProducto(producto.getFila(), producto.getColumna(), producto.getCodigo());
        }
    }

    /**
     * Busqueda secuencial (lineal) en arreglo unidimensional usando bucle for.
     */
    public int buscarIndicePorCodigo(String codigo) {
        if (codigo == null) {
            return -1;
        }
        for (int i = 0; i < cantidadProductos; i++) {
            if (productos[i].getCodigo().equalsIgnoreCase(codigo.trim())) {
                return i;
            }
        }
        return -1;
    }

    public Producto buscarPorCodigo(String codigo) {
        int indice = buscarIndicePorCodigo(codigo);
        return indice != -1 ? productos[indice] : null;
    }

    public void actualizarProducto(Producto actualizado) {
        int indice = buscarIndicePorCodigo(actualizado.getCodigo());
        if (indice == -1) {
            throw new IllegalArgumentException("No se encontro el producto con codigo: " + actualizado.getCodigo());
        }
        Producto actual = productos[indice];
        actual.setNombre(actualizado.getNombre());
        actual.setCategoria(actualizado.getCategoria());
        actual.setPrecio(actualizado.getPrecio());
        actual.setStock(actualizado.getStock());
        actual.setStockMinimo(actualizado.getStockMinimo());
        actual.setProveedor(actualizado.getProveedor());
    }

    /**
     * Elimina un producto desplazando los elementos del arreglo 1D hacia la izquierda.
     */
    public boolean eliminarProducto(String codigo) {
        int indice = buscarIndicePorCodigo(codigo);
        if (indice == -1) {
            return false;
        }
        mapaEstanteria.liberarPorCodigo(productos[indice].getCodigo());

        for (int i = indice; i < cantidadProductos - 1; i++) {
            productos[i] = productos[i + 1];
        }
        productos[cantidadProductos - 1] = null;
        cantidadProductos--;
        return true;
    }

    public Producto[] obtenerProductos() {
        Producto[] copia = new Producto[cantidadProductos];
        for (int i = 0; i < cantidadProductos; i++) {
            copia[i] = productos[i];
        }
        return copia;
    }

    /**
     * Filtra productos por codigo, nombre, categoria o proveedor devolviendo un arreglo 1D.
     */
    public Producto[] buscarProductos(String textoBusqueda) {
        if (textoBusqueda == null || textoBusqueda.trim().isEmpty()) {
            return obtenerProductos();
        }
        String filtro = textoBusqueda.trim().toLowerCase();
        int coincidencias = 0;

        for (int i = 0; i < cantidadProductos; i++) {
            if (coincideProducto(productos[i], filtro)) {
                coincidencias++;
            }
        }

        Producto[] resultado = new Producto[coincidencias];
        int pos = 0;
        for (int i = 0; i < cantidadProductos; i++) {
            if (coincideProducto(productos[i], filtro)) {
                resultado[pos] = productos[i];
                pos++;
            }
        }
        return resultado;
    }

    private boolean coincideProducto(Producto p, String filtro) {
        return p.getCodigo().toLowerCase().contains(filtro)
                || p.getNombre().toLowerCase().contains(filtro)
                || p.getCategoria().toLowerCase().contains(filtro)
                || p.getProveedor().toLowerCase().contains(filtro);
    }

    /**
     * Ordena un arreglo de productos usando el algoritmo Burbuja (bucles anidados)
     * y seleccion multiple (switch-case).
     */
    public void ordenarProductos(Producto[] arreglo, int criterioOrden) {
        if (arreglo == null || arreglo.length < 2) {
            return;
        }
        for (int i = 0; i < arreglo.length - 1; i++) {
            for (int j = 0; j < arreglo.length - 1 - i; j++) {
                boolean intercambiar = false;
                switch (criterioOrden) {
                    case ORDEN_CODIGO:
                        intercambiar = arreglo[j].getCodigo().compareToIgnoreCase(arreglo[j + 1].getCodigo()) > 0;
                        break;
                    case ORDEN_NOMBRE:
                        intercambiar = arreglo[j].getNombre().compareToIgnoreCase(arreglo[j + 1].getNombre()) > 0;
                        break;
                    case ORDEN_STOCK_ASC:
                        intercambiar = arreglo[j].getStock() > arreglo[j + 1].getStock();
                        break;
                    case ORDEN_PRECIO_DESC:
                        intercambiar = arreglo[j].getPrecio() < arreglo[j + 1].getPrecio();
                        break;
                    default:
                        intercambiar = false;
                        break;
                }
                if (intercambiar) {
                    Producto temp = arreglo[j];
                    arreglo[j] = arreglo[j + 1];
                    arreglo[j + 1] = temp;
                }
            }
        }
    }

    /**
     * Devuelve un arreglo 1D con todos los productos que tienen stock igual o menor al minimo.
     */
    public Producto[] obtenerProductosFaltantes() {
        int totalFaltantes = 0;
        for (int i = 0; i < cantidadProductos; i++) {
            if (productos[i].necesitaReposicion()) {
                totalFaltantes++;
            }
        }

        Producto[] faltantes = new Producto[totalFaltantes];
        int pos = 0;
        for (int i = 0; i < cantidadProductos; i++) {
            if (productos[i].necesitaReposicion()) {
                faltantes[pos] = productos[i];
                pos++;
            }
        }
        ordenarProductos(faltantes, ORDEN_STOCK_ASC);
        return faltantes;
    }

    // ==================== MOVIMIENTOS DE ENTRADA / SALIDA ====================

    public Movimiento registrarMovimiento(String codigoProducto, String tipo, int cantidad, String observacion) {
        if (cantidadMovimientos >= MAX_MOVIMIENTOS) {
            throw new IllegalStateException("Se alcanzo el limite maximo del historial de movimientos.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad del movimiento debe ser mayor a cero.");
        }
        Producto producto = buscarPorCodigo(codigoProducto);
        if (producto == null) {
            throw new IllegalArgumentException("Producto no encontrado: " + codigoProducto);
        }

        String tipoNormalizado = tipo.trim().toUpperCase();
        switch (tipoNormalizado) {
            case Movimiento.ENTRADA:
                producto.setStock(producto.getStock() + cantidad);
                break;
            case Movimiento.SALIDA:
                if (cantidad > producto.getStock()) {
                    throw new IllegalArgumentException(
                            "Stock insuficiente para " + producto.getNombre()
                                    + ". Stock actual: " + producto.getStock());
                }
                producto.setStock(producto.getStock() - cantidad);
                break;
            default:
                throw new IllegalArgumentException("Tipo de movimiento invalido: " + tipo);
        }

        String fechaActual = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date());
        String obsLimpia = (observacion == null || observacion.trim().isEmpty())
                ? (Movimiento.ENTRADA.equals(tipoNormalizado) ? "Reposicion de mercaderia" : "Venta en mostrador")
                : observacion.trim().replace(";", ",");

        Movimiento mov = new Movimiento(
                siguienteIdMovimiento,
                fechaActual,
                tipoNormalizado,
                producto.getCodigo(),
                producto.getNombre(),
                cantidad,
                obsLimpia
        );
        siguienteIdMovimiento++;
        movimientos[cantidadMovimientos] = mov;
        cantidadMovimientos++;
        return mov;
    }

    public Movimiento[] obtenerMovimientos() {
        Movimiento[] copia = new Movimiento[cantidadMovimientos];
        for (int i = 0; i < cantidadMovimientos; i++) {
            copia[i] = movimientos[i];
        }
        return copia;
    }

    public Movimiento[] obtenerMovimientosFiltrados(String tipoFiltro) {
        if (tipoFiltro == null || "TODOS".equalsIgnoreCase(tipoFiltro)) {
            return obtenerMovimientos();
        }
        int total = 0;
        for (int i = 0; i < cantidadMovimientos; i++) {
            if (movimientos[i].getTipo().equalsIgnoreCase(tipoFiltro)) {
                total++;
            }
        }
        Movimiento[] filtrados = new Movimiento[total];
        int pos = 0;
        for (int i = 0; i < cantidadMovimientos; i++) {
            if (movimientos[i].getTipo().equalsIgnoreCase(tipoFiltro)) {
                filtrados[pos] = movimientos[i];
                pos++;
            }
        }
        return filtrados;
    }

    // ==================== GESTION DE PROVEEDORES (ARREGLO 1D) ====================

    public void agregarProveedor(Proveedor proveedor) {
        if (cantidadProveedores >= MAX_PROVEEDORES) {
            throw new IllegalStateException("Capacidad maxima de proveedores alcanzada.");
        }
        if (buscarProveedorPorRuc(proveedor.getRuc()) != null) {
            throw new IllegalArgumentException("Ya existe un proveedor con el RUC: " + proveedor.getRuc());
        }
        proveedores[cantidadProveedores] = proveedor;
        cantidadProveedores++;
    }

    public Proveedor buscarProveedorPorRuc(String ruc) {
        if (ruc == null) {
            return null;
        }
        for (int i = 0; i < cantidadProveedores; i++) {
            if (proveedores[i].getRuc().equals(ruc.trim())) {
                return proveedores[i];
            }
        }
        return null;
    }

    public Proveedor buscarProveedorPorNombre(String nombre) {
        if (nombre == null) {
            return null;
        }
        for (int i = 0; i < cantidadProveedores; i++) {
            if (proveedores[i].getNombre().equalsIgnoreCase(nombre.trim())) {
                return proveedores[i];
            }
        }
        return null;
    }

    public Proveedor[] obtenerProveedores() {
        Proveedor[] copia = new Proveedor[cantidadProveedores];
        for (int i = 0; i < cantidadProveedores; i++) {
            copia[i] = proveedores[i];
        }
        return copia;
    }

    public String[] obtenerNombresProveedores() {
        String[] nombres = new String[cantidadProveedores];
        for (int i = 0; i < cantidadProveedores; i++) {
            nombres[i] = proveedores[i].getNombre();
        }
        return nombres;
    }

    // ==================== ESTANTERIA (MATRIZ 2D) ====================

    public MapaEstanteria getMapaEstanteria() {
        return mapaEstanteria;
    }

    public void asignarProductoAEstanteria(String codigoProducto, int fila, int columna) {
        Producto producto = buscarPorCodigo(codigoProducto);
        if (producto == null) {
            throw new IllegalArgumentException("Producto no encontrado: " + codigoProducto);
        }
        if (!mapaEstanteria.esPosicionValida(fila, columna)) {
            throw new IllegalArgumentException("Ubicacion fuera de rango en la estanteria.");
        }

        // Si la celda destino tenia otro producto, desvinculamos ese producto
        String codigoAnterior = mapaEstanteria.obtenerCodigo(fila, columna);
        if (codigoAnterior != null && !codigoAnterior.equalsIgnoreCase(codigoProducto)) {
            Producto otro = buscarPorCodigo(codigoAnterior);
            if (otro != null) {
                otro.setFila(-1);
                otro.setColumna(-1);
            }
        }

        mapaEstanteria.asignarProducto(fila, columna, producto.getCodigo());
        producto.setFila(fila);
        producto.setColumna(columna);
    }

    public void liberarEspacioEstanteria(int fila, int columna) {
        String codigo = mapaEstanteria.liberarPosicion(fila, columna);
        if (codigo != null) {
            Producto p = buscarPorCodigo(codigo);
            if (p != null) {
                p.setFila(-1);
                p.setColumna(-1);
            }
        }
    }

    // ==================== CARGA MASIVA DESDE ARCHIVOS ====================

    public void cargarProductos(Producto[] lista, int total) {
        this.cantidadProductos = 0;
        for (int i = 0; i < total && i < MAX_PRODUCTOS; i++) {
            if (lista[i] != null) {
                this.productos[this.cantidadProductos] = lista[i];
                this.cantidadProductos++;
            }
        }
        mapaEstanteria.sincronizarDesdeProductos(this.productos, this.cantidadProductos);
    }

    public void cargarMovimientos(Movimiento[] lista, int total) {
        this.cantidadMovimientos = 0;
        int maxId = 0;
        for (int i = 0; i < total && i < MAX_MOVIMIENTOS; i++) {
            if (lista[i] != null) {
                this.movimientos[this.cantidadMovimientos] = lista[i];
                if (lista[i].getId() > maxId) {
                    maxId = lista[i].getId();
                }
                this.cantidadMovimientos++;
            }
        }
        this.siguienteIdMovimiento = maxId + 1;
    }

    // ==================== ESTADISTICAS (CONTADORES Y ACUMULADORES) ====================

    public int getCantidadProductos() {
        return cantidadProductos;
    }

    public int getCantidadMovimientos() {
        return cantidadMovimientos;
    }

    public int getCantidadProveedores() {
        return cantidadProveedores;
    }

    public int calcularTotalUnidadesEnStock() {
        int total = 0;
        for (int i = 0; i < cantidadProductos; i++) {
            total += productos[i].getStock();
        }
        return total;
    }

    public double calcularValorTotalInventario() {
        double suma = 0.0;
        for (int i = 0; i < cantidadProductos; i++) {
            suma += productos[i].calcularValorTotal();
        }
        return suma;
    }

    public int contarProductosOptimos() {
        int contador = 0;
        for (int i = 0; i < cantidadProductos; i++) {
            if (!productos[i].necesitaReposicion()) {
                contador++;
            }
        }
        return contador;
    }

    public int contarProductosStockBajo() {
        int contador = 0;
        for (int i = 0; i < cantidadProductos; i++) {
            if (productos[i].necesitaReposicion() && !productos[i].estaAgotado()) {
                contador++;
            }
        }
        return contador;
    }

    public int contarProductosAgotados() {
        int contador = 0;
        for (int i = 0; i < cantidadProductos; i++) {
            if (productos[i].estaAgotado()) {
                contador++;
            }
        }
        return contador;
    }

    public int contarUnidadesPorTipoMovimiento(String tipo) {
        int suma = 0;
        for (int i = 0; i < cantidadMovimientos; i++) {
            if (movimientos[i].getTipo().equalsIgnoreCase(tipo)) {
                suma += movimientos[i].getCantidad();
            }
        }
        return suma;
    }

    /**
     * Acumula el stock total por cada categoria definida en CATEGORIAS.
     */
    public int[] calcularStockPorCategoria() {
        int[] totales = new int[CATEGORIAS.length];
        for (int i = 0; i < cantidadProductos; i++) {
            String cat = productos[i].getCategoria();
            for (int j = 0; j < CATEGORIAS.length; j++) {
                if (CATEGORIAS[j].equalsIgnoreCase(cat)) {
                    totales[j] += productos[i].getStock();
                    break;
                }
            }
        }
        return totales;
    }
}
