package com.cloud_technological.edna_erp.modules.tesoreria.dto.egreso;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CreateEgresoDetalleDto {
    private Long cuentaPagarId;
    private BigDecimal valorAplicado;
}
