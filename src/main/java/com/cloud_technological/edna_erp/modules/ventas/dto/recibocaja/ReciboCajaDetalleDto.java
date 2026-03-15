package com.cloud_technological.edna_erp.modules.ventas.dto.recibocaja;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ReciboCajaDetalleDto {
    private Long id;
    private Long reciboId;
    private Long cuentaCobrarId;
    private String numeroDocumentoCuentaCobrar;
    private BigDecimal valorAplicado;
    private Short activo;
}
