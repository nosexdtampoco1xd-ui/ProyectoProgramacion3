package com.inventario.api.repository;

import com.inventario.api.entity.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VentaRepository extends JpaRepository<Venta, Integer> {

    List<Venta> findByEmpleadoIdEmpleado(Integer idEmpleado);

    List<Venta> findByFechaBetween(LocalDateTime inicio, LocalDateTime fin);
}
