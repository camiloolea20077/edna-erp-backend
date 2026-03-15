package com.cloud_technological.edna_erp.modules.seguridad.permisos.services;

import com.cloud_technological.edna_erp.modules.seguridad.permisos.dto.CreatePermisoDto;
import com.cloud_technological.edna_erp.modules.seguridad.permisos.dto.PermisoDto;
import com.cloud_technological.edna_erp.modules.seguridad.permisos.dto.PermisoTableDto;
import com.cloud_technological.edna_erp.modules.seguridad.permisos.dto.UpdatePermisoDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface PermisoService {
    PageImpl<PermisoTableDto> listar(PageableDto<?> pageable, Long moduloId);
    PermisoDto obtenerPorId(Long id);
    PermisoDto crear(CreatePermisoDto dto);
    PermisoDto actualizar(Long id, UpdatePermisoDto dto);
    void eliminar(Long id);
}
