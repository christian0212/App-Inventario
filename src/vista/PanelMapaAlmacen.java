package vista;

import controlador.GestorInventario;
import controlador.MapaEstanteria;
import modelo.Producto;
import util.GestorArchivos;
import util.Validador;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Panel grafico interactivo del Mapa de Almacen basado en la matriz 2D (MapaEstanteria).
 * Permite inspeccionar, asignar y liberar ubicaciones [fila][columna].
 */
public class PanelMapaAlmacen extends JPanel {

    private final GestorInventario gestor;
    private final Runnable onDatosActualizados;

    private final JButton[][] botonesMatriz;
    private final JProgressBar barraOcupacion;
    private final JLabel lblResumenOcupacion;

    private int filaSeleccionada = 0;
    private int columnaSeleccionada = 0;

    private final JLabel lblCeldaSeleccionada;
    private final JLabel lblDetalleProducto;
    private final JComboBox<String> cmbProductoAsignar;

    public PanelMapaAlmacen(GestorInventario gestor, Runnable onDatosActualizados) {
        this.gestor = gestor;
        this.onDatosActualizados = onDatosActualizados;
        this.botonesMatriz = new JButton[MapaEstanteria.FILAS][MapaEstanteria.COLUMNAS];

        setLayout(new BorderLayout(14, 14));
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        // 1. Cabecera y barra de ocupacion
        JPanel zonaSuperior = new JPanel(new BorderLayout(10, 10));
        zonaSuperior.setOpaque(false);

        JPanel titulos = new JPanel(new GridLayout(2, 1, 0, 2));
        titulos.setOpaque(false);
        JLabel lblTitulo = new JLabel("Mapa de Almacen - Estanteria (Matriz 2D)");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        JLabel lblSub = new JLabel("Distribucion fisica 4 pasillos (A-D) x 5 posiciones (1-5). Haz clic en una celda para gestionar.");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSub.setForeground(new Color(148, 163, 184));
        titulos.add(lblTitulo);
        titulos.add(lblSub);

        JPanel panelOcupacion = new JPanel(new BorderLayout(8, 4));
        panelOcupacion.setOpaque(false);
        panelOcupacion.setPreferredSize(new Dimension(280, 44));
        lblResumenOcupacion = new JLabel("Ocupacion: 0 / 20 (0%)");
        lblResumenOcupacion.setFont(new Font("Segoe UI", Font.BOLD, 12));
        barraOcupacion = new JProgressBar(0, 100);
        barraOcupacion.setStringPainted(true);
        barraOcupacion.setPreferredSize(new Dimension(260, 20));
        panelOcupacion.add(lblResumenOcupacion, BorderLayout.NORTH);
        panelOcupacion.add(barraOcupacion, BorderLayout.CENTER);

        JPanel leyenda = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 2));
        leyenda.setOpaque(false);
        leyenda.add(crearChipLeyenda("Optimo", new Color(16, 185, 129)));
        leyenda.add(crearChipLeyenda("Stock Bajo", new Color(245, 158, 11)));
        leyenda.add(crearChipLeyenda("Agotado", new Color(239, 68, 68)));
        leyenda.add(crearChipLeyenda("Libre", new Color(100, 116, 139)));

        JPanel filaCabecera = new JPanel(new BorderLayout(12, 0));
        filaCabecera.setOpaque(false);
        filaCabecera.add(titulos, BorderLayout.CENTER);
        filaCabecera.add(panelOcupacion, BorderLayout.EAST);

        zonaSuperior.add(filaCabecera, BorderLayout.NORTH);
        zonaSuperior.add(leyenda, BorderLayout.SOUTH);
        add(zonaSuperior, BorderLayout.NORTH);

        // 2. Cuadricula 2D central
        JPanel contenedorMatriz = new JPanel(new GridLayout(MapaEstanteria.FILAS, MapaEstanteria.COLUMNAS, 10, 10));
        contenedorMatriz.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(71, 85, 105, 110), 1),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));

        for (int f = 0; f < MapaEstanteria.FILAS; f++) {
            for (int c = 0; c < MapaEstanteria.COLUMNAS; c++) {
                final int fila = f;
                final int col = c;
                JButton btnCelda = new JButton();
                btnCelda.setFocusPainted(false);
                btnCelda.setHorizontalAlignment(SwingConstants.CENTER);
                btnCelda.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                btnCelda.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        seleccionarCelda(fila, col);
                    }
                });
                botonesMatriz[f][c] = btnCelda;
                contenedorMatriz.add(btnCelda);
            }
        }
        add(contenedorMatriz, BorderLayout.CENTER);

        // 3. Panel inspector lateral derecho
        JPanel inspector = new JPanel(new BorderLayout(10, 12));
        inspector.setPreferredSize(new Dimension(300, 460));
        inspector.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(71, 85, 105, 110), 1),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));

        lblCeldaSeleccionada = new JLabel("Celda seleccionada: A1");
        lblCeldaSeleccionada.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblCeldaSeleccionada.setForeground(new Color(59, 130, 246));

        lblDetalleProducto = new JLabel("<html><i>Seleccione una ubicacion del mapa.</i></html>");
        lblDetalleProducto.setVerticalAlignment(SwingConstants.TOP);
        lblDetalleProducto.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JPanel panelControles = new JPanel(new GridLayout(4, 1, 8, 8));
        panelControles.setOpaque(false);

        JLabel lblAsignar = new JLabel("Asignar producto a esta posicion:");
        lblAsignar.setFont(new Font("Segoe UI", Font.BOLD, 12));

        cmbProductoAsignar = new JComboBox<>();

        JButton btnAsignar = new JButton("Asignar Ubicacion");
        btnAsignar.setBackground(new Color(16, 185, 129));
        btnAsignar.setForeground(Color.WHITE);
        btnAsignar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnAsignar.setFocusPainted(false);
        btnAsignar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                asignarProductoACelda();
            }
        });

        JButton btnLiberar = new JButton("Liberar Espacio");
        btnLiberar.setBackground(new Color(220, 38, 38));
        btnLiberar.setForeground(Color.WHITE);
        btnLiberar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLiberar.setFocusPainted(false);
        btnLiberar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                liberarCeldaActual();
            }
        });

        panelControles.add(lblAsignar);
        panelControles.add(cmbProductoAsignar);
        panelControles.add(btnAsignar);
        panelControles.add(btnLiberar);

        inspector.add(lblCeldaSeleccionada, BorderLayout.NORTH);
        inspector.add(lblDetalleProducto, BorderLayout.CENTER);
        inspector.add(panelControles, BorderLayout.SOUTH);

        add(inspector, BorderLayout.EAST);

        actualizarDatos();
    }

    private JLabel crearChipLeyenda(String texto, Color color) {
        JLabel lbl = new JLabel("■ " + texto);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(color);
        return lbl;
    }

    public void actualizarDatos() {
        MapaEstanteria mapa = gestor.getMapaEstanteria();

        int ocupados = mapa.contarOcupados();
        int total = mapa.getTotalEspacios();
        int pct = (int) Math.round(mapa.calcularPorcentajeOcupacion());
        lblResumenOcupacion.setText("Ocupados: " + ocupados + " / " + total + " espacios (" + pct + "%)");
        barraOcupacion.setValue(pct);

        for (int f = 0; f < MapaEstanteria.FILAS; f++) {
            for (int c = 0; c < MapaEstanteria.COLUMNAS; c++) {
                String etiqueta = MapaEstanteria.obtenerEtiqueta(f, c);
                String codigo = mapa.obtenerCodigo(f, c);
                JButton btn = botonesMatriz[f][c];

                Color bordeColor;
                String html;
                if (codigo == null) {
                    bordeColor = new Color(100, 116, 139);
                    html = "<html><center><b style='font-size:11px;color:#94a3b8;'>" + etiqueta
                            + "</b><br><span style='font-size:10px;color:#64748b;'>LIBRE</span></center></html>";
                } else {
                    Producto p = gestor.buscarPorCodigo(codigo);
                    if (p != null) {
                        String colorHex;
                        if (p.estaAgotado()) {
                            bordeColor = new Color(239, 68, 68);
                            colorHex = "#ef4444";
                        } else if (p.necesitaReposicion()) {
                            bordeColor = new Color(245, 158, 11);
                            colorHex = "#f59e0b";
                        } else {
                            bordeColor = new Color(16, 185, 129);
                            colorHex = "#10b981";
                        }
                        String nomCorto = p.getNombre().length() > 14 ? p.getNombre().substring(0, 13) + ".." : p.getNombre();
                        html = "<html><center><b style='font-size:11px;color:" + colorHex + ";'>" + etiqueta + " · " + p.getCodigo()
                                + "</b><br><span style='font-size:10px;'>" + nomCorto
                                + "</span><br><b style='font-size:10px;color:" + colorHex + ";'>Stock: " + p.getStock()
                                + "</b></center></html>";
                    } else {
                        bordeColor = new Color(100, 116, 139);
                        html = "<html><center><b>" + etiqueta + "</b><br>" + codigo + "</center></html>";
                    }
                }

                btn.setText(html);
                int grosor = (f == filaSeleccionada && c == columnaSeleccionada) ? 3 : 1;
                Color colorFinalBorde = (f == filaSeleccionada && c == columnaSeleccionada)
                        ? new Color(59, 130, 246)
                        : bordeColor;
                btn.setBorder(BorderFactory.createLineBorder(colorFinalBorde, grosor));
            }
        }

        recargarComboProductos();
        actualizarInspector();
    }

    private void recargarComboProductos() {
        cmbProductoAsignar.removeAllItems();
        Producto[] productos = gestor.obtenerProductos();
        for (int i = 0; i < productos.length; i++) {
            Producto p = productos[i];
            cmbProductoAsignar.addItem(p.getCodigo() + " - " + p.getNombre() + " [" + p.obtenerCodigoUbicacion() + "]");
        }
    }

    private void seleccionarCelda(int fila, int columna) {
        this.filaSeleccionada = fila;
        this.columnaSeleccionada = columna;
        actualizarDatos();
    }

    private void actualizarInspector() {
        String etiqueta = MapaEstanteria.obtenerEtiqueta(filaSeleccionada, columnaSeleccionada);
        lblCeldaSeleccionada.setText("Ubicacion: " + etiqueta + " [" + filaSeleccionada + "][" + columnaSeleccionada + "]");

        String codigo = gestor.getMapaEstanteria().obtenerCodigo(filaSeleccionada, columnaSeleccionada);
        if (codigo == null) {
            lblDetalleProducto.setText("<html><br><b>Estado:</b> Espacio disponible<br><br>"
                    + "Selecciona un producto en la lista inferior y presiona <i>Asignar Ubicacion</i> "
                    + "para ubicarlo en esta celda de la matriz 2D.</html>");
        } else {
            Producto p = gestor.buscarPorCodigo(codigo);
            if (p != null) {
                lblDetalleProducto.setText("<html><br>"
                        + "<b>Codigo:</b> " + p.getCodigo() + "<br><br>"
                        + "<b>Producto:</b> " + p.getNombre() + "<br><br>"
                        + "<b>Categoria:</b> " + p.getCategoria() + "<br><br>"
                        + "<b>Precio:</b> " + Validador.formatearMoneda(p.getPrecio()) + "<br><br>"
                        + "<b>Stock Actual:</b> " + p.getStock() + " uds (Min: " + p.getStockMinimo() + ")<br><br>"
                        + "<b>Estado:</b> " + p.obtenerEstadoStock() + "<br><br>"
                        + "<b>Proveedor:</b> " + p.getProveedor()
                        + "</html>");
            }
        }
    }

    private void asignarProductoACelda() {
        try {
            if (cmbProductoAsignar.getSelectedItem() == null) {
                throw new IllegalArgumentException("No hay productos disponibles para asignar.");
            }
            String item = cmbProductoAsignar.getSelectedItem().toString();
            String codigo = item.split(" - ")[0].trim();

            gestor.asignarProductoAEstanteria(codigo, filaSeleccionada, columnaSeleccionada);
            GestorArchivos.guardarProductos(gestor);
            onDatosActualizados.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void liberarCeldaActual() {
        gestor.liberarEspacioEstanteria(filaSeleccionada, columnaSeleccionada);
        GestorArchivos.guardarProductos(gestor);
        onDatosActualizados.run();
    }
}
