package com.cloud_technological.edna_erp.modules.geografia.services;

import com.cloud_technological.edna_erp.modules.geografia.dto.ciudad.CiudadDto;
import com.cloud_technological.edna_erp.modules.geografia.dto.ciudad.CiudadTableDto;
import com.cloud_technological.edna_erp.modules.geografia.dto.ciudad.CreateCiudadDto;
import com.cloud_technological.edna_erp.modules.geografia.dto.ciudad.UpdateCiudadDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface CiudadService {
    PageImpl<CiudadTableDto> listar(PageableDto<?> pageable, Long paisId, Long departamentoId);
    CiudadDto obtenerPorId(Long id);
    CiudadDto crear(CreateCiudadDto dto);
    CiudadDto actualizar(Long id, UpdateCiudadDto dto);
    void eliminar(Long id);
}
