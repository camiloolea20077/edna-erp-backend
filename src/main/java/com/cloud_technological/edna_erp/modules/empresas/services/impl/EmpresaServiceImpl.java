package com.cloud_technological.edna_erp.modules.empresas.services.impl;

import com.cloud_technological.edna_erp.modules.empresas.dto.empresa.CreateEmpresaDto;
import com.cloud_technological.edna_erp.modules.empresas.dto.empresa.EmpresaDto;
import com.cloud_technological.edna_erp.modules.empresas.dto.empresa.EmpresaTableDto;
import com.cloud_technological.edna_erp.modules.empresas.dto.empresa.UpdateEmpresaDto;
import com.cloud_technological.edna_erp.modules.empresas.entities.EmpresaEntity;
import com.cloud_technological.edna_erp.modules.empresas.repositories.jpa.EmpresaJPARepository;
import com.cloud_technological.edna_erp.modules.empresas.repositories.query.EmpresaQueryRepository;
import com.cloud_technological.edna_erp.modules.empresas.services.EmpresaService;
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
public class EmpresaServiceImpl implements EmpresaService {

    @Autowired
    private EmpresaJPARepository empresaJPARepository;

    @Autowired
    private EmpresaQueryRepository empresaQueryRepository;

    @Autowired
    private SecurityUtils securityUtils;

    @Override
    @Transactional(readOnly = true)
    public PageImpl<EmpresaTableDto> listar(PageableDto<?> pageable) {
        return empresaQueryRepository.listar(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public EmpresaDto obtenerPorId(Long id) {
        return empresaQueryRepository.obtenerPorId(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Empresa no encontrada"));
    }

    @Override
    public EmpresaDto crear(CreateEmpresaDto dto) {
        if (empresaJPARepository.existsByNitAndDeletedAtIsNull(dto.getNit())) {
            throw new GlobalException(HttpStatus.CONFLICT, "Ya existe una empresa con el NIT: " + dto.getNit());
        }
        Long usuarioId = securityUtils.getUsuarioId();
        EmpresaEntity entity = new EmpresaEntity();
        entity.setNombre(dto.getNombre());
        entity.setRazonSocial(dto.getRazonSocial());
        entity.setNit(dto.getNit());
        entity.setTelefono(dto.getTelefono());
        entity.setEmail(dto.getEmail());
        entity.setDireccion(dto.getDireccion());
        entity.setPaisId(dto.getPaisId());
        entity.setDepartamentoId(dto.getDepartamentoId());
        entity.setCiudadId(dto.getCiudadId());
        entity.setCodigoPostal(dto.getCodigoPostal());
        entity.setLogoUrl(dto.getLogoUrl());
        entity.setSitioWeb(dto.getSitioWeb());
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);
        EmpresaEntity saved = empresaJPARepository.save(entity);
        return obtenerPorId(saved.getId());
    }

    @Override
    public EmpresaDto actualizar(Long id, UpdateEmpresaDto dto) {
        EmpresaEntity entity = empresaJPARepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Empresa no encontrada"));
        if (empresaJPARepository.existsByNitAndIdNotAndDeletedAtIsNull(dto.getNit(), id)) {
            throw new GlobalException(HttpStatus.CONFLICT, "Ya existe otra empresa con el NIT: " + dto.getNit());
        }
        Long usuarioId = securityUtils.getUsuarioId();
        entity.setNombre(dto.getNombre());
        entity.setRazonSocial(dto.getRazonSocial());
        entity.setNit(dto.getNit());
        entity.setTelefono(dto.getTelefono());
        entity.setEmail(dto.getEmail());
        entity.setDireccion(dto.getDireccion());
        entity.setPaisId(dto.getPaisId());
        entity.setDepartamentoId(dto.getDepartamentoId());
        entity.setCiudadId(dto.getCiudadId());
        entity.setCodigoPostal(dto.getCodigoPostal());
        entity.setLogoUrl(dto.getLogoUrl());
        entity.setSitioWeb(dto.getSitioWeb());
        if (dto.getActivo() != null) entity.setActivo(dto.getActivo());
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        empresaJPARepository.save(entity);
        return obtenerPorId(id);
    }

    @Override
    public void eliminar(Long id) {
        EmpresaEntity entity = empresaJPARepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Empresa no encontrada"));
        Long usuarioId = securityUtils.getUsuarioId();
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedBy(usuarioId);
        empresaJPARepository.save(entity);
    }
}
