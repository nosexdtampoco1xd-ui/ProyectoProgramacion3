-- Datos semilla para inventariodb
USE `inventariodb`;

-- Categorías
INSERT INTO `Categoria` (`idCategoria`, `descripcion`, `habilitada`) VALUES
(1, 'Electrónica y Cómputo', 1),
(2, 'Abarrotes y Alimentos', 1),
(3, 'Artículos de Limpieza', 1);

-- Empleados
INSERT INTO `Empleado` (`idEmpleado`, `nombre`, `fechaNacimiento`, `sexo`) VALUES
(1, 'Carlos Mendoza', '1990-05-15', 'M'),
(2, 'Ana Gómez', '1995-10-22', 'F');

-- Productos
INSERT INTO `Producto` (`idProducto`, `nombre`, `precioCompra`, `codigoBarras`, `stock`, `habilitado`, `idCategoria`, `precioVenta`) VALUES
(1, 'Laptop Dell Inspiron 15', 9500.00, '7501234567890', 15, 1, 1, 13999.00),
(2, 'Mouse Inalámbrico Logitech', 150.00, '7509876543210', 50, 1, 1, 299.00),
(3, 'Café Soluble Clásico 200g', 65.00, '7501112223334', 100, 1, 2, 95.00),
(4, 'Detergente Multiusos 1L', 28.00, '7504445556667', 60, 1, 3, 45.00);

-- Compra inicial para abastecer inventario
INSERT INTO `Compra` (`idCompra`, `fecha`, `total`, `idEmpleado`) VALUES
(1, '2026-11-01', 31500.00, 1);

INSERT INTO `DetalleCompra` (`idDetalleCompra`, `precioCompra`, `cantidad`, `idCompra`, `idProducto`) VALUES
(1, 9500.00, 3, 1, 1),
(2, 150.00, 20, 1, 2);

-- Venta registrada
INSERT INTO `Venta` (`idVenta`, `fecha`, `idEmpleado`, `total`) VALUES
(1, '2026-11-15 11:30:00', 2, 14298.00);

INSERT INTO `DetalleVenta` (`idDetalleVenta`, `idVenta`, `idProducto`, `precioVenta`, `cantidad`) VALUES
(1, 1, 1, 13999.00, 1),
(2, 1, 2, 299.00, 1);
