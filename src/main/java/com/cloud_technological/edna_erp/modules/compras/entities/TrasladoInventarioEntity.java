package com.cloud_technological.edna_erp.modules.compras.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "traslado_inventario")
public class TrasladoInventarioEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long empresaId;
    private Long sedeOrigenId;
    private Long bodegaOrigenId;
    private Long sedeDestinoId;
    private Long bodegaDestinoId;
    private String numeroDocumento;
    private LocalDate fechaDocumento;
    private LocalDateTime fechaAplicacion;
    private Long estadoDocumentoId;
    private String observaciones;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
    private Long createdBy;
    private Long updatedBy;
}
