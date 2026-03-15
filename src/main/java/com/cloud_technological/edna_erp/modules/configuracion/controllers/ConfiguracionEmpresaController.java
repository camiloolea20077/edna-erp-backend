package com.cloud_technological.edna_erp.modules.configuracion.controllers;

import com.cloud_technological.edna_erp.modules.configuracion.dto.configuracion.ConfiguracionEmpresaDto;
import com.cloud_technological.edna_erp.modules.configuracion.dto.configuracion.ConfiguracionEmpresaTableDto;
import com.cloud_technological.edna_erp.modules.configuracion.dto.configuracion.CreateConfiguracionEmpresaDto;
import com.cloud_technological.edna_erp.modules.configuracion.dto.configuracion.UpdateConfiguracionEmpresaDto;
import com.cloud_technological.edna_erp.modules.configuracion.services.ConfiguracionEmpresaService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/configuracion-empresa")
public class ConfiguracionEmpresaController {

    @Autowired private ConfiguracionEmpresaService configuracionService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<ConfiguracionEmpresaTableDto>>> listar(@RequestBody PageableDto<Object> pageable) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, configuracionService.listar(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ConfiguracionEmpresaDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, configuracionService.obtenerPorId(id)));
    }

    @GetMapping("/clave/{clave}")
    public ResponseEntity<ApiResponse<ConfiguracionEmpresaDto>> obtenerPorClave(@PathVariable String clave) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, configuracionService.obtenerPorClave(clave)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<ConfiguracionEmpresaDto>> crear(@Valid @RequestBody CreateConfiguracionEmpresaDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Configuración creada", false, configuracionService.crear(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ConfiguracionEmpresaDto>> actualizar(@PathVariable Long id, @RequestBody UpdateConfiguracionEmpresaDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Configuración actualizada", false, configuracionService.actualizar(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        configuracionService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Configuración eliminada", false, null));
    }
}
