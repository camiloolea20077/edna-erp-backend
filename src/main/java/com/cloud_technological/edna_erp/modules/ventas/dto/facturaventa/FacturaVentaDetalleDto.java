package com.cloud_technological.edna_erp.modules.ventas.dto.facturaventa;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class FacturaVentaDetalleDto {
    private Long id;
    private Long facturaId;
    private Long productoId;
    private String nombreProducto;
    private String descripcion;
    private BigDecimal cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal descuentoPorcentaje;
    private Long impuestoId;
    private BigDecimal subtotal;
    private BigDecimal total;
    private Short activo;
}
