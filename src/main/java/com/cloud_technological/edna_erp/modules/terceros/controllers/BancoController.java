package com.cloud_technological.edna_erp.modules.terceros.controllers;

import com.cloud_technological.edna_erp.modules.terceros.dto.banco.BancoDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.banco.BancoTableDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.banco.CreateBancoDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.banco.UpdateBancoDto;
import com.cloud_technological.edna_erp.modules.terceros.services.BancoService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bancos")
public class BancoController {

    @Autowired private BancoService bancoService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<BancoTableDto>>> listar(@RequestBody PageableDto<?> pageable) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, bancoService.listar(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BancoDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, bancoService.obtenerPorId(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<BancoDto>> crear(@Valid @RequestBody CreateBancoDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Banco creado", false, bancoService.crear(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BancoDto>> actualizar(@PathVariable Long id, @Valid @RequestBody UpdateBancoDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Banco actualizado", false, bancoService.actualizar(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        bancoService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Banco eliminado", false, null));
    }
}
