package com.inventario.api.controller;

import com.inventario.api.entity.Categoria;
import com.inventario.api.service.CategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
@Tag(name = "Categorías", description = "Endpoints para la administración del catálogo de categorías de productos")
@CrossOrigin(origins = "*")
public class CategoriaController {

    private final CategoriaService service;

    @Autowired
    public CategoriaController(CategoriaService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar todas las categorías")
    public ResponseEntity<List<Categoria>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/habilitadas")
    @Operation(summary = "Listar únicamente las categorías habilitadas")
    public ResponseEntity<List<Categoria>> getHabilitadas() {
        return ResponseEntity.ok(service.findHabilitadas());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener categoría por ID")
    public ResponseEntity<Categoria> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    @Operation(summary = "Crear una nueva categoría")
    public ResponseEntity<Categoria> create(@Valid @RequestBody Categoria categoria) {
        Categoria nueva = service.create(categoria);
        return new ResponseEntity<>(nueva, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar categoría existente")
    public ResponseEntity<Categoria> update(@PathVariable Integer id,
                                            @Valid @RequestBody Categoria categoria) {
        return ResponseEntity.ok(service.update(id, categoria));
    }

    @PatchMapping("/{id}/toggle")
    @Operation(summary = "Alternar estado habilitada/deshabilitada de una categoría")
    public ResponseEntity<Categoria> toggle(@PathVariable Integer id) {
        return ResponseEntity.ok(service.toggleHabilitada(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar categoría por ID")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar categorías por descripción")
    public ResponseEntity<List<Categoria>> search(@RequestParam String descripcion) {
        return ResponseEntity.ok(service.searchByDescripcion(descripcion));
    }
}
