package com.cloud_technological.edna_erp.modules.inventario.services.impl;

import com.cloud_technological.edna_erp.modules.inventario.dto.bodega.BodegaDto;
import com.cloud_technological.edna_erp.modules.inventario.dto.bodega.BodegaTableDto;
import com.cloud_technological.edna_erp.modules.inventario.dto.bodega.CreateBodegaDto;
import com.cloud_technological.edna_erp.modules.inventario.dto.bodega.UpdateBodegaDto;
import com.cloud_technological.edna_erp.modules.inventario.entities.BodegaEntity;
import com.cloud_technological.edna_erp.modules.inventario.repositories.jpa.BodegaJPARepository;
import com.cloud_technological.edna_erp.modules.inventario.repositories.query.BodegaQueryRepository;
import com.cloud_technological.edna_erp.modules.inventario.services.BodegaService;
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
public class BodegaServiceImpl implements BodegaService {

    @Autowired private BodegaJPARepository bodegaJPARepository;
    @Autowired private BodegaQueryRepository bodegaQueryRepository;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<BodegaTableDto> listar(PageableDto<?> pageable, Long sedeId) {
        return bodegaQueryRepository.listar(pageable, getEmpresaId(), sedeId);
    }

    @Override
    @Transactional(readOnly = true)
    public BodegaDto obtenerPorId(Long id) {
        return bodegaQueryRepository.obtenerPorId(id, getEmpresaId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Bodega no encontrada"));
    }

    @Override
    public BodegaDto crear(CreateBodegaDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        if (dto.getCodigo() != null && !dto.getCodigo().isBlank() &&
                bodegaJPARepository.existsByCodigoIgnoreCaseAndEmpresaIdAndSedeIdAndDeletedAtIsNull(
                        dto.getCodigo(), empresaId, dto.getSedeId())) {
            throw new GlobalException(HttpStatus.CONFLICT, "Ya existe una bodega con el código: " + dto.getCodigo());
        }
        boolean esPrimera = bodegaJPARepository.countByEmpresaIdAndSedeIdAndDeletedAtIsNull(empresaId, dto.getSedeId()) == 0;
        BodegaEntity entity = new BodegaEntity();
        entity.setEmpresaId(empresaId);
        entity.setSedeId(dto.getSedeId());
        entity.setCodigo(dto.getCodigo());
        entity.setNombre(dto.getNombre());
        entity.setDescripcion(dto.getDescripcion());
        entity.setEsPrincipal(esPrimera ? (short) 1 : (short) 0);
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);
        BodegaEntity saved = bodegaJPARepository.save(entity);
        return obtenerPorId(saved.getId());
    }

    @Override
    public BodegaDto actualizar(Long id, UpdateBodegaDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        BodegaEntity entity = bodegaJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Bodega no encontrada"));
        entity.setNombre(dto.getNombre());
        entity.setDescripcion(dto.getDescripcion());
        if (dto.getEsPrincipal() != null) entity.setEsPrincipal(dto.getEsPrincipal());
        if (dto.getActivo() != null) entity.setActivo(dto.getActivo());
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        bodegaJPARepository.save(entity);
        return obtenerPorId(id);
    }

    @Override
    public void eliminar(Long id) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        BodegaEntity entity = bodegaJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Bodega no encontrada"));
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedBy(usuarioId);
        bodegaJPARepository.save(entity);
    }
}
