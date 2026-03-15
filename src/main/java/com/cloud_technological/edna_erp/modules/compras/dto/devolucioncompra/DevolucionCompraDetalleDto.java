package com.cloud_technological.edna_erp.modules.compras.dto.devolucioncompra;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DevolucionCompraDetalleDto {
    private Long id;
    private Long devolucionId;
    private Long productoId;
    private String nombreProducto;
    private BigDecimal cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal subtotal;
    private BigDecimal total;
    private Short activo;
}
