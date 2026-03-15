package com.cloud_technological.edna_erp.modules.tesoreria.dto.movimientocaja;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class MovimientoCajaTableDto {
    private Long id;
    private Long aperturaId;
    private String tipo;
    private String concepto;
    private BigDecimal valor;
    private String referencia;
    private Short activo;
    private Long totalRows;
}
