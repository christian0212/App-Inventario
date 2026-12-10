package modelo;

// Clase sencilla que guarda los datos de acceso del usuario del sistema
public class Usuario {

    private String nombre;
    private String clave;

    // Constructor con el nombre y la clave inicial
    public Usuario(String nombre, String clave) {
        this.nombre = nombre;
        this.clave = clave;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }
}
