package com.cloud_technological.edna_erp.modules.inventario.repositories.query;

import com.cloud_technological.edna_erp.modules.inventario.dto.bodega.BodegaDto;
import com.cloud_technological.edna_erp.modules.inventario.dto.bodega.BodegaTableDto;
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
public class BodegaQueryRepository {

    @Autowired private JdbcTemplate jdbcTemplate;

    public PageImpl<BodegaTableDto> listar(PageableDto<?> pageable, Long empresaId, Long sedeId) {
        List<Object> params = new ArrayList<>();
        params.add(empresaId);
        StringBuilder where = new StringBuilder("WHERE b.deleted_at IS NULL AND b.empresa_id = ?");
        if (sedeId != null) {
            where.append(" AND b.sede_id = ?");
            params.add(sedeId);
        }
        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            where.append(" AND (b.nombre ILIKE ? OR b.codigo ILIKE ?)");
            params.add("%" + pageable.getSearch() + "%");
            params.add("%" + pageable.getSearch() + "%");
        }
        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "b.nombre";
        String order = "DESC".equalsIgnoreCase(pageable.getOrder()) ? "DESC" : "ASC";
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT b.id, b.empresa_id, b.sede_id, s.nombre AS nombre_sede, " +
                "b.codigo, b.nombre, b.descripcion, b.es_principal, b.activo, COUNT(*) OVER() AS total_rows " +
                "FROM bodegas b JOIN sedes s ON s.id = b.sede_id " +
                where + " ORDER BY " + orderBy + " " + order + " LIMIT ? OFFSET ?";

        List<BodegaTableDto> list = jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(BodegaTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }

    public Optional<BodegaDto> obtenerPorId(Long id, Long empresaId) {
        String sql = "SELECT b.id, b.empresa_id, b.sede_id, s.nombre AS nombre_sede, " +
                "b.codigo, b.nombre, b.descripcion, b.es_principal, b.activo, b.created_at, b.updated_at " +
                "FROM bodegas b JOIN sedes s ON s.id = b.sede_id " +
                "WHERE b.id = ? AND b.empresa_id = ? AND b.deleted_at IS NULL";
        List<BodegaDto> list = jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(BodegaDto.class), id, empresaId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }
}
