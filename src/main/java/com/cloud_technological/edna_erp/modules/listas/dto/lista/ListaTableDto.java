package com.cloud_technological.edna_erp.modules.listas.dto.lista;

import lombok.Data;

@Data
public class ListaTableDto {
    private Long id;
    private String codigo;
    private String nombre;
    private Short esGlobal;
    private Short activo;
    private Long totalRows;
}
