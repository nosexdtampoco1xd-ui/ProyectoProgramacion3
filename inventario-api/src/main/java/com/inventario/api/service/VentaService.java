package com.inventario.api.service;

import com.inventario.api.dto.VentaRequest;
import com.inventario.api.entity.Venta;

import java.time.LocalDateTime;
import java.util.List;

public interface VentaService {

    List<Venta> findAll();

    Venta findById(Integer id);

    Venta create(VentaRequest request);

    void delete(Integer id);

    List<Venta> findByEmpleado(Integer idEmpleado);

    List<Venta> findByRangoFechas(LocalDateTime inicio, LocalDateTime fin);
}
