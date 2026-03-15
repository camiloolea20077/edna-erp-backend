package com.cloud_technological.edna_erp.modules.inventario.repositories.query;

import com.cloud_technological.edna_erp.modules.inventario.dto.movimiento.MovimientoInventarioDto;
import com.cloud_technological.edna_erp.modules.inventario.dto.movimiento.MovimientoInventarioTableDto;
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
public class MovimientoInventarioQueryRepository {

    @Autowired private JdbcTemplate jdbcTemplate;

    public PageImpl<MovimientoInventarioTableDto> listar(PageableDto<?> pageable, Long empresaId, Long productoId) {
        List<Object> params = new ArrayList<>();
        params.add(empresaId);
        StringBuilder where = new StringBuilder("WHERE m.deleted_at IS NULL AND m.empresa_id = ?");
        if (productoId != null) { where.append(" AND m.producto_id = ?"); params.add(productoId); }
        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            where.append(" AND (p.nombre ILIKE ? OR m.documento_origen ILIKE ? OR m.referencia ILIKE ?)");
            String q = "%" + pageable.getSearch() + "%";
            params.add(q); params.add(q); params.add(q);
        }
        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "m.fecha_movimiento";
        String order = "DESC".equalsIgnoreCase(pageable.getOrder()) ? "DESC" : "ASC";
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT m.id, m.empresa_id, m.sede_id, s.nombre AS nombre_sede, " +
                "m.bodega_id, b.nombre AS nombre_bodega, m.producto_id, p.nombre AS nombre_producto, " +
                "m.tipo_movimiento_id, li.nombre AS nombre_tipo_movimiento, " +
                "m.fecha_movimiento, m.documento_origen, m.referencia, m.cantidad, " +
                "m.costo_unitario, m.costo_total, m.activo, COUNT(*) OVER() AS total_rows " +
                "FROM movimientos_inventario m " +
                "LEFT JOIN sedes s ON s.id = m.sede_id " +
                "LEFT JOIN bodegas b ON b.id = m.bodega_id " +
                "JOIN productos p ON p.id = m.producto_id " +
                "LEFT JOIN lista_items li ON li.id = m.tipo_movimiento_id " +
                where + " ORDER BY " + orderBy + " " + order + " LIMIT ? OFFSET ?";

        List<MovimientoInventarioTableDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(MovimientoInventarioTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }

    public Optional<MovimientoInventarioDto> obtenerPorId(Long id, Long empresaId) {
        String sql = "SELECT m.id, m.empresa_id, m.sede_id, s.nombre AS nombre_sede, " +
                "m.bodega_id, b.nombre AS nombre_bodega, m.producto_id, p.nombre AS nombre_producto, " +
                "m.tercero_id, t.razon_social AS nombre_tercero, " +
                "m.tipo_movimiento_id, li.nombre AS nombre_tipo_movimiento, " +
                "m.fecha_movimiento, m.documento_origen, m.modulo_origen, m.referencia, " +
                "m.cantidad, m.costo_unitario, m.costo_total, m.observaciones, m.activo, m.created_at " +
                "FROM movimientos_inventario m " +
                "LEFT JOIN sedes s ON s.id = m.sede_id " +
                "LEFT JOIN bodegas b ON b.id = m.bodega_id " +
                "JOIN productos p ON p.id = m.producto_id " +
                "LEFT JOIN terceros t ON t.id = m.tercero_id " +
                "LEFT JOIN lista_items li ON li.id = m.tipo_movimiento_id " +
                "WHERE m.id = ? AND m.empresa_id = ? AND m.deleted_at IS NULL";
        List<MovimientoInventarioDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(MovimientoInventarioDto.class), id, empresaId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }
}
