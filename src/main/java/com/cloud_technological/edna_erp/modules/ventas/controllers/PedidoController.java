package com.cloud_technological.edna_erp.modules.ventas.controllers;

import com.cloud_technological.edna_erp.modules.ventas.dto.pedido.CreatePedidoDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.pedido.PedidoDetalleDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.pedido.PedidoDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.pedido.PedidoTableDto;
import com.cloud_technological.edna_erp.modules.ventas.services.PedidoService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    @Autowired private PedidoService pedidoService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<PedidoTableDto>>> listar(
            @RequestBody PageableDto<?> pageable) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                pedidoService.listar(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PedidoDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                pedidoService.obtenerPorId(id)));
    }

    @GetMapping("/{id}/detalle")
    public ResponseEntity<ApiResponse<List<PedidoDetalleDto>>> listarDetalle(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                pedidoService.listarDetalle(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<PedidoDto>> crear(
            @Valid @RequestBody CreatePedidoDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Pedido creado", false,
                pedidoService.crear(dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        pedidoService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Pedido eliminado", false, null));
    }

    @PostMapping("/desde-cotizacion/{cotizacionId}")
    public ResponseEntity<ApiResponse<PedidoDto>> convertirDesdeCotizacion(
            @PathVariable Long cotizacionId) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Pedido creado desde cotización", false,
                pedidoService.convertirDesdeCotizacion(cotizacionId)));
    }
}
