package vista;

import controlador.GestorInventario;
import modelo.Producto;
import util.GeneradorReportes;
import util.GestorArchivos;
import util.Validador;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Panel principal de Dashboard, graficos Java2D simples y alertas de reposicion.
 */
public class PanelDashboardAlertas extends JPanel {

    private final GestorInventario gestor;

    private final JLabel lblTotalProductos;
    private final JLabel lblTotalUnidades;
    private final JLabel lblAlertasCriticas;
    private final JLabel lblValorInventario;

    private final GraficoStockBarrasPanel panelBarras;
    private final GraficoCategoriasDonaPanel panelDona;

    private final DefaultTableModel modeloAlertas;
    private final JTable tablaAlertas;

    public PanelDashboardAlertas(GestorInventario gestor) {
        this.gestor = gestor;
        setLayout(new BorderLayout(14, 14));
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        // 1. Encabezado + tarjetas KPI
        JPanel zonaSuperior = new JPanel(new BorderLayout(10, 12));
        zonaSuperior.setOpaque(false);

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);

        JLabel titulo = new JLabel("Dashboard de Inventario y Alertas");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        JLabel subtitulo = new JLabel("Resumen operativo en tiempo real, graficos de stock y productos por reponer");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitulo.setForeground(new Color(148, 163, 184));

        JPanel textosCabecera = new JPanel(new GridLayout(2, 1, 0, 2));
        textosCabecera.setOpaque(false);
        textosCabecera.add(titulo);
        textosCabecera.add(subtitulo);

