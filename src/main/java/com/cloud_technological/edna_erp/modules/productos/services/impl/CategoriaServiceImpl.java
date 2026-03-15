package com.cloud_technological.edna_erp.modules.productos.services.impl;

import com.cloud_technological.edna_erp.modules.productos.dto.categoria.CategoriaDto;
import com.cloud_technological.edna_erp.modules.productos.dto.categoria.CategoriaTableDto;
import com.cloud_technological.edna_erp.modules.productos.dto.categoria.CreateCategoriaDto;
import com.cloud_technological.edna_erp.modules.productos.dto.categoria.UpdateCategoriaDto;
import com.cloud_technological.edna_erp.modules.productos.entities.CategoriaEntity;
import com.cloud_technological.edna_erp.modules.productos.repositories.jpa.CategoriaJPARepository;
import com.cloud_technological.edna_erp.modules.productos.repositories.query.CategoriaQueryRepository;
import com.cloud_technological.edna_erp.modules.productos.services.CategoriaService;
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
public class CategoriaServiceImpl implements CategoriaService {

    @Autowired private CategoriaJPARepository categoriaJPARepository;
    @Autowired private CategoriaQueryRepository categoriaQueryRepository;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<CategoriaTableDto> listar(PageableDto<?> pageable) {
        return categoriaQueryRepository.listar(pageable, getEmpresaId());
    }

    @Override
    @Transactional(readOnly = true)
    public CategoriaDto obtenerPorId(Long id) {
        return categoriaQueryRepository.obtenerPorId(id, getEmpresaId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Categoría no encontrada"));
    }

    @Override
    public CategoriaDto crear(CreateCategoriaDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        if (dto.getCodigo() != null && !dto.getCodigo().isBlank()
                && categoriaJPARepository.existsByCodigoIgnoreCaseAndEmpresaIdAndDeletedAtIsNull(dto.getCodigo(), empresaId)) {
            throw new GlobalException(HttpStatus.CONFLICT, "Ya existe una categoría con el código: " + dto.getCodigo());
        }
        CategoriaEntity entity = new CategoriaEntity();
        entity.setEmpresaId(empresaId);
        entity.setCategoriaPadreId(dto.getCategoriaPadreId());
        entity.setCodigo(dto.getCodigo());
        entity.setNombre(dto.getNombre());
        entity.setDescripcion(dto.getDescripcion());
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);
        CategoriaEntity saved = categoriaJPARepository.save(entity);
        return obtenerPorId(saved.getId());
    }

    @Override
    public CategoriaDto actualizar(Long id, UpdateCategoriaDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        CategoriaEntity entity = categoriaJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Categoría no encontrada"));
        entity.setCategoriaPadreId(dto.getCategoriaPadreId());
        entity.setNombre(dto.getNombre());
        entity.setDescripcion(dto.getDescripcion());
        if (dto.getActivo() != null) entity.setActivo(dto.getActivo());
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        categoriaJPARepository.save(entity);
        return obtenerPorId(id);
    }

    @Override
    public void eliminar(Long id) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        CategoriaEntity entity = categoriaJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Categoría no encontrada"));
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedBy(usuarioId);
        categoriaJPARepository.save(entity);
    }
}
