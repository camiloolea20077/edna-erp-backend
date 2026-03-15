package com.cloud_technological.edna_erp.modules.productos.repositories.query;

import com.cloud_technological.edna_erp.modules.productos.dto.categoria.CategoriaDto;
import com.cloud_technological.edna_erp.modules.productos.dto.categoria.CategoriaTableDto;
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
public class CategoriaQueryRepository {

    @Autowired private JdbcTemplate jdbcTemplate;

    public PageImpl<CategoriaTableDto> listar(PageableDto<?> pageable, Long empresaId) {
        List<Object> params = new ArrayList<>();
        params.add(empresaId);
        StringBuilder where = new StringBuilder("WHERE c.deleted_at IS NULL AND c.empresa_id = ?");
        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            where.append(" AND (c.nombre ILIKE ? OR c.codigo ILIKE ?)");
            params.add("%" + pageable.getSearch() + "%");
            params.add("%" + pageable.getSearch() + "%");
        }
        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "c.nombre";
        String order = "DESC".equalsIgnoreCase(pageable.getOrder()) ? "DESC" : "ASC";
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT c.id, c.empresa_id, c.categoria_padre_id, cp.nombre AS nombre_categoria_padre, " +
                "c.codigo, c.nombre, c.descripcion, c.activo, COUNT(*) OVER() AS total_rows " +
                "FROM categorias c LEFT JOIN categorias cp ON cp.id = c.categoria_padre_id " +
                where + " ORDER BY " + orderBy + " " + order + " LIMIT ? OFFSET ?";

        List<CategoriaTableDto> list = jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(CategoriaTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }

    public Optional<CategoriaDto> obtenerPorId(Long id, Long empresaId) {
        String sql = "SELECT c.id, c.empresa_id, c.categoria_padre_id, cp.nombre AS nombre_categoria_padre, " +
                "c.codigo, c.nombre, c.descripcion, c.activo, c.created_at, c.updated_at " +
                "FROM categorias c LEFT JOIN categorias cp ON cp.id = c.categoria_padre_id " +
                "WHERE c.id = ? AND c.empresa_id = ? AND c.deleted_at IS NULL";
        List<CategoriaDto> list = jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(CategoriaDto.class), id, empresaId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }
}
