package com.cloud_technological.edna_erp.modules.seguridad.modulos.dto;

import lombok.Data;

@Data
public class ModuloTableDto {
    private Long id;
    private String codigo;
    private String nombre;
    private String descripcion;
    private Integer ordenVisual;
    private String ruta;
    private String icono;
    private Short activo;
    private Long totalRows;
}
