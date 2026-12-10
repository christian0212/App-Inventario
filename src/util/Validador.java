package util;

// Clase de apoyo para validar textos y numeros antes de guardarlos
public class Validador {

    // Revisa si una cadena esta vacia o solo tiene espacios
    public static boolean estaVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    // Quita los punto y coma para que no rompan las columnas del archivo txt
    public static String limpiarTexto(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.trim().replace(";", ",");
    }

    // Convierte un texto a numero entero positivo usando try-catch
    public static int convertirAEnteroPositivo(String texto) {
        try {
            int numero = Integer.parseInt(texto.trim());
            if (numero > 0) {
                return numero;
            }
            return -1;
        } catch (NumberFormatException e) {
            // Si el usuario escribio letras o simbolos devolvemos -1
            return -1;
        }
    }
}
