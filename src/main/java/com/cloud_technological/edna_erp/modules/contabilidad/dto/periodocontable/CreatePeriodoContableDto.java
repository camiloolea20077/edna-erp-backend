package com.cloud_technological.edna_erp.modules.contabilidad.dto.periodocontable;

import lombok.Data;
import java.time.LocalDate;

@Data
public class CreatePeriodoContableDto {
    private String nombre;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
}
