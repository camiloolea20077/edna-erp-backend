package com.cloud_technological.edna_erp.modules.tesoreria.dto.movimientocaja;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CreateMovimientoCajaDto {
    private Long aperturaId;
    private String tipo;
    private String concepto;
    private BigDecimal valor;
    private String referencia;
}
