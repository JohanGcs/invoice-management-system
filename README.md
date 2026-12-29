# 🧾 Sistema de Facturación — Aplicación de escritorio en Java

Aplicación de escritorio para pequeños negocios, desarrollada en **Java (Swing)**
con una **arquitectura por capas** (modelo, persistencia, servicio y vista).
Permite administrar un catálogo de productos, armar facturas con cantidades,
descuentos e IVA, emitirlas con numeración consecutiva, consultar el historial e
imprimir o exportar cada factura. Todo se guarda automáticamente en archivos de
texto y la interfaz tiene un diseño moderno propio.

> Proyecto académico — Programación orientada a objetos. Autor: **Johan Camilo Garavito Hormaza**.

![Panel de control](docs/capturas/inicio.png)

---

## ✨ Características

- **Panel de control** con indicadores de ventas totales, ventas del día,
  ticket promedio y tamaño del catálogo, ranking de productos más vendidos y
  últimas facturas.
- **Catálogo de productos**: registrar, editar y eliminar, con códigos
  consecutivos (`P-0001`), nombres únicos (sin distinguir mayúsculas ni
  tildes) y búsqueda en vivo.
- **Punto de venta**:
  - búsqueda del producto con teclado (flechas y Enter),
  - cantidades por línea (agrupa automáticamente el mismo producto),
  - edición de la cantidad en la tabla y eliminación de líneas,
  - datos del cliente (o "Consumidor final"),
  - descuento **fijo** o **porcentual**, validado en vivo,
  - tarifa de **IVA** colombiana: 0 %, 5 % o 19 %,
  - totales recalculados en tiempo real.
- **Facturas inmutables** con numeración consecutiva `FAC-000001`. Cada factura
  guarda una copia del nombre y precio del producto, así que editar el catálogo
  no altera facturas ya emitidas.
- **Historial** con búsqueda por número, cliente o documento, columnas
  ordenables y vista previa de cada factura.
- **Impresión y exportación a HTML** de cualquier factura, con los datos del
  negocio configurables.
- **Persistencia robusta**: escritura atómica (archivo temporal y renombrado),
  registros dañados que se omiten sin perder el resto y copia de respaldo
  automática del archivo afectado.
- **Dinero con `BigDecimal`** y redondeo comercial: sin errores de punto flotante.
- **Interfaz moderna** hecha a mano sobre Swing: barra lateral, tarjetas con
  sombra, botones animados, iconos vectoriales, campos con indicaciones, avisos
  flotantes y estados vacíos.
- **Atajos de teclado**: `Ctrl+1…4` (o `Alt+1…4`) para navegar, `Supr` para
  quitar o eliminar, `Enter` para agregar o guardar, `Esc` para cerrar diálogos.
- **Registro de eventos** en `datos/facturacion.log` y captura global de
  errores inesperados.
- **Suite de 32 pruebas** propia, sin librerías externas.

---

## 🖼️ Capturas

| Nueva factura | Historial |
|---|---|
| ![Nueva factura](docs/capturas/facturar.png) | ![Historial](docs/capturas/historial.png) |

| Productos | Factura emitida |
|---|---|
| ![Productos](docs/capturas/productos.png) | ![Factura](docs/capturas/dialogo.png) |

---

## 🧱 Arquitectura

La aplicación está organizada en capas. Cada capa solo depende de las capas
inferiores, y la vista nunca accede directamente a los archivos.

