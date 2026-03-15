package com.cloud_technological.edna_erp.modules.contabilidad.dto.centrocosto;

import lombok.Data;

@Data
public class CreateCentroCostoDto {
    private Long centroPadreId;
    private String codigo;
    private String nombre;
    private String descripcion;
}
