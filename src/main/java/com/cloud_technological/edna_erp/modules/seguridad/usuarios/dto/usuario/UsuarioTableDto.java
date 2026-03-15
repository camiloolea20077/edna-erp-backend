package com.cloud_technological.edna_erp.modules.seguridad.usuarios.dto.usuario;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UsuarioTableDto {
    private Long id;
    private String email;
    private String nombres;
    private String apellidos;
    private String telefono;
    private Short estadoAcceso;
    private Short activo;
    private LocalDateTime ultimoAccesoAt;
    private String nombreSede;
    private String nombreRol;
    private Long totalRows;
}
