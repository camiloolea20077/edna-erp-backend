package com.cloud_technological.edna_erp.modules.productos.services.impl;

import com.cloud_technological.edna_erp.modules.productos.dto.producto.CreateProductoDto;
import com.cloud_technological.edna_erp.modules.productos.dto.producto.ProductoDto;
import com.cloud_technological.edna_erp.modules.productos.dto.producto.ProductoTableDto;
import com.cloud_technological.edna_erp.modules.productos.dto.producto.UpdateProductoDto;
import com.cloud_technological.edna_erp.modules.productos.entities.ProductoEntity;
import com.cloud_technological.edna_erp.modules.productos.repositories.jpa.ProductoJPARepository;
import com.cloud_technological.edna_erp.modules.productos.repositories.query.ProductoQueryRepository;
import com.cloud_technological.edna_erp.modules.productos.services.ProductoService;
import com.cloud_technological.edna_erp.utils.GlobalException;
import com.cloud_technological.edna_erp.utils.PageableDto;
import com.cloud_technological.edna_erp.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@Transactional
public class ProductoServiceImpl implements ProductoService {

    @Autowired private ProductoJPARepository productoJPARepository;
    @Autowired private ProductoQueryRepository productoQueryRepository;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<ProductoTableDto> listar(PageableDto<?> pageable, Long categoriaId) {
        return productoQueryRepository.listar(pageable, getEmpresaId(), categoriaId);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoDto obtenerPorId(Long id) {
        return productoQueryRepository.obtenerPorId(id, getEmpresaId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }

    @Override
    public ProductoDto crear(CreateProductoDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        if (productoJPARepository.existsByCodigoIgnoreCaseAndEmpresaIdAndDeletedAtIsNull(dto.getCodigo(), empresaId)) {
            throw new GlobalException(HttpStatus.CONFLICT, "Ya existe un producto con el código: " + dto.getCodigo());
        }
        ProductoEntity entity = new ProductoEntity();
        entity.setEmpresaId(empresaId);
        entity.setCategoriaId(dto.getCategoriaId());
        entity.setUnidadMedidaId(dto.getUnidadMedidaId());
        entity.setCodigo(dto.getCodigo());
        entity.setCodigoBarras(dto.getCodigoBarras());
        entity.setNombre(dto.getNombre());
        entity.setDescripcion(dto.getDescripcion());
        entity.setTipoProductoId(dto.getTipoProductoId());
        entity.setManejaInventario(dto.getManejaInventario() != null ? dto.getManejaInventario() : (short) 1);
        entity.setManejaLotes(dto.getManejaLotes() != null ? dto.getManejaLotes() : (short) 0);
        entity.setManejaSeries(dto.getManejaSeries() != null ? dto.getManejaSeries() : (short) 0);
        entity.setCostoPromedio(dto.getCostoPromedio() != null ? dto.getCostoPromedio() : BigDecimal.ZERO);
        entity.setPrecioVenta(dto.getPrecioVenta());
        entity.setImpuestoId(dto.getImpuestoId());
        entity.setStockMinimo(dto.getStockMinimo());
        entity.setStockMaximo(dto.getStockMaximo());
        entity.setPeso(dto.getPeso());
        entity.setVolumen(dto.getVolumen());
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);
        ProductoEntity saved = productoJPARepository.save(entity);
        return obtenerPorId(saved.getId());
    }

    @Override
    public ProductoDto actualizar(Long id, UpdateProductoDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        ProductoEntity entity = productoJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
        entity.setCategoriaId(dto.getCategoriaId());
        entity.setUnidadMedidaId(dto.getUnidadMedidaId());
        entity.setCodigoBarras(dto.getCodigoBarras());
        entity.setNombre(dto.getNombre());
        entity.setDescripcion(dto.getDescripcion());
        entity.setTipoProductoId(dto.getTipoProductoId());
        if (dto.getManejaInventario() != null) entity.setManejaInventario(dto.getManejaInventario());
        if (dto.getManejaLotes() != null) entity.setManejaLotes(dto.getManejaLotes());
        if (dto.getManejaSeries() != null) entity.setManejaSeries(dto.getManejaSeries());
        if (dto.getCostoPromedio() != null) entity.setCostoPromedio(dto.getCostoPromedio());
        if (dto.getPrecioVenta() != null) entity.setPrecioVenta(dto.getPrecioVenta());
        entity.setImpuestoId(dto.getImpuestoId());
        entity.setStockMinimo(dto.getStockMinimo());
        entity.setStockMaximo(dto.getStockMaximo());
        entity.setPeso(dto.getPeso());
        entity.setVolumen(dto.getVolumen());
        if (dto.getActivo() != null) entity.setActivo(dto.getActivo());
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        productoJPARepository.save(entity);
        return obtenerPorId(id);
    }

    @Override
    public void eliminar(Long id) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        ProductoEntity entity = productoJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedBy(usuarioId);
        productoJPARepository.save(entity);
    }
}
