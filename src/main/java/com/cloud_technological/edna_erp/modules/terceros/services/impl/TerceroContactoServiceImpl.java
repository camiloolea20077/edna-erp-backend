package com.cloud_technological.edna_erp.modules.terceros.services.impl;

import com.cloud_technological.edna_erp.modules.terceros.dto.contacto.CreateTerceroContactoDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.contacto.TerceroContactoDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.contacto.UpdateTerceroContactoDto;
import com.cloud_technological.edna_erp.modules.terceros.entities.TerceroContactoEntity;
import com.cloud_technological.edna_erp.modules.terceros.repositories.jpa.TerceroContactoJPARepository;
import com.cloud_technological.edna_erp.modules.terceros.repositories.query.TerceroContactoQueryRepository;
import com.cloud_technological.edna_erp.modules.terceros.services.TerceroContactoService;
import com.cloud_technological.edna_erp.utils.GlobalException;
import com.cloud_technological.edna_erp.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class TerceroContactoServiceImpl implements TerceroContactoService {

    @Autowired private TerceroContactoJPARepository contactoJPARepository;
    @Autowired private TerceroContactoQueryRepository contactoQueryRepository;
    @Autowired private SecurityUtils securityUtils;

    @Override
    @Transactional(readOnly = true)
    public List<TerceroContactoDto> listarPorTercero(Long terceroId) {
        return contactoQueryRepository.listarPorTercero(terceroId);
    }

    @Override
    @Transactional(readOnly = true)
    public TerceroContactoDto obtenerPorId(Long id) {
        return contactoQueryRepository.obtenerPorId(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Contacto no encontrado"));
    }

    @Override
    public TerceroContactoDto crear(Long terceroId, CreateTerceroContactoDto dto) {
        Long usuarioId = securityUtils.getUsuarioId();
        TerceroContactoEntity entity = new TerceroContactoEntity();
        entity.setTerceroId(terceroId);
        entity.setNombre(dto.getNombre());
        entity.setCargo(dto.getCargo());
        entity.setTelefono(dto.getTelefono());
        entity.setCelular(dto.getCelular());
        entity.setEmail(dto.getEmail());
        entity.setEsPrincipal(dto.getEsPrincipal() != null ? dto.getEsPrincipal() : (short) 0);
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);
        TerceroContactoEntity saved = contactoJPARepository.save(entity);
        return obtenerPorId(saved.getId());
    }

    @Override
    public TerceroContactoDto actualizar(Long id, Long terceroId, UpdateTerceroContactoDto dto) {
        Long usuarioId = securityUtils.getUsuarioId();
        TerceroContactoEntity entity = contactoJPARepository.findByIdAndTerceroIdAndDeletedAtIsNull(id, terceroId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Contacto no encontrado"));
        entity.setNombre(dto.getNombre());
        entity.setCargo(dto.getCargo());
        entity.setTelefono(dto.getTelefono());
        entity.setCelular(dto.getCelular());
        entity.setEmail(dto.getEmail());
        if (dto.getEsPrincipal() != null) entity.setEsPrincipal(dto.getEsPrincipal());
        if (dto.getActivo() != null) entity.setActivo(dto.getActivo());
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        contactoJPARepository.save(entity);
        return obtenerPorId(id);
    }

    @Override
    public void eliminar(Long id, Long terceroId) {
        Long usuarioId = securityUtils.getUsuarioId();
        TerceroContactoEntity entity = contactoJPARepository.findByIdAndTerceroIdAndDeletedAtIsNull(id, terceroId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Contacto no encontrado"));
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedBy(usuarioId);
        contactoJPARepository.save(entity);
    }
}
