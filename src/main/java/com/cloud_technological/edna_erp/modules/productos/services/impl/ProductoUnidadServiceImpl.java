package com.cloud_technological.edna_erp.modules.productos.services.impl;

import com.cloud_technological.edna_erp.modules.productos.dto.productounidad.CreateProductoUnidadDto;
import com.cloud_technological.edna_erp.modules.productos.dto.productounidad.ProductoUnidadDto;
import com.cloud_technological.edna_erp.modules.productos.dto.productounidad.UpdateProductoUnidadDto;
import com.cloud_technological.edna_erp.modules.productos.entities.ProductoUnidadEntity;
import com.cloud_technological.edna_erp.modules.productos.repositories.jpa.ProductoUnidadJPARepository;
import com.cloud_technological.edna_erp.modules.productos.repositories.query.ProductoUnidadQueryRepository;
import com.cloud_technological.edna_erp.modules.productos.services.ProductoUnidadService;
import com.cloud_technological.edna_erp.utils.GlobalException;
import com.cloud_technological.edna_erp.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ProductoUnidadServiceImpl implements ProductoUnidadService {

    @Autowired private ProductoUnidadJPARepository productoUnidadJPARepository;
    @Autowired private ProductoUnidadQueryRepository productoUnidadQueryRepository;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoUnidadDto> listarPorProducto(Long productoId) {
        return productoUnidadQueryRepository.listarPorProducto(productoId);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoUnidadDto obtenerPorId(Long id) {
        return productoUnidadQueryRepository.obtenerPorId(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Unidad de producto no encontrada"));
    }

    @Override
    public ProductoUnidadDto crear(Long productoId, CreateProductoUnidadDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        if (productoUnidadJPARepository.existsByProductoIdAndUnidadMedidaIdAndDeletedAtIsNull(productoId, dto.getUnidadMedidaId())) {
            throw new GlobalException(HttpStatus.CONFLICT, "El producto ya tiene asignada esta unidad de medida");
        }
        ProductoUnidadEntity entity = new ProductoUnidadEntity();
        entity.setEmpresaId(empresaId);
        entity.setProductoId(productoId);
        entity.setUnidadMedidaId(dto.getUnidadMedidaId());
        entity.setEsPrincipal(dto.getEsPrincipal() != null ? dto.getEsPrincipal() : (short) 0);
        entity.setFactorConversion(dto.getFactorConversion() != null ? dto.getFactorConversion() : BigDecimal.ONE);
        entity.setCodigoBarras(dto.getCodigoBarras());
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);
        ProductoUnidadEntity saved = productoUnidadJPARepository.save(entity);
        return obtenerPorId(saved.getId());
    }

    @Override
    public ProductoUnidadDto actualizar(Long id, Long productoId, UpdateProductoUnidadDto dto) {
        Long usuarioId = securityUtils.getUsuarioId();
        ProductoUnidadEntity entity = productoUnidadJPARepository.findByIdAndProductoIdAndDeletedAtIsNull(id, productoId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Unidad de producto no encontrada"));
        if (dto.getEsPrincipal() != null) entity.setEsPrincipal(dto.getEsPrincipal());
        if (dto.getFactorConversion() != null) entity.setFactorConversion(dto.getFactorConversion());
        entity.setCodigoBarras(dto.getCodigoBarras());
        if (dto.getActivo() != null) entity.setActivo(dto.getActivo());
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        productoUnidadJPARepository.save(entity);
        return obtenerPorId(id);
    }

    @Override
    public void eliminar(Long id, Long productoId) {
        Long usuarioId = securityUtils.getUsuarioId();
        ProductoUnidadEntity entity = productoUnidadJPARepository.findByIdAndProductoIdAndDeletedAtIsNull(id, productoId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Unidad de producto no encontrada"));
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedBy(usuarioId);
        productoUnidadJPARepository.save(entity);
    }
}
