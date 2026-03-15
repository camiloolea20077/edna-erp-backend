package com.cloud_technological.edna_erp.modules.compras.dto.facturaproveedor;

import javax.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateFacturaProveedorDetalleDto {
    private Long productoId;
    private String descripcion;
    @NotNull(message = "La cantidad es obligatoria")
    private BigDecimal cantidad;
    @NotNull(message = "El precio unitario es obligatorio")
    private BigDecimal precioUnitario;
    private BigDecimal descuentoPorcentaje = BigDecimal.ZERO;
    private Long impuestoId;
    private BigDecimal impuestoPorcentaje = BigDecimal.ZERO;
}
