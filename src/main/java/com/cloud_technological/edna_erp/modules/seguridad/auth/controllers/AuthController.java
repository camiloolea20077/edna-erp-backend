package com.cloud_technological.edna_erp.modules.seguridad.auth.controllers;

import com.cloud_technological.edna_erp.modules.seguridad.auth.dto.CreateSuperAdminDto;
import com.cloud_technological.edna_erp.modules.seguridad.auth.dto.LoginDto;
import com.cloud_technological.edna_erp.modules.seguridad.auth.dto.LoginResponseDto;
import com.cloud_technological.edna_erp.modules.seguridad.auth.services.AuthService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * Login con email + password.
     * Retorna JWT con empresaId, usuarioId, rol, sucursalId.
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponseDto>> login(@Valid @RequestBody LoginDto dto) {
        LoginResponseDto response = authService.login(dto);
        return ResponseEntity.ok(new ApiResponse<>(200, "Login exitoso", false, response));
    }

    /**
     * Bootstrap: crea empresa + sede principal + rol SUPER_ADMIN + primer usuario.
     * Solo disponible si no existe un super_admin previo con ese NIT/email.
     */
    @PostMapping("/super-admin/crear")
    public ResponseEntity<ApiResponse<LoginResponseDto>> crearSuperAdmin(
            @Valid @RequestBody CreateSuperAdminDto dto) {
        LoginResponseDto response = authService.crearSuperAdmin(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(201, "Super admin creado exitosamente", false, response));
    }
}
