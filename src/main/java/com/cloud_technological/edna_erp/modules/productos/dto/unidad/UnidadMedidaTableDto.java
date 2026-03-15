package com.cloud_technological.edna_erp.modules.productos.dto.unidad;

import lombok.Data;

@Data
public class UnidadMedidaTableDto {
    private Long id;
    private Long empresaId;
    private String codigo;
    private String nombre;
    private String abreviatura;
    private Short activo;
    private Long totalRows;
}
