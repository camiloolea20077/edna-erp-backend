package com.cloud_technological.edna_erp.modules.tesoreria.dto.aperturacaja;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AperturaCajaDto {
    private Long id;
    private Long cajaId;
    private String nombreCaja;
    private Long usuarioId;
    private LocalDateTime fechaApertura;
    private LocalDateTime fechaCierre;
    private BigDecimal saldoInicial;
    private BigDecimal saldoFinal;
    private Short estado;
    private String observaciones;
    private LocalDateTime createdAt;
}
