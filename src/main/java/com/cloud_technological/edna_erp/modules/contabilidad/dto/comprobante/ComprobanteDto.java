package com.cloud_technological.edna_erp.modules.contabilidad.dto.comprobante;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ComprobanteDto {
    private Long id;
    private Long empresaId;
    private Long sedeId;
    private Long periodoId;
    private String nombrePeriodo;
    private Long tipoComprobanteId;
    private String numeroDocumento;
    private LocalDate fechaDocumento;
    private LocalDate fechaContable;
    private String descripcion;
    private BigDecimal totalDebito;
    private BigDecimal totalCredito;
    private String moduloOrigen;
    private String documentoOrigen;
    private Short estado;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
