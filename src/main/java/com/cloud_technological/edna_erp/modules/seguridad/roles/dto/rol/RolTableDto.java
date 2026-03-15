package com.cloud_technological.edna_erp.modules.seguridad.roles.dto.rol;

import lombok.Data;

@Data
public class RolTableDto {
    private Long id;
    private String nombre;
    private String descripcion;
    private Short esSistema;
    private Short activo;
    private Long totalRows;
}
