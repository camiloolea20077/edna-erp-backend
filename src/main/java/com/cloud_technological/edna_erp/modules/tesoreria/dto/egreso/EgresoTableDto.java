package com.cloud_technological.edna_erp.modules.tesoreria.dto.egreso;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class EgresoTableDto {
    private Long id;
    private Long empresaId;
    private Long sedeId;
    private Long terceroId;
    private String nombreTercero;
    private String numeroDocumento;
    private LocalDate fechaDocumento;
    private BigDecimal total;
    private Short activo;
    private Long totalRows;
}
