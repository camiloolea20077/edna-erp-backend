package com.cloud_technological.edna_erp.modules.ventas.dto.cotizacion;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CotizacionDetalleDto {
    private Long id;
    private Long cotizacionId;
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
