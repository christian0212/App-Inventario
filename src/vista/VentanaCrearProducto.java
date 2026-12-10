package vista;

import controlador.GestorProductos;
import util.ArchivoProductos;
import util.Validador;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// Ventana emergente para registrar un nuevo producto en el arreglo
public class VentanaCrearProducto extends JDialog {

    private GestorProductos gestorProductos;
    private JTextField campoNombre;
    private JTextField campoDescripcion;
    private JTextField campoProveedor;
    private JComboBox<String> comboTipo;

    public VentanaCrearProducto(JFrame ventanaPadre, GestorProductos gestorProductos) {
        super(ventanaPadre, "Registro de productos", true);
        this.gestorProductos = gestorProductos;

        setSize(415, 375);
        setResizable(false);
        setLocationRelativeTo(ventanaPadre);

        JPanel panelFondo = new JPanel();
        panelFondo.setLayout(null);
        panelFondo.setBackground(Color.WHITE);
        setContentPane(panelFondo);

        // Franja naranja superior
        JPanel barraNaranja = new JPanel();
        barraNaranja.setBackground(new Color(242, 101, 50));
        barraNaranja.setBounds(0, 0, 415, 12);
        panelFondo.add(barraNaranja);

        // Titulo y subtitulo de la ventana
        JLabel etiquetaTitulo = new JLabel("Registro de productos");
        etiquetaTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        etiquetaTitulo.setBounds(26, 26, 300, 25);
        panelFondo.add(etiquetaTitulo);

        JLabel etiquetaSub1 = new JLabel("Aqui puedes ingresar las caracteristicas de cada producto.");
        etiquetaSub1.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        etiquetaSub1.setBounds(26, 54, 360, 18);
        panelFondo.add(etiquetaSub1);

        JLabel etiquetaSub2 = new JLabel("Para anadir unidades, ingresa a inventario.");
        etiquetaSub2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        etiquetaSub2.setBounds(26, 72, 360, 18);
        panelFondo.add(etiquetaSub2);

        // Campos del formulario
        JLabel etiquetaNombre = new JLabel("Nombre:");
        etiquetaNombre.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        etiquetaNombre.setBounds(40, 114, 95, 24);
        panelFondo.add(etiquetaNombre);

        campoNombre = new JTextField();
        campoNombre.setBounds(142, 114, 215, 25);
        panelFondo.add(campoNombre);

        JLabel etiquetaDescripcion = new JLabel("Descripcion:");
        etiquetaDescripcion.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        etiquetaDescripcion.setBounds(40, 152, 95, 24);
        panelFondo.add(etiquetaDescripcion);

        campoDescripcion = new JTextField();
        campoDescripcion.setBounds(142, 152, 215, 25);
        panelFondo.add(campoDescripcion);

        JLabel etiquetaProveedor = new JLabel("Proveedor:");
        etiquetaProveedor.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        etiquetaProveedor.setBounds(40, 190, 95, 24);
        panelFondo.add(etiquetaProveedor);

        campoProveedor = new JTextField();
        campoProveedor.setBounds(142, 190, 215, 25);
        panelFondo.add(campoProveedor);

        JLabel etiquetaTipo = new JLabel("Tipo:");
        etiquetaTipo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        etiquetaTipo.setBounds(40, 228, 95, 24);
        panelFondo.add(etiquetaTipo);

        comboTipo = new JComboBox<>(GestorProductos.TIPOS_PRODUCTO);
        comboTipo.setBounds(142, 228, 215, 25);
        panelFondo.add(comboTipo);

        // Botones Guardar y Cancelar centrados abajo
        JButton botonGuardar = new JButton("Guardar");
        botonGuardar.setBounds(118, 282, 90, 28);
        panelFondo.add(botonGuardar);

        JButton botonCancelar = new JButton("Cancelar");
        botonCancelar.setBounds(222, 282, 90, 28);
        panelFondo.add(botonCancelar);

        botonGuardar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                guardarNuevoProducto();
            }
        });

        botonCancelar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    // Valida los campos, agrega al arreglo y guarda en el archivo txt
    private void guardarNuevoProducto() {
        String nombre = Validador.limpiarTexto(campoNombre.getText());
        String descripcion = Validador.limpiarTexto(campoDescripcion.getText());
        String proveedor = Validador.limpiarTexto(campoProveedor.getText());
        String tipo = comboTipo.getSelectedItem().toString();

        if (Validador.estaVacio(nombre) || Validador.estaVacio(descripcion) || Validador.estaVacio(proveedor)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Por favor, complete todos los campos obligatorios.",
                    "Campos vacios",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        boolean seAgrego = gestorProductos.agregarProducto(nombre, descripcion, proveedor, tipo);
        if (seAgrego) {
            ArchivoProductos.guardar(gestorProductos);
            JOptionPane.showMessageDialog(
                    this,
                    "Producto registrado correctamente.",
                    "Registro exitoso",
                    JOptionPane.INFORMATION_MESSAGE
            );
            dispose();
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "El arreglo de productos esta lleno (maximo " + GestorProductos.CAPACIDAD_MAXIMA + ").",
                    "Limite alcanzado",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
