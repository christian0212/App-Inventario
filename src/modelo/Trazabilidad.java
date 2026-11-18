package modelo;

public class Trazabilidad {
    private int indentificador;
    private int cantidad;
    private String codigoProducto;
    private String fecha;


    public static final String ENTRADA = "ENTRADA";
    public static final String SALIDA = "SALIDA";


    public Trazabilidad(int indentificador, int cantidad, String codigoProducto, String fecha) {
        this.indentificador = indentificador;
        this.cantidad = cantidad;
        this.codigoProducto = codigoProducto;
        this.fecha = fecha;
    }

    public int getIndentificador() {
        return indentificador;
    }

    public int getCantidad() {
        return cantidad;
    }

    public String getCodigoProducto() {
        return codigoProducto;
    }

    public String getFecha() {
        return fecha;
    }
}
