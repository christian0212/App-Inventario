package modelo;

/**
 * Representa a un proveedor de mercaderia para la bodega.
 * Aplica POO pura (Semanas 12 y 13): encapsulamiento y sobrecarga de constructores.
 */
public class Proveedor {

    private String ruc;
    private String nombre;
    private String telefono;
    private String correo;
    private String rubro;

    public Proveedor(String ruc, String nombre, String telefono, String correo, String rubro) {
        this.ruc = ruc;
        this.nombre = nombre;
        this.telefono = telefono;
        this.correo = correo;
        this.rubro = rubro;
    }

    /**
     * Constructor sobrecargado con rubro general por defecto.
     */
    public Proveedor(String ruc, String nombre, String telefono, String correo) {
        this(ruc, nombre, telefono, correo, "Abarrotes en general");
    }

    public String getRuc() {
        return ruc;
    }

    public void setRuc(String ruc) {
        this.ruc = ruc;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getRubro() {
        return rubro;
    }

    public void setRubro(String rubro) {
        this.rubro = rubro;
    }

    @Override
    public String toString() {
        return nombre + " (RUC: " + ruc + ")";
    }
}
