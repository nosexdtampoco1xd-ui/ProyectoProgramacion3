package com.inventario.api.controller;

import com.inventario.api.dto.VentaRequest;
import com.inventario.api.entity.Venta;
import com.inventario.api.service.VentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/ventas")
@Tag(name = "Ventas", description = "Endpoints para el registro de ventas (POS) y descuento automático de inventario")
@CrossOrigin(origins = "*")
public class VentaController {

    private final VentaService service;

    @Autowired
    public VentaController(VentaService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar todas las ventas registradas con sus detalles")
    public ResponseEntity<List<Venta>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una venta por ID con su detalle de productos")
    public ResponseEntity<Venta> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/empleado/{idEmpleado}")
    @Operation(summary = "Consultar ventas realizadas por un empleado")
    public ResponseEntity<List<Venta>> getByEmpleado(@PathVariable Integer idEmpleado) {
        return ResponseEntity.ok(service.findByEmpleado(idEmpleado));
    }

    @GetMapping("/rango")
    @Operation(summary = "Filtrar ventas por rango de fechas")
    public ResponseEntity<List<Venta>> getByRango(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        return ResponseEntity.ok(service.findByRangoFechas(inicio, fin));
    }

    @PostMapping
    @Operation(summary = "Registrar una nueva venta (valida y descuenta stock atómicamente)")
    public ResponseEntity<Venta> create(@Valid @RequestBody VentaRequest request) {
        Venta nueva = service.create(request);
        return new ResponseEntity<>(nueva, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancelar venta y reponer existencias en inventario")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
