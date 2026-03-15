package com.cloud_technological.edna_erp.modules.compras.dto.ordencompra;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrdenCompraDetalleDto {
    private Long id;
    private Long ordenCompraId;
    private Long productoId;
    private String nombreProducto;
    private String descripcion;
    private BigDecimal cantidad;
    private BigDecimal cantidadRecibida;
    private BigDecimal precioUnitario;
    private BigDecimal descuentoPorcentaje;
    private BigDecimal impuestoPorcentaje;
    private BigDecimal subtotal;
    private BigDecimal total;
    private Short activo;
}
