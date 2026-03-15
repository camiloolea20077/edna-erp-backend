package com.cloud_technological.edna_erp.modules.terceros.services.impl;

import com.cloud_technological.edna_erp.modules.terceros.dto.banco.BancoDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.banco.BancoTableDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.banco.CreateBancoDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.banco.UpdateBancoDto;
import com.cloud_technological.edna_erp.modules.terceros.entities.BancoEntity;
import com.cloud_technological.edna_erp.modules.terceros.repositories.jpa.BancoJPARepository;
import com.cloud_technological.edna_erp.modules.terceros.repositories.query.BancoQueryRepository;
import com.cloud_technological.edna_erp.modules.terceros.services.BancoService;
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
public class BancoServiceImpl implements BancoService {

    @Autowired private BancoJPARepository bancoJPARepository;
    @Autowired private BancoQueryRepository bancoQueryRepository;
    @Autowired private SecurityUtils securityUtils;

    @Override
    @Transactional(readOnly = true)
    public PageImpl<BancoTableDto> listar(PageableDto<?> pageable) {
        return bancoQueryRepository.listar(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public BancoDto obtenerPorId(Long id) {
        return bancoQueryRepository.obtenerPorId(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Banco no encontrado"));
    }

    @Override
    public BancoDto crear(CreateBancoDto dto) {
        Long usuarioId = securityUtils.getUsuarioId();
        if (bancoJPARepository.existsByCodigoIgnoreCaseAndDeletedAtIsNull(dto.getCodigo())) {
            throw new GlobalException(HttpStatus.CONFLICT, "Ya existe un banco con el código: " + dto.getCodigo());
        }
        BancoEntity entity = new BancoEntity();
        entity.setCodigo(dto.getCodigo().toUpperCase());
        entity.setNombre(dto.getNombre());
        entity.setPaisId(dto.getPaisId());
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);
        BancoEntity saved = bancoJPARepository.save(entity);
        return obtenerPorId(saved.getId());
    }

    @Override
    public BancoDto actualizar(Long id, UpdateBancoDto dto) {
        Long usuarioId = securityUtils.getUsuarioId();
        BancoEntity entity = bancoJPARepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Banco no encontrado"));
        entity.setNombre(dto.getNombre());
        entity.setPaisId(dto.getPaisId());
        if (dto.getActivo() != null) entity.setActivo(dto.getActivo());
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        bancoJPARepository.save(entity);
        return obtenerPorId(id);
    }

    @Override
    public void eliminar(Long id) {
        Long usuarioId = securityUtils.getUsuarioId();
        BancoEntity entity = bancoJPARepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Banco no encontrado"));
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedBy(usuarioId);
        bancoJPARepository.save(entity);
    }
}
