package com.cloud_technological.edna_erp.modules.ventas.dto.devolucionventa;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CreateDevolucionVentaDetalleDto {
    private Long facturaDetalleId;
    private Long productoId;
    private BigDecimal cantidad;
    private BigDecimal precioUnitario;
}
