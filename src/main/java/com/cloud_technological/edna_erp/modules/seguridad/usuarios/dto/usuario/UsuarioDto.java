package com.cloud_technological.edna_erp.modules.seguridad.usuarios.dto.usuario;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UsuarioDto {
    private Long id;
    private Long empresaId;
    private Long sedeId;
    private String email;
    private String nombres;
    private String apellidos;
    private String telefono;
    private Short estadoAcceso;
    private Short activo;
    private Short requiere2fa;
    private LocalDateTime ultimoAccesoAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String nombreSede;
    private String nombreEmpresa;
    private Long rolId;
    private String nombreRol;
}
