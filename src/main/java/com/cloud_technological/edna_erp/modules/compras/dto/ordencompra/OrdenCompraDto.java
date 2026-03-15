package com.cloud_technological.edna_erp.modules.compras.dto.ordencompra;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class OrdenCompraDto {
    private Long id;
    private Long empresaId;
    private Long sedeId;
    private Long terceroId;
    private Long compradorId;
    private String numeroDocumento;
    private LocalDate fechaDocumento;
    private LocalDate fechaEntrega;
    private Long estadoDocumentoId;
    private BigDecimal subtotal;
    private BigDecimal descuentoTotal;
    private BigDecimal impuestoTotal;
    private BigDecimal total;
    private String observaciones;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String nombreProveedor;
    private String nombreSede;
    private String nombreEstado;
}
