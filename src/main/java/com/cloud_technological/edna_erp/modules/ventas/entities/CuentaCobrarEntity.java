package com.cloud_technological.edna_erp.modules.ventas.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "cuentas_cobrar")
public class CuentaCobrarEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long empresaId;
    private Long sedeId;
    private Long terceroId;
    private Long facturaId;
    private LocalDate fechaDocumento;
    private LocalDate fechaVencimiento;
    private String numeroDocumento;
    private BigDecimal valorOriginal;
    private BigDecimal saldoActual;
    private Short activo;
    private LocalDateTime createdAt;
    private Long createdBy;
}
