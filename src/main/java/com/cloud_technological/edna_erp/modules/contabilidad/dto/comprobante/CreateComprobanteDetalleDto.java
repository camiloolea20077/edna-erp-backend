package com.cloud_technological.edna_erp.modules.contabilidad.dto.comprobante;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CreateComprobanteDetalleDto {
    private Long cuentaId;
    private Long centroCostoId;
    private String descripcion;
    private BigDecimal debito;
    private BigDecimal credito;
    private Long terceroId;
}
