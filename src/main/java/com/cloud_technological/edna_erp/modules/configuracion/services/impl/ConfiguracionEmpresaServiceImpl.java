package com.cloud_technological.edna_erp.modules.configuracion.services.impl;

import com.cloud_technological.edna_erp.modules.configuracion.dto.configuracion.ConfiguracionEmpresaDto;
import com.cloud_technological.edna_erp.modules.configuracion.dto.configuracion.ConfiguracionEmpresaTableDto;
import com.cloud_technological.edna_erp.modules.configuracion.dto.configuracion.CreateConfiguracionEmpresaDto;
import com.cloud_technological.edna_erp.modules.configuracion.dto.configuracion.UpdateConfiguracionEmpresaDto;
import com.cloud_technological.edna_erp.modules.configuracion.entities.ConfiguracionEmpresaEntity;
import com.cloud_technological.edna_erp.modules.configuracion.repositories.jpa.ConfiguracionEmpresaJPARepository;
import com.cloud_technological.edna_erp.modules.configuracion.repositories.query.ConfiguracionEmpresaQueryRepository;
import com.cloud_technological.edna_erp.modules.configuracion.services.ConfiguracionEmpresaService;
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
public class ConfiguracionEmpresaServiceImpl implements ConfiguracionEmpresaService {

    @Autowired private ConfiguracionEmpresaJPARepository configuracionJPARepository;
    @Autowired private ConfiguracionEmpresaQueryRepository configuracionQueryRepository;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<ConfiguracionEmpresaTableDto> listar(PageableDto<Object> pageable) {
        return configuracionQueryRepository.listar(pageable, getEmpresaId());
    }

    @Override
    @Transactional(readOnly = true)
    public ConfiguracionEmpresaDto obtenerPorId(Long id) {
        return configuracionQueryRepository.obtenerPorId(id, getEmpresaId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Configuración no encontrada"));
    }

    @Override
    @Transactional(readOnly = true)
    public ConfiguracionEmpresaDto obtenerPorClave(String clave) {
        Long empresaId = getEmpresaId();
        ConfiguracionEmpresaEntity entity = configuracionJPARepository
                .findByClaveAndEmpresaIdAndDeletedAtIsNull(clave, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Configuración no encontrada: " + clave));
        return configuracionQueryRepository.obtenerPorId(entity.getId(), empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Configuración no encontrada"));
    }

    @Override
    public ConfiguracionEmpresaDto crear(CreateConfiguracionEmpresaDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        if (configuracionJPARepository.existsByClaveAndEmpresaIdAndDeletedAtIsNull(dto.getClave(), empresaId)) {
            throw new GlobalException(HttpStatus.CONFLICT, "Ya existe la configuración con clave: " + dto.getClave());
        }
        ConfiguracionEmpresaEntity entity = new ConfiguracionEmpresaEntity();
        entity.setEmpresaId(empresaId);
        entity.setClave(dto.getClave());
        entity.setValor(dto.getValor());
        entity.setTipoDato(dto.getTipoDato() != null ? dto.getTipoDato() : "string");
        entity.setDescripcion(dto.getDescripcion());
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);
        ConfiguracionEmpresaEntity saved = configuracionJPARepository.save(entity);
        return obtenerPorId(saved.getId());
    }

    @Override
    public ConfiguracionEmpresaDto actualizar(Long id, UpdateConfiguracionEmpresaDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        ConfiguracionEmpresaEntity entity = configuracionJPARepository
                .findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Configuración no encontrada"));
        entity.setValor(dto.getValor());
        if (dto.getTipoDato() != null) entity.setTipoDato(dto.getTipoDato());
        entity.setDescripcion(dto.getDescripcion());
        if (dto.getActivo() != null) entity.setActivo(dto.getActivo());
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        configuracionJPARepository.save(entity);
        return obtenerPorId(id);
    }

    @Override
    public void eliminar(Long id) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        ConfiguracionEmpresaEntity entity = configuracionJPARepository
                .findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Configuración no encontrada"));
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedBy(usuarioId);
        configuracionJPARepository.save(entity);
    }
}
