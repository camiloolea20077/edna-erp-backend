package com.cloud_technological.edna_erp.modules.ventas.dto.facturaventa;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class CreateFacturaVentaDto {
    private Long sedeId;
    private Long terceroId;
    private Long pedidoId;
    private String numeroDocumento;
    private LocalDate fechaDocumento;
    private LocalDate fechaVencimiento;
    private Long estadoDocumentoId;
    private String observaciones;
    private List<CreateFacturaVentaDetalleDto> detalle;
}
