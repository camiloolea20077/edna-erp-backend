package com.cloud_technological.edna_erp.modules.contabilidad.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "comprobante_detalle")
public class ComprobanteDetalleEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long comprobanteId;
    private Long cuentaId;
    private Long centroCostoId;
    private String descripcion;
    private BigDecimal debito;
    private BigDecimal credito;
    private Long terceroId;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long createdBy;
    private Long updatedBy;
}
