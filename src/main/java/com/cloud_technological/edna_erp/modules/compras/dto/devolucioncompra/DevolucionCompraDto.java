package com.cloud_technological.edna_erp.modules.compras.dto.devolucioncompra;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class DevolucionCompraDto {
    private Long id;
    private Long empresaId;
    private Long sedeId;
    private Long facturaProveedorId;
    private Long terceroId;
    private String numeroDocumento;
    private LocalDate fechaDocumento;
    private String motivo;
    private Long estadoDocumentoId;
    private BigDecimal subtotal;
    private BigDecimal impuestoTotal;
    private BigDecimal total;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String nombreProveedor;
    private String nombreSede;
    private String nombreEstado;
}
