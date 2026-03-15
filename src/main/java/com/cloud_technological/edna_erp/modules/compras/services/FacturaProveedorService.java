package com.cloud_technological.edna_erp.modules.compras.services;

import com.cloud_technological.edna_erp.modules.compras.dto.facturaproveedor.CreateFacturaProveedorDto;
import com.cloud_technological.edna_erp.modules.compras.dto.facturaproveedor.FacturaProveedorDetalleDto;
import com.cloud_technological.edna_erp.modules.compras.dto.facturaproveedor.FacturaProveedorDto;
import com.cloud_technological.edna_erp.modules.compras.dto.facturaproveedor.FacturaProveedorTableDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

import java.util.List;

public interface FacturaProveedorService {
    PageImpl<FacturaProveedorTableDto> listar(PageableDto<?> pageable);
    FacturaProveedorDto obtenerPorId(Long id);
    List<FacturaProveedorDetalleDto> listarDetalle(Long facturaId);
    FacturaProveedorDto crear(CreateFacturaProveedorDto dto);
    void eliminar(Long id);
}
