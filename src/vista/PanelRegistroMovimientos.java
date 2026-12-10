package vista;

import controlador.GestorInventario;
import modelo.Movimiento;
import modelo.Producto;
import util.GestorArchivos;
import util.Validador;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Panel para registrar movimientos de ENTRADA y SALIDA de mercaderia
 * y consultar el historial persistido en data/historial_movimientos.txt.
 */
public class PanelRegistroMovimientos extends JPanel {

    private final GestorInventario gestor;
    private final Runnable onDatosActualizados;

    private final JComboBox<String> cmbProducto;
    private final JComboBox<String> cmbTipo;
    private final JTextField txtCantidad;
    private final JTextField txtObservacion;

    private final JLabel lblResumenTotal;
    private final JLabel lblResumenEntradas;
    private final JLabel lblResumenSalidas;
    private final JComboBox<String> cmbFiltroTipo;

    private final DefaultTableModel modeloTabla;
    private final JTable tablaMovimientos;

    public PanelRegistroMovimientos(GestorInventario gestor, Runnable onDatosActualizados) {
        this.gestor = gestor;
        this.onDatosActualizados = onDatosActualizados;

        setLayout(new BorderLayout(14, 14));
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        // 1. Encabezado + Formulario de registro
        JPanel zonaSuperior = new JPanel(new BorderLayout(10, 12));
        zonaSuperior.setOpaque(false);

        JPanel titulos = new JPanel(new GridLayout(2, 1, 0, 2));
        titulos.setOpaque(false);
        JLabel lblTitulo = new JLabel("Registro de Entradas y Salidas");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        JLabel lblSub = new JLabel("Actualiza el stock en tiempo real con validacion de excepciones y guardado automatico");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSub.setForeground(new Color(148, 163, 184));
        titulos.add(lblTitulo);
        titulos.add(lblSub);

        JPanel cardForm = new JPanel(new GridLayout(2, 5, 10, 6));
        cardForm.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(71, 85, 105, 110), 1),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        cmbProducto = new JComboBox<>();
        cmbTipo = new JComboBox<>(new String[]{Movimiento.ENTRADA, Movimiento.SALIDA});
        txtCantidad = new JTextField();
        txtObservacion = new JTextField();