```
┌───────────────────────────────────────────────────────────────┐
│  vista            VentanaPrincipal, PanelInicio, PanelFacturacion,
│                   PanelHistorial, PanelProductos, DialogoFactura
│  vista.componentes  Sistema de diseño: Tema, BotonModerno, CampoTexto,
│                   PanelTarjeta, BarraLateral, Icono, Notificacion…
└──────────────────────────────┬────────────────────────────────┘
                               │ usa
┌──────────────────────────────▼────────────────────────────────┐
│  servicio         ServicioCatalogo, ServicioFacturacion,
│                   Estadisticas, ExportadorFactura, Empresa
│                   (casos de uso + avisos de cambio a la vista)
└──────────────────────────────┬────────────────────────────────┘
                               │ usa interfaces
┌──────────────────────────────▼────────────────────────────────┐
│  persistencia     RepositorioProductos / RepositorioFacturas
│                   ├─ …Archivo  (texto UTF-8, escritura atómica)
│                   └─ …Memoria  (para pruebas)
└──────────────────────────────┬────────────────────────────────┘
                               │
┌──────────────────────────────▼────────────────────────────────┐
│  modelo           Producto, Cliente, LineaFactura, Factura,
│                   BorradorFactura, Totales, TasaIva, Dinero
│  modelo.descuento Descuento (sellada): SinDescuento,
│                   DescuentoFijo, DescuentoPorcentual
└───────────────────────────────────────────────────────────────┘
          util: UtilTexto (normalización, números), Formato (moneda, fechas)
          principal: Aplicacion (punto de entrada y composición)
```

### Decisiones de diseño

- **Reglas de negocio en el modelo.** `Producto`, `Cliente`, `LineaFactura` y
  los descuentos validan sus datos al construirse, así ninguna capa puede crear
  un objeto inválido.
- **Factura inmutable + borrador mutable.** `BorradorFactura` se edita en
  pantalla; al emitir se genera una `Factura` inmutable con sus totales.
- **Interfaz sellada `Descuento`** con *Null Object* (`SinDescuento`): no hay
  `null` en los cálculos y la persistencia trata todas las variantes.
- **Repositorios detrás de interfaces** (inversión de dependencias): se puede
  cambiar el archivo de texto por una base de datos sin tocar servicios ni vista.
- **Patrón Observador** (`Notificador`): cuando el catálogo o el historial
  cambian, todas las pantallas se actualizan solas.
- **Reloj inyectable** en `ServicioFacturacion` para probar fechas y estadísticas.

### Estructura del proyecto

```
invoice-management-system/
├── src/
│   ├── modelo/              # Entidades y reglas de negocio
│   │   └── descuento/       # Tipos de descuento
│   ├── persistencia/        # Repositorios (archivo y memoria) y codificación
│   ├── servicio/            # Casos de uso, estadísticas y exportación HTML
│   ├── vista/               # Ventana principal y secciones
│   │   └── componentes/     # Sistema de diseño reutilizable
│   ├── util/                # Texto, números y formatos
│   └── principal/           # Punto de entrada (Aplicacion)
├── test/prueba/             # Pruebas sin dependencias externas
├── docs/capturas/           # Imágenes del README
├── dist/                    # JAR ejecutable + lanzador .bat
├── construir.ps1            # Compila, prueba y empaqueta
├── empresa.properties.ejemplo
└── README.md
```

---

## 🚀 Ejecución rápida (JAR)

Requiere **Java 17 o superior**.

1. Descarga la carpeta [`dist/`](dist/) (`Facturacion.jar` y `Facturacion.bat`).
2. Ejecuta:
   - **Windows:** doble clic en `Facturacion.bat`, o
   - **Consola:** desde `dist/`:
     ```bash
     java -jar Facturacion.jar
     ```
3. La primera vez se crea la carpeta `datos/` junto al JAR con un catálogo de
   ejemplo, listo para facturar.

### Datos del negocio

Copia [`empresa.properties.ejemplo`](empresa.properties.ejemplo) como
`datos/empresa.properties` y escribe el nombre, NIT, dirección, teléfono y
correo de tu negocio. Aparecerán en el encabezado de cada factura.

### Carpeta de datos

| Archivo                    | Contenido                                  |
|----------------------------|--------------------------------------------|
| `datos/productos.txt`      | Catálogo de productos                      |
| `datos/facturas.txt`       | Historial de facturas emitidas             |
| `datos/empresa.properties` | Datos del emisor (opcional)                |
| `datos/facturacion.log`    | Registro de eventos y errores              |

Para usar otra carpeta:
`java -Dfacturacion.datos=C:\MisFacturas -jar Facturacion.jar`

