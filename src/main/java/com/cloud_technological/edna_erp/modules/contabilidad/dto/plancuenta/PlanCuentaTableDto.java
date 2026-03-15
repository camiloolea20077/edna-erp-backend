package com.cloud_technological.edna_erp.modules.contabilidad.dto.plancuenta;

import lombok.Data;

@Data
public class PlanCuentaTableDto {
    private Long id;
    private Long empresaId;
    private Long cuentaPadreId;
    private String codigoCuentaPadre;
    private String nombreCuentaPadre;
    private String codigo;
    private String nombre;
    private String naturaleza;
    private String tipo;
    private Integer nivel;
    private Short permiteMovimientos;
    private Short activo;
    private Long totalRows;
}
