package com.cloud_technological.edna_erp.modules.empresas.dto.empresa;

import lombok.Data;

@Data
public class EmpresaTableDto {
    private Long id;
    private String nombre;
    private String razonSocial;
    private String nit;
    private String email;
    private Short activo;
    private Long totalRows;
}
