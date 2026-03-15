package com.cloud_technological.edna_erp.modules.ventas.dto.recibocaja;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class CreateReciboCajaDto {
    private Long sedeId;
    private Long terceroId;
    private String numeroDocumento;
    private LocalDate fechaDocumento;
    private String observaciones;
    private List<CreateReciboDetalleDto> detalle;
}
