package com.cloud_technological.edna_erp.modules.productos.repositories.query;

import com.cloud_technological.edna_erp.modules.productos.dto.productounidad.ProductoUnidadDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ProductoUnidadQueryRepository {

    @Autowired private JdbcTemplate jdbcTemplate;

    public List<ProductoUnidadDto> listarPorProducto(Long productoId) {
        String sql = "SELECT pu.id, pu.empresa_id, pu.producto_id, pu.unidad_medida_id, " +
                "um.nombre AS nombre_unidad_medida, um.abreviatura, pu.es_principal, " +
                "pu.factor_conversion, pu.codigo_barras, pu.activo, pu.created_at, pu.updated_at " +
                "FROM producto_unidades pu " +
                "JOIN unidades_medida um ON um.id = pu.unidad_medida_id " +
                "WHERE pu.producto_id = ? AND pu.deleted_at IS NULL ORDER BY pu.es_principal DESC";
        return jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(ProductoUnidadDto.class), productoId);
    }

    public Optional<ProductoUnidadDto> obtenerPorId(Long id) {
        String sql = "SELECT pu.id, pu.empresa_id, pu.producto_id, pu.unidad_medida_id, " +
                "um.nombre AS nombre_unidad_medida, um.abreviatura, pu.es_principal, " +
                "pu.factor_conversion, pu.codigo_barras, pu.activo, pu.created_at, pu.updated_at " +
                "FROM producto_unidades pu " +
                "JOIN unidades_medida um ON um.id = pu.unidad_medida_id " +
                "WHERE pu.id = ? AND pu.deleted_at IS NULL";
        List<ProductoUnidadDto> list = jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(ProductoUnidadDto.class), id);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }
}
