package com.cloud_technological.edna_erp.modules.compras.dto.traslado;

import lombok.Data;

import java.time.LocalDate;

@Data
public class TrasladoInventarioTableDto {
    private Long id;
    private Long empresaId;
    private String numeroDocumento;
    private LocalDate fechaDocumento;
    private String nombreSedeOrigen;
    private String nombreSedeDestino;
    private String nombreEstado;
    private Short activo;
    private Long totalRows;
}
