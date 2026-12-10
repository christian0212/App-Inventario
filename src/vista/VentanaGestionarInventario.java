package vista;

import controlador.GestorProductos;
import controlador.GestorStock;
import modelo.Producto;
import util.ArchivoProductos;
import util.Validador;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// Ventana para ver todos los productos agregados, actualizar stock y borrar productos
public class VentanaGestionarInventario extends JDialog {

    private GestorProductos gestorProductos;
    private GestorStock gestorStock;
    private DefaultTableModel modeloTabla;
    private JTable tablaInventario;
    private JTextField campoCantidad;
    private JLabel etiquetaTotal;

    public VentanaGestionarInventario(JFrame ventanaPadre, GestorProductos gestorProductos, GestorStock gestorStock) {
        super(ventanaPadre, "Gestionar Inventario", true);
        this.gestorProductos = gestorProductos;
        this.gestorStock = gestorStock;

        setSize(660, 445);
        setResizable(false);
        setLocationRelativeTo(ventanaPadre);

        JPanel panelFondo = new JPanel();
        panelFondo.setLayout(null);
        panelFondo.setBackground(Color.WHITE);
        setContentPane(panelFondo);

        // Franja naranja superior
        JPanel barraNaranja = new JPanel();
        barraNaranja.setBackground(new Color(242, 101, 50));
        barraNaranja.setBounds(0, 0, 660, 12);
        panelFondo.add(barraNaranja);

        JLabel etiquetaTitulo = new JLabel("Gestionar Inventario");
        etiquetaTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        etiquetaTitulo.setBounds(24, 24, 300, 25);
        panelFondo.add(etiquetaTitulo);

        JLabel etiquetaSub = new JLabel("Aqui puedes ver los productos agregados, anadir/quitar stock o eliminar productos.");
        etiquetaSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        etiquetaSub.setBounds(24, 50, 560, 18);
        panelFondo.add(etiquetaSub);

        // Tabla con el listado completo del arreglo de productos
        String[] columnas = {"Codigo", "Nombre", "Descripcion", "Proveedor", "Tipo", "Stock"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaInventario = new JTable(modeloTabla);
        tablaInventario.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaInventario.setRowHeight(23);

        JScrollPane scrollTabla = new JScrollPane(tablaInventario);
        scrollTabla.setBounds(24, 82, 598, 210);
        panelFondo.add(scrollTabla);

        etiquetaTotal = new JLabel("Productos: 0");
        etiquetaTotal.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        etiquetaTotal.setBounds(24, 298, 480, 20);
        panelFondo.add(etiquetaTotal);

        // Controles para modificar stock o borrar el producto seleccionado
        JLabel etiquetaCantidad = new JLabel("Cantidad:");
        etiquetaCantidad.setBounds(24, 332, 65, 26);
        panelFondo.add(etiquetaCantidad);

        campoCantidad = new JTextField();
        campoCantidad.setBounds(90, 332, 70, 26);
        panelFondo.add(campoCantidad);

        JButton botonAnadir = new JButton("Anadir stock");
        botonAnadir.setBounds(172, 332, 115, 28);
        panelFondo.add(botonAnadir);

        JButton botonQuitar = new JButton("Quitar stock");
        botonQuitar.setBounds(297, 332, 110, 28);
        panelFondo.add(botonQuitar);

        JButton botonEliminar = new JButton("Eliminar producto");
        botonEliminar.setBounds(417, 332, 130, 28);
        panelFondo.add(botonEliminar);

        JButton botonCerrar = new JButton("Cerrar");
        botonCerrar.setBounds(555, 332, 68, 28);
        panelFondo.add(botonCerrar);

        // Eventos de los botones
        botonAnadir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                modificarStock(true);
            }
        });

        botonQuitar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                modificarStock(false);
            }
        });

        botonEliminar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                borrarProductoSeleccionado();
            }
        });

        botonCerrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        cargarTablaInventario();
    }

    // Recorre el arreglo de productos del gestor y los muestra en la tabla
    private void cargarTablaInventario() {
        modeloTabla.setRowCount(0);

        for (int i = 0; i < gestorProductos.getTotalProductos(); i++) {
            Producto p = gestorProductos.obtenerProductoEn(i);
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

        etiquetaTotal.setText("Productos: " + gestorProductos.getTotalProductos()
                + "   |   Unidades totales en stock: " + gestorStock.calcularTotalUnidades());
    }

    // Suma o resta unidades al producto seleccionado segun el parametro sumar
    private void modificarStock(boolean sumar) {
        int fila = tablaInventario.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Seleccione un producto de la tabla primero.",
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int cantidad = Validador.convertirAEnteroPositivo(campoCantidad.getText());
        if (cantidad == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Ingrese una cantidad valida mayor que cero.",
                    "Cantidad invalida",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int codigo = Integer.parseInt(modeloTabla.getValueAt(fila, 0).toString());
        boolean exito;

        if (sumar) {
            exito = gestorStock.agregarStock(codigo, cantidad);
        } else {
            exito = gestorStock.quitarStock(codigo, cantidad);
        }

        if (exito) {
            ArchivoProductos.guardar(gestorProductos);
            campoCantidad.setText("");
            cargarTablaInventario();
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "No hay stock suficiente para quitar esa cantidad.",
                    "Stock insuficiente",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Elimina el producto elegido del arreglo y actualiza el archivo txt
    private void borrarProductoSeleccionado() {
        int fila = tablaInventario.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Seleccione el producto que desea eliminar.",
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int codigo = Integer.parseInt(modeloTabla.getValueAt(fila, 0).toString());
        String nombre = modeloTabla.getValueAt(fila, 1).toString();

        int confirmar = JOptionPane.showConfirmDialog(
                this,
                "Seguro que desea eliminar el producto '" + nombre + "'?",
                "Confirmar eliminacion",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmar == JOptionPane.YES_OPTION) {
            if (gestorProductos.eliminarProducto(codigo)) {
                ArchivoProductos.guardar(gestorProductos);
                cargarTablaInventario();
                JOptionPane.showMessageDialog(
                        this,
                        "Producto eliminado correctamente.",
                        "Eliminado",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        }
    }
}
