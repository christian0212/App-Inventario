package modelo;

public class Proveedor {
    private String ruc;
    private int telefono;
    private String correo;
    private String nombre;

    public Proveedor(String ruc, String correo, int telefono, String nombre) {
        this.ruc = ruc;
        this.correo = correo;
        this.telefono = telefono;
        this.nombre = nombre;
    }

    public String getRuc() {
        return ruc;
    }

    public void setRuc(String ruc) {
        this.ruc = ruc;
    }

    public int getTelefono() {
        return telefono;
    }

    public void setTelefono(int telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
