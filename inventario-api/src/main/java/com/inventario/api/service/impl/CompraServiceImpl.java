package com.inventario.api.service.impl;

import com.inventario.api.dto.CompraRequest;
import com.inventario.api.dto.DetalleCompraRequest;
import com.inventario.api.entity.Compra;
import com.inventario.api.entity.DetalleCompra;
import com.inventario.api.entity.Empleado;
import com.inventario.api.entity.Producto;
import com.inventario.api.exception.ResourceNotFoundException;
import com.inventario.api.repository.CompraRepository;
import com.inventario.api.repository.ProductoRepository;
import com.inventario.api.service.CompraService;
import com.inventario.api.service.EmpleadoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class CompraServiceImpl implements CompraService {

    private final CompraRepository compraRepository;
    private final ProductoRepository productoRepository;
    private final EmpleadoService empleadoService;

    @Autowired
    public CompraServiceImpl(CompraRepository compraRepository,
                             ProductoRepository productoRepository,
                             EmpleadoService empleadoService) {
        this.compraRepository = compraRepository;
        this.productoRepository = productoRepository;
        this.empleadoService = empleadoService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Compra> findAll() {
        return compraRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Compra findById(Integer id) {
        return compraRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Compra", "idCompra", id));
    }

    @Override
    @Transactional
    public Compra create(CompraRequest request) {
        Empleado empleado = empleadoService.findById(request.getIdEmpleado());

        Compra compra = new Compra();
        compra.setIdCompra(null);
        compra.setFecha(request.getFecha() != null ? request.getFecha() : LocalDate.now());
        compra.setEmpleado(empleado);

        double totalCalculado = 0.0;

        for (DetalleCompraRequest item : request.getDetalles()) {
            Producto producto = productoRepository.findById(item.getIdProducto())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto", "idProducto", item.getIdProducto()));

            // Aumentar inventario por la compra realizada
            producto.setStock(producto.getStock() + item.getCantidad());
            producto.setPrecioCompra(item.getPrecioCompra());
            productoRepository.save(producto);

            DetalleCompra detalle = new DetalleCompra();
            detalle.setProducto(producto);
            detalle.setPrecioCompra(item.getPrecioCompra());
            detalle.setCantidad(item.getCantidad());

            compra.addDetalle(detalle);
            totalCalculado += (item.getPrecioCompra() * item.getCantidad());
        }

        compra.setTotal(totalCalculado);
        return compraRepository.save(compra);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Compra compra = findById(id);
        // Si se cancela la compra, revertimos el stock
        for (DetalleCompra detalle : compra.getDetalles()) {
            Producto p = detalle.getProducto();
            int nuevoStock = Math.max(0, p.getStock() - detalle.getCantidad());
            p.setStock(nuevoStock);
            productoRepository.save(p);
        }
        compraRepository.delete(compra);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Compra> findByEmpleado(Integer idEmpleado) {
        empleadoService.findById(idEmpleado);
        return compraRepository.findByEmpleadoIdEmpleado(idEmpleado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Compra> findByRangoFechas(LocalDate inicio, LocalDate fin) {
        return compraRepository.findByFechaBetween(inicio, fin);
    }
}
