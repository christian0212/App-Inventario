package util;

/**
 * Utilidad de validacion y procesamiento de cadenas de texto.
 * Aplica los temas del silabo (Semanas 14 a 16): manipulacion de cadenas (String)
 * y manejo de excepciones (try-catch, throw IllegalArgumentException).
 */
public class Validador {

    /**
     * Valida que el codigo del producto no este vacio, no contenga punto y coma
     * y solo use letras, digitos o guiones.
     */
    public static String validarCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El codigo del producto es obligatorio.");
        }
        String limpio = codigo.trim().toUpperCase();
        if (limpio.length() < 3 || limpio.length() > 20) {
            throw new IllegalArgumentException("El codigo debe tener entre 3 y 20 caracteres.");
        }
        for (int i = 0; i < limpio.length(); i++) {
            char ch = limpio.charAt(i);
            if (!Character.isLetterOrDigit(ch) && ch != '-' && ch != '_') {
                throw new IllegalArgumentException(
                        "El codigo solo puede contener letras, numeros y guiones (ej. PROD-001).");
            }
        }
        return limpio;
    }

    /**
     * Valida que un campo de texto no este vacio y elimina el delimitador ';'.
     */
    public static String validarTexto(String texto, String nombreCampo) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' es obligatorio.");
        }
        return limpiarDelimitador(texto.trim());
    }

    /**
     * Reemplaza cualquier punto y coma para evitar corrupcion en los archivos .txt.
     */
    public static String limpiarDelimitador(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace(";", ",").replace("\r", " ").replace("\n", " ").trim();
    }

    /**
     * Convierte una cadena a entero >= 0 capturando NumberFormatException.
     */
    public static int validarEnteroNoNegativo(String texto, String nombreCampo) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' es obligatorio.");
        }
        try {
            int valor = Integer.parseInt(texto.trim());
            if (valor < 0) {
                throw new IllegalArgumentException("El campo '" + nombreCampo + "' no puede ser negativo.");
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' debe ser un numero entero valido.");
        }
    }

    /**
     * Convierte una cadena a entero > 0 capturando NumberFormatException.
     */
    public static int validarEnteroPositivo(String texto, String nombreCampo) {
        int valor = validarEnteroNoNegativo(texto, nombreCampo);
        if (valor <= 0) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' debe ser mayor que cero.");
        }
        return valor;
    }

    /**
     * Convierte una cadena a decimal > 0 aceptando punto o coma decimal.
     */
    public static double validarDecimalPositivo(String texto, String nombreCampo) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' es obligatorio.");
        }
        String normalizado = texto.trim().replace(",", ".");
        try {
            double valor = Double.parseDouble(normalizado);
            if (valor <= 0) {
                throw new IllegalArgumentException("El campo '" + nombreCampo + "' debe ser mayor que cero.");
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' debe ser un numero decimal valido.");
        }
    }

    /**
     * Valida un RUC peruano de 11 digitos numericos que inicie con 10 o 20.
     */
    public static String validarRuc(String ruc) {
        if (ruc == null || ruc.trim().isEmpty()) {
            throw new IllegalArgumentException("El RUC del proveedor es obligatorio.");
        }
        String limpio = ruc.trim();
        if (limpio.length() != 11 || !esSoloDigitos(limpio)) {
            throw new IllegalArgumentException("El RUC debe tener exactamente 11 digitos numericos.");
        }
        if (!limpio.startsWith("10") && !limpio.startsWith("20")) {
            throw new IllegalArgumentException("El RUC debe comenzar con 10 o 20.");
        }
        return limpio;
    }

    /**
     * Valida un telefono celular peruano de 9 digitos.
     */
    public static String validarTelefono(String telefono) {
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new IllegalArgumentException("El telefono es obligatorio.");
        }
        String limpio = telefono.trim();
        if (limpio.length() != 9 || !esSoloDigitos(limpio)) {
            throw new IllegalArgumentException("El telefono debe tener exactamente 9 digitos.");
        }
        return limpio;
    }

    /**
     * Valida el formato basico de un correo electronico usando metodos de String.
     */
    public static String validarCorreo(String correo) {
        if (correo == null || correo.trim().isEmpty()) {
            throw new IllegalArgumentException("El correo electronico es obligatorio.");
        }
        String limpio = correo.trim();
        int arroba = limpio.indexOf('@');
        int punto = limpio.lastIndexOf('.');
        if (arroba <= 0 || punto <= arroba + 1 || punto >= limpio.length() - 1 || limpio.contains(" ")) {
            throw new IllegalArgumentException("Ingrese un correo electronico valido (ej. ventas@empresa.pe).");
        }
        return limpio;
    }

    public static boolean esSoloDigitos(String texto) {
        if (texto == null || texto.isEmpty()) {
            return false;
        }
        for (int i = 0; i < texto.length(); i++) {
            if (!Character.isDigit(texto.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public static String formatearMoneda(double monto) {
        return String.format("S/ %.2f", monto);
    }
}
