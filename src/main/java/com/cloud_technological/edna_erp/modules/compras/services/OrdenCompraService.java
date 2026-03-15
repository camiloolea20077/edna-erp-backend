package com.cloud_technological.edna_erp.modules.compras.services;

import com.cloud_technological.edna_erp.modules.compras.dto.ordencompra.CreateOrdenCompraDto;
import com.cloud_technological.edna_erp.modules.compras.dto.ordencompra.OrdenCompraDetalleDto;
import com.cloud_technological.edna_erp.modules.compras.dto.ordencompra.OrdenCompraDto;
import com.cloud_technological.edna_erp.modules.compras.dto.ordencompra.OrdenCompraTableDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

import java.util.List;

public interface OrdenCompraService {
    PageImpl<OrdenCompraTableDto> listar(PageableDto<?> pageable);
    OrdenCompraDto obtenerPorId(Long id);
    List<OrdenCompraDetalleDto> listarDetalle(Long ordenId);
    OrdenCompraDto crear(CreateOrdenCompraDto dto);
    OrdenCompraDto actualizar(Long id, CreateOrdenCompraDto dto);
    void eliminar(Long id);
}
