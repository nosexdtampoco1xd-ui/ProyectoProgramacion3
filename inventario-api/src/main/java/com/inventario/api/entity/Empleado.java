package com.inventario.api.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.inventario.api.converter.StringToBlobConverter;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Entity
@Table(name = "Empleado")
public class Empleado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idEmpleado")
    private Integer idEmpleado;

    @NotBlank(message = "El nombre del empleado no puede estar vacío")
    @Size(max = 45, message = "El nombre no puede exceder 45 caracteres")
    @Column(name = "nombre", length = 45, nullable = false)
    private String nombre;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Column(name = "fechaNacimiento")
    private LocalDate fechaNacimiento;

    @Convert(converter = StringToBlobConverter.class)
    @Column(name = "sexo")
    private String sexo;

    public Empleado() {
    }

    public Empleado(Integer idEmpleado, String nombre, LocalDate fechaNacimiento, String sexo) {
        this.idEmpleado = idEmpleado;
        this.nombre = nombre;
        this.fechaNacimiento = fechaNacimiento;
        this.sexo = sexo;
    }

    public Integer getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(Integer idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    @Override
    public String toString() {
        return "Empleado{" +
                "idEmpleado=" + idEmpleado +
                ", nombre='" + nombre + '\'' +
                ", fechaNacimiento=" + fechaNacimiento +
                ", sexo='" + sexo + '\'' +
                '}';
    }
}
