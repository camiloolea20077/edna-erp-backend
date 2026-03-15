package com.cloud_technological.edna_erp.modules.ventas.services;

import com.cloud_technological.edna_erp.modules.ventas.dto.pedido.CreatePedidoDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.pedido.PedidoDetalleDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.pedido.PedidoDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.pedido.PedidoTableDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

import java.util.List;

public interface PedidoService {
    PageImpl<PedidoTableDto> listar(PageableDto<?> pageable);
    PedidoDto obtenerPorId(Long id);
    List<PedidoDetalleDto> listarDetalle(Long pedidoId);
    PedidoDto crear(CreatePedidoDto dto);
    void eliminar(Long id);
    PedidoDto convertirDesdeCotizacion(Long cotizacionId);
}
