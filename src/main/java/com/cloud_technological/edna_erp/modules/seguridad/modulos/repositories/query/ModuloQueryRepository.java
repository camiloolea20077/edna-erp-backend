package com.cloud_technological.edna_erp.modules.seguridad.modulos.repositories.query;

import com.cloud_technological.edna_erp.modules.seguridad.modulos.dto.ModuloDto;
import com.cloud_technological.edna_erp.modules.seguridad.modulos.dto.ModuloTableDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class ModuloQueryRepository {

    @Autowired private JdbcTemplate jdbcTemplate;

    public PageImpl<ModuloTableDto> listar(PageableDto<?> pageable) {
        List<Object> params = new ArrayList<>();
        StringBuilder where = new StringBuilder("WHERE m.deleted_at IS NULL");
        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            where.append(" AND (m.nombre ILIKE ? OR m.codigo ILIKE ?)");
            params.add("%" + pageable.getSearch() + "%");
            params.add("%" + pageable.getSearch() + "%");
        }
        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "m.orden_visual";
        String order = "DESC".equalsIgnoreCase(pageable.getOrder()) ? "DESC" : "ASC";
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT m.id, m.codigo, m.nombre, m.descripcion, m.orden_visual, " +
                "m.ruta, m.icono, m.activo, COUNT(*) OVER() AS total_rows " +
                "FROM modulos m " + where +
                " ORDER BY " + orderBy + " " + order +
                " LIMIT ? OFFSET ?";

        List<ModuloTableDto> list = jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(ModuloTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, org.springframework.data.domain.PageRequest.of((int) page, (int) rows), total);
    }

    public Optional<ModuloDto> obtenerPorId(Long id) {
        String sql = "SELECT id, codigo, nombre, descripcion, orden_visual, ruta, icono, activo, " +
                "created_at, updated_at FROM modulos WHERE id = ? AND deleted_at IS NULL";
        List<ModuloDto> list = jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(ModuloDto.class), id);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }
}
