package com.cloud_technological.edna_erp.modules.compras.dto.traslado;

import javax.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateTrasladoDetalleDto {
    @NotNull(message = "El producto es obligatorio")
    private Long productoId;
    @NotNull(message = "La cantidad es obligatoria")
    private BigDecimal cantidad;
    private BigDecimal costoUnitario;
}
