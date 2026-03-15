package com.cloud_technological.edna_erp.modules.ventas.dto.pedido;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class CreatePedidoDto {
    private Long sedeId;
    private Long terceroId;
    private Long cotizacionId;
    private Long vendedorId;
    private String numeroDocumento;
    private LocalDate fechaDocumento;
    private LocalDate fechaEntrega;
    private Long estadoDocumentoId;
    private String observaciones;
    private List<CreatePedidoDetalleDto> detalle;
}
