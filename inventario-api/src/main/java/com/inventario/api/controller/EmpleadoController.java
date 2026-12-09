package com.inventario.api.controller;

import com.inventario.api.entity.Empleado;
import com.inventario.api.service.EmpleadoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/empleados")
@Tag(name = "Empleados", description = "Endpoints para la gestión del personal y operadores")
@CrossOrigin(origins = "*")
public class EmpleadoController {

    private final EmpleadoService service;

    @Autowired
    public EmpleadoController(EmpleadoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar todos los empleados")
    public ResponseEntity<List<Empleado>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener empleado por ID")
    public ResponseEntity<Empleado> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    @Operation(summary = "Registrar un nuevo empleado")
    public ResponseEntity<Empleado> create(@Valid @RequestBody Empleado empleado) {
        Empleado nuevo = service.create(empleado);
        return new ResponseEntity<>(nuevo, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar información de un empleado")
    public ResponseEntity<Empleado> update(@PathVariable Integer id,
                                           @Valid @RequestBody Empleado empleado) {
        return ResponseEntity.ok(service.update(id, empleado));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un empleado por ID")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar empleados por nombre")
    public ResponseEntity<List<Empleado>> search(@RequestParam String nombre) {
        return ResponseEntity.ok(service.searchByNombre(nombre));
    }
}
