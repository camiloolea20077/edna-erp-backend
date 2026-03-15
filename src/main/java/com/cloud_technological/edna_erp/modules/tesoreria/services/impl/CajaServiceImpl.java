package com.cloud_technological.edna_erp.modules.tesoreria.services.impl;

import com.cloud_technological.edna_erp.modules.tesoreria.dto.caja.CajaDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.caja.CajaTableDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.caja.CreateCajaDto;
import com.cloud_technological.edna_erp.modules.tesoreria.entities.CajaEntity;
import com.cloud_technological.edna_erp.modules.tesoreria.repositories.jpa.CajaJPARepository;
import com.cloud_technological.edna_erp.modules.tesoreria.repositories.query.CajaQueryRepository;
import com.cloud_technological.edna_erp.modules.tesoreria.services.CajaService;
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
public class CajaServiceImpl implements CajaService {

    @Autowired private CajaJPARepository cajaJPARepository;
    @Autowired private CajaQueryRepository cajaQueryRepository;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<CajaTableDto> listar(PageableDto<?> pageable) {
        return cajaQueryRepository.listar(pageable, getEmpresaId());
    }

    @Override
    @Transactional(readOnly = true)
    public CajaDto obtenerPorId(Long id) {
        return cajaQueryRepository.obtenerPorId(id, getEmpresaId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Caja no encontrada"));
    }

    @Override
    public CajaDto crear(CreateCajaDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();

        if (cajaJPARepository.existsByNombreAndEmpresaIdAndDeletedAtIsNull(dto.getNombre(), empresaId)) {
            throw new GlobalException(HttpStatus.CONFLICT,
                    "Ya existe una caja con el nombre: " + dto.getNombre());
        }

        CajaEntity entity = new CajaEntity();
        entity.setEmpresaId(empresaId);
        entity.setSedeId(dto.getSedeId());
        entity.setNombre(dto.getNombre());
        entity.setDescripcion(dto.getDescripcion());
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);

        CajaEntity saved = cajaJPARepository.save(entity);
        return obtenerPorId(saved.getId());
    }

    @Override
    public void eliminar(Long id) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        CajaEntity entity = cajaJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Caja no encontrada"));
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        cajaJPARepository.save(entity);
    }
}
