package com.inventario.api.service.impl;

import com.inventario.api.entity.Empleado;
import com.inventario.api.exception.ResourceNotFoundException;
import com.inventario.api.repository.EmpleadoRepository;
import com.inventario.api.service.EmpleadoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmpleadoServiceImpl implements EmpleadoService {

    private final EmpleadoRepository repository;

    @Autowired
    public EmpleadoServiceImpl(EmpleadoRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Empleado> findAll() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Empleado findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Empleado", "idEmpleado", id));
    }

    @Override
    @Transactional
    public Empleado create(Empleado empleado) {
        empleado.setIdEmpleado(null);
        return repository.save(empleado);
    }

    @Override
    @Transactional
    public Empleado update(Integer id, Empleado details) {
        Empleado existente = findById(id);
        existente.setNombre(details.getNombre());
        existente.setFechaNacimiento(details.getFechaNacimiento());
        existente.setSexo(details.getSexo());
        return repository.save(existente);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Empleado empleado = findById(id);
        repository.delete(empleado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Empleado> searchByNombre(String nombre) {
        return repository.findByNombreContainingIgnoreCase(nombre);
    }
}
