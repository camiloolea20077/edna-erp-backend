package com.cloud_technological.edna_erp.modules.ventas.services;

import com.cloud_technological.edna_erp.modules.ventas.dto.devolucionventa.CreateDevolucionVentaDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.devolucionventa.DevolucionVentaDetalleDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.devolucionventa.DevolucionVentaDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.devolucionventa.DevolucionVentaTableDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

import java.util.List;

public interface DevolucionVentaService {
    PageImpl<DevolucionVentaTableDto> listar(PageableDto<?> pageable);
    DevolucionVentaDto obtenerPorId(Long id);
    List<DevolucionVentaDetalleDto> listarDetalle(Long devolucionId);
    DevolucionVentaDto crear(CreateDevolucionVentaDto dto);
    void eliminar(Long id);
}
