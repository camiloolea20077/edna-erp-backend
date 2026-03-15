package com.cloud_technological.edna_erp.modules.seguridad.usuarios.controllers;

import com.cloud_technological.edna_erp.modules.seguridad.usuarios.dto.usuario.CambiarPasswordDto;
import com.cloud_technological.edna_erp.modules.seguridad.usuarios.dto.usuario.CreateUsuarioDto;
import com.cloud_technological.edna_erp.modules.seguridad.usuarios.dto.usuario.UsuarioDto;
import com.cloud_technological.edna_erp.modules.seguridad.usuarios.dto.usuario.UsuarioTableDto;
import com.cloud_technological.edna_erp.modules.seguridad.usuarios.dto.usuario.UpdateUsuarioDto;
import com.cloud_technological.edna_erp.modules.seguridad.usuarios.services.UsuarioService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<UsuarioTableDto>>> listar(
            @RequestBody PageableDto<?> pageable) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, usuarioService.listar(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UsuarioDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, usuarioService.obtenerPorId(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<UsuarioDto>> crear(@Valid @RequestBody CreateUsuarioDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(201, "Usuario creado", false, usuarioService.crear(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UsuarioDto>> actualizar(
            @PathVariable Long id, @Valid @RequestBody UpdateUsuarioDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Usuario actualizado", false,
                usuarioService.actualizar(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        usuarioService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Usuario eliminado", false, null));
    }

    @PutMapping("/{id}/cambiar-password")
    public ResponseEntity<ApiResponse<Void>> cambiarPassword(
            @PathVariable Long id, @Valid @RequestBody CambiarPasswordDto dto) {
        usuarioService.cambiarPassword(id, dto);
        return ResponseEntity.ok(new ApiResponse<>(200, "Contraseña actualizada", false, null));
    }

    @PutMapping("/{id}/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @PathVariable Long id, @RequestBody Map<String, String> body) {
        String nuevaPassword = body.get("password");
        if (nuevaPassword == null || nuevaPassword.length() < 8) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(400, "La contraseña debe tener mínimo 8 caracteres", true, null));
        }
        usuarioService.resetPassword(id, nuevaPassword);
        return ResponseEntity.ok(new ApiResponse<>(200, "Contraseña reseteada", false, null));
    }
}
