package com.cloud_technological.edna_erp.modules.productos.repositories.query;

import com.cloud_technological.edna_erp.modules.productos.dto.producto.ProductoDto;
import com.cloud_technological.edna_erp.modules.productos.dto.producto.ProductoTableDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class ProductoQueryRepository {

    @Autowired private JdbcTemplate jdbcTemplate;

    public PageImpl<ProductoTableDto> listar(PageableDto<?> pageable, Long empresaId, Long categoriaId) {
        List<Object> params = new ArrayList<>();
        params.add(empresaId);
        StringBuilder where = new StringBuilder("WHERE p.deleted_at IS NULL AND p.empresa_id = ?");
        if (categoriaId != null) {
            where.append(" AND p.categoria_id = ?");
            params.add(categoriaId);
        }
        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            where.append(" AND (p.codigo ILIKE ? OR p.nombre ILIKE ? OR p.codigo_barras ILIKE ?)");
            String q = "%" + pageable.getSearch() + "%";
            params.add(q); params.add(q); params.add(q);
        }
        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "p.nombre";
        String order = "DESC".equalsIgnoreCase(pageable.getOrder()) ? "DESC" : "ASC";
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT p.id, p.empresa_id, p.categoria_id, cat.nombre AS nombre_categoria, " +
                "p.unidad_medida_id, um.nombre AS nombre_unidad_medida, p.codigo, p.codigo_barras, " +
                "p.nombre, p.maneja_inventario, p.costo_promedio, p.precio_venta, p.activo, " +
                "COUNT(*) OVER() AS total_rows " +
                "FROM productos p " +
                "LEFT JOIN categorias cat ON cat.id = p.categoria_id " +
                "LEFT JOIN unidades_medida um ON um.id = p.unidad_medida_id " +
                where + " ORDER BY " + orderBy + " " + order + " LIMIT ? OFFSET ?";

        List<ProductoTableDto> list = jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(ProductoTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }

    public Optional<ProductoDto> obtenerPorId(Long id, Long empresaId) {
        String sql = "SELECT p.id, p.empresa_id, p.categoria_id, cat.nombre AS nombre_categoria, " +
                "p.unidad_medida_id, um.nombre AS nombre_unidad_medida, um.abreviatura AS abreviatura_unidad, " +
                "p.codigo, p.codigo_barras, p.nombre, p.descripcion, " +
                "p.tipo_producto_id, li_tipo.nombre AS nombre_tipo_producto, " +
                "p.maneja_inventario, p.maneja_lotes, p.maneja_series, " +
                "p.costo_promedio, p.precio_venta, p.impuesto_id, li_imp.nombre AS nombre_impuesto, " +
                "p.stock_minimo, p.stock_maximo, p.peso, p.volumen, p.activo, p.created_at, p.updated_at " +
                "FROM productos p " +
                "LEFT JOIN categorias cat ON cat.id = p.categoria_id " +
                "LEFT JOIN unidades_medida um ON um.id = p.unidad_medida_id " +
                "LEFT JOIN lista_items li_tipo ON li_tipo.id = p.tipo_producto_id " +
                "LEFT JOIN lista_items li_imp ON li_imp.id = p.impuesto_id " +
                "WHERE p.id = ? AND p.empresa_id = ? AND p.deleted_at IS NULL";
        List<ProductoDto> list = jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(ProductoDto.class), id, empresaId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }
}
