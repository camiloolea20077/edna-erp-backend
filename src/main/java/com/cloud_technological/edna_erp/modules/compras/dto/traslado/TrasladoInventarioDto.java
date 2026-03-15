package com.cloud_technological.edna_erp.modules.compras.dto.traslado;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class TrasladoInventarioDto {
    private Long id;
    private Long empresaId;
    private String numeroDocumento;
    private LocalDate fechaDocumento;
    private LocalDateTime fechaAplicacion;
    private Long sedeOrigenId;
    private Long bodegaOrigenId;
    private Long sedeDestinoId;
    private Long bodegaDestinoId;
    private Long estadoDocumentoId;
    private String observaciones;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String nombreSedeOrigen;
    private String nombreSedeDestino;
    private String nombreEstado;
}
