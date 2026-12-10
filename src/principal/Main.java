package principal;

import controlador.GestorAcceso;
import controlador.GestorProductos;
import controlador.GestorStock;
import util.ArchivoClave;
import util.ArchivoProductos;
import vista.VentanaLogin;
import vista.VentanaPrincipal;

import javax.swing.UIManager;

// Clase principal desde donde arranca el programa
public class Main {

    public static void main(String[] args) {
        // Activamos el estilo clasico de Windows para que los botones se vean simples y limpios
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("Se usara el estilo por defecto de Java.");
        }

        // Creamos los controladores separados por responsabilidad
        GestorProductos gestorProductos = new GestorProductos();
        GestorStock gestorStock = new GestorStock(gestorProductos);
        GestorAcceso gestorAcceso = new GestorAcceso();

        // Cargamos los datos guardados en la carpeta data
        ArchivoProductos.cargar(gestorProductos);
        ArchivoClave.cargar(gestorAcceso);

        // Pedimos la clave antes de entrar al menu
        VentanaLogin login = new VentanaLogin(gestorAcceso);
        login.setVisible(true);

        // Si el ingreso fue correcto, abrimos la ventana principal
        if (login.isAccesoCorrecto()) {
            VentanaPrincipal ventana = new VentanaPrincipal(gestorProductos, gestorStock, gestorAcceso);
            ventana.setVisible(true);
        } else {
            System.exit(0);
        }
    }
}
