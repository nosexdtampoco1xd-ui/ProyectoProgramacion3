package com.inventario.api.service;

import com.inventario.api.entity.Empleado;

import java.util.List;

public interface EmpleadoService {

    List<Empleado> findAll();

    Empleado findById(Integer id);

    Empleado create(Empleado empleado);

    Empleado update(Integer id, Empleado empleado);

    void delete(Integer id);

    List<Empleado> searchByNombre(String nombre);
}
