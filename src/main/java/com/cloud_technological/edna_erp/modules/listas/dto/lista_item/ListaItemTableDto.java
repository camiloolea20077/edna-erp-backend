package com.cloud_technological.edna_erp.modules.listas.dto.lista_item;

import lombok.Data;

@Data
public class ListaItemTableDto {
    private Long id;
    private Long listaId;
    private String listaNombre;
    private String codigo;
    private String nombre;
    private String valor;
    private Integer ordenVisual;
    private Short activo;
    private Long totalRows;
}
