package controlador;

import modelo.Usuario;

// Controlador que maneja la validacion y el cambio de clave del sistema
public class GestorAcceso {

    private Usuario usuario;

    // Por defecto el sistema arranca con la clave 1234
    public GestorAcceso() {
        this.usuario = new Usuario("Administrador", "1234");
    }

    public String getClaveActual() {
        return usuario.getClave();
    }

    // Asigna una clave cargada desde el archivo data/clave.txt
    public void cargarClave(String claveGuardada) {
        if (claveGuardada != null && !claveGuardada.trim().isEmpty()) {
            usuario.setClave(claveGuardada.trim());
        }
    }

    // Verifica si la clave escrita coincide con la del usuario
    public boolean verificarClave(String claveIngresada) {
        return usuario.getClave().equals(claveIngresada);
    }

    // Cambia la clave solo si la clave actual es correcta
    public boolean cambiarClave(String claveActual, String claveNueva) {
        if (!verificarClave(claveActual)) {
            return false;
        }
        usuario.setClave(claveNueva.trim());
        return true;
    }
}
