package com.cloud_technological.edna_erp.modules.productos.services.impl;

import com.cloud_technological.edna_erp.modules.productos.dto.unidad.CreateUnidadMedidaDto;
import com.cloud_technological.edna_erp.modules.productos.dto.unidad.UnidadMedidaDto;
import com.cloud_technological.edna_erp.modules.productos.dto.unidad.UnidadMedidaTableDto;
import com.cloud_technological.edna_erp.modules.productos.dto.unidad.UpdateUnidadMedidaDto;
import com.cloud_technological.edna_erp.modules.productos.entities.UnidadMedidaEntity;
import com.cloud_technological.edna_erp.modules.productos.repositories.jpa.UnidadMedidaJPARepository;
import com.cloud_technological.edna_erp.modules.productos.repositories.query.UnidadMedidaQueryRepository;
import com.cloud_technological.edna_erp.modules.productos.services.UnidadMedidaService;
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
public class UnidadMedidaServiceImpl implements UnidadMedidaService {

    @Autowired private UnidadMedidaJPARepository unidadMedidaJPARepository;
    @Autowired private UnidadMedidaQueryRepository unidadMedidaQueryRepository;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<UnidadMedidaTableDto> listar(PageableDto<?> pageable) {
        return unidadMedidaQueryRepository.listar(pageable, getEmpresaId());
    }

    @Override
    @Transactional(readOnly = true)
    public UnidadMedidaDto obtenerPorId(Long id) {
        return unidadMedidaQueryRepository.obtenerPorId(id, getEmpresaId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Unidad de medida no encontrada"));
    }

    @Override
    public UnidadMedidaDto crear(CreateUnidadMedidaDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        if (unidadMedidaJPARepository.existsByCodigoIgnoreCaseAndEmpresaIdAndDeletedAtIsNull(dto.getCodigo(), empresaId)) {
            throw new GlobalException(HttpStatus.CONFLICT, "Ya existe una unidad de medida con el código: " + dto.getCodigo());
        }
        UnidadMedidaEntity entity = new UnidadMedidaEntity();
        entity.setEmpresaId(empresaId);
        entity.setCodigo(dto.getCodigo());
        entity.setNombre(dto.getNombre());
        entity.setAbreviatura(dto.getAbreviatura());
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);
        UnidadMedidaEntity saved = unidadMedidaJPARepository.save(entity);
        return obtenerPorId(saved.getId());
    }

    @Override
    public UnidadMedidaDto actualizar(Long id, UpdateUnidadMedidaDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        UnidadMedidaEntity entity = unidadMedidaJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Unidad de medida no encontrada"));
        entity.setNombre(dto.getNombre());
        entity.setAbreviatura(dto.getAbreviatura());
        if (dto.getActivo() != null) entity.setActivo(dto.getActivo());
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        unidadMedidaJPARepository.save(entity);
        return obtenerPorId(id);
    }

    @Override
    public void eliminar(Long id) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        UnidadMedidaEntity entity = unidadMedidaJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Unidad de medida no encontrada"));
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedBy(usuarioId);
        unidadMedidaJPARepository.save(entity);
    }
}
