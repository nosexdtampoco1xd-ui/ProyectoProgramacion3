# 🛒 Inventario POS Web - Cliente Frontend

> **Aplicación Web para Punto de Venta (POS) y Gestión de Inventarios desarrollada con HTML5, CSS3 y JavaScript Moderno (Vanilla ES6+).**  
> Consume el servidor web RESTful de **Inventario API** (`http://localhost:8081/api`).

---

## 📋 Características

- **💳 Punto de Venta (POS)**:
  - Catálogo de productos disponibles con precios e indicadores de stock.
  - **Buscador interactivo y lector de código de barras**: Escribe o escanea un código de barras en el campo de texto y presiona `Enter` para agregar el producto inmediatamente al carrito.
  - Carrito / Ticket de cobro con control de cantidades (+ / -) y validación de stock disponible.
  - Cálculo automático de subtotal y total.
  - **Cobro de venta atómico**: Al cobrar, envía la transacción al backend y abre un modal con el ticket de venta en formato comprobante listo para imprimir.
- **📦 Control de Inventario y Productos**:
  - Listado completo de existencias.
  - Botón de filtro rápido para productos con existencias críticas (**Bajo Stock &le; 10**).
  - Modal para registrar y editar productos (código de barras, categoría, precios y stock inicial).
  - Alternador rápido de estado Habilitado / Inactivo con un solo clic (`PATCH /toggle`).
- **📥 Abastecimiento / Compras a Proveedores**:
  - Formulario para registrar compras de mercancía, aumentando las existencias en almacén y actualizando el costo.
- **📜 Historial de Ventas y Compras**:
  - Consulta de tickets emitidos con posibilidad de ver el desglose o cancelar ventas (lo cual devuelve automáticamente el stock al almacén).
- **📑 Catálogos**:
  - Gestión de categorías de producto y catálogo de empleados / cajeros.
- **🔔 Notificaciones y Conexión**:
  - Monitor del estado de la API (`http://localhost:8081/api`) en la barra lateral.
  - Alertas flotantes (Toasts) ante operaciones exitosas o errores de validación.

---

## 🚀 Cómo Ejecutar la Aplicación

No requiere instalaciones adicionales ni herramientas de construcción (`npm`, `webpack`, etc.).

### Opción 1: Directo en el Navegador
Haz doble clic sobre el archivo **`index.html`** o arrástralo a Google Chrome, Microsoft Edge o Firefox.

### Opción 2: Con Live Server (Recomendado en VS Code)
1. Abre la carpeta `inventario-web` en VS Code.
2. Da clic derecho en `index.html` y selecciona **Open with Live Server**.

### Opción 3: Con Python
Desde la terminal en `d:\Estudios\workspace\inventario-web`:
```powershell
python -m http.server 3001
```
Luego abre [http://localhost:3001](http://localhost:3001).

---

## ⚙️ Configuración del Backend

La URL del servicio REST está configurada en `js/api.js`:
```javascript
const API_BASE_URL = 'http://localhost:8081/api';
```
*Asegúrate de tener corriendo el proyecto `inventario-api` en el puerto 8081.*
