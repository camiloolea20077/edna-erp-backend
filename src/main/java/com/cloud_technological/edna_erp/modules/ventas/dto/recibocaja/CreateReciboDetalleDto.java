package com.cloud_technological.edna_erp.modules.ventas.dto.recibocaja;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CreateReciboDetalleDto {
    private Long cuentaCobrarId;
    private BigDecimal valorAplicado;
}
