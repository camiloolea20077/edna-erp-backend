package com.cloud_technological.edna_erp.modules.tesoreria.dto.aperturacaja;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CreateAperturaCajaDto {
    private Long cajaId;
    private BigDecimal saldoInicial;
    private String observaciones;
}
