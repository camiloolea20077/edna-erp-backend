package com.cloud_technological.edna_erp.modules.configuracion.services.impl;

import com.cloud_technological.edna_erp.modules.configuracion.dto.parametro.CreateParametroSistemaDto;
import com.cloud_technological.edna_erp.modules.configuracion.dto.parametro.ParametroSistemaDto;
import com.cloud_technological.edna_erp.modules.configuracion.dto.parametro.ParametroSistemaTableDto;
import com.cloud_technological.edna_erp.modules.configuracion.dto.parametro.UpdateParametroSistemaDto;
import com.cloud_technological.edna_erp.modules.configuracion.entities.ParametroSistemaEntity;
import com.cloud_technological.edna_erp.modules.configuracion.repositories.jpa.ParametroSistemaJPARepository;
import com.cloud_technological.edna_erp.modules.configuracion.repositories.query.ParametroSistemaQueryRepository;
import com.cloud_technological.edna_erp.modules.configuracion.services.ParametroSistemaService;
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
public class ParametroSistemaServiceImpl implements ParametroSistemaService {

    @Autowired private ParametroSistemaJPARepository parametroJPARepository;
    @Autowired private ParametroSistemaQueryRepository parametroQueryRepository;
    @Autowired private SecurityUtils securityUtils;

    @Override
    @Transactional(readOnly = true)
    public PageImpl<ParametroSistemaTableDto> listar(PageableDto<?> pageable) {
        return parametroQueryRepository.listar(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public ParametroSistemaDto obtenerPorId(Long id) {
        return parametroQueryRepository.obtenerPorId(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Parámetro no encontrado"));
    }

    @Override
    @Transactional(readOnly = true)
    public ParametroSistemaDto obtenerPorClave(String clave) {
        ParametroSistemaEntity entity = parametroJPARepository.findByClaveAndDeletedAtIsNull(clave)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Parámetro no encontrado: " + clave));
        return parametroQueryRepository.obtenerPorId(entity.getId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Parámetro no encontrado"));
    }

    @Override
    public ParametroSistemaDto crear(CreateParametroSistemaDto dto) {
        Long usuarioId = securityUtils.getUsuarioId();
        if (parametroJPARepository.existsByClaveIgnoreCaseAndDeletedAtIsNull(dto.getClave())) {
            throw new GlobalException(HttpStatus.CONFLICT, "Ya existe el parámetro con clave: " + dto.getClave());
        }
        ParametroSistemaEntity entity = new ParametroSistemaEntity();
        entity.setClave(dto.getClave());
        entity.setValor(dto.getValor());
        entity.setTipoDato(dto.getTipoDato() != null ? dto.getTipoDato() : "string");
        entity.setDescripcion(dto.getDescripcion());
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);
        ParametroSistemaEntity saved = parametroJPARepository.save(entity);
        return obtenerPorId(saved.getId());
    }

    @Override
    public ParametroSistemaDto actualizar(Long id, UpdateParametroSistemaDto dto) {
        Long usuarioId = securityUtils.getUsuarioId();
        ParametroSistemaEntity entity = parametroJPARepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Parámetro no encontrado"));
        entity.setValor(dto.getValor());
        if (dto.getTipoDato() != null) entity.setTipoDato(dto.getTipoDato());
        entity.setDescripcion(dto.getDescripcion());
        if (dto.getActivo() != null) entity.setActivo(dto.getActivo());
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        parametroJPARepository.save(entity);
        return obtenerPorId(id);
    }

    @Override
    public void eliminar(Long id) {
        Long usuarioId = securityUtils.getUsuarioId();
        ParametroSistemaEntity entity = parametroJPARepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Parámetro no encontrado"));
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedBy(usuarioId);
        parametroJPARepository.save(entity);
    }
}
