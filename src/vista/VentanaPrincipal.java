package vista;

import controlador.GestorAcceso;
import controlador.GestorProductos;
import controlador.GestorStock;
import util.ArchivoClave;
import util.ArchivoProductos;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

// Ventana principal del programa con el menu de opciones
public class VentanaPrincipal extends JFrame {

    private GestorProductos gestorProductos;
    private GestorStock gestorStock;
    private GestorAcceso gestorAcceso;

    public VentanaPrincipal(GestorProductos gestorProductos, GestorStock gestorStock, GestorAcceso gestorAcceso) {
        this.gestorProductos = gestorProductos;
        this.gestorStock = gestorStock;
        this.gestorAcceso = gestorAcceso;

        setTitle("Inventario de productos");
        setSize(560, 460);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        JPanel panelFondo = new JPanel();
        panelFondo.setLayout(null);
        panelFondo.setBackground(Color.WHITE);
        setContentPane(panelFondo);

        // Franja naranja superior igual al diseno base
        JPanel barraNaranja = new JPanel();
        barraNaranja.setBackground(new Color(242, 101, 50));
        barraNaranja.setBounds(0, 0, 560, 12);
        panelFondo.add(barraNaranja);

        // Titulo y texto de bienvenida
        JLabel etiquetaTitulo = new JLabel("Inventario de productos");
        etiquetaTitulo.setFont(new Font("Segoe UI", Font.BOLD, 19));
        etiquetaTitulo.setBounds(25, 28, 350, 26);
        panelFondo.add(etiquetaTitulo);

        JLabel etiquetaSubtitulo = new JLabel("Bienvenido, seleccione una opcion:");
        etiquetaSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        etiquetaSubtitulo.setBounds(25, 56, 350, 20);
        panelFondo.add(etiquetaSubtitulo);

        // Boton 1: Crear nuevos productos
        JButton botonCrear = crearBotonMenu("  Crear nuevos productos", IconosSimples.crearIconoMas(), 30, 100, 480);
        panelFondo.add(botonCrear);

        // Boton 2: Consultar y editar productos
        JButton botonConsultar = crearBotonMenu("  Consultar y editar productos", IconosSimples.crearIconoLupa(), 30, 148, 480);
        panelFondo.add(botonConsultar);

        // Boton 3: Gestionar Inventario (ver agregados, stock y borrar)
        JButton botonGestionar = crearBotonMenu("  Gestionar Inventario", IconosSimples.crearIconoHerramienta(), 30, 196, 480);
        panelFondo.add(botonGestionar);

        // Boton 4: Cambiar clave
        JButton botonCambiarClave = crearBotonMenu("  Cambiar clave", IconosSimples.crearIconoEscudo(), 30, 244, 480);
        panelFondo.add(botonCambiarClave);

        // Boton 5: Salir
        JButton botonSalir = crearBotonMenu("  Salir", IconosSimples.crearIconoSalir(), 30, 298, 130);
        panelFondo.add(botonSalir);

        // Pie de ventana
        JLabel etiquetaPie1 = new JLabel("Proyecto de Inventario de Bodega - Taller de Programacion UTP.");
        etiquetaPie1.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        etiquetaPie1.setBounds(30, 368, 480, 18);
        panelFondo.add(etiquetaPie1);

        JLabel etiquetaPie2 = new JLabel("Almacenamiento con arreglos y archivos de texto (data/inventario_productos.txt).");
        etiquetaPie2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        etiquetaPie2.setForeground(new Color(90, 90, 90));
        etiquetaPie2.setBounds(30, 388, 480, 18);
        panelFondo.add(etiquetaPie2);

        // Eventos de cada boton
        botonCrear.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                VentanaCrearProducto ventanaCrear = new VentanaCrearProducto(VentanaPrincipal.this, gestorProductos);
                ventanaCrear.setVisible(true);
            }
        });

        botonConsultar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                VentanaConsultarEditar ventanaEditar = new VentanaConsultarEditar(VentanaPrincipal.this, gestorProductos);
                ventanaEditar.setVisible(true);
            }
        });

        botonGestionar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                VentanaGestionarInventario ventanaGestion = new VentanaGestionarInventario(
                        VentanaPrincipal.this, gestorProductos, gestorStock);
                ventanaGestion.setVisible(true);
            }
        });

        botonCambiarClave.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                VentanaCambiarClave ventanaClave = new VentanaCambiarClave(VentanaPrincipal.this, gestorAcceso);
                ventanaClave.setVisible(true);
            }
        });

        botonSalir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                salirDelPrograma();
            }
        });

        // Si el usuario cierra desde la X de arriba, tambien guardamos antes de salir
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salirDelPrograma();
            }
        });
    }

    // Metodo auxiliar para crear los botones del menu con el mismo estilo
    private JButton crearBotonMenu(String texto, javax.swing.Icon icono, int x, int y, int ancho) {
        JButton boton = new JButton(texto, icono);
        boton.setBounds(x, y, ancho, 36);
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        boton.setFocusPainted(false);
        return boton;
    }

    // Confirma la salida y guarda el arreglo en el archivo txt
    private void salirDelPrograma() {
        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "Desea salir del sistema?",
                "Confirmar salida",
                JOptionPane.YES_NO_OPTION
        );

        if (respuesta == JOptionPane.YES_OPTION) {
            ArchivoProductos.guardar(gestorProductos);
            ArchivoClave.guardar(gestorAcceso);
            dispose();
            System.exit(0);
        }
    }
}
