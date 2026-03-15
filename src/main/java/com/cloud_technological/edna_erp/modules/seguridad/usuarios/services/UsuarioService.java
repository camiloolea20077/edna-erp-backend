package com.cloud_technological.edna_erp.modules.seguridad.usuarios.services;

import com.cloud_technological.edna_erp.modules.seguridad.usuarios.dto.usuario.CambiarPasswordDto;
import com.cloud_technological.edna_erp.modules.seguridad.usuarios.dto.usuario.CreateUsuarioDto;
import com.cloud_technological.edna_erp.modules.seguridad.usuarios.dto.usuario.UsuarioDto;
import com.cloud_technological.edna_erp.modules.seguridad.usuarios.dto.usuario.UsuarioTableDto;
import com.cloud_technological.edna_erp.modules.seguridad.usuarios.dto.usuario.UpdateUsuarioDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface UsuarioService {
    PageImpl<UsuarioTableDto> listar(PageableDto<?> pageable);
    UsuarioDto obtenerPorId(Long id);
    UsuarioDto crear(CreateUsuarioDto dto);
    UsuarioDto actualizar(Long id, UpdateUsuarioDto dto);
    void eliminar(Long id);
    void cambiarPassword(Long id, CambiarPasswordDto dto);
    void resetPassword(Long id, String nuevaPassword);
}
