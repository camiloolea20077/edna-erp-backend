package com.cloud_technological.edna_erp.modules.productos.repositories.query;

import com.cloud_technological.edna_erp.modules.productos.dto.unidad.UnidadMedidaDto;
import com.cloud_technological.edna_erp.modules.productos.dto.unidad.UnidadMedidaTableDto;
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
public class UnidadMedidaQueryRepository {

    @Autowired private JdbcTemplate jdbcTemplate;

    public PageImpl<UnidadMedidaTableDto> listar(PageableDto<?> pageable, Long empresaId) {
        List<Object> params = new ArrayList<>();
        params.add(empresaId);
        StringBuilder where = new StringBuilder("WHERE deleted_at IS NULL AND (empresa_id = ? OR empresa_id IS NULL)");
        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            where.append(" AND (nombre ILIKE ? OR codigo ILIKE ? OR abreviatura ILIKE ?)");
            String q = "%" + pageable.getSearch() + "%";
            params.add(q); params.add(q); params.add(q);
        }
        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "nombre";
        String order = "DESC".equalsIgnoreCase(pageable.getOrder()) ? "DESC" : "ASC";
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT id, empresa_id, codigo, nombre, abreviatura, activo, COUNT(*) OVER() AS total_rows " +
                "FROM unidades_medida " + where + " ORDER BY " + orderBy + " " + order + " LIMIT ? OFFSET ?";

        List<UnidadMedidaTableDto> list = jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(UnidadMedidaTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }

    public Optional<UnidadMedidaDto> obtenerPorId(Long id, Long empresaId) {
        String sql = "SELECT id, empresa_id, codigo, nombre, abreviatura, activo, created_at, updated_at " +
                "FROM unidades_medida WHERE id = ? AND (empresa_id = ? OR empresa_id IS NULL) AND deleted_at IS NULL";
        List<UnidadMedidaDto> list = jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(UnidadMedidaDto.class), id, empresaId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }
}
