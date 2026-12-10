package vista;

import controlador.GestorInventario;
import modelo.Producto;
import modelo.Proveedor;
import util.GestorArchivos;
import util.Validador;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Panel CRUD para el catalogo de productos y gestion de proveedores.
 */
public class PanelCatalogoProductos extends JPanel {

    private final GestorInventario gestor;
    private final Runnable onDatosActualizados;

    private final JTextField txtBuscar;
    private final JComboBox<String> cmbOrdenar;
    private final DefaultTableModel modeloTabla;
    private final JTable tablaProductos;

    private final JTextField txtCodigo;
    private final JTextField txtNombre;
    private final JComboBox<String> cmbCategoria;
    private final JTextField txtPrecio;
    private final JTextField txtStock;
    private final JTextField txtStockMinimo;
    private final JComboBox<String> cmbProveedor;

    public PanelCatalogoProductos(GestorInventario gestor, Runnable onDatosActualizados) {
        this.gestor = gestor;
        this.onDatosActualizados = onDatosActualizados;

        setLayout(new BorderLayout(14, 14));
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        // Encabezado
        JPanel cabecera = new JPanel(new BorderLayout(10, 8));
        cabecera.setOpaque(false);

        JPanel titulos = new JPanel(new GridLayout(2, 1, 0, 2));
        titulos.setOpaque(false);
        JLabel lblTitulo = new JLabel("Catalogo de Productos");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        JLabel lblSub = new JLabel("Registro, busqueda secuencial, ordenamiento burbuja y control de stock minimo");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSub.setForeground(new Color(148, 163, 184));
        titulos.add(lblTitulo);
        titulos.add(lblSub);

        JButton btnProveedores = new JButton("Directorio de Proveedores");
        btnProveedores.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnProveedores.setFocusPainted(false);
        btnProveedores.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirDialogoProveedores();
            }
        });

        cabecera.add(titulos, BorderLayout.CENTER);
        cabecera.add(btnProveedores, BorderLayout.EAST);
        add(cabecera, BorderLayout.NORTH);

        // Panel Izquierdo: Barra de busqueda/orden + Tabla
        JPanel zonaTabla = new JPanel(new BorderLayout(10, 10));
        zonaTabla.setOpaque(false);

        JPanel barraFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        barraFiltros.setOpaque(false);

        txtBuscar = new JTextField(22);
        txtBuscar.setToolTipText("Buscar por codigo, nombre, categoria o proveedor");
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                actualizarTabla();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                actualizarTabla();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                actualizarTabla();
            }
        });

        cmbOrdenar = new JComboBox<>(new String[]{
                "Codigo (A-Z)", "Nombre (A-Z)", "Stock (Menor primero)", "Precio (Mayor primero)"
        });
        cmbOrdenar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                actualizarTabla();
            }
        });

        barraFiltros.add(new JLabel("Buscar:"));
        barraFiltros.add(txtBuscar);
        barraFiltros.add(new JLabel("Ordenar:"));
        barraFiltros.add(cmbOrdenar);

        String[] columnas = {"Codigo", "Nombre", "Categoria", "Precio", "Stock", "Min.", "Ubicacion", "Proveedor", "Estado"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaProductos = new JTable(modeloTabla);
        tablaProductos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaProductos.setRowHeight(28);
        tablaProductos.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tablaProductos.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaProductos.getColumnModel().getColumn(8).setCellRenderer(new RenderizadorEstado());
        tablaProductos.getColumnModel().getColumn(0).setPreferredWidth(78);
        tablaProductos.getColumnModel().getColumn(1).setPreferredWidth(155);
        tablaProductos.getColumnModel().getColumn(2).setPreferredWidth(76);
        tablaProductos.getColumnModel().getColumn(3).setPreferredWidth(62);
        tablaProductos.getColumnModel().getColumn(4).setPreferredWidth(46);
        tablaProductos.getColumnModel().getColumn(5).setPreferredWidth(44);
        tablaProductos.getColumnModel().getColumn(6).setPreferredWidth(66);
        tablaProductos.getColumnModel().getColumn(7).setPreferredWidth(115);
        tablaProductos.getColumnModel().getColumn(8).setPreferredWidth(92);

        tablaProductos.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    cargarSeleccionEnFormulario();
                }
            }
        });

        zonaTabla.add(barraFiltros, BorderLayout.NORTH);
        zonaTabla.add(new JScrollPane(tablaProductos), BorderLayout.CENTER);
        add(zonaTabla, BorderLayout.CENTER);

        // Panel Derecho: Formulario CRUD
        JPanel panelForm = new JPanel(new BorderLayout(8, 12));
        panelForm.setPreferredSize(new Dimension(320, 480));
        panelForm.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(71, 85, 105, 110), 1),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));

        JLabel lblFormTitulo = new JLabel("Ficha del Producto");
        lblFormTitulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        panelForm.add(lblFormTitulo, BorderLayout.NORTH);

        JPanel campos = new JPanel(new GridBagLayout());
        campos.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 2, 5, 2);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        txtCodigo = new JTextField();
        txtNombre = new JTextField();
        cmbCategoria = new JComboBox<>(GestorInventario.CATEGORIAS);
        txtPrecio = new JTextField();
        txtStock = new JTextField();
        txtStockMinimo = new JTextField();
        cmbProveedor = new JComboBox<>();

        agregarCampo(campos, gbc, 0, "Codigo (ej. PROD-013):", txtCodigo);
        agregarCampo(campos, gbc, 2, "Nombre del Producto:", txtNombre);
        agregarCampo(campos, gbc, 4, "Categoria:", cmbCategoria);
        agregarCampo(campos, gbc, 6, "Precio Unitario (S/):", txtPrecio);
        agregarCampo(campos, gbc, 8, "Stock Inicial / Actual:", txtStock);
        agregarCampo(campos, gbc, 10, "Stock Minimo (Alerta):", txtStockMinimo);
        agregarCampo(campos, gbc, 12, "Proveedor:", cmbProveedor);

        panelForm.add(campos, BorderLayout.CENTER);

        JPanel botones = new JPanel(new GridLayout(2, 2, 8, 8));
        botones.setOpaque(false);

        JButton btnAgregar = new JButton("Agregar");
        btnAgregar.setBackground(new Color(16, 185, 129));
        btnAgregar.setForeground(Color.WHITE);
        btnAgregar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnAgregar.setFocusPainted(false);

        JButton btnActualizar = new JButton("Actualizar");
        btnActualizar.setBackground(new Color(37, 99, 235));
        btnActualizar.setForeground(Color.WHITE);
        btnActualizar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnActualizar.setFocusPainted(false);

        JButton btnEliminar = new JButton("Eliminar");
        btnEliminar.setBackground(new Color(220, 38, 38));
        btnEliminar.setForeground(Color.WHITE);
        btnEliminar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnEliminar.setFocusPainted(false);

        JButton btnLimpiar = new JButton("Limpiar");
        btnLimpiar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLimpiar.setFocusPainted(false);

        btnAgregar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                accionAgregar();
            }
        });
        btnActualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                accionActualizar();
            }
        });
        btnEliminar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                accionEliminar();
            }
        });
        btnLimpiar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                limpiarFormulario();
            }
        });

        botones.add(btnAgregar);
        botones.add(btnActualizar);
        botones.add(btnEliminar);
        botones.add(btnLimpiar);
        panelForm.add(botones, BorderLayout.SOUTH);

        add(panelForm, BorderLayout.EAST);

        actualizarDatos();
    }

    private void agregarCampo(JPanel panel, GridBagConstraints gbc, int fila, String etiqueta, Component comp) {
        gbc.gridx = 0;
        gbc.gridy = fila;
        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(lbl, gbc);

        gbc.gridy = fila + 1;
        comp.setPreferredSize(new Dimension(240, 30));
        panel.add(comp, gbc);
    }

    public void actualizarDatos() {
        recargarComboProveedores();
        actualizarTabla();
    }

    private void recargarComboProveedores() {
        Object seleccion = cmbProveedor.getSelectedItem();
        cmbProveedor.removeAllItems();
        String[] nombres = gestor.obtenerNombresProveedores();
        for (int i = 0; i < nombres.length; i++) {
            cmbProveedor.addItem(nombres[i]);
        }
        if (seleccion != null) {
            cmbProveedor.setSelectedItem(seleccion);
        }
    }

    private void actualizarTabla() {
        modeloTabla.setRowCount(0);
        Producto[] lista = gestor.buscarProductos(txtBuscar.getText());
        gestor.ordenarProductos(lista, cmbOrdenar.getSelectedIndex());

        for (int i = 0; i < lista.length; i++) {
            Producto p = lista[i];
            modeloTabla.addRow(new Object[]{
                    p.getCodigo(),
                    p.getNombre(),
                    p.getCategoria(),
                    Validador.formatearMoneda(p.getPrecio()),
                    p.getStock(),
                    p.getStockMinimo(),
                    p.obtenerCodigoUbicacion(),
                    p.getProveedor(),
                    p.obtenerEstadoStock()
            });
        }
    }

    private void cargarSeleccionEnFormulario() {
        int fila = tablaProductos.getSelectedRow();
        if (fila < 0) {
            return;
        }
        String codigo = String.valueOf(modeloTabla.getValueAt(fila, 0));
        Producto p = gestor.buscarPorCodigo(codigo);
        if (p != null) {
            txtCodigo.setText(p.getCodigo());
            txtNombre.setText(p.getNombre());
            cmbCategoria.setSelectedItem(p.getCategoria());
            txtPrecio.setText(String.valueOf(p.getPrecio()));
            txtStock.setText(String.valueOf(p.getStock()));
            txtStockMinimo.setText(String.valueOf(p.getStockMinimo()));
            cmbProveedor.setSelectedItem(p.getProveedor());
        }
    }

    private Producto construirProductoDesdeFormulario() {
        String codigo = Validador.validarCodigo(txtCodigo.getText());
        String nombre = Validador.validarTexto(txtNombre.getText(), "Nombre");
        String categoria = String.valueOf(cmbCategoria.getSelectedItem());
        double precio = Validador.validarDecimalPositivo(txtPrecio.getText(), "Precio");
        int stock = Validador.validarEnteroNoNegativo(txtStock.getText(), "Stock");
        int stockMin = Validador.validarEnteroNoNegativo(txtStockMinimo.getText(), "Stock Minimo");
        String proveedor = cmbProveedor.getSelectedItem() != null
                ? cmbProveedor.getSelectedItem().toString()
                : "Proveedor General";

        return new Producto(codigo, nombre, categoria, precio, stock, stockMin, proveedor);
    }

    private void accionAgregar() {
        try {
            Producto nuevo = construirProductoDesdeFormulario();
            gestor.agregarProducto(nuevo);
            GestorArchivos.guardarProductos(gestor);
            limpiarFormulario();
            onDatosActualizados.run();
            JOptionPane.showMessageDialog(this, "Producto agregado y guardado correctamente.", "Exito", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validacion", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void accionActualizar() {
        try {
            Producto actualizado = construirProductoDesdeFormulario();
            gestor.actualizarProducto(actualizado);
            GestorArchivos.guardarProductos(gestor);
            onDatosActualizados.run();
            JOptionPane.showMessageDialog(this, "Producto actualizado correctamente.", "Exito", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validacion", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void accionEliminar() {
        String codigo = txtCodigo.getText().trim();
        if (codigo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto de la tabla para eliminar.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Desea eliminar permanentemente el producto " + codigo + "?",
                "Confirmar eliminacion",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            if (gestor.eliminarProducto(codigo)) {
                GestorArchivos.guardarProductos(gestor);
                limpiarFormulario();
                onDatosActualizados.run();
                JOptionPane.showMessageDialog(this, "Producto eliminado del inventario.", "Exito", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "No se encontro el producto especificado.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiarFormulario() {
        txtCodigo.setText("");
        txtNombre.setText("");
        txtPrecio.setText("");
        txtStock.setText("");
        txtStockMinimo.setText("");
        tablaProductos.clearSelection();
    }

    private void abrirDialogoProveedores() {
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        final JDialog dialogo = new JDialog(owner, "Directorio de Proveedores (Arreglo 1D)", true);
        dialogo.setSize(760, 440);
        dialogo.setLocationRelativeTo(this);
        dialogo.setLayout(new BorderLayout(10, 10));

        final DefaultTableModel modProv = new DefaultTableModel(
                new String[]{"RUC", "Razon Social", "Telefono", "Correo", "Rubro"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        Runnable refrescarProv = new Runnable() {
            @Override
            public void run() {
                modProv.setRowCount(0);
                Proveedor[] lista = gestor.obtenerProveedores();
                for (int i = 0; i < lista.length; i++) {
                    Proveedor pr = lista[i];
                    modProv.addRow(new Object[]{pr.getRuc(), pr.getNombre(), pr.getTelefono(), pr.getCorreo(), pr.getRubro()});
                }
            }
        };
        refrescarProv.run();

        JTable tablaProv = new JTable(modProv);
        tablaProv.setRowHeight(26);

        JPanel formNuevo = new JPanel(new GridLayout(2, 5, 8, 6));
        formNuevo.setBorder(BorderFactory.createTitledBorder("Registrar Nuevo Proveedor"));

        final JTextField txtRuc = new JTextField();
        final JTextField txtNomProv = new JTextField();
        final JTextField txtTel = new JTextField();
        final JTextField txtCorreo = new JTextField();
        final JComboBox<String> cmbRubro = new JComboBox<>(GestorInventario.CATEGORIAS);

        formNuevo.add(new JLabel("RUC (11 digitos):"));
        formNuevo.add(new JLabel("Nombre:"));
        formNuevo.add(new JLabel("Telefono (9 dig.):"));
        formNuevo.add(new JLabel("Correo:"));
        formNuevo.add(new JLabel("Rubro:"));

        formNuevo.add(txtRuc);
        formNuevo.add(txtNomProv);
        formNuevo.add(txtTel);
        formNuevo.add(txtCorreo);
        formNuevo.add(cmbRubro);

        JButton btnGuardarProv = new JButton("Agregar Proveedor");
        btnGuardarProv.setBackground(new Color(16, 185, 129));
        btnGuardarProv.setForeground(Color.WHITE);
        btnGuardarProv.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String ruc = Validador.validarRuc(txtRuc.getText());
                    String nom = Validador.validarTexto(txtNomProv.getText(), "Nombre");
                    String tel = Validador.validarTelefono(txtTel.getText());
                    String cor = Validador.validarCorreo(txtCorreo.getText());
                    String rub = String.valueOf(cmbRubro.getSelectedItem());

                    gestor.agregarProveedor(new Proveedor(ruc, nom, tel, cor, rub));
                    refrescarProv.run();
                    recargarComboProveedores();
                    txtRuc.setText("");
                    txtNomProv.setText("");
                    txtTel.setText("");
                    txtCorreo.setText("");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialogo, ex.getMessage(), "Validacion", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        JPanel pie = new JPanel(new BorderLayout(8, 8));
        pie.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        pie.add(formNuevo, BorderLayout.CENTER);
        pie.add(btnGuardarProv, BorderLayout.EAST);

        dialogo.add(new JScrollPane(tablaProv), BorderLayout.CENTER);
        dialogo.add(pie, BorderLayout.SOUTH);
        dialogo.setVisible(true);
    }

    private static class RenderizadorEstado extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(getFont().deriveFont(Font.BOLD));
            String estado = value != null ? value.toString() : "";
            if (!isSelected) {
                if (Producto.ESTADO_AGOTADO.equals(estado)) {
                    c.setForeground(new Color(239, 68, 68));
                } else if (Producto.ESTADO_BAJO.equals(estado)) {
                    c.setForeground(new Color(245, 158, 11));
                } else {
                    c.setForeground(new Color(16, 185, 129));
                }
            }
            return c;
        }
    }
}
