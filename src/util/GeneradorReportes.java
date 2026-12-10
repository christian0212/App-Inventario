package util;

import controlador.GestorInventario;
import modelo.Producto;
import modelo.Proveedor;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Genera el reporte estructurado de productos faltantes para enviar a proveedores
 * y lo guarda en data/reporte_faltantes.txt.
 * Aplica StringBuilder (Semanas 14-15), excepciones y clase File (Semana 18).
 */
public class GeneradorReportes {

    /**
     * Construye el texto del reporte de faltantes usando StringBuilder y lo guarda en disco.
     */
    public static String generarReporteFaltantes(GestorInventario gestor) {
        GestorArchivos.asegurarCarpetaDatos();

        Producto[] faltantes = gestor.obtenerProductosFaltantes();
        String fechaEmision = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date());

        StringBuilder sb = new StringBuilder();
        sb.append("=====================================================================================\n");
        sb.append("                  SISTEMA DE INVENTARIO DE BODEGA - REPORTE DE FALTANTES             \n");
        sb.append("=====================================================================================\n");
        sb.append("Fecha de emision : ").append(fechaEmision).append("\n");
        sb.append("Total productos  : ").append(gestor.getCantidadProductos()).append("\n");
        sb.append("Productos criticos/agotados : ").append(faltantes.length).append("\n");
        sb.append("-------------------------------------------------------------------------------------\n");

        if (faltantes.length == 0) {
            sb.append("Excelente: No existen productos por debajo del stock minimo en este momento.\n");
        } else {
            sb.append(String.format("%-10s %-24s %-7s %-7s %-8s %-11s %-18s%n",
                    "CODIGO", "PRODUCTO", "STOCK", "MINIMO", "PEDIR", "SUBTOTAL", "PROVEEDOR"));
            sb.append("-------------------------------------------------------------------------------------\n");

            int totalUnidadesPedir = 0;
            double inversionEstimada = 0.0;

            for (int i = 0; i < faltantes.length; i++) {
                Producto p = faltantes[i];
                int pedir = p.calcularCantidadSugeridaPedido();
                double subtotal = pedir * p.getPrecio();
                totalUnidadesPedir += pedir;
                inversionEstimada += subtotal;

                String nombreCorto = recortarTexto(p.getNombre(), 23);
                String provCorto = recortarTexto(p.getProveedor(), 17);

                sb.append(String.format("%-10s %-24s %-7d %-7d %-8d S/ %8.2f %-18s%n",
                        p.getCodigo(), nombreCorto, p.getStock(), p.getStockMinimo(),
                        pedir, subtotal, provCorto));
            }

            sb.append("-------------------------------------------------------------------------------------\n");
            sb.append(String.format("TOTAL UNIDADES SUGERIDAS A PEDIR : %d unidades%n", totalUnidadesPedir));
            sb.append(String.format("INVERSION ESTIMADA DE REPOSICION : S/ %.2f%n", inversionEstimada));
            sb.append("-------------------------------------------------------------------------------------\n");
            sb.append("DATOS DE CONTACTO DE PROVEEDORES INVOLUCRADOS:\n");

            // Evita duplicar proveedores usando un arreglo auxiliar 1D
            String[] proveedoresImpresos = new String[faltantes.length];
            int cantidadImpresos = 0;

            for (int i = 0; i < faltantes.length; i++) {
                String nombreProv = faltantes[i].getProveedor();
                if (!contieneTexto(proveedoresImpresos, cantidadImpresos, nombreProv)) {
                    proveedoresImpresos[cantidadImpresos] = nombreProv;
                    cantidadImpresos++;

                    Proveedor prov = gestor.buscarProveedorPorNombre(nombreProv);
                    if (prov != null) {
                        sb.append("  * ").append(prov.getNombre())
                                .append(" | RUC: ").append(prov.getRuc())
                                .append(" | Tel: ").append(prov.getTelefono())
                                .append(" | Email: ").append(prov.getCorreo())
                                .append("\n");
                    } else {
                        sb.append("  * ").append(nombreProv).append("\n");
                    }
                }
            }
        }

        sb.append("=====================================================================================\n");
        String contenido = sb.toString();

        guardarTextoEnArchivo(GestorArchivos.ARCHIVO_REPORTE_FALTANTES, contenido);
        return contenido;
    }

    private static void guardarTextoEnArchivo(String ruta, String contenido) {
        File archivo = new File(ruta);
        PrintWriter escritor = null;
        try {
            escritor = new PrintWriter(new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8));
            escritor.print(contenido);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo guardar el reporte en " + ruta + ": " + e.getMessage(), e);
        } finally {
            if (escritor != null) {
                escritor.close();
            }
        }
    }

    private static boolean contieneTexto(String[] arreglo, int limite, String objetivo) {
        for (int i = 0; i < limite; i++) {
            if (arreglo[i] != null && arreglo[i].equalsIgnoreCase(objetivo)) {
                return true;
            }
        }
        return false;
    }

    private static String recortarTexto(String texto, int max) {
        if (texto == null) {
            return "";
        }
        if (texto.length() <= max) {
            return texto;
        }
        return texto.substring(0, max - 2) + "..";
    }
}
