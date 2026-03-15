package com.cloud_technological.edna_erp.modules.empresas.dto.sede;

import lombok.Data;

@Data
public class SedeTableDto {
    private Long id;
    private String codigo;
    private String nombre;
    private String telefono;
    private Short esPrincipal;
    private Short activo;
    private String nombreCiudad;
    private Long totalRows;
}
