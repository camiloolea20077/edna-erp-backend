package com.cloud_technological.edna_erp.modules.compras.dto.facturaproveedor;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class FacturaProveedorTableDto {
    private Long id;
    private Long empresaId;
    private String numeroDocumento;
    private String numeroFacturaExt;
    private LocalDate fechaDocumento;
    private LocalDate fechaVencimiento;
    private String nombreProveedor;
    private String nombreEstado;
    private BigDecimal total;
    private BigDecimal saldoPendiente;
    private Short activo;
    private Long totalRows;
}
