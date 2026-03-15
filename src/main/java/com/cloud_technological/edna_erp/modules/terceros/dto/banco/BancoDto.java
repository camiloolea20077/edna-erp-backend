package com.cloud_technological.edna_erp.modules.terceros.dto.banco;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BancoDto {
    private Long id;
    private String codigo;
    private String nombre;
    private Long paisId;
    private String nombrePais;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
