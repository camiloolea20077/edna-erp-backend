package com.cloud_technological.edna_erp.modules.geografia.services.impl;

import com.cloud_technological.edna_erp.modules.geografia.dto.departamento.CreateDepartamentoDto;
import com.cloud_technological.edna_erp.modules.geografia.dto.departamento.DepartamentoDto;
import com.cloud_technological.edna_erp.modules.geografia.dto.departamento.DepartamentoTableDto;
import com.cloud_technological.edna_erp.modules.geografia.dto.departamento.UpdateDepartamentoDto;
import com.cloud_technological.edna_erp.modules.geografia.entities.DepartamentoEntity;
import com.cloud_technological.edna_erp.modules.geografia.repositories.jpa.DepartamentoJPARepository;
import com.cloud_technological.edna_erp.modules.geografia.repositories.jpa.PaisJPARepository;
import com.cloud_technological.edna_erp.modules.geografia.repositories.query.DepartamentoQueryRepository;
import com.cloud_technological.edna_erp.modules.geografia.services.DepartamentoService;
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
public class DepartamentoServiceImpl implements DepartamentoService {

    @Autowired
    private DepartamentoJPARepository departamentoJPARepository;

    @Autowired
    private PaisJPARepository paisJPARepository;

    @Autowired
    private DepartamentoQueryRepository departamentoQueryRepository;

    @Autowired
    private SecurityUtils securityUtils;

    @Override
    @Transactional(readOnly = true)
    public PageImpl<DepartamentoTableDto> listar(PageableDto<?> pageable, Long paisId) {
        return departamentoQueryRepository.listar(pageable, paisId);
    }

    @Override
    @Transactional(readOnly = true)
    public DepartamentoDto obtenerPorId(Long id) {
        return departamentoQueryRepository.obtenerPorId(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Departamento no encontrado"));
    }

    @Override
    public DepartamentoDto crear(CreateDepartamentoDto dto) {
        paisJPARepository.findByIdAndDeletedAtIsNull(dto.getPaisId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "País no encontrado"));
        if (departamentoJPARepository.existsByPaisIdAndNombreIgnoreCaseAndDeletedAtIsNull(dto.getPaisId(), dto.getNombre())) {
            throw new GlobalException(HttpStatus.CONFLICT,
                    "Ya existe un departamento con el nombre '" + dto.getNombre() + "' en este país");
        }
        Long usuarioId = securityUtils.getUsuarioId();
        DepartamentoEntity entity = new DepartamentoEntity();
        entity.setPaisId(dto.getPaisId());
        entity.setCodigo(dto.getCodigo());
        entity.setNombre(dto.getNombre());
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);
        DepartamentoEntity saved = departamentoJPARepository.save(entity);
        return obtenerPorId(saved.getId());
    }

    @Override
    public DepartamentoDto actualizar(Long id, UpdateDepartamentoDto dto) {
        DepartamentoEntity entity = departamentoJPARepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Departamento no encontrado"));
        if (departamentoJPARepository.existsByPaisIdAndNombreIgnoreCaseAndIdNotAndDeletedAtIsNull(
                dto.getPaisId(), dto.getNombre(), id)) {
            throw new GlobalException(HttpStatus.CONFLICT,
                    "Ya existe otro departamento con el nombre '" + dto.getNombre() + "' en este país");
        }
        Long usuarioId = securityUtils.getUsuarioId();
        entity.setPaisId(dto.getPaisId());
        entity.setCodigo(dto.getCodigo());
        entity.setNombre(dto.getNombre());
        if (dto.getActivo() != null) entity.setActivo(dto.getActivo());
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        departamentoJPARepository.save(entity);
        return obtenerPorId(id);
    }

    @Override
    public void eliminar(Long id) {
        DepartamentoEntity entity = departamentoJPARepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Departamento no encontrado"));
        Long usuarioId = securityUtils.getUsuarioId();
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedBy(usuarioId);
        departamentoJPARepository.save(entity);
    }
}
