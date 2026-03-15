package com.cloud_technological.edna_erp.modules.inventario.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "inventario_sede")
public class InventarioSedeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long empresaId;
    private Long sedeId;
    private Long bodegaId;
    private Long productoId;
    private BigDecimal stockActual;
    private BigDecimal stockReservado;
    private BigDecimal stockDisponible;
    private BigDecimal costoPromedio;
    private LocalDateTime ultimaEntradaAt;
    private LocalDateTime ultimaSalidaAt;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
    private Long createdBy;
    private Long updatedBy;
}
