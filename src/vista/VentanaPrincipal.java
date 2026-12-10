package vista;

import controlador.GestorInventario;
import util.GestorArchivos;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Ventana principal del Sistema de Inventario de Bodega.
 * Integra la navegacion lateral y sincroniza los 4 modulos graficos.
 */
public class VentanaPrincipal extends JFrame {

    private static final String CARD_DASHBOARD = "DASHBOARD";
    private static final String CARD_CATALOGO = "CATALOGO";
    private static final String CARD_MOVIMIENTOS = "MOVIMIENTOS";
    private static final String CARD_MAPA = "MAPA";

    private final GestorInventario gestor;

    private final CardLayout cardLayout;
    private final JPanel panelContenido;

    private final PanelDashboardAlertas panelDashboard;
    private final PanelCatalogoProductos panelCatalogo;
    private final PanelRegistroMovimientos panelMovimientos;
    private final PanelMapaAlmacen panelMapa;

    private final JButton[] botonesNav;
    private final JLabel lblEstado;
    private boolean modoOscuro = true;

    public VentanaPrincipal(GestorInventario gestor) {
        this.gestor = gestor;

        setTitle("Sistema de Inventario de Bodega - Taller de Programacion UTP");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1260, 780);
        setMinimumSize(new Dimension(1060, 680));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        Runnable refrescarTodo = new Runnable() {
            @Override
            public void run() {
                actualizarTodasLasVistas();
            }
        };

        // Modulos de la aplicacion
        panelDashboard = new PanelDashboardAlertas(gestor);
        panelCatalogo = new PanelCatalogoProductos(gestor, refrescarTodo);
        panelMovimientos = new PanelRegistroMovimientos(gestor, refrescarTodo);
        panelMapa = new PanelMapaAlmacen(gestor, refrescarTodo);

        cardLayout = new CardLayout();
        panelContenido = new JPanel(cardLayout);
        panelContenido.add(panelDashboard, CARD_DASHBOARD);
        panelContenido.add(panelCatalogo, CARD_CATALOGO);
        panelContenido.add(panelMovimientos, CARD_MOVIMIENTOS);
        panelContenido.add(panelMapa, CARD_MAPA);

