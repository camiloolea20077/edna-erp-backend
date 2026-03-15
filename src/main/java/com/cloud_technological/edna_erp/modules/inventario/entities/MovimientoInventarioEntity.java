package com.cloud_technological.edna_erp.modules.inventario.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "movimientos_inventario")
public class MovimientoInventarioEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long empresaId;
    private Long sedeId;
    private Long bodegaId;
    private Long productoId;
    private Long terceroId;
    private Long tipoMovimientoId;
    private LocalDateTime fechaMovimiento;
    private String documentoOrigen;
    private String moduloOrigen;
    private String referencia;
    private BigDecimal cantidad;
    private BigDecimal costoUnitario;
    private BigDecimal costoTotal;
    private String observaciones;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
    private Long createdBy;
    private Long updatedBy;
}
