package com.cloud_technological.edna_erp.modules.geografia.dto.ciudad;

import lombok.Data;

@Data
public class CiudadTableDto {
    private Long id;
    private Long paisId;
    private String nombrePais;
    private Long departamentoId;
    private String nombreDepartamento;
    private String codigo;
    private String nombre;
    private Short activo;
    private Long totalRows;
}
