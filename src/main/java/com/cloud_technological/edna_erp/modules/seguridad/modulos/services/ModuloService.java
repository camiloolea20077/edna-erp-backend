package com.cloud_technological.edna_erp.modules.seguridad.modulos.services;

import com.cloud_technological.edna_erp.modules.seguridad.modulos.dto.CreateModuloDto;
import com.cloud_technological.edna_erp.modules.seguridad.modulos.dto.ModuloDto;
import com.cloud_technological.edna_erp.modules.seguridad.modulos.dto.ModuloTableDto;
import com.cloud_technological.edna_erp.modules.seguridad.modulos.dto.UpdateModuloDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface ModuloService {
    PageImpl<ModuloTableDto> listar(PageableDto<?> pageable);
    ModuloDto obtenerPorId(Long id);
    ModuloDto crear(CreateModuloDto dto);
    ModuloDto actualizar(Long id, UpdateModuloDto dto);
    void eliminar(Long id);
}
