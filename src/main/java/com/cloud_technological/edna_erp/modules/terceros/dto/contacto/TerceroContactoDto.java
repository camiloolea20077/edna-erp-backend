package com.cloud_technological.edna_erp.modules.terceros.dto.contacto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TerceroContactoDto {
    private Long id;
    private Long terceroId;
    private String nombre;
    private String cargo;
    private String telefono;
    private String celular;
    private String email;
    private Short esPrincipal;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
