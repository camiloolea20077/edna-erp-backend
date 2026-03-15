package com.cloud_technological.edna_erp.modules.core.notificaciones.controllers;

import com.cloud_technological.edna_erp.modules.core.notificaciones.dto.NotificacionTableDto;
import com.cloud_technological.edna_erp.modules.core.notificaciones.services.NotificacionService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notificaciones")
public class NotificacionController {

    @Autowired private NotificacionService notificacionService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<NotificacionTableDto>>> listar(@RequestBody PageableDto<?> pageable) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, notificacionService.listar(pageable)));
    }

    @PostMapping("/marcar-leida/{id}")
    public ResponseEntity<ApiResponse<Void>> marcarLeida(@PathVariable Long id) {
        notificacionService.marcarLeida(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Notificación marcada como leída", false, null));
    }

    @GetMapping("/no-leidas/count")
    public ResponseEntity<ApiResponse<Integer>> contarNoLeidas() {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, notificacionService.contarNoLeidas()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        notificacionService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Notificación eliminada", false, null));
    }
}
