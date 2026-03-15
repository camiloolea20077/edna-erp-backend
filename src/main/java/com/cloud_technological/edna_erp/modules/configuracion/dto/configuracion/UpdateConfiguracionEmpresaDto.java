package com.cloud_technological.edna_erp.modules.configuracion.dto.configuracion;

import lombok.Data;

@Data
public class UpdateConfiguracionEmpresaDto {
    private String valor;
    private String tipoDato;
    private String descripcion;
    private Short activo;
}
