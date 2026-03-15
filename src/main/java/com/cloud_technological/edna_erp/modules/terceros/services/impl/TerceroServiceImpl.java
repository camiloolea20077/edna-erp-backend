package com.cloud_technological.edna_erp.modules.terceros.services.impl;

import com.cloud_technological.edna_erp.modules.terceros.dto.tercero.CreateTerceroDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.tercero.TerceroDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.tercero.TerceroTableDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.tercero.UpdateTerceroDto;
import com.cloud_technological.edna_erp.modules.terceros.entities.TerceroEntity;
import com.cloud_technological.edna_erp.modules.terceros.repositories.jpa.TerceroJPARepository;
import com.cloud_technological.edna_erp.modules.terceros.repositories.query.TerceroQueryRepository;
import com.cloud_technological.edna_erp.modules.terceros.services.TerceroService;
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
public class TerceroServiceImpl implements TerceroService {

    @Autowired private TerceroJPARepository terceroJPARepository;
    @Autowired private TerceroQueryRepository terceroQueryRepository;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<TerceroTableDto> listar(PageableDto<?> pageable, Long tipoTerceroId) {
        return terceroQueryRepository.listar(pageable, getEmpresaId(), tipoTerceroId);
    }

    @Override
    @Transactional(readOnly = true)
    public TerceroDto obtenerPorId(Long id) {
        return terceroQueryRepository.obtenerPorId(id, getEmpresaId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Tercero no encontrado"));
    }

    @Override
    public TerceroDto crear(CreateTerceroDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        if (terceroJPARepository.existsByNumeroDocumentoAndEmpresaIdAndDeletedAtIsNull(dto.getNumeroDocumento(), empresaId)) {
            throw new GlobalException(HttpStatus.CONFLICT, "Ya existe un tercero con el documento: " + dto.getNumeroDocumento());
        }
        TerceroEntity entity = new TerceroEntity();
        entity.setEmpresaId(empresaId);
        entity.setTipoTerceroId(dto.getTipoTerceroId());
        entity.setTipoDocumentoId(dto.getTipoDocumentoId());
        entity.setNumeroDocumento(dto.getNumeroDocumento());
        entity.setDigitoVerificacion(dto.getDigitoVerificacion());
        entity.setNombre(dto.getNombre());
        entity.setApellido(dto.getApellido());
        entity.setRazonSocial(dto.getRazonSocial());
        entity.setTelefono(dto.getTelefono());
        entity.setCelular(dto.getCelular());
        entity.setEmail(dto.getEmail());
        entity.setDireccion(dto.getDireccion());
        entity.setPaisId(dto.getPaisId());
        entity.setDepartamentoId(dto.getDepartamentoId());
        entity.setCiudadId(dto.getCiudadId());
        entity.setFechaNacimiento(dto.getFechaNacimiento());
        entity.setContactoPrincipal(dto.getContactoPrincipal());
        entity.setObservaciones(dto.getObservaciones());
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);
        TerceroEntity saved = terceroJPARepository.save(entity);
        return obtenerPorId(saved.getId());
    }

    @Override
    public TerceroDto actualizar(Long id, UpdateTerceroDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        TerceroEntity entity = terceroJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Tercero no encontrado"));
        entity.setTipoTerceroId(dto.getTipoTerceroId());
        entity.setTipoDocumentoId(dto.getTipoDocumentoId());
        entity.setNombre(dto.getNombre());
        entity.setApellido(dto.getApellido());
        entity.setRazonSocial(dto.getRazonSocial());
        entity.setTelefono(dto.getTelefono());
        entity.setCelular(dto.getCelular());
        entity.setEmail(dto.getEmail());
        entity.setDireccion(dto.getDireccion());
        entity.setPaisId(dto.getPaisId());
        entity.setDepartamentoId(dto.getDepartamentoId());
        entity.setCiudadId(dto.getCiudadId());
        entity.setFechaNacimiento(dto.getFechaNacimiento());
        entity.setContactoPrincipal(dto.getContactoPrincipal());
        entity.setObservaciones(dto.getObservaciones());
        if (dto.getActivo() != null) entity.setActivo(dto.getActivo());
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        terceroJPARepository.save(entity);
        return obtenerPorId(id);
    }

    @Override
    public void eliminar(Long id) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        TerceroEntity entity = terceroJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Tercero no encontrado"));
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedBy(usuarioId);
        terceroJPARepository.save(entity);
    }
}
