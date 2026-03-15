package com.cloud_technological.edna_erp.modules.compras.services;

import com.cloud_technological.edna_erp.modules.compras.dto.devolucioncompra.CreateDevolucionCompraDto;
import com.cloud_technological.edna_erp.modules.compras.dto.devolucioncompra.DevolucionCompraDetalleDto;
import com.cloud_technological.edna_erp.modules.compras.dto.devolucioncompra.DevolucionCompraDto;
import com.cloud_technological.edna_erp.modules.compras.dto.devolucioncompra.DevolucionCompraTableDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

import java.util.List;

public interface DevolucionCompraService {
    PageImpl<DevolucionCompraTableDto> listar(PageableDto<?> pageable);
    DevolucionCompraDto obtenerPorId(Long id);
    List<DevolucionCompraDetalleDto> listarDetalle(Long devolucionId);
    DevolucionCompraDto crear(CreateDevolucionCompraDto dto);
    void eliminar(Long id);
}
