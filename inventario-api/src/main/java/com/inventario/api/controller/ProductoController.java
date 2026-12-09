package com.inventario.api.controller;

import com.inventario.api.dto.ProductoRequest;
import com.inventario.api.entity.Producto;
import com.inventario.api.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Endpoints para la gestión del catálogo de productos e inventario")
@CrossOrigin(origins = "*")
public class ProductoController {

    private final ProductoService service;

    @Autowired
    public ProductoController(ProductoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar todos los productos")
    public ResponseEntity<List<Producto>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/habilitados")
    @Operation(summary = "Listar solo los productos activos para venta")
    public ResponseEntity<List<Producto>> getHabilitados() {
        return ResponseEntity.ok(service.findHabilitados());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener producto por ID")
    public ResponseEntity<Producto> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/codigo/{codigoBarras}")
    @Operation(summary = "Buscar producto por código de barras")
    public ResponseEntity<Producto> getByCodigoBarras(@PathVariable String codigoBarras) {
        return ResponseEntity.ok(service.findByCodigoBarras(codigoBarras));
    }

    @GetMapping("/categoria/{idCategoria}")
    @Operation(summary = "Listar productos pertenecientes a una categoría")
    public ResponseEntity<List<Producto>> getByCategoria(@PathVariable Integer idCategoria) {
        return ResponseEntity.ok(service.findByCategoria(idCategoria));
    }

    @GetMapping("/bajo-stock")
    @Operation(summary = "Consultar productos con existencias por debajo o igual a un límite")
    public ResponseEntity<List<Producto>> getBajoStock(@RequestParam(defaultValue = "10") Integer limite) {
        return ResponseEntity.ok(service.findByBajoStock(limite));
    }

    @PostMapping
    @Operation(summary = "Registrar un nuevo producto")
    public ResponseEntity<Producto> create(@Valid @RequestBody ProductoRequest request) {
        Producto nuevo = service.create(request);
        return new ResponseEntity<>(nuevo, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar información de un producto")
    public ResponseEntity<Producto> update(@PathVariable Integer id,
                                           @Valid @RequestBody ProductoRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @PatchMapping("/{id}/toggle")
    @Operation(summary = "Alternar estado habilitado/deshabilitado de un producto")
    public ResponseEntity<Producto> toggle(@PathVariable Integer id) {
        return ResponseEntity.ok(service.toggleHabilitado(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un producto por ID")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar productos por nombre")
    public ResponseEntity<List<Producto>> search(@RequestParam String nombre) {
        return ResponseEntity.ok(service.searchByNombre(nombre));
    }
}
