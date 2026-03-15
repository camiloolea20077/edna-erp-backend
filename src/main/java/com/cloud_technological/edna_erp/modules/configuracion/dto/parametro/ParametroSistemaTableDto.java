package com.cloud_technological.edna_erp.modules.configuracion.dto.parametro;

import lombok.Data;

@Data
public class ParametroSistemaTableDto {
    private Long id;
    private String clave;
    private String valor;
    private String tipoDato;
    private String descripcion;
    private Short activo;
    private Long totalRows;
}
