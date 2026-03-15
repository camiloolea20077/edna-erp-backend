package com.cloud_technological.edna_erp.modules.productos.dto.productounidad;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class UpdateProductoUnidadDto {
    private Short esPrincipal;
    private BigDecimal factorConversion;
    private String codigoBarras;
    private Short activo;
}
