package com.cloud_technological.edna_erp.modules.listas.services.impl;

import com.cloud_technological.edna_erp.modules.listas.dto.lista_item.CreateListaItemDto;
import com.cloud_technological.edna_erp.modules.listas.dto.lista_item.ListaItemDto;
import com.cloud_technological.edna_erp.modules.listas.dto.lista_item.ListaItemTableDto;
import com.cloud_technological.edna_erp.modules.listas.dto.lista_item.UpdateListaItemDto;
import com.cloud_technological.edna_erp.modules.listas.entities.ListaItemEntity;
import com.cloud_technological.edna_erp.modules.listas.repositories.jpa.ListaItemJPARepository;
import com.cloud_technological.edna_erp.modules.listas.repositories.jpa.ListaJPARepository;
import com.cloud_technological.edna_erp.modules.listas.repositories.query.ListaItemQueryRepository;
import com.cloud_technological.edna_erp.modules.listas.services.ListaItemService;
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
public class ListaItemServiceImpl implements ListaItemService {

    @Autowired
    private ListaItemJPARepository listaItemJPARepository;

    @Autowired
    private ListaJPARepository listaJPARepository;

    @Autowired
    private ListaItemQueryRepository listaItemQueryRepository;

    @Autowired
    private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        return id != null ? id.longValue() : null;
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<ListaItemTableDto> listar(PageableDto<?> pageable, Long listaId) {
        return listaItemQueryRepository.listar(pageable, listaId, getEmpresaId());
    }

    @Override
    @Transactional(readOnly = true)
    public ListaItemDto obtenerPorId(Long id) {
        return listaItemQueryRepository.obtenerPorId(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Item de lista no encontrado"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ListaItemDto> listarPorCodigoLista(String codigoLista) {
        return listaItemQueryRepository.listarPorCodigoLista(codigoLista, getEmpresaId());
    }

    @Override
    public ListaItemDto crear(CreateListaItemDto dto) {
        listaJPARepository.findByIdAndDeletedAtIsNull(dto.getListaId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Lista no encontrada"));
        if (listaItemJPARepository.existsByListaIdAndCodigoAndDeletedAtIsNull(dto.getListaId(), dto.getCodigo())) {
            throw new GlobalException(HttpStatus.CONFLICT,
                    "Ya existe un item con el código '" + dto.getCodigo() + "' en esta lista");
        }
        Long usuarioId = securityUtils.getUsuarioId();
        ListaItemEntity entity = new ListaItemEntity();
        entity.setListaId(dto.getListaId());
        entity.setCodigo(dto.getCodigo().toUpperCase());
        entity.setNombre(dto.getNombre());
        entity.setValor(dto.getValor());
        entity.setOrdenVisual(dto.getOrdenVisual() != null ? dto.getOrdenVisual() : 0);
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);
        ListaItemEntity saved = listaItemJPARepository.save(entity);
        return obtenerPorId(saved.getId());
    }

    @Override
    public ListaItemDto actualizar(Long id, UpdateListaItemDto dto) {
        ListaItemEntity entity = listaItemJPARepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Item de lista no encontrado"));
        if (listaItemJPARepository.existsByListaIdAndCodigoAndIdNotAndDeletedAtIsNull(
                entity.getListaId(), dto.getCodigo(), id)) {
            throw new GlobalException(HttpStatus.CONFLICT,
                    "Ya existe otro item con el código '" + dto.getCodigo() + "' en esta lista");
        }
        Long usuarioId = securityUtils.getUsuarioId();
        entity.setCodigo(dto.getCodigo().toUpperCase());
        entity.setNombre(dto.getNombre());
        entity.setValor(dto.getValor());
        if (dto.getOrdenVisual() != null) entity.setOrdenVisual(dto.getOrdenVisual());
        if (dto.getActivo() != null) entity.setActivo(dto.getActivo());
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        listaItemJPARepository.save(entity);
        return obtenerPorId(id);
    }

    @Override
    public void eliminar(Long id) {
        ListaItemEntity entity = listaItemJPARepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Item de lista no encontrado"));
        Long usuarioId = securityUtils.getUsuarioId();
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedBy(usuarioId);
        listaItemJPARepository.save(entity);
    }
}
