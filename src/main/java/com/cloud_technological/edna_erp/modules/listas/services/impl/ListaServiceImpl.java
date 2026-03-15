package com.cloud_technological.edna_erp.modules.listas.services.impl;

import com.cloud_technological.edna_erp.modules.listas.dto.lista.CreateListaDto;
import com.cloud_technological.edna_erp.modules.listas.dto.lista.ListaDto;
import com.cloud_technological.edna_erp.modules.listas.dto.lista.ListaTableDto;
import com.cloud_technological.edna_erp.modules.listas.dto.lista.UpdateListaDto;
import com.cloud_technological.edna_erp.modules.listas.entities.ListaEntity;
import com.cloud_technological.edna_erp.modules.listas.repositories.jpa.ListaJPARepository;
import com.cloud_technological.edna_erp.modules.listas.repositories.query.ListaQueryRepository;
import com.cloud_technological.edna_erp.modules.listas.services.ListaService;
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
public class ListaServiceImpl implements ListaService {

    @Autowired
    private ListaJPARepository listaJPARepository;

    @Autowired
    private ListaQueryRepository listaQueryRepository;

    @Autowired
    private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        return id != null ? id.longValue() : null;
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<ListaTableDto> listar(PageableDto<?> pageable) {
        return listaQueryRepository.listar(pageable, getEmpresaId());
    }

    @Override
    @Transactional(readOnly = true)
    public ListaDto obtenerPorId(Long id) {
        return listaQueryRepository.obtenerPorId(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Lista no encontrada"));
    }

    @Override
    @Transactional(readOnly = true)
    public ListaDto obtenerPorCodigo(String codigo) {
        return listaQueryRepository.obtenerPorCodigo(codigo, getEmpresaId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Lista no encontrada con código: " + codigo));
    }

    @Override
    public ListaDto crear(CreateListaDto dto) {
        Long empresaId = getEmpresaId();
        if (listaJPARepository.existsByCodigoAndEmpresaIdAndDeletedAtIsNull(dto.getCodigo(), empresaId)) {
            throw new GlobalException(HttpStatus.CONFLICT, "Ya existe una lista con el código: " + dto.getCodigo());
        }
        Long usuarioId = securityUtils.getUsuarioId();
        ListaEntity entity = new ListaEntity();
        entity.setEmpresaId(empresaId);
        entity.setCodigo(dto.getCodigo().toUpperCase());
        entity.setNombre(dto.getNombre());
        entity.setDescripcion(dto.getDescripcion());
        entity.setEsGlobal((short) 0);
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);
        ListaEntity saved = listaJPARepository.save(entity);
        return obtenerPorId(saved.getId());
    }

    @Override
    public ListaDto actualizar(Long id, UpdateListaDto dto) {
        ListaEntity entity = listaJPARepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Lista no encontrada"));
        Long empresaId = getEmpresaId();
        if (listaJPARepository.existsByCodigoAndEmpresaIdAndIdNotAndDeletedAtIsNull(dto.getCodigo(), empresaId, id)) {
            throw new GlobalException(HttpStatus.CONFLICT, "Ya existe otra lista con el código: " + dto.getCodigo());
        }
        Long usuarioId = securityUtils.getUsuarioId();
        entity.setCodigo(dto.getCodigo().toUpperCase());
        entity.setNombre(dto.getNombre());
        entity.setDescripcion(dto.getDescripcion());
        if (dto.getActivo() != null) entity.setActivo(dto.getActivo());
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        listaJPARepository.save(entity);
        return obtenerPorId(id);
    }

    @Override
    public void eliminar(Long id) {
        ListaEntity entity = listaJPARepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Lista no encontrada"));
        Long usuarioId = securityUtils.getUsuarioId();
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedBy(usuarioId);
        listaJPARepository.save(entity);
    }
}
