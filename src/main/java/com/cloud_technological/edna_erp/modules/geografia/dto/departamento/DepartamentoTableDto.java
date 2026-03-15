package com.cloud_technological.edna_erp.modules.geografia.dto.departamento;

import lombok.Data;

@Data
public class DepartamentoTableDto {
    private Long id;
    private Long paisId;
    private String nombrePais;
    private String codigo;
    private String nombre;
    private Short activo;
    private Long totalRows;
}
