package com.cloud_technological.edna_erp.modules.contabilidad.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "comprobantes")
public class ComprobanteEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long empresaId;
    private Long sedeId;
    private Long periodoId;
    private Long tipoComprobanteId;
    private String numeroDocumento;
    private LocalDate fechaDocumento;
    private LocalDate fechaContable;
    private String descripcion;
    private BigDecimal totalDebito;
    private BigDecimal totalCredito;
    private String moduloOrigen;
    private String documentoOrigen;
    private Short estado;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
    private Long createdBy;
    private Long updatedBy;
}
