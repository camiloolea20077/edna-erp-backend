package com.cloud_technological.edna_erp.modules.seguridad.modulos.services.impl;

import com.cloud_technological.edna_erp.modules.seguridad.modulos.dto.CreateModuloDto;
import com.cloud_technological.edna_erp.modules.seguridad.modulos.dto.ModuloDto;
import com.cloud_technological.edna_erp.modules.seguridad.modulos.dto.ModuloTableDto;
import com.cloud_technological.edna_erp.modules.seguridad.modulos.dto.UpdateModuloDto;
import com.cloud_technological.edna_erp.modules.seguridad.modulos.entities.ModuloEntity;
import com.cloud_technological.edna_erp.modules.seguridad.modulos.repositories.jpa.ModuloJPARepository;
import com.cloud_technological.edna_erp.modules.seguridad.modulos.repositories.query.ModuloQueryRepository;
import com.cloud_technological.edna_erp.modules.seguridad.modulos.services.ModuloService;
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
public class ModuloServiceImpl implements ModuloService {

    @Autowired private ModuloJPARepository moduloJPARepository;
    @Autowired private ModuloQueryRepository moduloQueryRepository;
    @Autowired private SecurityUtils securityUtils;

    @Override
    @Transactional(readOnly = true)
    public PageImpl<ModuloTableDto> listar(PageableDto<?> pageable) {
        return moduloQueryRepository.listar(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public ModuloDto obtenerPorId(Long id) {
        return moduloQueryRepository.obtenerPorId(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Módulo no encontrado"));
    }

    @Override
    public ModuloDto crear(CreateModuloDto dto) {
        Long usuarioId = securityUtils.getUsuarioId();
        if (moduloJPARepository.existsByCodigoIgnoreCaseAndDeletedAtIsNull(dto.getCodigo())) {
            throw new GlobalException(HttpStatus.CONFLICT, "Ya existe un módulo con el código: " + dto.getCodigo());
        }
        ModuloEntity entity = new ModuloEntity();
        entity.setCodigo(dto.getCodigo().toUpperCase());
        entity.setNombre(dto.getNombre());
        entity.setDescripcion(dto.getDescripcion());
        entity.setOrdenVisual(dto.getOrdenVisual());
        entity.setRuta(dto.getRuta());
        entity.setIcono(dto.getIcono());
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);
        ModuloEntity saved = moduloJPARepository.save(entity);
        return obtenerPorId(saved.getId());
    }

    @Override
    public ModuloDto actualizar(Long id, UpdateModuloDto dto) {
        Long usuarioId = securityUtils.getUsuarioId();
        ModuloEntity entity = moduloJPARepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Módulo no encontrado"));
        entity.setNombre(dto.getNombre());
        entity.setDescripcion(dto.getDescripcion());
        entity.setOrdenVisual(dto.getOrdenVisual());
        entity.setRuta(dto.getRuta());
        entity.setIcono(dto.getIcono());
        if (dto.getActivo() != null) entity.setActivo(dto.getActivo());
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        moduloJPARepository.save(entity);
        return obtenerPorId(id);
    }

    @Override
    public void eliminar(Long id) {
        Long usuarioId = securityUtils.getUsuarioId();
        ModuloEntity entity = moduloJPARepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Módulo no encontrado"));
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedBy(usuarioId);
        moduloJPARepository.save(entity);
    }
}
