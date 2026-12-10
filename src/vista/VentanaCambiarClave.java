package vista;

import controlador.GestorAcceso;
import util.ArchivoClave;
import util.Validador;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// Ventana simple para cambiar la clave de ingreso al sistema
public class VentanaCambiarClave extends JDialog {

    private GestorAcceso gestorAcceso;
    private JPasswordField campoClaveActual;
    private JPasswordField campoClaveNueva;
    private JPasswordField campoConfirmarClave;

    public VentanaCambiarClave(JFrame ventanaPadre, GestorAcceso gestorAcceso) {
        super(ventanaPadre, "Cambiar clave", true);
        this.gestorAcceso = gestorAcceso;

        setSize(400, 320);
        setResizable(false);
        setLocationRelativeTo(ventanaPadre);

        JPanel panelFondo = new JPanel();
        panelFondo.setLayout(null);
        panelFondo.setBackground(Color.WHITE);
        setContentPane(panelFondo);

        // Franja naranja superior
        JPanel barraNaranja = new JPanel();
        barraNaranja.setBackground(new Color(242, 101, 50));
        barraNaranja.setBounds(0, 0, 400, 12);
        panelFondo.add(barraNaranja);

        JLabel etiquetaTitulo = new JLabel("Cambiar clave");
        etiquetaTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        etiquetaTitulo.setBounds(26, 26, 250, 25);
        panelFondo.add(etiquetaTitulo);

        JLabel etiquetaSub = new JLabel("Ingresa tu clave actual y escribe la nueva clave.");
        etiquetaSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        etiquetaSub.setBounds(26, 54, 340, 18);
        panelFondo.add(etiquetaSub);

        JLabel etiquetaActual = new JLabel("Clave actual:");
        etiquetaActual.setBounds(30, 96, 120, 24);
        panelFondo.add(etiquetaActual);

        campoClaveActual = new JPasswordField();
        campoClaveActual.setBounds(155, 96, 195, 25);
        panelFondo.add(campoClaveActual);

        JLabel etiquetaNueva = new JLabel("Nueva clave:");
        etiquetaNueva.setBounds(30, 136, 120, 24);
        panelFondo.add(etiquetaNueva);

        campoClaveNueva = new JPasswordField();
        campoClaveNueva.setBounds(155, 136, 195, 25);
        panelFondo.add(campoClaveNueva);

        JLabel etiquetaConfirmar = new JLabel("Confirmar clave:");
        etiquetaConfirmar.setBounds(30, 176, 120, 24);
        panelFondo.add(etiquetaConfirmar);

        campoConfirmarClave = new JPasswordField();
        campoConfirmarClave.setBounds(155, 176, 195, 25);
        panelFondo.add(campoConfirmarClave);

        JButton botonGuardar = new JButton("Guardar");
        botonGuardar.setBounds(105, 232, 95, 28);
        panelFondo.add(botonGuardar);

        JButton botonCancelar = new JButton("Cancelar");
        botonCancelar.setBounds(215, 232, 95, 28);
        panelFondo.add(botonCancelar);

        botonGuardar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                procesarCambioClave();
            }
        });

        botonCancelar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    // Valida los 3 campos y actualiza la clave en memoria y en data/clave.txt
    private void procesarCambioClave() {
        String claveActual = new String(campoClaveActual.getPassword());
        String claveNueva = new String(campoClaveNueva.getPassword());
        String claveConfirmada = new String(campoConfirmarClave.getPassword());

        if (Validador.estaVacio(claveActual) || Validador.estaVacio(claveNueva) || Validador.estaVacio(claveConfirmada)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Complete todos los campos de clave.",
                    "Campos vacios",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (!claveNueva.equals(claveConfirmada)) {
            JOptionPane.showMessageDialog(
                    this,
                    "La nueva clave y la confirmacion no coinciden.",
                    "Error",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        boolean cambiada = gestorAcceso.cambiarClave(claveActual, claveNueva);
        if (cambiada) {
            ArchivoClave.guardar(gestorAcceso);
            JOptionPane.showMessageDialog(
                    this,
                    "Clave actualizada correctamente.",
                    "Cambio exitoso",
                    JOptionPane.INFORMATION_MESSAGE
            );
            dispose();
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "La clave actual no es correcta.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
