package com.cloud_technological.edna_erp.modules.configuracion.dto.configuracion;

import lombok.Data;

@Data
public class ConfiguracionEmpresaTableDto {
    private Long id;
    private Long empresaId;
    private String clave;
    private String valor;
    private String tipoDato;
    private String descripcion;
    private Short activo;
    private Long totalRows;
}
