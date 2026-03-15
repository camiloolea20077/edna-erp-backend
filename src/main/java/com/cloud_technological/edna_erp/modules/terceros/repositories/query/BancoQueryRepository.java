package com.cloud_technological.edna_erp.modules.terceros.repositories.query;

import com.cloud_technological.edna_erp.modules.terceros.dto.banco.BancoDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.banco.BancoTableDto;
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
public class BancoQueryRepository {

    @Autowired private JdbcTemplate jdbcTemplate;

    public PageImpl<BancoTableDto> listar(PageableDto<?> pageable) {
        List<Object> params = new ArrayList<>();
        StringBuilder where = new StringBuilder("WHERE b.deleted_at IS NULL");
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

        String sql = "SELECT b.id, b.codigo, b.nombre, b.pais_id, p.nombre AS nombre_pais, " +
                "b.activo, COUNT(*) OVER() AS total_rows " +
                "FROM bancos b LEFT JOIN paises p ON p.id = b.pais_id " +
                where + " ORDER BY " + orderBy + " " + order + " LIMIT ? OFFSET ?";

        List<BancoTableDto> list = jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(BancoTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }

    public Optional<BancoDto> obtenerPorId(Long id) {
        String sql = "SELECT b.id, b.codigo, b.nombre, b.pais_id, p.nombre AS nombre_pais, " +
                "b.activo, b.created_at, b.updated_at " +
                "FROM bancos b LEFT JOIN paises p ON p.id = b.pais_id WHERE b.id = ? AND b.deleted_at IS NULL";
        List<BancoDto> list = jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(BancoDto.class), id);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }
}