        JButton btnRegistrar = new JButton("Registrar Movimiento");
        btnRegistrar.setBackground(new Color(37, 99, 235));
        btnRegistrar.setForeground(Color.WHITE);
        btnRegistrar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRegistrar.setFocusPainted(false);
        btnRegistrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                registrarNuevoMovimiento();
            }
        });

        cardForm.add(new JLabel("Producto:"));
        cardForm.add(new JLabel("Tipo de Movimiento:"));
        cardForm.add(new JLabel("Cantidad:"));
        cardForm.add(new JLabel("Observacion (opcional):"));
        cardForm.add(new JLabel("Accion:"));

        cardForm.add(cmbProducto);
        cardForm.add(cmbTipo);
        cardForm.add(txtCantidad);
        cardForm.add(txtObservacion);
        cardForm.add(btnRegistrar);

        zonaSuperior.add(titulos, BorderLayout.NORTH);
        zonaSuperior.add(cardForm, BorderLayout.CENTER);
        add(zonaSuperior, BorderLayout.NORTH);

        // 2. Resumen + Tabla de historial
        JPanel zonaHistorial = new JPanel(new BorderLayout(10, 10));
        zonaHistorial.setOpaque(false);

        JPanel barraResumen = new JPanel(new BorderLayout());
        barraResumen.setOpaque(false);

        JPanel kpis = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 4));
        kpis.setOpaque(false);
        lblResumenTotal = new JLabel("Movimientos: 0");
        lblResumenTotal.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblResumenEntradas = new JLabel("Entradas: +0 uds");
        lblResumenEntradas.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblResumenEntradas.setForeground(new Color(16, 185, 129));
        lblResumenSalidas = new JLabel("Salidas: -0 uds");
        lblResumenSalidas.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblResumenSalidas.setForeground(new Color(239, 68, 68));

        kpis.add(lblResumenTotal);
        kpis.add(lblResumenEntradas);
        kpis.add(lblResumenSalidas);

        JPanel filtroPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filtroPanel.setOpaque(false);
        cmbFiltroTipo = new JComboBox<>(new String[]{"TODOS", Movimiento.ENTRADA, Movimiento.SALIDA});
        cmbFiltroTipo.setPreferredSize(new Dimension(130, 28));
        cmbFiltroTipo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                actualizarTabla();
            }
        });
        filtroPanel.add(new JLabel("Filtrar por tipo:"));
        filtroPanel.add(cmbFiltroTipo);

        barraResumen.add(kpis, BorderLayout.CENTER);
        barraResumen.add(filtroPanel, BorderLayout.EAST);

        String[] columnas = {"ID", "Fecha y Hora", "Tipo", "Codigo", "Producto", "Cantidad", "Observacion"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaMovimientos = new JTable(modeloTabla);
        tablaMovimientos.setRowHeight(27);
        tablaMovimientos.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tablaMovimientos.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaMovimientos.getColumnModel().getColumn(2).setCellRenderer(new RenderizadorTipoMovimiento());

        zonaHistorial.add(barraResumen, BorderLayout.NORTH);
        zonaHistorial.add(new JScrollPane(tablaMovimientos), BorderLayout.CENTER);
        add(zonaHistorial, BorderLayout.CENTER);

        actualizarDatos();
    }

    public void actualizarDatos() {
        recargarComboProductos();
        lblResumenTotal.setText("Movimientos registrados: " + gestor.getCantidadMovimientos());
        lblResumenEntradas.setText("Total Entradas: +" + gestor.contarUnidadesPorTipoMovimiento(Movimiento.ENTRADA) + " uds  ");
        lblResumenSalidas.setText("Total Salidas: -" + gestor.contarUnidadesPorTipoMovimiento(Movimiento.SALIDA) + " uds  ");
        actualizarTabla();
        revalidate();
    }

    private void recargarComboProductos() {
        int indicePrevio = cmbProducto.getSelectedIndex();
        cmbProducto.removeAllItems();
        Producto[] productos = gestor.obtenerProductos();
        for (int i = 0; i < productos.length; i++) {
            Producto p = productos[i];
            cmbProducto.addItem(p.getCodigo() + " - " + p.getNombre() + " (Stock: " + p.getStock() + ")");
        }
        if (indicePrevio >= 0 && indicePrevio < cmbProducto.getItemCount()) {
            cmbProducto.setSelectedIndex(indicePrevio);
        }
    }

    private void actualizarTabla() {
        modeloTabla.setRowCount(0);
        String filtro = String.valueOf(cmbFiltroTipo.getSelectedItem());
        Movimiento[] lista = gestor.obtenerMovimientosFiltrados(filtro);

        // Mostrar del mas reciente al mas antiguo
        for (int i = lista.length - 1; i >= 0; i--) {
            Movimiento m = lista[i];
            modeloTabla.addRow(new Object[]{
                    "#" + m.getId(),
                    m.getFecha(),
                    m.getTipo(),
                    m.getCodigoProducto(),
                    m.getNombreProducto(),
                    m.esEntrada() ? "+" + m.getCantidad() : "-" + m.getCantidad(),
                    m.getObservacion()
            });
        }
    }

    private void registrarNuevoMovimiento() {
        try {
            if (cmbProducto.getSelectedItem() == null) {
                throw new IllegalArgumentException("No hay productos registrados en el catalogo.");
            }
            String seleccionado = cmbProducto.getSelectedItem().toString();
            String codigoProducto = seleccionado.split(" - ")[0].trim();
            String tipo = String.valueOf(cmbTipo.getSelectedItem());
            int cantidad = Validador.validarEnteroPositivo(txtCantidad.getText(), "Cantidad");
            String obs = Validador.limpiarDelimitador(txtObservacion.getText());

            Movimiento mov = gestor.registrarMovimiento(codigoProducto, tipo, cantidad, obs);
            GestorArchivos.guardarTodo(gestor);

            txtCantidad.setText("");
            txtObservacion.setText("");
            onDatosActualizados.run();

            JOptionPane.showMessageDialog(
                    this,
                    "Movimiento #" + mov.getId() + " (" + mov.getTipo() + ") registrado correctamente.",
                    "Movimiento guardado",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de validacion", JOptionPane.WARNING_MESSAGE);
        }
    }

    private static class RenderizadorTipoMovimiento extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(getFont().deriveFont(Font.BOLD));
            String tipo = value != null ? value.toString() : "";
            if (!isSelected) {
                if (Movimiento.ENTRADA.equalsIgnoreCase(tipo)) {
                    c.setForeground(new Color(16, 185, 129));
                } else {
                    c.setForeground(new Color(239, 68, 68));
                }
            }
            return c;
        }
    }
}
