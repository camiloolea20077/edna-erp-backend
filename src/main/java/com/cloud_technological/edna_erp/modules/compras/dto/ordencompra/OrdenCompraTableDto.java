package com.cloud_technological.edna_erp.modules.compras.dto.ordencompra;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class OrdenCompraTableDto {
    private Long id;
    private Long empresaId;
    private String numeroDocumento;
    private LocalDate fechaDocumento;
    private String nombreProveedor;
    private Long sedeId;
    private String nombreSede;
    private String nombreEstado;
    private BigDecimal subtotal;
    private BigDecimal total;
    private Short activo;
    private Long totalRows;
}
