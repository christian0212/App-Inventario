# Inventario de Productos — Taller de Programación (UTP)

Aplicación de escritorio sencilla en **Java Swing** alineada al sílabo de Taller de Programación UTP: **POO, arreglos unidimensionales, bucles, condicionales, cadenas, manejo de excepciones y archivos de texto (`File`)**.

El código está dividido en clases cortas y fáciles de leer, donde cada clase cumple una sola función.

## Funciones incluidas

1. **Acceso con clave** (clave inicial por defecto: `1234`, guardada en `data/clave.txt`).
2. **Crear nuevos productos:** registra `Nombre`, `Descripción`, `Proveedor` y `Tipo` en el arreglo `Producto[100]`.
3. **Consultar y editar productos:** busca productos por nombre, selecciona de la tabla y actualiza sus datos.
4. **Gestionar Inventario:** lista todos los productos agregados, suma/resta unidades de stock y permite **eliminar productos**.
5. **Cambiar clave:** valida la clave actual y guarda la nueva clave en `data/clave.txt`.
6. **Salir:** guarda los cambios en `data/inventario_productos.txt` y cierra el sistema.

## Estructura ordenada (5 paquetes)

```text
APP-INVENTARIO/
├── data/
│   ├── inventario_productos.txt    (Productos separados por ";")
│   └── clave.txt                   (Clave de acceso)
├── docs/
│   ├── Diagrama_Casos_De_Uso.png
│   ├── Diagrama_Clases_UML.png
│   └── Manual_Usuario_Mockups.pdf
├── src/
│   ├── principal/
│   │   └── Main.java               (Arranque del sistema)
│   ├── modelo/                     (POO pura)
│   │   ├── Producto.java           (Datos de un producto)
│   │   └── Usuario.java            (Datos de acceso y clave)
│   ├── controlador/                (Arreglos y logica separada)
│   │   ├── GestorProductos.java    (Arreglo Producto[100]: crear, buscar, editar, borrar)
│   │   ├── GestorStock.java        (Sumar/restar unidades y total de stock)
│   │   └── GestorAcceso.java       (Verificar y cambiar la clave)
│   ├── util/                       (Validacion y archivos TXT)
│   │   ├── Validador.java          (Valida textos y numeros con try-catch)
│   │   ├── ArchivoProductos.java   (Lee y guarda inventario_productos.txt)
│   │   └── ArchivoClave.java       (Lee y guarda clave.txt)
│   └── vista/                      (Ventanas Swing clasicas)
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

- **En Windows:** doble clic en `run.bat`.
- **En IntelliJ IDEA:** abrir el proyecto y ejecutar `src/principal/Main.java`.
- **Clave inicial:** `1234`
