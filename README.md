# Inventario de Productos — Taller de Programación (UTP)

Aplicación sencilla de escritorio en **Java Swing** usando únicamente los temas del sílabo de Taller de Programación UTP: **POO, arreglos unidimensionales, bucles, condicionales, cadenas, manejo de excepciones y archivos de texto (`File`)**.

## Funciones incluidas

1. **Acceso con clave** (clave inicial por defecto: `1234`, guardada en `data/clave.txt`).
2. **Crear nuevos productos:** registra `Nombre`, `Descripción`, `Proveedor` y `Tipo` en el arreglo `Producto[100]`.
3. **Consultar y editar productos:** busca productos por nombre en el arreglo, selecciona uno y actualiza sus datos.
4. **Gestionar Inventario:** muestra todos los productos agregados en tabla, permite añadir/quitar stock y **eliminar productos** del arreglo.
5. **Cambiar clave:** valida la clave actual y guarda la nueva clave en `data/clave.txt`.
6. **Salir:** guarda los cambios en `data/inventario_productos.txt` y cierra la aplicación.

## Estructura del proyecto

```text
APP-INVENTARIO/
├── data/
│   ├── inventario_productos.txt    (Productos separados por ";")
│   └── clave.txt                   (Clave de acceso del sistema)
├── docs/
│   ├── Diagrama_Casos_De_Uso.png
│   ├── Diagrama_Clases_UML.png
│   └── Manual_Usuario_Mockups.pdf
├── src/
│   ├── principal/
│   │   └── Main.java
│   ├── modelo/
│   │   └── Producto.java
│   ├── controlador/
│   │   └── GestorInventario.java
│   ├── util/
│   │   ├── GestorArchivos.java
│   │   └── Validador.java
│   └── vista/
│       ├── IconosSimples.java
│       ├── VentanaLogin.java
│       ├── VentanaPrincipal.java
│       ├── VentanaCrearProducto.java
│       ├── VentanaConsultarEditar.java
│       ├── VentanaGestionarInventario.java
│       └── VentanaCambiarClave.java
└── run.bat
```

## Cómo ejecutar

- **En Windows:** haz doble clic en `run.bat` (compila y abre el programa sin librerías externas).
- **En IntelliJ IDEA:** abre el proyecto y ejecuta `src/principal/Main.java`.
- **Clave inicial:** `1234`
