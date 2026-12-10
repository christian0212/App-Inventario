package principal;

import controlador.GestorInventario;
import util.GestorArchivos;
import vista.VentanaPrincipal;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Punto de entrada principal del Sistema de Inventario de Bodega.
 * Configura el estilo visual moderno (FlatLaf Dark si esta disponible en lib/)
 * carga la persistencia en data/ y abre la interfaz grafica Swing.
 */
public class Main {

    public static void main(String[] args) {
        configurarAparienciaVisual();

        final GestorInventario gestor = new GestorInventario();
        GestorArchivos.cargarTodo(gestor);

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                VentanaPrincipal ventana = new VentanaPrincipal(gestor);
                ventana.setVisible(true);
            }
        });
    }

    /**
     * Activa FlatLaf Dark de forma segura; si no esta en el classpath usa Nimbus.
     */
    private static void configurarAparienciaVisual() {
        try {
            Class<?> flatDark = Class.forName("com.formdev.flatlaf.FlatDarkLaf");
            flatDark.getMethod("setup").invoke(null);
            UIManager.put("Button.arc", 10);
            UIManager.put("Component.arc", 10);
            UIManager.put("TextComponent.arc", 8);
            UIManager.put("ProgressBar.arc", 10);
        } catch (Exception e) {
            try {
                UIManager.LookAndFeelInfo[] instalados = UIManager.getInstalledLookAndFeels();
                for (int i = 0; i < instalados.length; i++) {
                    if ("Nimbus".equals(instalados[i].getName())) {
                        UIManager.setLookAndFeel(instalados[i].getClassName());
                        break;
                    }
                }
            } catch (Exception ignored) {
            }
        }
    }
}
