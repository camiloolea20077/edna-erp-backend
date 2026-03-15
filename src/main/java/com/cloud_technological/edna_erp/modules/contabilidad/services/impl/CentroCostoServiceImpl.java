package com.cloud_technological.edna_erp.modules.contabilidad.services.impl;

import com.cloud_technological.edna_erp.modules.contabilidad.dto.centrocosto.CentroCostoDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.centrocosto.CentroCostoTableDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.centrocosto.CreateCentroCostoDto;
import com.cloud_technological.edna_erp.modules.contabilidad.entities.CentroCostoEntity;
import com.cloud_technological.edna_erp.modules.contabilidad.repositories.jpa.CentroCostoJPARepository;
import com.cloud_technological.edna_erp.modules.contabilidad.repositories.query.CentroCostoQueryRepository;
import com.cloud_technological.edna_erp.modules.contabilidad.services.CentroCostoService;
import com.cloud_technological.edna_erp.utils.GlobalException;
import com.cloud_technological.edna_erp.utils.PageableDto;
import com.cloud_technological.edna_erp.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class CentroCostoServiceImpl implements CentroCostoService {

    @Autowired private CentroCostoJPARepository centroCostoJPARepository;
    @Autowired private CentroCostoQueryRepository centroCostoQueryRepository;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<CentroCostoTableDto> listar(PageableDto<?> pageable) {
        return centroCostoQueryRepository.listar(pageable, getEmpresaId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CentroCostoTableDto> listarPorPadre(Long centroPadreId) {
        return centroCostoQueryRepository.listarPorPadre(getEmpresaId(), centroPadreId);
    }

    @Override
    @Transactional(readOnly = true)
    public CentroCostoDto obtenerPorId(Long id) {
        return centroCostoQueryRepository.obtenerPorId(id, getEmpresaId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Centro de costo no encontrado"));
    }

    @Override
    public CentroCostoDto crear(CreateCentroCostoDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();

        if (centroCostoJPARepository.existsByCodigoAndEmpresaIdAndDeletedAtIsNull(dto.getCodigo(), empresaId)) {
            throw new GlobalException(HttpStatus.CONFLICT, "Ya existe un centro de costo con el código: " + dto.getCodigo());
        }

        if (dto.getCentroPadreId() != null) {
            centroCostoJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(dto.getCentroPadreId(), empresaId)
                    .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Centro de costo padre no encontrado"));
        }

        CentroCostoEntity entity = new CentroCostoEntity();
        entity.setEmpresaId(empresaId);
        entity.setCentroPadreId(dto.getCentroPadreId());
        entity.setCodigo(dto.getCodigo());
        entity.setNombre(dto.getNombre());
        entity.setDescripcion(dto.getDescripcion());
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);

        CentroCostoEntity saved = centroCostoJPARepository.save(entity);
        return obtenerPorId(saved.getId());
    }

    @Override
    public void eliminar(Long id) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();

        CentroCostoEntity entity = centroCostoJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Centro de costo no encontrado"));

        if (centroCostoJPARepository.existsByCentroPadreIdAndDeletedAtIsNull(id)) {
            throw new GlobalException(HttpStatus.BAD_REQUEST, "No se puede eliminar un centro de costo que tiene centros hijo activos");
        }

        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        centroCostoJPARepository.save(entity);
    }
}
