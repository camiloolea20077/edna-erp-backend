package com.cloud_technological.edna_erp.modules.ventas.dto.pedido;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PedidoDetalleDto {
    private Long id;
    private Long pedidoId;
    private Long productoId;
    private String nombreProducto;
    private String descripcion;
    private BigDecimal cantidad;
    private BigDecimal cantidadDespachada;
    private BigDecimal precioUnitario;
    private BigDecimal descuentoPorcentaje;
    private Long impuestoId;
    private BigDecimal subtotal;
    private BigDecimal total;
    private Short activo;
}
