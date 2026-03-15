package com.cloud_technological.edna_erp.modules.productos.dto.productounidad;

import javax.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class CreateProductoUnidadDto {
    @NotNull(message = "La unidad de medida es obligatoria")
    private Long unidadMedidaId;
    private Short esPrincipal;
    private BigDecimal factorConversion;
    private String codigoBarras;
}
