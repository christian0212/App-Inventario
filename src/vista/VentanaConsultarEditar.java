package vista;

import controlador.GestorProductos;
import modelo.Producto;
import util.ArchivoProductos;
import util.Validador;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// Ventana para buscar productos en el arreglo y editar sus datos
public class VentanaConsultarEditar extends JDialog {

    private GestorProductos gestorProductos;
    private JTextField campoBuscar;
    private DefaultTableModel modeloTabla;
    private JTable tablaProductos;

    private JTextField campoNombre;
    private JTextField campoDescripcion;
    private JTextField campoProveedor;
    private JComboBox<String> comboTipo;

    private int codigoSeleccionado;

    public VentanaConsultarEditar(JFrame ventanaPadre, GestorProductos gestorProductos) {
        super(ventanaPadre, "Consultar y editar productos", true);
        this.gestorProductos = gestorProductos;
        this.codigoSeleccionado = -1;

        setSize(620, 480);
        setResizable(false);
        setLocationRelativeTo(ventanaPadre);

        JPanel panelFondo = new JPanel();
        panelFondo.setLayout(null);
        panelFondo.setBackground(Color.WHITE);
        setContentPane(panelFondo);

        // Franja naranja superior
        JPanel barraNaranja = new JPanel();
        barraNaranja.setBackground(new Color(242, 101, 50));
        barraNaranja.setBounds(0, 0, 620, 12);
        panelFondo.add(barraNaranja);

        JLabel etiquetaTitulo = new JLabel("Consultar y editar productos");
        etiquetaTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        etiquetaTitulo.setBounds(24, 24, 340, 25);
        panelFondo.add(etiquetaTitulo);

        JLabel etiquetaSub = new JLabel("Busca un producto, seleccionalo en la tabla y modifica sus datos.");
        etiquetaSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        etiquetaSub.setBounds(24, 50, 460, 18);
        panelFondo.add(etiquetaSub);

        // Zona de busqueda por nombre
        JLabel etiquetaBuscar = new JLabel("Buscar por nombre:");
        etiquetaBuscar.setBounds(24, 82, 125, 24);
        panelFondo.add(etiquetaBuscar);

        campoBuscar = new JTextField();
        campoBuscar.setBounds(150, 82, 310, 25);
        panelFondo.add(campoBuscar);

        JButton botonBuscar = new JButton("Buscar");
        botonBuscar.setBounds(472, 82, 110, 25);
        panelFondo.add(botonBuscar);

        // Tabla con los productos encontrados
        String[] columnas = {"Codigo", "Nombre", "Descripcion", "Proveedor", "Tipo", "Stock"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaProductos = new JTable(modeloTabla);
        tablaProductos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaProductos.setRowHeight(22);

        JScrollPane scrollTabla = new JScrollPane(tablaProductos);
        scrollTabla.setBounds(24, 118, 558, 130);
        panelFondo.add(scrollTabla);

        // Formulario inferior para editar el producto elegido
        JLabel etiquetaNombre = new JLabel("Nombre:");
        etiquetaNombre.setBounds(24, 265, 90, 24);
        panelFondo.add(etiquetaNombre);

        campoNombre = new JTextField();
        campoNombre.setBounds(115, 265, 175, 25);
        panelFondo.add(campoNombre);

        JLabel etiquetaProveedor = new JLabel("Proveedor:");
        etiquetaProveedor.setBounds(310, 265, 80, 24);
        panelFondo.add(etiquetaProveedor);

        campoProveedor = new JTextField();
        campoProveedor.setBounds(392, 265, 190, 25);
        panelFondo.add(campoProveedor);

        JLabel etiquetaDescripcion = new JLabel("Descripcion:");
        etiquetaDescripcion.setBounds(24, 305, 90, 24);
        panelFondo.add(etiquetaDescripcion);

        campoDescripcion = new JTextField();
        campoDescripcion.setBounds(115, 305, 175, 25);
        panelFondo.add(campoDescripcion);

        JLabel etiquetaTipo = new JLabel("Tipo:");
        etiquetaTipo.setBounds(310, 305, 80, 24);
        panelFondo.add(etiquetaTipo);

        comboTipo = new JComboBox<>(GestorProductos.TIPOS_PRODUCTO);
        comboTipo.setBounds(392, 305, 190, 25);
        panelFondo.add(comboTipo);

        // Botones de accion
        JButton botonGuardarCambios = new JButton("Guardar cambios");
        botonGuardarCambios.setBounds(185, 368, 135, 30);
        panelFondo.add(botonGuardarCambios);

        JButton botonCerrar = new JButton("Cerrar");
        botonCerrar.setBounds(338, 368, 100, 30);
        panelFondo.add(botonCerrar);

        // Eventos
        botonBuscar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cargarTabla(campoBuscar.getText());
            }
        });

        campoBuscar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cargarTabla(campoBuscar.getText());
            }
        });

        tablaProductos.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    cargarDatosSeleccionados();
                }
            }
        });

        botonGuardarCambios.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                guardarEdicion();
            }
        });

        botonCerrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        // Al abrir la ventana mostramos todos los productos registrados
        cargarTabla("");
    }

    // Llena la tabla con los productos que coinciden con el texto de busqueda
    private void cargarTabla(String texto) {
        modeloTabla.setRowCount(0);
        Producto[] resultados = gestorProductos.buscarPorNombre(texto);

        for (int i = 0; i < resultados.length; i++) {
            Producto p = resultados[i];
            Object[] fila = {
                    p.getCodigo(),
                    p.getNombre(),
                    p.getDescripcion(),
                    p.getProveedor(),
                    p.getTipo(),
                    p.getStock()
            };
            modeloTabla.addRow(fila);
        }
    }

    // Pasa los datos de la fila seleccionada a las cajas de texto para editarlos
    private void cargarDatosSeleccionados() {
        int fila = tablaProductos.getSelectedRow();
        if (fila == -1) {
            return;
        }

        codigoSeleccionado = Integer.parseInt(modeloTabla.getValueAt(fila, 0).toString());
        campoNombre.setText(modeloTabla.getValueAt(fila, 1).toString());
        campoDescripcion.setText(modeloTabla.getValueAt(fila, 2).toString());
        campoProveedor.setText(modeloTabla.getValueAt(fila, 3).toString());
        comboTipo.setSelectedItem(modeloTabla.getValueAt(fila, 4).toString());
    }

    // Guarda los nuevos datos del producto seleccionado en el arreglo y archivo txt
    private void guardarEdicion() {
        if (codigoSeleccionado == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Primero seleccione un producto de la tabla.",
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String nombre = Validador.limpiarTexto(campoNombre.getText());
        String descripcion = Validador.limpiarTexto(campoDescripcion.getText());
        String proveedor = Validador.limpiarTexto(campoProveedor.getText());
        String tipo = comboTipo.getSelectedItem().toString();

        if (Validador.estaVacio(nombre) || Validador.estaVacio(descripcion) || Validador.estaVacio(proveedor)) {
            JOptionPane.showMessageDialog(
                    this,
                    "No puede dejar campos vacios al editar.",
                    "Campos vacios",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        boolean actualizado = gestorProductos.editarProducto(codigoSeleccionado, nombre, descripcion, proveedor, tipo);
        if (actualizado) {
            ArchivoProductos.guardar(gestorProductos);
            cargarTabla(campoBuscar.getText());
            JOptionPane.showMessageDialog(
                    this,
                    "Datos del producto actualizados correctamente.",
                    "Edicion exitosa",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }
}
