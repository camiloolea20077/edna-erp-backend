package com.cloud_technological.edna_erp.modules.tesoreria.dto.egreso;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class CreateEgresoDto {
    private Long sedeId;
    private Long terceroId;
    private String numeroDocumento;
    private LocalDate fechaDocumento;
    private String observaciones;
    private List<CreateEgresoDetalleDto> detalle;
}
