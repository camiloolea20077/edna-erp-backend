package com.cloud_technological.edna_erp.modules.tesoreria.controllers;

import com.cloud_technological.edna_erp.modules.tesoreria.dto.cuentabancaria.CreateCuentaBancariaDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.cuentabancaria.CuentaBancariaDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.cuentabancaria.CuentaBancariaTableDto;
import com.cloud_technological.edna_erp.modules.tesoreria.services.CuentaBancariaService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cuentas-bancarias")
public class CuentaBancariaController {

    @Autowired private CuentaBancariaService cuentaBancariaService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<CuentaBancariaTableDto>>> listar(
            @RequestBody PageableDto<?> pageable) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                cuentaBancariaService.listar(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CuentaBancariaDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                cuentaBancariaService.obtenerPorId(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<CuentaBancariaDto>> crear(
            @Valid @RequestBody CreateCuentaBancariaDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Cuenta bancaria creada", false,
                cuentaBancariaService.crear(dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        cuentaBancariaService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Cuenta bancaria eliminada", false, null));
    }
}
