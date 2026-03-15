package com.cloud_technological.edna_erp.modules.geografia.services.impl;

import com.cloud_technological.edna_erp.modules.geografia.dto.pais.CreatePaisDto;
import com.cloud_technological.edna_erp.modules.geografia.dto.pais.PaisDto;
import com.cloud_technological.edna_erp.modules.geografia.dto.pais.PaisTableDto;
import com.cloud_technological.edna_erp.modules.geografia.dto.pais.UpdatePaisDto;
import com.cloud_technological.edna_erp.modules.geografia.entities.PaisEntity;
import com.cloud_technological.edna_erp.modules.geografia.repositories.jpa.PaisJPARepository;
import com.cloud_technological.edna_erp.modules.geografia.repositories.query.PaisQueryRepository;
import com.cloud_technological.edna_erp.modules.geografia.services.PaisService;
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
public class PaisServiceImpl implements PaisService {

    @Autowired
    private PaisJPARepository paisJPARepository;

    @Autowired
    private PaisQueryRepository paisQueryRepository;

    @Autowired
    private SecurityUtils securityUtils;

    @Override
    @Transactional(readOnly = true)
    public PageImpl<PaisTableDto> listar(PageableDto<?> pageable) {
        return paisQueryRepository.listar(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public PaisDto obtenerPorId(Long id) {
        return paisQueryRepository.obtenerPorId(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "País no encontrado"));
    }

    @Override
    public PaisDto crear(CreatePaisDto dto) {
        if (paisJPARepository.existsByCodigoIso2AndDeletedAtIsNull(dto.getCodigoIso2().toUpperCase())) {
            throw new GlobalException(HttpStatus.CONFLICT,
                    "Ya existe un país con el código ISO2: " + dto.getCodigoIso2());
        }
        Long usuarioId = securityUtils.getUsuarioId();
        PaisEntity entity = new PaisEntity();
        entity.setCodigoIso2(dto.getCodigoIso2().toUpperCase());
        entity.setCodigoIso3(dto.getCodigoIso3() != null ? dto.getCodigoIso3().toUpperCase() : null);
        entity.setNombre(dto.getNombre());
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);
        PaisEntity saved = paisJPARepository.save(entity);
        return obtenerPorId(saved.getId());
    }

    @Override
    public PaisDto actualizar(Long id, UpdatePaisDto dto) {
        PaisEntity entity = paisJPARepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "País no encontrado"));
        if (paisJPARepository.existsByCodigoIso2AndIdNotAndDeletedAtIsNull(dto.getCodigoIso2().toUpperCase(), id)) {
            throw new GlobalException(HttpStatus.CONFLICT,
                    "Ya existe otro país con el código ISO2: " + dto.getCodigoIso2());
        }
        Long usuarioId = securityUtils.getUsuarioId();
        entity.setCodigoIso2(dto.getCodigoIso2().toUpperCase());
        entity.setCodigoIso3(dto.getCodigoIso3() != null ? dto.getCodigoIso3().toUpperCase() : null);
        entity.setNombre(dto.getNombre());
        if (dto.getActivo() != null) entity.setActivo(dto.getActivo());
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        paisJPARepository.save(entity);
        return obtenerPorId(id);
    }

    @Override
    public void eliminar(Long id) {
        PaisEntity entity = paisJPARepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "País no encontrado"));
        Long usuarioId = securityUtils.getUsuarioId();
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedBy(usuarioId);
        paisJPARepository.save(entity);
    }
}
