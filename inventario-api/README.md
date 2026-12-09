# 🛒 API REST InventarioDB (Punto de Venta y Control de Inventario)

> **Servicio Web RESTful desarrollado con Java 17, Spring Boot 3, Spring Data JPA y MySQL.**  
> Diseñado especialmente con fines académicos y didácticos para la enseñanza de Programación Orientada a Objetos, Arquitectura en Capas, Transacciones Atómicas (ACID) y Relaciones Maestro-Detalle.

---

## 📋 Tabla de Contenidos
1. [Descripción del Proyecto](#-descripción-del-proyecto)
2. [Características Destacadas para Docencia](#-características-destacadas-para-docencia)
3. [Arquitectura del Proyecto (Estructura de Capas)](#-arquitectura-del-proyecto-estructura-de-capas)
4. [Mapeo de Tipos Especiales (JPA Converters)](#-mapeo-de-tipos-especiales-jpa-converters)
5. [Modelo de Base de Datos](#-modelo-de-base-de-datos)
6. [Configuración y Requisitos](#-configuración-y-requisitos)
7. [Cómo Ejecutar el Proyecto](#-cómo-ejecutar-el-proyecto)
8. [Documentación Interactiva (Swagger UI)](#-documentación-interactiva-swagger-ui)
9. [Catálogo de Endpoints REST](#-catálogo-de-endpoints-rest)
10. [Pruebas con Postman y HTTP Client](#-pruebas-con-postman-y-http-client)
11. [Retos y Ejercicios Didácticos para Alumnos](#-retos-y-ejercicios-didácticos-para-alumnos)

---

## 🎯 Descripción del Proyecto

Este servicio web implementa la lógica completa de un sistema de Punto de Venta (POS) y Gestión de Almacén para el esquema `inventariodb`:
- **Categorías de Productos**: Catálogo activo/inactivo.
- **Productos e Inventario**: Control de existencias (stock), precio de compra, precio de venta, búsqueda por código de barras y alertas de stock bajo.
- **Personal / Empleados**: Registro del personal responsable de compras y ventas.
- **Módulo de Ventas (Salida de Almacén)**: Registro transaccional maestro-detalle donde al vender productos se valida disponibilidad y se descuenta el stock atómicamente.
- **Módulo de Compras (Entrada de Almacén)**: Registro de abastecimiento donde al comprar productos se incrementa el inventario y se actualiza el costo.

---

## 💡 Características Destacadas para Docencia

1. **Transaccionalidad Atómica (`@Transactional`)**:
   - En una venta, si uno de los 5 productos solicitados no tiene stock suficiente, toda la operación se revierte (Rollback) lanzando una excepción personalizada `InsufficientStockException`.
2. **Relaciones Maestro-Detalle**:
   - Mapeo bidireccional `@OneToMany` y `@ManyToOne` con `CascadeType.ALL` y `orphanRemoval = true`, permitiendo crear una venta completa con todos sus renglones en una sola petición JSON.
3. **Mapeadores de Tipos JPA (`AttributeConverter`)**:
   - El script SQL de MySQL Workbench definió las columnas `habilitada`, `habilitado` y `sexo` como tipo `BLOB`. En lugar de forzar a los alumnos a manipular arreglos de bytes en sus modelos, se implementaron conversores automáticos (`BooleanToBlobConverter` y `StringToBlobConverter`), exponiendo propiedades limpias `Boolean` y `String` en la API JSON.

---

## 🏗 Arquitectura del Proyecto (Estructura de Capas)

```
inventario-api/
├── pom.xml                                      # Spring Boot 3.2.5, JPA, MySQL, Swagger
├── mvnw / mvnw.cmd / .mvn                       # Wrapper de Maven
├── requests.http                                # Peticiones listas para ejecutar en IntelliJ / VS Code
├── inventario-api.postman_collection.json       # Colección exportada para Postman
├── README.md                                    # Guía detallada
└── src/
    ├── main/
    │   ├── java/com/inventario/api/
    │   │   ├── InventarioApiApplication.java    # Clase principal Spring Boot
    │   │   ├── converter/                       # JPA AttributeConverters para columnas BLOB
    │   │   │   ├── BooleanToBlobConverter.java
    │   │   │   └── StringToBlobConverter.java
    │   │   ├── entity/                          # Entidades JPA
    │   │   │   ├── Categoria.java
    │   │   │   ├── Producto.java
    │   │   │   ├── Empleado.java
    │   │   │   ├── Venta.java
    │   │   │   ├── DetalleVenta.java
    │   │   │   ├── Compra.java
    │   │   │   └── DetalleCompra.java
    │   │   ├── dto/                             # Payloads limpios de petición
    │   │   │   ├── ProductoRequest.java
    │   │   │   ├── VentaRequest.java
    │   │   │   ├── DetalleVentaRequest.java
    │   │   │   ├── CompraRequest.java
    │   │   │   └── DetalleCompraRequest.java
    │   │   ├── repository/                      # Repositorios JPA
    │   │   │   ├── CategoriaRepository.java
    │   │   │   ├── ProductoRepository.java
    │   │   │   ├── EmpleadoRepository.java
    │   │   │   ├── VentaRepository.java
    │   │   │   ├── DetalleVentaRepository.java
    │   │   │   ├── CompraRepository.java
    │   │   │   └── DetalleCompraRepository.java
    │   │   ├── service/                         # Lógica de Negocio
    │   │   │   ├── CategoriaService.java (impl/CategoriaServiceImpl.java)
    │   │   │   ├── ProductoService.java  (impl/ProductoServiceImpl.java)
    │   │   │   ├── EmpleadoService.java  (impl/EmpleadoServiceImpl.java)
    │   │   │   ├── VentaService.java     (impl/VentaServiceImpl.java)
    │   │   │   └── CompraService.java    (impl/CompraServiceImpl.java)
    │   │   ├── controller/                      # Controladores REST con OpenAPI
    │   │   │   ├── CategoriaController.java  (/api/categorias)
    │   │   │   ├── ProductoController.java   (/api/productos)
    │   │   │   ├── EmpleadoController.java   (/api/empleados)
    │   │   │   ├── VentaController.java      (/api/ventas)
    │   │   │   └── CompraController.java     (/api/compras)
    │   │   ├── exception/                       # Manejo global de excepciones
    │   │   │   ├── ResourceNotFoundException.java
    │   │   │   ├── BadRequestException.java
    │   │   │   ├── InsufficientStockException.java
    │   │   │   ├── ErrorDetails.java
    │   │   │   └── GlobalExceptionHandler.java
    │   │   └── config/                          # Configuración CORS y OpenAPI
    │   │       ├── CorsConfig.java
    │   │       └── OpenApiConfig.java
    │   └── resources/
    │       ├── application.properties           # Puerto 8081, credenciales MySQL y JPA
    │       └── db/
    │           ├── schema.sql                   # DDL original
    │           └── data-seed.sql                # Datos de prueba para iniciar
    └── test/
        └── java/com/inventario/api/
```

---

## 🗄 Modelo de Base de Datos

Relaciones del esquema `inventariodb`:
- `Categoria` **(1 : N)** `Producto`
- `Empleado` **(1 : N)** `Venta`
- `Empleado` **(1 : N)** `Compra`
- `Venta` **(1 : N)** `DetalleVenta` **(N : 1)** `Producto`
- `Compra` **(1 : N)** `DetalleCompra` **(N : 1)** `Producto`

---

## ⚙️ Configuración y Requisitos

- **Java JDK 17 o superior**.
- **MySQL 8.x** escuchando en el puerto `3306`.
- El servicio está configurado en el puerto **`8081`** en [application.properties](file:///d:/Estudios/workspace/inventario-api/src/main/resources/application.properties) para que puedas tener ejecutando simultáneamente `invernadero-api` (puerto 8080) e `inventario-api` (puerto 8081) sin conflicto de puertos.

Para inicializar la base de datos:
```sql
source src/main/resources/db/schema.sql;
source src/main/resources/db/data-seed.sql;
```

---

## 🚀 Cómo Ejecutar el Proyecto

Desde la consola en `d:\Estudios\workspace\inventario-api`:
```powershell
.\mvnw.cmd spring-boot:run
```

*O ábrelo en IntelliJ IDEA / VS Code / Eclipse y ejecuta la clase `InventarioApiApplication.java`.*

---

## 📖 Documentación Interactiva (Swagger UI)

Una vez iniciado el servidor, accede a:

👉 **[http://localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html)**

---

## 📡 Catálogo de Endpoints REST

### 1. Categorías (`/api/categorias`)
| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/categorias` | Listar todas |
| `GET` | `/api/categorias/habilitadas` | Listar solo activas |
| `GET` | `/api/categorias/{id}` | Buscar por ID |
| `POST` | `/api/categorias` | Registrar categoría |
| `PUT` | `/api/categorias/{id}` | Actualizar categoría |
| `PATCH`| `/api/categorias/{id}/toggle` | Alternar estado habilitada/deshabilitada |
| `DELETE`| `/api/categorias/{id}` | Eliminar categoría |
| `GET` | `/api/categorias/buscar?descripcion=...` | Búsqueda por texto |

### 2. Productos e Inventario (`/api/productos`)
| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/productos` | Listar todos |
| `GET` | `/api/productos/habilitados` | Listar solo disponibles para venta |
| `GET` | `/api/productos/{id}` | Buscar por ID |
| `GET` | `/api/productos/codigo/{codigoBarras}` | Búsqueda por código de barras (lector óptico) |
| `GET` | `/api/productos/categoria/{idCategoria}` | Filtrar por categoría |
| `GET` | `/api/productos/bajo-stock?limite=10` | Alerta de productos con existencias críticas |
| `POST` | `/api/productos` | Registrar nuevo producto |
| `PUT` | `/api/productos/{id}` | Actualizar datos y precios |
| `PATCH`| `/api/productos/{id}/toggle` | Activar / Desactivar producto |
| `DELETE`| `/api/productos/{id}` | Eliminar producto |
| `GET` | `/api/productos/buscar?nombre=...` | Buscar por nombre |

### 3. Empleados (`/api/empleados`)
| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/empleados` | Listar personal |
| `GET` | `/api/empleados/{id}` | Buscar por ID |
| `POST` | `/api/empleados` | Registrar empleado |
| `PUT` | `/api/empleados/{id}` | Actualizar datos de empleado |
| `DELETE`| `/api/empleados/{id}` | Eliminar empleado |

### 4. Ventas / Punto de Venta (`/api/ventas`)
| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/ventas` | Historial general de ventas con renglones |
| `GET` | `/api/ventas/{id}` | Detalle de un ticket de venta |
| `GET` | `/api/ventas/empleado/{idEmpleado}` | Ventas cobradas por un empleado |
| `GET` | `/api/ventas/rango?inicio=...&fin=...` | Ventas en un rango de fechas |
| `POST` | `/api/ventas` | **Cobrar venta**: Valida stock, descuenta inventario y calcula total |
| `DELETE`| `/api/ventas/{id}` | Cancelar venta (reintegra el stock a almacén) |

#### Ejemplo de Payload para Crear Venta (`POST /api/ventas`):
```json
{
  "idEmpleado": 2,
  "detalles": [
    {
      "idProducto": 1,
      "cantidad": 1
    },
    {
      "idProducto": 2,
      "cantidad": 2
    }
  ]
}
```

### 5. Compras / Abastecimiento (`/api/compras`)
| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/compras` | Listar compras realizadas |
| `GET` | `/api/compras/{id}` | Detalle de compra por ID |
| `GET` | `/api/compras/empleado/{idEmpleado}` | Compras hechas por empleado |
| `GET` | `/api/compras/rango?inicio=...&fin=...` | Compras en un rango de fechas |
| `POST` | `/api/compras` | **Registrar compra**: Aumenta existencias en almacén |
| `DELETE`| `/api/compras/{id}` | Cancelar compra (revierte el stock ingresado) |

---

## 🧪 Pruebas con Postman y HTTP Client

1. **`requests.http`**: Permite ejecutar directamente todas las peticiones desde IntelliJ IDEA o VS Code con el botón play verde.
2. **`inventario-api.postman_collection.json`**: Colección completa para importar en Postman.

---

## 🎓 Retos y Ejercicios Didácticos para Alumnos

1. **Cálculo de Ganancia Neta**:
   - Crear un endpoint `GET /api/ventas/{id}/ganancia` que reste el costo (`precioCompra`) del precio cobrado (`precioVenta`) en cada renglón del detalle.
2. **Generación de Ticket en PDF o Texto Plano**:
   - Diseñar un endpoint `GET /api/ventas/{id}/ticket` que retorne el comprobante formateado listo para imprimir.
3. **Control de Descuentos o Promociones**:
   - Agregar a `DetalleVenta` un campo `porcentajeDescuento` y recalcular el subtotal aplicando la rebaja.
