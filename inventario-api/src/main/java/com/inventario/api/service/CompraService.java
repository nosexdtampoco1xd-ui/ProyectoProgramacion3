package com.inventario.api.service;

import com.inventario.api.dto.CompraRequest;
import com.inventario.api.entity.Compra;

import java.time.LocalDate;
import java.util.List;

public interface CompraService {

    List<Compra> findAll();

    Compra findById(Integer id);

    Compra create(CompraRequest request);

    void delete(Integer id);

    List<Compra> findByEmpleado(Integer idEmpleado);

    List<Compra> findByRangoFechas(LocalDate inicio, LocalDate fin);
}
