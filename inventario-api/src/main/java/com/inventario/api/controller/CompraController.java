package com.inventario.api.controller;

import com.inventario.api.dto.CompraRequest;
import com.inventario.api.entity.Compra;
import com.inventario.api.service.CompraService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/compras")
@Tag(name = "Compras", description = "Endpoints para el registro de abastecimiento y aumento de inventario")
@CrossOrigin(origins = "*")
public class CompraController {

    private final CompraService service;

    @Autowired
    public CompraController(CompraService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar todas las compras realizadas")
    public ResponseEntity<List<Compra>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una compra por ID con su detalle")
    public ResponseEntity<Compra> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/empleado/{idEmpleado}")
    @Operation(summary = "Consultar compras gestionadas por un empleado")
    public ResponseEntity<List<Compra>> getByEmpleado(@PathVariable Integer idEmpleado) {
        return ResponseEntity.ok(service.findByEmpleado(idEmpleado));
    }

    @GetMapping("/rango")
    @Operation(summary = "Filtrar compras por rango de fechas")
    public ResponseEntity<List<Compra>> getByRango(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return ResponseEntity.ok(service.findByRangoFechas(inicio, fin));
    }

    @PostMapping
    @Operation(summary = "Registrar una nueva compra (abastece inventario atómicamente)")
    public ResponseEntity<Compra> create(@Valid @RequestBody CompraRequest request) {
        Compra nueva = service.create(request);
        return new ResponseEntity<>(nueva, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancelar compra y revertir stock")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
