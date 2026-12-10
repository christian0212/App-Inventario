package principal;

import controlador.GestorInventario;
import util.GestorArchivos;
import vista.VentanaLogin;
import vista.VentanaPrincipal;

import javax.swing.UIManager;

// Clase principal desde donde arranca el programa
public class Main {

    public static void main(String[] args) {
        // Usamos el estilo clasico del sistema operativo (Windows) para que los botones se vean limpios
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("Se usara el estilo por defecto de Java.");
        }

        // Creamos el gestor y cargamos los productos y la clave desde la carpeta data
        GestorInventario gestor = new GestorInventario();
        GestorArchivos.cargarProductos(gestor);
        GestorArchivos.cargarClave(gestor);

        // Primero pedimos la clave en la ventana de acceso
        VentanaLogin login = new VentanaLogin(gestor);
        login.setVisible(true);

        // Si la clave fue correcta, abrimos el menu principal
        if (login.isAccesoCorrecto()) {
            VentanaPrincipal ventana = new VentanaPrincipal(gestor);
            ventana.setVisible(true);
        } else {
            System.exit(0);
        }
    }
}
