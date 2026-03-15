package com.cloud_technological.edna_erp.modules.seguridad.roles.services;

import com.cloud_technological.edna_erp.modules.seguridad.roles.dto.rol.CreateRolDto;
import com.cloud_technological.edna_erp.modules.seguridad.roles.dto.rol.RolDto;
import com.cloud_technological.edna_erp.modules.seguridad.roles.dto.rol.RolTableDto;
import com.cloud_technological.edna_erp.modules.seguridad.roles.dto.rol.UpdateRolDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface RolService {
    PageImpl<RolTableDto> listar(PageableDto<?> pageable);
    RolDto obtenerPorId(Long id);
    RolDto crear(CreateRolDto dto);
    RolDto actualizar(Long id, UpdateRolDto dto);
    void eliminar(Long id);
}
