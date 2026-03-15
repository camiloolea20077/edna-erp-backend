package com.cloud_technological.edna_erp.modules.ventas.dto.cotizacion;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class CreateCotizacionDto {
    private Long sedeId;
    private Long terceroId;
    private Long vendedorId;
    private String numeroDocumento;
    private LocalDate fechaDocumento;
    private LocalDate fechaVencimiento;
    private Long estadoDocumentoId;
    private String observaciones;
    private List<CreateCotizacionDetalleDto> detalle;
}
