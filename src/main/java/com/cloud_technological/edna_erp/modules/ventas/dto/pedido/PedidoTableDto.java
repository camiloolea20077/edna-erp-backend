package com.cloud_technological.edna_erp.modules.ventas.dto.pedido;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class PedidoTableDto {
    private Long id;
    private Long empresaId;
    private Long sedeId;
    private Long terceroId;
    private String nombreTercero;
    private Long cotizacionId;
    private Long vendedorId;
    private String numeroDocumento;
    private LocalDate fechaDocumento;
    private LocalDate fechaEntrega;
    private Long estadoDocumentoId;
    private BigDecimal subtotal;
    private BigDecimal descuentoTotal;
    private BigDecimal impuestoTotal;
    private BigDecimal total;
    private Short activo;
    private Long totalRows;
}
