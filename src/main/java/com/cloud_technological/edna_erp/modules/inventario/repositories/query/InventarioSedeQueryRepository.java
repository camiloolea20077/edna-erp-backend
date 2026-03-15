package com.cloud_technological.edna_erp.modules.inventario.repositories.query;

import com.cloud_technological.edna_erp.modules.inventario.dto.inventariosede.InventarioSedeDto;
import com.cloud_technological.edna_erp.modules.inventario.dto.inventariosede.InventarioSedeTableDto;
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
public class InventarioSedeQueryRepository {

    @Autowired private JdbcTemplate jdbcTemplate;

    public PageImpl<InventarioSedeTableDto> listar(PageableDto<?> pageable, Long empresaId, Long sedeId, Long bodegaId) {
        List<Object> params = new ArrayList<>();
        params.add(empresaId);
        StringBuilder where = new StringBuilder("WHERE i.deleted_at IS NULL AND i.empresa_id = ?");
        if (sedeId != null) { where.append(" AND i.sede_id = ?"); params.add(sedeId); }
        if (bodegaId != null) { where.append(" AND i.bodega_id = ?"); params.add(bodegaId); }
        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            where.append(" AND (p.nombre ILIKE ? OR p.codigo ILIKE ?)");
            params.add("%" + pageable.getSearch() + "%");
            params.add("%" + pageable.getSearch() + "%");
        }
        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "p.nombre";
        String order = "DESC".equalsIgnoreCase(pageable.getOrder()) ? "DESC" : "ASC";
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT i.id, i.empresa_id, i.sede_id, s.nombre AS nombre_sede, " +
                "i.bodega_id, b.nombre AS nombre_bodega, i.producto_id, p.codigo AS codigo_producto, " +
                "p.nombre AS nombre_producto, i.stock_actual, i.stock_reservado, i.stock_disponible, " +
                "i.costo_promedio, i.activo, COUNT(*) OVER() AS total_rows " +
                "FROM inventario_sede i " +
                "JOIN sedes s ON s.id = i.sede_id " +
                "LEFT JOIN bodegas b ON b.id = i.bodega_id " +
                "JOIN productos p ON p.id = i.producto_id " +
                where + " ORDER BY " + orderBy + " " + order + " LIMIT ? OFFSET ?";

        List<InventarioSedeTableDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(InventarioSedeTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }

    public Optional<InventarioSedeDto> obtenerPorId(Long id, Long empresaId) {
        String sql = "SELECT i.id, i.empresa_id, i.sede_id, s.nombre AS nombre_sede, " +
                "i.bodega_id, b.nombre AS nombre_bodega, i.producto_id, p.codigo AS codigo_producto, " +
                "p.nombre AS nombre_producto, i.stock_actual, i.stock_reservado, i.stock_disponible, " +
                "i.costo_promedio, i.ultima_entrada_at, i.ultima_salida_at, i.activo, i.created_at, i.updated_at " +
                "FROM inventario_sede i " +
                "JOIN sedes s ON s.id = i.sede_id " +
                "LEFT JOIN bodegas b ON b.id = i.bodega_id " +
                "JOIN productos p ON p.id = i.producto_id " +
                "WHERE i.id = ? AND i.empresa_id = ? AND i.deleted_at IS NULL";
        List<InventarioSedeDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(InventarioSedeDto.class), id, empresaId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }
}