---

## 🛠️ Compilar desde el código

### Con el script (Windows)

```powershell
.\construir.ps1              # compila, ejecuta las pruebas y genera dist\Facturacion.jar
.\construir.ps1 -SinPruebas  # solo compila y empaqueta
```

### Manualmente

```bash
# 1. Compilar
javac -encoding UTF-8 -d build/classes $(find src -name "*.java")
#  En PowerShell:
#  javac -encoding UTF-8 -d build\classes (Get-ChildItem -Recurse -Filter *.java -Path src).FullName

# 2. Ejecutar (en Linux/macOS el separador de classpath es ":" y en Windows ";")
java -cp build/classes principal.Aplicacion

# 3. Generar el JAR
jar --create --file dist/Facturacion.jar --main-class principal.Aplicacion -C build/classes .
```

En IntelliJ IDEA basta con marcar `src` como *Sources Root*, `test` como
*Test Sources Root* y ejecutar `principal.Aplicacion`.

### Generar el JavaDoc

```bash
javadoc -encoding UTF-8 -charset UTF-8 -d JavaDoc -private $(find src -name "*.java")
```

---

## 🧮 Reglas de cálculo

```
subtotal      = Σ (precio unitario × cantidad)
descuento     = fijo:        mín(monto, subtotal)
                porcentual:  subtotal × % / 100      (0 < % ≤ 100)
base gravable = subtotal − descuento
IVA           = base gravable × tarifa (0 %, 5 % o 19 %)
total         = base gravable + IVA
```

Todos los importes se redondean a dos decimales con redondeo comercial
(`HALF_UP`). El total nunca es negativo.

Los precios y descuentos aceptan formatos como `12500`, `12.500`,
`$ 1.250.000`, `12.500,50` o `12,5`.

---

## 💾 Formato de los archivos

Texto UTF-8, un campo por tabulador. Tabuladores, saltos de línea y barras
invertidas dentro de los datos se escapan (`\t`, `\n`, `\\`).

```text
# productos.txt
P-0001	Café molido 500 g	18900.00

# facturas.txt
FACTURA	FAC-000001	2026-05-02T10:30:15	Ana Pérez	1020304050	PORCENTUAL	5.00	GENERAL
LINEA	P-0001	Café molido 500 g	18900.00	2
FIN
```

---

## 🧪 Pruebas

La suite está en `test/prueba/` y no usa librerías externas. Cubre reglas del
modelo, cálculo de totales, lectura de números, codificación de archivos,
persistencia (incluidos archivos dañados), servicios, estadísticas y el escape
de HTML en la exportación.

```powershell
javac -encoding UTF-8 -cp build\classes -d build\test (Get-ChildItem -Recurse -Filter *.java -Path test).FullName
java -cp "build\classes;build\test" prueba.EjecutarPruebas
```

Resultado esperado: `32 de 32 pruebas superadas.`

---

## 🎓 Aprendizajes

El proyecto pone en práctica:

- Interfaces gráficas con Swing y componentes propios dibujados con Java2D.
- Modelado de dominio orientado a objetos: encapsulación, inmutabilidad,
  herencia por interfaces selladas y polimorfismo en los tipos de descuento
  (fijo y porcentual).
- Arquitectura por capas e inversión de dependencias con repositorios.
- Patrones Observador y *Null Object*.
- Persistencia segura en archivos y manejo de errores.
- Pruebas automatizadas sin dependencias externas.

Para probarlo, ejecútalo en un entorno de escritorio gráfico: recorre el
catálogo, agrega productos a una factura y aplica cada tipo de descuento.

---

## 🧰 Tecnologías

- **Java 17+** (desarrollado y probado con JDK 21)
- **Swing / Java2D** para la interfaz y los iconos vectoriales
- **java.nio.file** para la persistencia en texto
- **java.util.logging** para el registro de eventos
- Sin dependencias externas ni gestor de construcción

---

## 👤 Autor

**Johan Camilo Garavito Hormaza**
Proyecto desarrollado con fines académicos.
