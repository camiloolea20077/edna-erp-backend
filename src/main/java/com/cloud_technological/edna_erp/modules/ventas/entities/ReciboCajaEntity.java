package com.cloud_technological.edna_erp.modules.ventas.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "recibos_caja")
public class ReciboCajaEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long empresaId;
    private Long sedeId;
    private Long terceroId;
    private String numeroDocumento;
    private LocalDate fechaDocumento;
    private BigDecimal total;
    private String observaciones;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
    private Long createdBy;
    private Long updatedBy;
}
