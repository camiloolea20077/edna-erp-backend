package com.cloud_technological.edna_erp.modules.terceros.dto.banco;

import lombok.Data;

@Data
public class BancoTableDto {
    private Long id;
    private String codigo;
    private String nombre;
    private Long paisId;
    private String nombrePais;
    private Short activo;
    private Long totalRows;
}
