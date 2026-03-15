package com.cloud_technological.edna_erp.modules.seguridad.permisos.dto;

import lombok.Data;

@Data
public class PermisoTableDto {
    private Long id;
    private Long moduloId;
    private String nombreModulo;
    private String codigo;
    private String nombre;
    private String descripcion;
    private Short activo;
    private Long totalRows;
}
