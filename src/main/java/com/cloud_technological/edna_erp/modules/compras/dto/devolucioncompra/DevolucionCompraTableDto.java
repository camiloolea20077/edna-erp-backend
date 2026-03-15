package com.cloud_technological.edna_erp.modules.compras.dto.devolucioncompra;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class DevolucionCompraTableDto {
    private Long id;
    private Long empresaId;
    private String numeroDocumento;
    private LocalDate fechaDocumento;
    private String nombreProveedor;
    private String nombreEstado;
    private BigDecimal total;
    private Short activo;
    private Long totalRows;
}
