package com.cloud_technological.edna_erp.modules.contabilidad.dto.comprobante;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class CreateComprobanteDto {
    private Long sedeId;
    private Long periodoId;
    private Long tipoComprobanteId;
    private String numeroDocumento;
    private LocalDate fechaDocumento;
    private LocalDate fechaContable;
    private String descripcion;
    private String moduloOrigen;
    private String documentoOrigen;
    private List<CreateComprobanteDetalleDto> detalle;
}
