package com.inventario.api.service.impl;

import com.inventario.api.dto.DetalleVentaRequest;
import com.inventario.api.dto.VentaRequest;
import com.inventario.api.entity.DetalleVenta;
import com.inventario.api.entity.Empleado;
import com.inventario.api.entity.Producto;
import com.inventario.api.entity.Venta;
import com.inventario.api.exception.BadRequestException;
import com.inventario.api.exception.InsufficientStockException;
import com.inventario.api.exception.ResourceNotFoundException;
import com.inventario.api.repository.ProductoRepository;
import com.inventario.api.repository.VentaRepository;
import com.inventario.api.service.EmpleadoService;
import com.inventario.api.service.VentaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class VentaServiceImpl implements VentaService {

    private final VentaRepository ventaRepository;
    private final ProductoRepository productoRepository;
    private final EmpleadoService empleadoService;

    @Autowired
    public VentaServiceImpl(VentaRepository ventaRepository,
                            ProductoRepository productoRepository,
                            EmpleadoService empleadoService) {
        this.ventaRepository = ventaRepository;
        this.productoRepository = productoRepository;
        this.empleadoService = empleadoService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Venta> findAll() {
        return ventaRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Venta findById(Integer id) {
        return ventaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venta", "idVenta", id));
    }

    @Override
    @Transactional
    public Venta create(VentaRequest request) {
        Empleado empleado = empleadoService.findById(request.getIdEmpleado());

        Venta venta = new Venta();
        venta.setIdVenta(null);
        venta.setFecha(request.getFecha() != null ? request.getFecha() : LocalDateTime.now());
        venta.setEmpleado(empleado);

        double totalCalculado = 0.0;

        for (DetalleVentaRequest item : request.getDetalles()) {
            Producto producto = productoRepository.findById(item.getIdProducto())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto", "idProducto", item.getIdProducto()));

            if (!Boolean.TRUE.equals(producto.getHabilitado())) {
                throw new BadRequestException("El producto '" + producto.getNombre() + "' no está habilitado para la venta");
            }

            if (producto.getStock() < item.getCantidad()) {
                throw new InsufficientStockException(producto.getNombre(), producto.getStock(), item.getCantidad());
            }

            // Descontar inventario
            producto.setStock(producto.getStock() - item.getCantidad());
            productoRepository.save(producto);

            // Determinar precio de venta
            double precio = (item.getPrecioVenta() != null && item.getPrecioVenta() > 0)
                    ? item.getPrecioVenta()
                    : producto.getPrecioVenta();

            DetalleVenta detalle = new DetalleVenta();
            detalle.setProducto(producto);
            detalle.setPrecioVenta(precio);
            detalle.setCantidad(item.getCantidad());

            venta.addDetalle(detalle);
            totalCalculado += (precio * item.getCantidad());
        }

        venta.setTotal(totalCalculado);
        return ventaRepository.save(venta);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Venta venta = findById(id);
        // Al cancelar una venta, devolvemos el stock a los productos
        for (DetalleVenta detalle : venta.getDetalles()) {
            Producto p = detalle.getProducto();
            p.setStock(p.getStock() + detalle.getCantidad());
            productoRepository.save(p);
        }
        ventaRepository.delete(venta);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Venta> findByEmpleado(Integer idEmpleado) {
        empleadoService.findById(idEmpleado);
        return ventaRepository.findByEmpleadoIdEmpleado(idEmpleado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Venta> findByRangoFechas(LocalDateTime inicio, LocalDateTime fin) {
        return ventaRepository.findByFechaBetween(inicio, fin);
    }
}
