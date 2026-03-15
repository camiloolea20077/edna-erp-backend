package com.cloud_technological.edna_erp.modules.seguridad.roles.services.impl;

import com.cloud_technological.edna_erp.modules.seguridad.roles.dto.rol.CreateRolDto;
import com.cloud_technological.edna_erp.modules.seguridad.roles.dto.rol.RolDto;
import com.cloud_technological.edna_erp.modules.seguridad.roles.dto.rol.RolTableDto;
import com.cloud_technological.edna_erp.modules.seguridad.roles.dto.rol.UpdateRolDto;
import com.cloud_technological.edna_erp.modules.seguridad.roles.entities.RolEntity;
import com.cloud_technological.edna_erp.modules.seguridad.roles.repositories.jpa.RolJPARepository;
import com.cloud_technological.edna_erp.modules.seguridad.roles.repositories.query.RolQueryRepository;
import com.cloud_technological.edna_erp.modules.seguridad.roles.services.RolService;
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
public class RolServiceImpl implements RolService {

    @Autowired private RolJPARepository rolJPARepository;
    @Autowired private RolQueryRepository rolQueryRepository;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<RolTableDto> listar(PageableDto<?> pageable) {
        return rolQueryRepository.listar(pageable, getEmpresaId());
    }

    @Override
    @Transactional(readOnly = true)
    public RolDto obtenerPorId(Long id) {
        return rolQueryRepository.obtenerPorId(id, getEmpresaId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Rol no encontrado"));
    }

    @Override
    public RolDto crear(CreateRolDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        if (rolJPARepository.existsByNombreIgnoreCaseAndEmpresaIdAndDeletedAtIsNull(dto.getNombre(), empresaId)) {
            throw new GlobalException(HttpStatus.CONFLICT, "Ya existe un rol con el nombre: " + dto.getNombre());
        }
        RolEntity entity = new RolEntity();
        entity.setEmpresaId(empresaId);
        entity.setNombre(dto.getNombre().toUpperCase());
        entity.setDescripcion(dto.getDescripcion());
        entity.setEsSistema((short) 0);
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);
        RolEntity saved = rolJPARepository.save(entity);
        return obtenerPorId(saved.getId());
    }

    @Override
    public RolDto actualizar(Long id, UpdateRolDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        RolEntity entity = rolJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Rol no encontrado"));
        if (entity.getEsSistema() == 1) {
            throw new GlobalException(HttpStatus.FORBIDDEN, "No se puede modificar un rol de sistema");
        }
        if (rolJPARepository.existsByNombreIgnoreCaseAndEmpresaIdAndIdNotAndDeletedAtIsNull(dto.getNombre(), empresaId, id)) {
            throw new GlobalException(HttpStatus.CONFLICT, "Ya existe otro rol con el nombre: " + dto.getNombre());
        }
        entity.setNombre(dto.getNombre().toUpperCase());
        entity.setDescripcion(dto.getDescripcion());
        if (dto.getActivo() != null) entity.setActivo(dto.getActivo());
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        rolJPARepository.save(entity);
        return obtenerPorId(id);
    }

    @Override
    public void eliminar(Long id) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        RolEntity entity = rolJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Rol no encontrado"));
        if (entity.getEsSistema() == 1) {
            throw new GlobalException(HttpStatus.FORBIDDEN, "No se puede eliminar un rol de sistema");
        }
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedBy(usuarioId);
        rolJPARepository.save(entity);
    }
}
