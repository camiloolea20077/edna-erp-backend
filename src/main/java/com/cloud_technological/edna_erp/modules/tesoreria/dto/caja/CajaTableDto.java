package com.cloud_technological.edna_erp.modules.tesoreria.dto.caja;

import lombok.Data;

@Data
public class CajaTableDto {
    private Long id;
    private Long empresaId;
    private Long sedeId;
    private String nombre;
    private String descripcion;
    private Short activo;
    private Long totalRows;
}
