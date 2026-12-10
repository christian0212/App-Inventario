package vista;

import javax.swing.Icon;
import javax.swing.ImageIcon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

// Clase sencilla que dibuja los iconos pequenos de los botones del menu principal
public class IconosSimples {

    // Icono verde con signo "+" para crear productos
    public static Icon crearIconoMas() {
        BufferedImage imagen = crearLienzo();
        Graphics2D g = prepararGrafico(imagen);

        g.setColor(new Color(34, 177, 76));
        g.fillOval(1, 1, 18, 18);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2.4f));
        g.drawLine(10, 5, 10, 15);
        g.drawLine(5, 10, 15, 10);

        g.dispose();
        return new ImageIcon(imagen);
    }

    // Icono de lupa azul para consultar y editar productos
    public static Icon crearIconoLupa() {
        BufferedImage imagen = crearLienzo();
        Graphics2D g = prepararGrafico(imagen);

        g.setColor(new Color(180, 215, 250));
        g.fillOval(2, 2, 11, 11);
        g.setColor(new Color(45, 105, 195));
        g.setStroke(new BasicStroke(2f));
        g.drawOval(2, 2, 11, 11);
        g.drawLine(11, 11, 17, 17);

        g.dispose();
        return new ImageIcon(imagen);
    }

    // Icono de llave/herramienta para gestionar inventario
    public static Icon crearIconoHerramienta() {
        BufferedImage imagen = crearLienzo();
        Graphics2D g = prepararGrafico(imagen);

        g.setColor(new Color(235, 150, 30));
        g.setStroke(new BasicStroke(2.6f));
        g.drawLine(4, 4, 16, 16);

        g.setColor(new Color(80, 130, 190));
        g.drawLine(15, 4, 5, 15);
        g.fillOval(13, 2, 6, 6);

        g.dispose();
        return new ImageIcon(imagen);
    }

    // Icono de escudo azul para cambiar clave
    public static Icon crearIconoEscudo() {
        BufferedImage imagen = crearLienzo();
        Graphics2D g = prepararGrafico(imagen);

        int[] puntosX = {10, 17, 16, 10, 4, 3};
        int[] puntosY = {2, 4, 12, 18, 12, 4};
        g.setColor(new Color(55, 125, 195));
        g.fillPolygon(puntosX, puntosY, 6);

        g.setColor(new Color(220, 238, 252));
        g.fillRect(10, 4, 6, 6);
        g.fillRect(4, 10, 6, 5);

        g.setColor(new Color(35, 85, 145));
        g.setStroke(new BasicStroke(1.4f));
        g.drawPolygon(puntosX, puntosY, 6);

        g.dispose();
        return new ImageIcon(imagen);
    }

    // Icono rojo de salida
    public static Icon crearIconoSalir() {
        BufferedImage imagen = crearLienzo();
        Graphics2D g = prepararGrafico(imagen);

        g.setColor(new Color(215, 50, 45));
        g.setStroke(new BasicStroke(2.4f));
        g.drawOval(2, 2, 16, 16);
        g.drawLine(5, 5, 15, 15);

        g.dispose();
        return new ImageIcon(imagen);
    }

    private static BufferedImage crearLienzo() {
        return new BufferedImage(20, 20, BufferedImage.TYPE_INT_ARGB);
    }

    private static Graphics2D prepararGrafico(BufferedImage imagen) {
        Graphics2D g = imagen.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return g;
    }
}
