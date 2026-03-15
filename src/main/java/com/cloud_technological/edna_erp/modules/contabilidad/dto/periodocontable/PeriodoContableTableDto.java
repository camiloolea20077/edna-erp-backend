package com.cloud_technological.edna_erp.modules.contabilidad.dto.periodocontable;

import lombok.Data;
import java.time.LocalDate;

@Data
public class PeriodoContableTableDto {
    private Long id;
    private Long empresaId;
    private String nombre;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private Short estado;
    private Short activo;
    private Long totalRows;
}
