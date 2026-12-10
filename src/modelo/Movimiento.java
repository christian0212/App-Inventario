package modelo;

/**
 * Representa un movimiento de entrada o salida de mercaderia en la bodega.
 * Aplica POO pura (Semanas 12 y 13): encapsulamiento, constantes y metodos de consulta.
 */
public class Movimiento {

    public static final String ENTRADA = "ENTRADA";
    public static final String SALIDA = "SALIDA";

    private int id;
    private String fecha;
    private String tipo;
    private String codigoProducto;
    private String nombreProducto;
    private int cantidad;
    private String observacion;

    public Movimiento(int id, String fecha, String tipo, String codigoProducto,
                      String nombreProducto, int cantidad, String observacion) {
        this.id = id;
        this.fecha = fecha;
        this.tipo = tipo;
        this.codigoProducto = codigoProducto;
        this.nombreProducto = nombreProducto;
        this.cantidad = cantidad;
        this.observacion = observacion;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getCodigoProducto() {
        return codigoProducto;
    }

    public void setCodigoProducto(String codigoProducto) {
        this.codigoProducto = codigoProducto;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public boolean esEntrada() {
        return ENTRADA.equalsIgnoreCase(tipo);
    }

    public boolean esSalida() {
        return SALIDA.equalsIgnoreCase(tipo);
    }

    /**
     * Serializa el movimiento a una linea separada por punto y coma ";" para archivo TXT.
     */
    public String aLineaArchivo() {
        return id + ";" + fecha + ";" + tipo + ";" + codigoProducto + ";"
                + nombreProducto + ";" + cantidad + ";" + observacion;
    }

    @Override
    public String toString() {
        return "#" + id + " [" + tipo + "] " + codigoProducto + " x" + cantidad + " (" + fecha + ")";
    }
}
