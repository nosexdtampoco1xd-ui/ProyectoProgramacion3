package com.inventario.api.repository;

import com.inventario.api.entity.Compra;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CompraRepository extends JpaRepository<Compra, Integer> {

    List<Compra> findByEmpleadoIdEmpleado(Integer idEmpleado);

    List<Compra> findByFechaBetween(LocalDate inicio, LocalDate fin);
}
