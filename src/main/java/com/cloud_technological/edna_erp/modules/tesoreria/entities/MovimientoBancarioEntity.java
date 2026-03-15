package com.cloud_technological.edna_erp.modules.tesoreria.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "movimientos_bancarios")
public class MovimientoBancarioEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long cuentaBancariaId;
    private String tipo;
    private LocalDate fechaMovimiento;
    private String concepto;
    private BigDecimal valor;
    private String referencia;
    private Short conciliado;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long createdBy;
    private Long updatedBy;
}
