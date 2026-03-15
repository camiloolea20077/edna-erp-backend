package com.cloud_technological.edna_erp.modules.ventas.services;

import com.cloud_technological.edna_erp.modules.ventas.dto.facturaventa.CreateFacturaVentaDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.facturaventa.FacturaVentaDetalleDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.facturaventa.FacturaVentaDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.facturaventa.FacturaVentaTableDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

import java.util.List;

public interface FacturaVentaService {
    PageImpl<FacturaVentaTableDto> listar(PageableDto<?> pageable);
    FacturaVentaDto obtenerPorId(Long id);
    List<FacturaVentaDetalleDto> listarDetalle(Long facturaId);
    FacturaVentaDto crear(CreateFacturaVentaDto dto);
    void eliminar(Long id);
}
