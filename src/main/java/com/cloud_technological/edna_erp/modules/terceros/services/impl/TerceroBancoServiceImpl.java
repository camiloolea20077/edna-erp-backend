package com.cloud_technological.edna_erp.modules.terceros.services.impl;

import com.cloud_technological.edna_erp.modules.terceros.dto.tercerobancos.CreateTerceroBancoDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.tercerobancos.TerceroBancoDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.tercerobancos.UpdateTerceroBancoDto;
import com.cloud_technological.edna_erp.modules.terceros.entities.TerceroBancoEntity;
import com.cloud_technological.edna_erp.modules.terceros.repositories.jpa.TerceroBancoJPARepository;
import com.cloud_technological.edna_erp.modules.terceros.repositories.query.TerceroBancoQueryRepository;
import com.cloud_technological.edna_erp.modules.terceros.services.TerceroBancoService;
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
public class TerceroBancoServiceImpl implements TerceroBancoService {

    @Autowired private TerceroBancoJPARepository terceroBancoJPARepository;
    @Autowired private TerceroBancoQueryRepository terceroBancoQueryRepository;
    @Autowired private SecurityUtils securityUtils;

    @Override
    @Transactional(readOnly = true)
    public List<TerceroBancoDto> listarPorTercero(Long terceroId) {
        return terceroBancoQueryRepository.listarPorTercero(terceroId);
    }

    @Override
    @Transactional(readOnly = true)
    public TerceroBancoDto obtenerPorId(Long id) {
        return terceroBancoQueryRepository.obtenerPorId(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Cuenta bancaria no encontrada"));
    }

    @Override
    public TerceroBancoDto crear(Long terceroId, CreateTerceroBancoDto dto) {
        Long usuarioId = securityUtils.getUsuarioId();
        if (terceroBancoJPARepository.existsByNumeroCuentaAndTerceroIdAndDeletedAtIsNull(dto.getNumeroCuenta(), terceroId)) {
            throw new GlobalException(HttpStatus.CONFLICT, "Ya existe una cuenta con el número: " + dto.getNumeroCuenta());
        }
        TerceroBancoEntity entity = new TerceroBancoEntity();
        entity.setTerceroId(terceroId);
        entity.setBancoId(dto.getBancoId());
        entity.setTipoCuentaId(dto.getTipoCuentaId());
        entity.setNumeroCuenta(dto.getNumeroCuenta());
        entity.setTitular(dto.getTitular());
        entity.setEsPrincipal(dto.getEsPrincipal() != null ? dto.getEsPrincipal() : (short) 0);
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);
        TerceroBancoEntity saved = terceroBancoJPARepository.save(entity);
        return obtenerPorId(saved.getId());
    }

    @Override
    public TerceroBancoDto actualizar(Long id, Long terceroId, UpdateTerceroBancoDto dto) {
        Long usuarioId = securityUtils.getUsuarioId();
        TerceroBancoEntity entity = terceroBancoJPARepository.findByIdAndTerceroIdAndDeletedAtIsNull(id, terceroId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Cuenta bancaria no encontrada"));
        if (dto.getBancoId() != null) entity.setBancoId(dto.getBancoId());
        if (dto.getTipoCuentaId() != null) entity.setTipoCuentaId(dto.getTipoCuentaId());
        if (dto.getNumeroCuenta() != null) entity.setNumeroCuenta(dto.getNumeroCuenta());
        if (dto.getTitular() != null) entity.setTitular(dto.getTitular());
        if (dto.getEsPrincipal() != null) entity.setEsPrincipal(dto.getEsPrincipal());
        if (dto.getActivo() != null) entity.setActivo(dto.getActivo());
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        terceroBancoJPARepository.save(entity);
        return obtenerPorId(id);
    }

    @Override
    public void eliminar(Long id, Long terceroId) {
        Long usuarioId = securityUtils.getUsuarioId();
        TerceroBancoEntity entity = terceroBancoJPARepository.findByIdAndTerceroIdAndDeletedAtIsNull(id, terceroId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Cuenta bancaria no encontrada"));
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedBy(usuarioId);
        terceroBancoJPARepository.save(entity);
    }
}
