package com.cloud_technological.edna_erp.modules.ventas.dto.devolucionventa;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class DevolucionVentaDetalleDto {
    private Long id;
    private Long devolucionId;
    private Long facturaDetalleId;
    private Long productoId;
    private String nombreProducto;
    private BigDecimal cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal subtotal;
    private BigDecimal total;
    private Short activo;
}
