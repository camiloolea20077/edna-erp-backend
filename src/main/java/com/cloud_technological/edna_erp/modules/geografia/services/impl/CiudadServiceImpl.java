package com.cloud_technological.edna_erp.modules.geografia.services.impl;

import com.cloud_technological.edna_erp.modules.geografia.dto.ciudad.CiudadDto;
import com.cloud_technological.edna_erp.modules.geografia.dto.ciudad.CiudadTableDto;
import com.cloud_technological.edna_erp.modules.geografia.dto.ciudad.CreateCiudadDto;
import com.cloud_technological.edna_erp.modules.geografia.dto.ciudad.UpdateCiudadDto;
import com.cloud_technological.edna_erp.modules.geografia.entities.CiudadEntity;
import com.cloud_technological.edna_erp.modules.geografia.repositories.jpa.CiudadJPARepository;
import com.cloud_technological.edna_erp.modules.geografia.repositories.jpa.DepartamentoJPARepository;
import com.cloud_technological.edna_erp.modules.geografia.repositories.jpa.PaisJPARepository;
import com.cloud_technological.edna_erp.modules.geografia.repositories.query.CiudadQueryRepository;
import com.cloud_technological.edna_erp.modules.geografia.services.CiudadService;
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
public class CiudadServiceImpl implements CiudadService {

    @Autowired
    private CiudadJPARepository ciudadJPARepository;

    @Autowired
    private DepartamentoJPARepository departamentoJPARepository;

    @Autowired
    private PaisJPARepository paisJPARepository;

    @Autowired
    private CiudadQueryRepository ciudadQueryRepository;

    @Autowired
    private SecurityUtils securityUtils;

    @Override
    @Transactional(readOnly = true)
    public PageImpl<CiudadTableDto> listar(PageableDto<?> pageable, Long paisId, Long departamentoId) {
        return ciudadQueryRepository.listar(pageable, paisId, departamentoId);
    }

    @Override
    @Transactional(readOnly = true)
    public CiudadDto obtenerPorId(Long id) {
        return ciudadQueryRepository.obtenerPorId(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Ciudad no encontrada"));
    }

    @Override
    public CiudadDto crear(CreateCiudadDto dto) {
        paisJPARepository.findByIdAndDeletedAtIsNull(dto.getPaisId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "País no encontrado"));
        departamentoJPARepository.findByIdAndDeletedAtIsNull(dto.getDepartamentoId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Departamento no encontrado"));
        if (ciudadJPARepository.existsByDepartamentoIdAndNombreIgnoreCaseAndDeletedAtIsNull(
                dto.getDepartamentoId(), dto.getNombre())) {
            throw new GlobalException(HttpStatus.CONFLICT,
                    "Ya existe una ciudad con el nombre '" + dto.getNombre() + "' en este departamento");
        }
        Long usuarioId = securityUtils.getUsuarioId();
        CiudadEntity entity = new CiudadEntity();
        entity.setPaisId(dto.getPaisId());
        entity.setDepartamentoId(dto.getDepartamentoId());
        entity.setCodigo(dto.getCodigo());
        entity.setNombre(dto.getNombre());
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);
        CiudadEntity saved = ciudadJPARepository.save(entity);
        return obtenerPorId(saved.getId());
    }

    @Override
    public CiudadDto actualizar(Long id, UpdateCiudadDto dto) {
        CiudadEntity entity = ciudadJPARepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Ciudad no encontrada"));
        if (ciudadJPARepository.existsByDepartamentoIdAndNombreIgnoreCaseAndIdNotAndDeletedAtIsNull(
                dto.getDepartamentoId(), dto.getNombre(), id)) {
            throw new GlobalException(HttpStatus.CONFLICT,
                    "Ya existe otra ciudad con el nombre '" + dto.getNombre() + "' en este departamento");
        }
        Long usuarioId = securityUtils.getUsuarioId();
        entity.setPaisId(dto.getPaisId());
        entity.setDepartamentoId(dto.getDepartamentoId());
        entity.setCodigo(dto.getCodigo());
        entity.setNombre(dto.getNombre());
        if (dto.getActivo() != null) entity.setActivo(dto.getActivo());
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        ciudadJPARepository.save(entity);
        return obtenerPorId(id);
    }

    @Override
    public void eliminar(Long id) {
        CiudadEntity entity = ciudadJPARepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Ciudad no encontrada"));
        Long usuarioId = securityUtils.getUsuarioId();
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedBy(usuarioId);
        ciudadJPARepository.save(entity);
    }
}
