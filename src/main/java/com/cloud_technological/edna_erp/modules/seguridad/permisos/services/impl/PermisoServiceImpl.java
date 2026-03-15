package com.cloud_technological.edna_erp.modules.seguridad.permisos.services.impl;

import com.cloud_technological.edna_erp.modules.seguridad.permisos.dto.CreatePermisoDto;
import com.cloud_technological.edna_erp.modules.seguridad.permisos.dto.PermisoDto;
import com.cloud_technological.edna_erp.modules.seguridad.permisos.dto.PermisoTableDto;
import com.cloud_technological.edna_erp.modules.seguridad.permisos.dto.UpdatePermisoDto;
import com.cloud_technological.edna_erp.modules.seguridad.permisos.entities.PermisoEntity;
import com.cloud_technological.edna_erp.modules.seguridad.permisos.repositories.jpa.PermisoJPARepository;
import com.cloud_technological.edna_erp.modules.seguridad.permisos.repositories.query.PermisoQueryRepository;
import com.cloud_technological.edna_erp.modules.seguridad.permisos.services.PermisoService;
import com.cloud_technological.edna_erp.utils.GlobalException;
import com.cloud_technological.edna_erp.utils.PageableDto;
import com.cloud_technological.edna_erp.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class PermisoServiceImpl implements PermisoService {

    @Autowired private PermisoJPARepository permisoJPARepository;
    @Autowired private PermisoQueryRepository permisoQueryRepository;
    @Autowired private SecurityUtils securityUtils;

    @Override
    @Transactional(readOnly = true)
    public PageImpl<PermisoTableDto> listar(PageableDto<?> pageable, Long moduloId) {
        return permisoQueryRepository.listar(pageable, moduloId);
    }

    @Override
    @Transactional(readOnly = true)
    public PermisoDto obtenerPorId(Long id) {
        return permisoQueryRepository.obtenerPorId(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Permiso no encontrado"));
    }

    @Override
    public PermisoDto crear(CreatePermisoDto dto) {
        Long usuarioId = securityUtils.getUsuarioId();
        if (permisoJPARepository.existsByCodigoIgnoreCaseAndDeletedAtIsNull(dto.getCodigo())) {
            throw new GlobalException(HttpStatus.CONFLICT, "Ya existe un permiso con el código: " + dto.getCodigo());
        }
        PermisoEntity entity = new PermisoEntity();
        entity.setModuloId(dto.getModuloId());
        entity.setCodigo(dto.getCodigo().toUpperCase());
        entity.setNombre(dto.getNombre());
        entity.setDescripcion(dto.getDescripcion());
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);
        PermisoEntity saved = permisoJPARepository.save(entity);
        return obtenerPorId(saved.getId());
    }

    @Override
    public PermisoDto actualizar(Long id, UpdatePermisoDto dto) {
        Long usuarioId = securityUtils.getUsuarioId();
        PermisoEntity entity = permisoJPARepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Permiso no encontrado"));
        entity.setModuloId(dto.getModuloId());
        entity.setNombre(dto.getNombre());
        entity.setDescripcion(dto.getDescripcion());
        if (dto.getActivo() != null) entity.setActivo(dto.getActivo());
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        permisoJPARepository.save(entity);
        return obtenerPorId(id);
    }

    @Override
    public void eliminar(Long id) {
        Long usuarioId = securityUtils.getUsuarioId();
        PermisoEntity entity = permisoJPARepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Permiso no encontrado"));
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedBy(usuarioId);
        permisoJPARepository.save(entity);
    }
}
