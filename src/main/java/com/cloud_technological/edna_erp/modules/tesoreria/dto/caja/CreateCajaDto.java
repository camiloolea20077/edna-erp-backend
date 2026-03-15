package com.cloud_technological.edna_erp.modules.tesoreria.dto.caja;

import lombok.Data;

@Data
public class CreateCajaDto {
    private Long sedeId;
    private String nombre;
    private String descripcion;
}
