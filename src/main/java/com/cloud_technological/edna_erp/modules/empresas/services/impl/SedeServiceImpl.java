package com.cloud_technological.edna_erp.modules.empresas.services.impl;

import com.cloud_technological.edna_erp.modules.empresas.dto.sede.CreateSedeDto;
import com.cloud_technological.edna_erp.modules.empresas.dto.sede.SedeDto;
import com.cloud_technological.edna_erp.modules.empresas.dto.sede.SedeTableDto;
import com.cloud_technological.edna_erp.modules.empresas.dto.sede.UpdateSedeDto;
import com.cloud_technological.edna_erp.modules.empresas.entities.SedeEntity;
import com.cloud_technological.edna_erp.modules.empresas.repositories.jpa.EmpresaJPARepository;
import com.cloud_technological.edna_erp.modules.empresas.repositories.jpa.SedeJPARepository;
import com.cloud_technological.edna_erp.modules.empresas.repositories.query.SedeQueryRepository;
import com.cloud_technological.edna_erp.modules.empresas.services.SedeService;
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
public class SedeServiceImpl implements SedeService {

    @Autowired
    private SedeJPARepository sedeJPARepository;

    @Autowired
    private EmpresaJPARepository empresaJPARepository;

    @Autowired
    private SedeQueryRepository sedeQueryRepository;

    @Autowired
    private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "No se pudo obtener la empresa del token");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<SedeTableDto> listar(PageableDto<?> pageable) {
        return sedeQueryRepository.listar(getEmpresaId(), pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public SedeDto obtenerPorId(Long id) {
        return sedeQueryRepository.obtenerPorId(id, getEmpresaId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Sede no encontrada"));
    }

    @Override
    public SedeDto crear(CreateSedeDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        empresaJPARepository.findByIdAndDeletedAtIsNull(empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Empresa no encontrada"));
        if (dto.getCodigo() != null && !dto.getCodigo().isBlank()
                && sedeJPARepository.existsByEmpresaIdAndCodigoAndDeletedAtIsNull(empresaId, dto.getCodigo())) {
            throw new GlobalException(HttpStatus.CONFLICT,
                    "Ya existe una sede con el código '" + dto.getCodigo() + "'");
        }
        boolean esPrimera = sedeJPARepository.countByEmpresaIdAndDeletedAtIsNull(empresaId) == 0;
        SedeEntity entity = new SedeEntity();
        entity.setEmpresaId(empresaId);
        entity.setCodigo(dto.getCodigo());
        entity.setNombre(dto.getNombre());
        entity.setTelefono(dto.getTelefono());
        entity.setEmail(dto.getEmail());
        entity.setDireccion(dto.getDireccion());
        entity.setPaisId(dto.getPaisId());
        entity.setDepartamentoId(dto.getDepartamentoId());
        entity.setCiudadId(dto.getCiudadId());
        entity.setEsPrincipal(esPrimera ? (short) 1 : (short) 0);
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);
        SedeEntity saved = sedeJPARepository.save(entity);
        return obtenerPorId(saved.getId());
    }

    @Override
    public SedeDto actualizar(Long id, UpdateSedeDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        SedeEntity entity = sedeJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Sede no encontrada"));
        if (dto.getCodigo() != null && !dto.getCodigo().isBlank()
                && sedeJPARepository.existsByEmpresaIdAndCodigoAndIdNotAndDeletedAtIsNull(empresaId, dto.getCodigo(), id)) {
            throw new GlobalException(HttpStatus.CONFLICT,
                    "Ya existe otra sede con el código '" + dto.getCodigo() + "'");
        }
        entity.setCodigo(dto.getCodigo());
        entity.setNombre(dto.getNombre());
        entity.setTelefono(dto.getTelefono());
        entity.setEmail(dto.getEmail());
        entity.setDireccion(dto.getDireccion());
        entity.setPaisId(dto.getPaisId());
        entity.setDepartamentoId(dto.getDepartamentoId());
        entity.setCiudadId(dto.getCiudadId());
        if (dto.getEsPrincipal() != null) entity.setEsPrincipal(dto.getEsPrincipal());
        if (dto.getActivo() != null) entity.setActivo(dto.getActivo());
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        sedeJPARepository.save(entity);
        return obtenerPorId(id);
    }

    @Override
    public void eliminar(Long id) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        SedeEntity entity = sedeJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Sede no encontrada"));
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedBy(usuarioId);
        sedeJPARepository.save(entity);
    }
}
