package com.cloud_technological.edna_erp.modules.compras.controllers;

import com.cloud_technological.edna_erp.modules.compras.dto.facturaproveedor.CreateFacturaProveedorDto;
import com.cloud_technological.edna_erp.modules.compras.dto.facturaproveedor.FacturaProveedorDetalleDto;
import com.cloud_technological.edna_erp.modules.compras.dto.facturaproveedor.FacturaProveedorDto;
import com.cloud_technological.edna_erp.modules.compras.dto.facturaproveedor.FacturaProveedorTableDto;
import com.cloud_technological.edna_erp.modules.compras.services.FacturaProveedorService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/facturas-proveedor")
public class FacturaProveedorController {

    @Autowired private FacturaProveedorService facturaProveedorService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<FacturaProveedorTableDto>>> listar(
            @RequestBody PageableDto<?> pageable) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                facturaProveedorService.listar(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FacturaProveedorDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                facturaProveedorService.obtenerPorId(id)));
    }

    @GetMapping("/{id}/detalle")
    public ResponseEntity<ApiResponse<List<FacturaProveedorDetalleDto>>> listarDetalle(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                facturaProveedorService.listarDetalle(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<FacturaProveedorDto>> crear(
            @Valid @RequestBody CreateFacturaProveedorDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Factura de proveedor creada", false,
                facturaProveedorService.crear(dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        facturaProveedorService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Factura de proveedor eliminada", false, null));
    }
}
