package com.cloud_technological.edna_erp.modules.contabilidad.services;

import com.cloud_technological.edna_erp.modules.contabilidad.dto.comprobante.ComprobanteDetalleDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.comprobante.ComprobanteDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.comprobante.ComprobanteTableDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.comprobante.CreateComprobanteDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

import java.util.List;

public interface ComprobanteService {
    PageImpl<ComprobanteTableDto> listar(PageableDto<?> pageable);
    ComprobanteDto obtenerPorId(Long id);
    List<ComprobanteDetalleDto> listarDetalle(Long comprobanteId);
    ComprobanteDto crear(CreateComprobanteDto dto);
    void eliminar(Long id);
}
