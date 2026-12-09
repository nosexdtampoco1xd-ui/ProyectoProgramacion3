package com.inventario.api.repository;

import com.inventario.api.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    List<Producto> findByHabilitadoTrue();

    List<Producto> findByCategoriaIdCategoria(Integer idCategoria);

    Optional<Producto> findByCodigoBarras(String codigoBarras);

    List<Producto> findByStockLessThanEqual(Integer stock);

    List<Producto> findByNombreContainingIgnoreCase(String nombre);
}
