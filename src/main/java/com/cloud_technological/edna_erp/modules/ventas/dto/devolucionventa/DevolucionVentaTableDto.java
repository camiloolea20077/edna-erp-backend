package com.cloud_technological.edna_erp.modules.ventas.dto.devolucionventa;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class DevolucionVentaTableDto {
    private Long id;
    private Long empresaId;
    private Long sedeId;
    private Long facturaId;
    private Long terceroId;
    private String nombreTercero;
    private String numeroDocumento;
    private LocalDate fechaDocumento;
    private Long estadoDocumentoId;
    private BigDecimal subtotal;
    private BigDecimal impuestoTotal;
    private BigDecimal total;
    private Short activo;
    private Long totalRows;
}
