package com.cloud_technological.edna_erp.modules.tesoreria.dto.egreso;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class EgresoDetalleDto {
    private Long id;
    private Long egresoId;
    private Long cuentaPagarId;
    private String numeroDocumentoCuentaPagar;
    private BigDecimal valorAplicado;
    private Short activo;
}