        // Barra lateral de navegacion
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(235, 760));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(71, 85, 105, 110)));

        JPanel marca = new JPanel();
        marca.setLayout(new BoxLayout(marca, BoxLayout.Y_AXIS));
        marca.setBorder(BorderFactory.createEmptyBorder(20, 18, 18, 18));
        JLabel lblApp = new JLabel("BodegaControl");
        lblApp.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblApp.setForeground(new Color(59, 130, 246));
        JLabel lblSubApp = new JLabel("Inventario Java · UTP");
        lblSubApp.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubApp.setForeground(new Color(148, 163, 184));
        marca.add(lblApp);
        marca.add(Box.createVerticalStrut(4));
        marca.add(lblSubApp);

        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBorder(BorderFactory.createEmptyBorder(6, 12, 12, 12));

        JButton btnDash = crearBotonNav("Dashboard y Alertas", CARD_DASHBOARD, 0);
        JButton btnCat = crearBotonNav("Catalogo de Productos", CARD_CATALOGO, 1);
        JButton btnMov = crearBotonNav("Entradas y Salidas", CARD_MOVIMIENTOS, 2);
        JButton btnMapa = crearBotonNav("Mapa de Almacen (2D)", CARD_MAPA, 3);
        botonesNav = new JButton[]{btnDash, btnCat, btnMov, btnMapa};

        menu.add(btnDash);
        menu.add(Box.createVerticalStrut(8));
        menu.add(btnCat);
        menu.add(Box.createVerticalStrut(8));
        menu.add(btnMov);
        menu.add(Box.createVerticalStrut(8));
        menu.add(btnMapa);

        JPanel pieSidebar = new JPanel();
        pieSidebar.setLayout(new BoxLayout(pieSidebar, BoxLayout.Y_AXIS));
        pieSidebar.setBorder(BorderFactory.createEmptyBorder(12, 12, 16, 12));

        JButton btnGuardar = crearBotonAccionSecundaria("Guardar en Archivos .txt");
        btnGuardar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                guardarManual();
            }
        });

        JButton btnTema = crearBotonAccionSecundaria("Cambiar Tema (Oscuro/Claro)");
        btnTema.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                alternarTema();
            }
        });

        pieSidebar.add(btnGuardar);
        pieSidebar.add(Box.createVerticalStrut(8));
        pieSidebar.add(btnTema);

        sidebar.add(marca, BorderLayout.NORTH);
        sidebar.add(menu, BorderLayout.CENTER);
        sidebar.add(pieSidebar, BorderLayout.SOUTH);

        // Barra de estado inferior
        JPanel barraEstado = new JPanel(new BorderLayout());
        barraEstado.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(71, 85, 105, 110)),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)
        ));
        lblEstado = new JLabel("Listo · Persistencia activa en " + GestorArchivos.CARPETA_DATA + "/");
        lblEstado.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblEstado.setForeground(new Color(148, 163, 184));
        JLabel lblSilabo = new JLabel("UTP · Taller de Programacion (Arreglos 1D/2D · POO · File)  ");
        lblSilabo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSilabo.setForeground(new Color(148, 163, 184));
        barraEstado.add(lblEstado, BorderLayout.CENTER);
        barraEstado.add(lblSilabo, BorderLayout.EAST);

        add(sidebar, BorderLayout.WEST);
        add(panelContenido, BorderLayout.CENTER);
        add(barraEstado, BorderLayout.SOUTH);

        marcarBotonActivo(0);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                try {
                    GestorArchivos.guardarTodo(gestor);
                } catch (Exception ignored) {
                }
                dispose();
                System.exit(0);
            }
        });
    }

    private JButton crearBotonNav(String texto, final String card, final int indice) {
        JButton btn = new JButton(texto);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(210, 42));
        btn.setPreferredSize(new Dimension(210, 42));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mostrarPanel(card, indice);
            }
        });
        return btn;
    }

    private JButton crearBotonAccionSecundaria(String texto) {
        JButton btn = new JButton(texto);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(210, 34));
        btn.setPreferredSize(new Dimension(210, 34));
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btn.setFocusPainted(false);
        return btn;
    }

    public void mostrarPanel(String card, int indice) {
        cardLayout.show(panelContenido, card);
        marcarBotonActivo(indice);
        actualizarTodasLasVistas();
    }

    private void marcarBotonActivo(int indiceActivo) {
        for (int i = 0; i < botonesNav.length; i++) {
            if (i == indiceActivo) {
                botonesNav[i].setBackground(new Color(37, 99, 235));
                botonesNav[i].setForeground(Color.WHITE);
            } else {
                botonesNav[i].setBackground(null);
                botonesNav[i].setForeground(null);
            }
        }
    }

    public void actualizarTodasLasVistas() {
        panelDashboard.actualizarDatos();
        panelCatalogo.actualizarDatos();
        panelMovimientos.actualizarDatos();
        panelMapa.actualizarDatos();
        String hora = new SimpleDateFormat("HH:mm:ss").format(new Date());
        lblEstado.setText("Actualizado " + hora + " · Productos: " + gestor.getCantidadProductos()
                + " · Movimientos: " + gestor.getCantidadMovimientos() + "  ");
        revalidate();
    }

    private void guardarManual() {
        try {
            GestorArchivos.guardarTodo(gestor);
            String hora = new SimpleDateFormat("HH:mm:ss").format(new Date());
            lblEstado.setText("Guardado exitoso a las " + hora + " en data/*.txt");
            JOptionPane.showMessageDialog(
                    this,
                    "Inventario y movimientos guardados correctamente en la carpeta data/.",
                    "Guardado",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al guardar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void alternarTema() {
        modoOscuro = !modoOscuro;
        String claseLaf = modoOscuro
                ? "com.formdev.flatlaf.FlatDarkLaf"
                : "com.formdev.flatlaf.FlatLightLaf";
        try {
            Class<?> laf = Class.forName(claseLaf);
            laf.getMethod("setup").invoke(null);
            SwingUtilities.updateComponentTreeUI(this);
            actualizarTodasLasVistas();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "FlatLaf no esta cargado en el classpath. Ejecuta incluyendo lib/flatlaf-3.5.4.jar.",
                    "Tema visual",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    public PanelDashboardAlertas getPanelDashboard() {
        return panelDashboard;
    }

    public PanelCatalogoProductos getPanelCatalogo() {
        return panelCatalogo;
    }

    public PanelRegistroMovimientos getPanelMovimientos() {
        return panelMovimientos;
    }

    public PanelMapaAlmacen getPanelMapa() {
        return panelMapa;
    }
}
