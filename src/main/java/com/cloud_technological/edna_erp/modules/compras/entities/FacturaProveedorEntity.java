package com.cloud_technological.edna_erp.modules.compras.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "facturas_proveedor")
public class FacturaProveedorEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long empresaId;
    private Long sedeId;
    private Long terceroId;
    private Long ordenCompraId;
    private String numeroDocumento;
    private String numeroFacturaExt;
    private LocalDate fechaDocumento;
    private LocalDate fechaVencimiento;
    private Long estadoDocumentoId;
    private BigDecimal subtotal;
    private BigDecimal descuentoTotal;
    private BigDecimal impuestoTotal;
    private BigDecimal retencionTotal;
    private BigDecimal total;
    private BigDecimal saldoPendiente;
    private String observaciones;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
    private Long createdBy;
    private Long updatedBy;
}
