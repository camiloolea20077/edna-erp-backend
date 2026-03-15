package com.cloud_technological.edna_erp.modules.compras.dto.facturaproveedor;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class FacturaProveedorDto {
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
    private String nombreProveedor;
    private String nombreSede;
    private String nombreEstado;
}
