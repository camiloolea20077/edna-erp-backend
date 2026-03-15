package com.cloud_technological.edna_erp.modules.contabilidad.dto.plancuenta;

import lombok.Data;

@Data
public class CreatePlanCuentaDto {
    private Long cuentaPadreId;
    private String codigo;
    private String nombre;
    private String naturaleza;
    private String tipo;
    private Short permiteMovimientos;
}
