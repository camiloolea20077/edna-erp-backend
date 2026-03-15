package com.cloud_technological.edna_erp.modules.ventas.dto.recibocaja;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ReciboCajaDto {
    private Long id;
    private Long empresaId;
    private Long sedeId;
    private Long terceroId;
    private String nombreTercero;
    private String numeroDocumento;
    private LocalDate fechaDocumento;
    private BigDecimal total;
    private String observaciones;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