        JButton btnReporte = new JButton("Generar Reporte de Faltantes (.txt)");
        btnReporte.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnReporte.setBackground(new Color(37, 99, 235));
        btnReporte.setForeground(Color.WHITE);
        btnReporte.setFocusPainted(false);
        btnReporte.setPreferredSize(new Dimension(260, 38));
        btnReporte.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                generarYMostrarReporte();
            }
        });

        cabecera.add(textosCabecera, BorderLayout.CENTER);
        cabecera.add(btnReporte, BorderLayout.EAST);

        JPanel gridKpis = new JPanel(new GridLayout(1, 4, 12, 0));
        gridKpis.setOpaque(false);

        lblTotalProductos = new JLabel("0");
        lblTotalUnidades = new JLabel("0");
        lblAlertasCriticas = new JLabel("0");
        lblValorInventario = new JLabel("S/ 0.00");

        gridKpis.add(crearTarjetaKpi("Productos en Catalogo", lblTotalProductos, new Color(59, 130, 246)));
        gridKpis.add(crearTarjetaKpi("Unidades en Stock", lblTotalUnidades, new Color(16, 185, 129)));
        gridKpis.add(crearTarjetaKpi("Alertas de Reposicion", lblAlertasCriticas, new Color(239, 68, 68)));
        gridKpis.add(crearTarjetaKpi("Valor Total Inventario", lblValorInventario, new Color(245, 158, 11)));

        zonaSuperior.add(cabecera, BorderLayout.NORTH);
        zonaSuperior.add(gridKpis, BorderLayout.CENTER);
        add(zonaSuperior, BorderLayout.NORTH);

        // 2. Zona central: dos graficos simples en Java2D (Barras + Dona)
        JPanel zonaGraficos = new JPanel(new GridLayout(1, 2, 14, 0));
        zonaGraficos.setOpaque(false);
        zonaGraficos.setPreferredSize(new Dimension(900, 290));

        panelBarras = new GraficoStockBarrasPanel();
        panelDona = new GraficoCategoriasDonaPanel();

        zonaGraficos.add(envolverTarjetaGrafico("Niveles de Stock Criticos vs Minimo (Barras)", panelBarras));
        zonaGraficos.add(envolverTarjetaGrafico("Distribucion de Unidades por Categoria (Dona)", panelDona));
        add(zonaGraficos, BorderLayout.CENTER);

        // 3. Zona inferior: Tabla de alertas de productos faltantes
        JPanel zonaAlertas = new JPanel(new BorderLayout(8, 8));
        zonaAlertas.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(71, 85, 105, 110), 1),
                BorderFactory.createEmptyBorder(10, 12, 12, 12)
        ));
        zonaAlertas.setPreferredSize(new Dimension(900, 210));

        JLabel lblTituloTabla = new JLabel("Alertas Activas: Productos con Stock Bajo o Agotado");
        lblTituloTabla.setFont(new Font("Segoe UI", Font.BOLD, 14));
        zonaAlertas.add(lblTituloTabla, BorderLayout.NORTH);

        String[] columnas = {"Codigo", "Producto", "Categoria", "Stock Actual", "Stock Minimo", "Pedir Sugerido", "Proveedor", "Estado"};
        modeloAlertas = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaAlertas = new JTable(modeloAlertas);
        tablaAlertas.setRowHeight(26);
        tablaAlertas.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tablaAlertas.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaAlertas.getColumnModel().getColumn(7).setCellRenderer(new RenderizadorEstadoStock());

        zonaAlertas.add(new JScrollPane(tablaAlertas), BorderLayout.CENTER);
        add(zonaAlertas, BorderLayout.SOUTH);

        actualizarDatos();
    }

    private JPanel crearTarjetaKpi(String titulo, JLabel lblValor, Color acento) {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, acento),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(71, 85, 105, 100), 1),
                        BorderFactory.createEmptyBorder(12, 14, 12, 14)
                )
        ));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTitulo.setForeground(new Color(148, 163, 184));

        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblValor.setForeground(acento);

        card.add(lblTitulo, BorderLayout.NORTH);
        card.add(lblValor, BorderLayout.CENTER);
        return card;
    }

    private JPanel envolverTarjetaGrafico(String titulo, JPanel contenido) {
        JPanel card = new JPanel(new BorderLayout(6, 6));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(71, 85, 105, 110), 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        JLabel lbl = new JLabel(titulo);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        card.add(lbl, BorderLayout.NORTH);
        card.add(contenido, BorderLayout.CENTER);
        return card;
    }

    public void actualizarDatos() {
        int totalProd = gestor.getCantidadProductos();
        int totalUnidades = gestor.calcularTotalUnidadesEnStock();
        int alertas = gestor.contarProductosStockBajo() + gestor.contarProductosAgotados();
        double valorTotal = gestor.calcularValorTotalInventario();

        lblTotalProductos.setText(String.valueOf(totalProd));
        lblTotalUnidades.setText(String.valueOf(totalUnidades));
        lblAlertasCriticas.setText(String.valueOf(alertas));
        lblValorInventario.setText(Validador.formatearMoneda(valorTotal));

        modeloAlertas.setRowCount(0);
        Producto[] faltantes = gestor.obtenerProductosFaltantes();
        for (int i = 0; i < faltantes.length; i++) {
            Producto p = faltantes[i];
            modeloAlertas.addRow(new Object[]{
                    p.getCodigo(),
                    p.getNombre(),
                    p.getCategoria(),
                    p.getStock(),
                    p.getStockMinimo(),
                    p.calcularCantidadSugeridaPedido(),
                    p.getProveedor(),
                    p.obtenerEstadoStock()
            });
        }

        panelBarras.repaint();
        panelDona.repaint();
    }

    public void generarYMostrarReporte() {
        try {
            String contenido = GeneradorReportes.generarReporteFaltantes(gestor);
            JTextArea area = new JTextArea(contenido, 20, 78);
            area.setFont(new Font("Consolas", Font.PLAIN, 12));
            area.setEditable(false);
            JScrollPane scroll = new JScrollPane(area);

            JOptionPane.showMessageDialog(
                    this,
                    scroll,
                    "Reporte guardado en " + GestorArchivos.ARCHIVO_REPORTE_FALTANTES,
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error al generar reporte: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Grafico de barras simple dibujado con Java2D (Graphics2D).
     * Muestra hasta 7 productos con menor stock comparando Stock Actual vs Stock Minimo.
     */
    private class GraficoStockBarrasPanel extends JPanel {

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color textoColor = UIManager.getColor("Label.foreground");
            if (textoColor == null) {
                textoColor = Color.LIGHT_GRAY;
            }
            Color gridColor = new Color(148, 163, 184, 65);

            Producto[] todos = gestor.obtenerProductos();
            if (todos.length == 0) {
                g2.setColor(textoColor);
                g2.setFont(new Font("Segoe UI", Font.ITALIC, 13));
                g2.drawString("No hay productos registrados para graficar.", 20, getHeight() / 2);
                g2.dispose();
                return;
            }

            gestor.ordenarProductos(todos, GestorInventario.ORDEN_STOCK_ASC);
            int limite = Math.min(todos.length, 7);

            int maxValor = 10;
            for (int i = 0; i < limite; i++) {
                if (todos[i].getStock() > maxValor) {
                    maxValor = todos[i].getStock();
                }
                if (todos[i].getStockMinimo() > maxValor) {
                    maxValor = todos[i].getStockMinimo();
                }
            }
            maxValor = ((maxValor / 5) + 1) * 5;

            int margenIzq = 42;
            int margenDer = 16;
            int margenSup = 26;
            int margenInf = 48;
            int anchoGraf = getWidth() - margenIzq - margenDer;
            int altoGraf = getHeight() - margenSup - margenInf;

            if (anchoGraf <= 40 || altoGraf <= 40) {
                g2.dispose();
                return;
            }

            // Leyenda superior
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            dibujarItemLeyenda(g2, margenIzq, 12, new Color(16, 185, 129), "Optimo");
            dibujarItemLeyenda(g2, margenIzq + 75, 12, new Color(245, 158, 11), "Stock Bajo");
            dibujarItemLeyenda(g2, margenIzq + 165, 12, new Color(239, 68, 68), "Agotado");
            dibujarItemLeyenda(g2, margenIzq + 245, 12, new Color(96, 165, 250), "Linea Minimo");

            // Lineas horizontales de guia
            int divisiones = 4;
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            for (int d = 0; d <= divisiones; d++) {
                int y = margenSup + altoGraf - (d * altoGraf / divisiones);
                int valorEje = d * maxValor / divisiones;
                g2.setColor(gridColor);
                g2.drawLine(margenIzq, y, margenIzq + anchoGraf, y);
                g2.setColor(new Color(148, 163, 184));
                g2.drawString(String.valueOf(valorEje), 8, y + 4);
            }

            // Barras por producto
            int espacioGrupo = anchoGraf / limite;
            int anchoBarra = Math.max(18, Math.min(42, espacioGrupo - 18));

            for (int i = 0; i < limite; i++) {
                Producto p = todos[i];
                int centroX = margenIzq + i * espacioGrupo + espacioGrupo / 2;
                int xBarra = centroX - anchoBarra / 2;

                int altoBarra = (int) Math.round((p.getStock() * 1.0 / maxValor) * altoGraf);
                int yBarra = margenSup + altoGraf - altoBarra;

                Color colorBarra;
                if (p.estaAgotado()) {
                    colorBarra = new Color(239, 68, 68);
                } else if (p.necesitaReposicion()) {
                    colorBarra = new Color(245, 158, 11);
                } else {
                    colorBarra = new Color(16, 185, 129);
                }

                g2.setColor(colorBarra);
                if (altoBarra > 0) {
                    g2.fillRoundRect(xBarra, yBarra, anchoBarra, altoBarra, 6, 6);
                } else {
                    g2.fillRect(xBarra, margenSup + altoGraf - 3, anchoBarra, 3);
                }

                // Marca de stock minimo
                int altoMin = (int) Math.round((p.getStockMinimo() * 1.0 / maxValor) * altoGraf);
                int yMin = margenSup + altoGraf - altoMin;
                g2.setColor(new Color(96, 165, 250));
                g2.setStroke(new BasicStroke(2.2f));
                g2.drawLine(xBarra - 4, yMin, xBarra + anchoBarra + 4, yMin);
                g2.setStroke(new BasicStroke(1f));

                // Valor sobre barra
                g2.setColor(textoColor);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                String valTxt = String.valueOf(p.getStock());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(valTxt, centroX - fm.stringWidth(valTxt) / 2, Math.max(margenSup + 10, yBarra - 5));

                // Etiqueta inferior (codigo + nombre corto)
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                String nombreCorto = p.getNombre().length() > 9 ? p.getNombre().substring(0, 8) + "." : p.getNombre();
                FontMetrics fm2 = g2.getFontMetrics();
                g2.drawString(nombreCorto, centroX - fm2.stringWidth(nombreCorto) / 2, margenSup + altoGraf + 16);
                g2.setColor(new Color(148, 163, 184));
                g2.drawString(p.getCodigo(), centroX - fm2.stringWidth(p.getCodigo()) / 2, margenSup + altoGraf + 30);
            }

            g2.dispose();
        }

        private void dibujarItemLeyenda(Graphics2D g2, int x, int y, Color color, String texto) {
            g2.setColor(color);
            g2.fillRoundRect(x, y - 8, 10, 10, 3, 3);
            g2.setColor(new Color(148, 163, 184));
            g2.drawString(texto, x + 14, y + 1);
        }
    }

    /**
     * Grafico circular (dona) simple dibujado con Java2D (Graphics2D).
     * Muestra la distribucion porcentual de unidades por categoria.
     */
    private class GraficoCategoriasDonaPanel extends JPanel {

        private final Color[] PALETA = {
                new Color(59, 130, 246),
                new Color(16, 185, 129),
                new Color(245, 158, 11),
                new Color(168, 85, 247),
                new Color(236, 72, 153),
                new Color(20, 184, 166)
        };

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color textoColor = UIManager.getColor("Label.foreground");
            if (textoColor == null) {
                textoColor = Color.LIGHT_GRAY;
            }
            Color fondoPanel = getBackground();

            int[] totales = gestor.calcularStockPorCategoria();
            int suma = 0;
            for (int i = 0; i < totales.length; i++) {
                suma += totales[i];
            }

            if (suma <= 0) {
                g2.setColor(textoColor);
                g2.setFont(new Font("Segoe UI", Font.ITALIC, 13));
                g2.drawString("Sin unidades registradas en inventario.", 20, getHeight() / 2);
                g2.dispose();
                return;
            }

            int diametro = Math.min(getHeight() - 36, (int) (getWidth() * 0.48));
            diametro = Math.max(110, diametro);
            int xCirc = 24;
            int yCirc = (getHeight() - diametro) / 2;

            double anguloActual = 90.0;
            for (int i = 0; i < totales.length; i++) {
                if (totales[i] <= 0) {
                    continue;
                }
                double barrido = (totales[i] * 360.0) / suma;
                g2.setColor(PALETA[i % PALETA.length]);
                g2.fillArc(xCirc, yCirc, diametro, diametro, (int) Math.round(anguloActual), (int) Math.ceil(barrido));
                anguloActual += barrido;
            }

            // Agujero central para estilo dona
            int hueco = (int) (diametro * 0.54);
            int xHueco = xCirc + (diametro - hueco) / 2;
            int yHueco = yCirc + (diametro - hueco) / 2;
            g2.setColor(fondoPanel);
            g2.fillOval(xHueco, yHueco, hueco, hueco);

            // Texto central de la dona
            g2.setColor(textoColor);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
            String totalStr = String.valueOf(suma);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(totalStr, xCirc + (diametro - fm.stringWidth(totalStr)) / 2, yCirc + diametro / 2 + 2);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g2.setColor(new Color(148, 163, 184));
            String lblUnid = "unidades";
            FontMetrics fmSub = g2.getFontMetrics();
            g2.drawString(lblUnid, xCirc + (diametro - fmSub.stringWidth(lblUnid)) / 2, yCirc + diametro / 2 + 18);

            // Leyenda lateral derecha
            int xLeyenda = xCirc + diametro + 28;
            int yLeyenda = Math.max(26, yCirc + 12);

            for (int i = 0; i < GestorInventario.CATEGORIAS.length; i++) {
                double pct = (totales[i] * 100.0) / suma;
                g2.setColor(PALETA[i % PALETA.length]);
                g2.fillRoundRect(xLeyenda, yLeyenda - 10, 12, 12, 4, 4);

                g2.setColor(textoColor);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                g2.drawString(GestorInventario.CATEGORIAS[i], xLeyenda + 18, yLeyenda);

                g2.setColor(new Color(148, 163, 184));
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                String detalle = String.format("%d uds (%.1f%%)", totales[i], pct);
                g2.drawString(detalle, xLeyenda + 18, yLeyenda + 14);

                yLeyenda += 34;
            }

            g2.dispose();
        }
    }

    /**
     * Colorea la celda del estado de stock en la tabla de alertas.
     */
    private static class RenderizadorEstadoStock extends DefaultTableCellRenderer {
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
