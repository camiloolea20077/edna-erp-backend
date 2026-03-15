package com.cloud_technological.edna_erp.modules.contabilidad.dto.comprobante;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ComprobanteDetalleDto {
    private Long id;
    private Long comprobanteId;
    private Long cuentaId;
    private String codigoCuenta;
    private String nombreCuenta;
    private Long centroCostoId;
    private String nombreCentroCosto;
    private String descripcion;
    private BigDecimal debito;
    private BigDecimal credito;
    private Long terceroId;
    private String nombreTercero;
    private Short activo;
}
