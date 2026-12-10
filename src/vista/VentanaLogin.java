package vista;

import controlador.GestorAcceso;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// Ventana inicial para pedir la clave antes de abrir el menu principal
public class VentanaLogin extends JDialog {

    private GestorAcceso gestorAcceso;
    private JPasswordField campoClave;
    private boolean accesoCorrecto;

    public VentanaLogin(GestorAcceso gestorAcceso) {
        this.gestorAcceso = gestorAcceso;
        this.accesoCorrecto = false;

        setTitle("Acceso al sistema");
        setModal(true);
        setSize(370, 240);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel panelFondo = new JPanel();
        panelFondo.setLayout(null);
        panelFondo.setBackground(Color.WHITE);
        setContentPane(panelFondo);

        // Franja naranja en la parte superior
        JPanel barraNaranja = new JPanel();
        barraNaranja.setBackground(new Color(242, 101, 50));
        barraNaranja.setBounds(0, 0, 370, 12);
        panelFondo.add(barraNaranja);

        JLabel etiquetaTitulo = new JLabel("Ingreso al Inventario");
        etiquetaTitulo.setFont(new Font("Segoe UI", Font.BOLD, 17));
        etiquetaTitulo.setBounds(25, 26, 300, 25);
        panelFondo.add(etiquetaTitulo);

        JLabel etiquetaSubtitulo = new JLabel("Ingrese la clave de acceso (clave inicial: 1234)");
        etiquetaSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        etiquetaSubtitulo.setBounds(25, 52, 310, 20);
        panelFondo.add(etiquetaSubtitulo);

        JLabel etiquetaClave = new JLabel("Clave:");
        etiquetaClave.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        etiquetaClave.setBounds(25, 92, 60, 25);
        panelFondo.add(etiquetaClave);

        campoClave = new JPasswordField();
        campoClave.setBounds(90, 92, 230, 26);
        panelFondo.add(campoClave);

        JButton botonIngresar = new JButton("Ingresar");
        botonIngresar.setBounds(90, 142, 105, 30);
        panelFondo.add(botonIngresar);

        JButton botonSalir = new JButton("Salir");
        botonSalir.setBounds(215, 142, 105, 30);
        panelFondo.add(botonSalir);

        // Al presionar Enter en la caja de clave tambien intenta ingresar
        campoClave.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                validarIngreso();
            }
        });

        botonIngresar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                validarIngreso();
            }
        });

        botonSalir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                accesoCorrecto = false;
                dispose();
            }
        });
    }

    // Revisa si la clave ingresada coincide con la clave del gestor
    private void validarIngreso() {
        String claveEscrita = new String(campoClave.getPassword());

        if (gestorAcceso.verificarClave(claveEscrita)) {
            accesoCorrecto = true;
            dispose();
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Clave incorrecta. Intente nuevamente.",
                    "Error de acceso",
                    JOptionPane.ERROR_MESSAGE
            );
            campoClave.setText("");
            campoClave.requestFocus();
        }
    }

    public boolean isAccesoCorrecto() {
        return accesoCorrecto;
    }
}
