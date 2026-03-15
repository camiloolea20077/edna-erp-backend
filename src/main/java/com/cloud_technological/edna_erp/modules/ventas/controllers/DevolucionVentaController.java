package com.cloud_technological.edna_erp.modules.ventas.controllers;

import com.cloud_technological.edna_erp.modules.ventas.dto.devolucionventa.CreateDevolucionVentaDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.devolucionventa.DevolucionVentaDetalleDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.devolucionventa.DevolucionVentaDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.devolucionventa.DevolucionVentaTableDto;
import com.cloud_technological.edna_erp.modules.ventas.services.DevolucionVentaService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/devoluciones-venta")
public class DevolucionVentaController {

    @Autowired private DevolucionVentaService devolucionVentaService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<DevolucionVentaTableDto>>> listar(
            @RequestBody PageableDto<?> pageable) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                devolucionVentaService.listar(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DevolucionVentaDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                devolucionVentaService.obtenerPorId(id)));
    }

    @GetMapping("/{id}/detalle")
    public ResponseEntity<ApiResponse<List<DevolucionVentaDetalleDto>>> listarDetalle(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                devolucionVentaService.listarDetalle(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<DevolucionVentaDto>> crear(
            @Valid @RequestBody CreateDevolucionVentaDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Devolución de venta creada", false,
                devolucionVentaService.crear(dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        devolucionVentaService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Devolución de venta eliminada", false, null));
    }
}
