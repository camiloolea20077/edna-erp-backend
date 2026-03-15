package com.cloud_technological.edna_erp.modules.ventas.dto.devolucionventa;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class CreateDevolucionVentaDto {
    private Long sedeId;
    private Long facturaId;
    private Long terceroId;
    private String numeroDocumento;
    private LocalDate fechaDocumento;
    private String motivo;
    private Long estadoDocumentoId;
    private List<CreateDevolucionVentaDetalleDto> detalle;
}
