package com.cloud_technological.edna_erp.modules.seguridad.roles.dto.rol;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class RolDto {
    private Long id;
    private Long empresaId;
    private String nombre;
    private String descripcion;
    private Short esSistema;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
