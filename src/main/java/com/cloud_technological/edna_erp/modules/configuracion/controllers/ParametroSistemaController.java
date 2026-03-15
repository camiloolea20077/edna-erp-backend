package com.cloud_technological.edna_erp.modules.configuracion.controllers;

import com.cloud_technological.edna_erp.modules.configuracion.dto.parametro.CreateParametroSistemaDto;
import com.cloud_technological.edna_erp.modules.configuracion.dto.parametro.ParametroSistemaDto;
import com.cloud_technological.edna_erp.modules.configuracion.dto.parametro.ParametroSistemaTableDto;
import com.cloud_technological.edna_erp.modules.configuracion.dto.parametro.UpdateParametroSistemaDto;
import com.cloud_technological.edna_erp.modules.configuracion.services.ParametroSistemaService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/parametros-sistema")
public class ParametroSistemaController {

    @Autowired private ParametroSistemaService parametroService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<ParametroSistemaTableDto>>> listar(@RequestBody PageableDto<?> pageable) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, parametroService.listar(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ParametroSistemaDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, parametroService.obtenerPorId(id)));
    }

    @GetMapping("/clave/{clave}")
    public ResponseEntity<ApiResponse<ParametroSistemaDto>> obtenerPorClave(@PathVariable String clave) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, parametroService.obtenerPorClave(clave)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<ParametroSistemaDto>> crear(@Valid @RequestBody CreateParametroSistemaDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Parámetro creado", false, parametroService.crear(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ParametroSistemaDto>> actualizar(@PathVariable Long id, @RequestBody UpdateParametroSistemaDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Parámetro actualizado", false, parametroService.actualizar(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        parametroService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Parámetro eliminado", false, null));
    }
}
