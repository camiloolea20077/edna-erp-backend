package com.cloud_technological.edna_erp.modules.seguridad.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponseDto {
    private String token;
    private String tipo;       // "Bearer"
    private Long usuarioId;
    private String nombres;
    private String apellidos;
    private String email;
    private Integer empresaId;
    private Long sucursalId;
    private String rol;
    private String nombreEmpresa;
}
