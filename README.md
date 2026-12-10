# Sistema de Inventario de Bodega (`SistemaInventarioBodega`)

Aplicación de escritorio desarrollada 100% en **Java (Swing + Java2D)** alineada estrictamente al **Sílabo de Taller de Programación de la Universidad Tecnológica del Perú (UTP)**.

## Correspondencia con el Sílabo UTP

| Semanas | Temas del Sílabo | Implementación en el Proyecto |
| :--- | :--- | :--- |
| **Semanas 2 a 11** | Tipos de datos, operadores, condicionales (`if-else`, `switch`), bucles (`for`, `while`), contadores, acumuladores, **Arreglos 1D**, búsqueda lineal, ordenamiento Burbuja y **Arreglos 2D (Matrices)**. | `controlador.GestorInventario` (`Producto[200]`, `Movimiento[1000]`, `Proveedor[50]`), `controlador.MapaEstanteria` (`String[4][5]`) |
| **Semanas 12 y 13** | **Programación Orientada a Objetos (POO)**: clases, objetos, encapsulamiento (`private`), getters/setters, constantes y sobrecarga de constructores. | `modelo.Producto`, `modelo.Movimiento`, `modelo.Proveedor` |
| **Semanas 14 a 18** | Cadenas (`String`, `StringBuilder`), manejo de excepciones (`try-catch-finally`, `throw`) y persistencia de archivos de texto con **Clase `File`**, `BufferedReader` y `PrintWriter`. | `util.Validador`, `util.GestorArchivos`, `util.GeneradorReportes`, carpeta `data/*.txt` |
| **Interfaz Gráfica** | Java Swing, gráficos nativos simples con `Graphics2D` (barras y dona) y modo oscuro/claro con FlatLaf. | `principal.Main`, `vista.VentanaPrincipal` y 4 paneles |

## Estructura de Carpetas

```text
SistemaInventarioBodega/
├── data/                                 <-- Archivos de texto (Semana 18: Clase File)
│   ├── inventario_productos.txt          (Catálogo guardado separado por ";")
│   ├── historial_movimientos.txt         (Registro de entradas y salidas)
│   └── reporte_faltantes.txt             (Lista generada para el proveedor)
├── docs/                                 <-- Documentación y diseño (Para el informe)
│   ├── Diagrama_Casos_De_Uso.png
│   ├── Diagrama_Clases_UML.png
│   └── Manual_Usuario_Mockups.pdf
├── lib/                                  <-- Librería visual externa
│   └── flatlaf-3.5.4.jar                 (Diseño moderno y modo oscuro/claro en Swing)
├── src/                                  <-- Código fuente dividido en 5 paquetes
│   ├── principal/
│   │   └── Main.java
│   ├── modelo/                           <-- POO pura (Semanas 12 y 13)
│   │   ├── Producto.java
│   │   ├── Movimiento.java
│   │   └── Proveedor.java
│   ├── controlador/                      <-- Lógica, Arreglos 1D/2D y Bucles (Semanas 2 a 11)
│   │   ├── GestorInventario.java
│   │   └── MapaEstanteria.java
│   ├── util/                             <-- Cadenas, Excepciones y Archivos (Semanas 14 a 18)
│   │   ├── GestorArchivos.java
│   │   ├── Validador.java
│   │   └── GeneradorReportes.java
│   └── vista/                            <-- Interfaz Gráfica Swing + Gráficos Java2D
│       ├── VentanaPrincipal.java
│       ├── PanelDashboardAlertas.java
│       ├── PanelCatalogoProductos.java
│       ├── PanelRegistroMovimientos.java
│       └── PanelMapaAlmacen.java
└── run.bat                               <-- Compila y ejecuta en un clic (Windows)
```

## Cómo Ejecutar

### Opción 1: Un clic en Windows
Ejecuta `run.bat` (compila todo automáticamente y abre la aplicación con FlatLaf).

### Opción 2: Consola / Terminal
```bash
javac -encoding UTF-8 -d out/production/APP-INVENTARIO -cp "lib/*" src/modelo/*.java src/controlador/*.java src/util/*.java src/vista/*.java src/principal/*.java
java --enable-native-access=ALL-UNNAMED -cp "out/production/APP-INVENTARIO;lib/*" principal.Main
```

### Opción 3: IntelliJ IDEA
Abre la carpeta del proyecto y ejecuta `src/principal/Main.java`.
