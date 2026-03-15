package com.cloud_technological.edna_erp.modules.contabilidad.dto.periodocontable;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class PeriodoContableDto {
    private Long id;
    private Long empresaId;
    private String nombre;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private Short estado;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
