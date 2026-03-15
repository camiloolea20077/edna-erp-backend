package com.cloud_technological.edna_erp.modules.geografia.dto.pais;

import lombok.Data;

@Data
public class PaisTableDto {
    private Long id;
    private String codigoIso2;
    private String codigoIso3;
    private String nombre;
    private Short activo;
    private Long totalRows;
}
