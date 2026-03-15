package com.cloud_technological.edna_erp.modules.tesoreria.controllers;

import com.cloud_technological.edna_erp.modules.tesoreria.dto.aperturacaja.AperturaCajaDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.aperturacaja.AperturaCajaTableDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.aperturacaja.CreateAperturaCajaDto;
import com.cloud_technological.edna_erp.modules.tesoreria.services.AperturaCajaService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/aperturas-caja")
public class AperturaCajaController {

    @Autowired private AperturaCajaService aperturaCajaService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<AperturaCajaTableDto>>> listar(
            @RequestBody PageableDto<?> pageable,
            @RequestParam(required = false) Long cajaId) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                aperturaCajaService.listar(pageable, cajaId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AperturaCajaDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                aperturaCajaService.obtenerPorId(id)));
    }

    @PostMapping("/abrir")
    public ResponseEntity<ApiResponse<AperturaCajaDto>> abrir(
            @Valid @RequestBody CreateAperturaCajaDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Apertura de caja creada", false,
                aperturaCajaService.abrir(dto)));
    }

    @PostMapping("/cerrar/{id}")
    public ResponseEntity<ApiResponse<AperturaCajaDto>> cerrar(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Apertura de caja cerrada", false,
                aperturaCajaService.cerrar(id)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        aperturaCajaService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Apertura de caja eliminada", false, null));
    }
}
