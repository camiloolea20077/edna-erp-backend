package com.cloud_technological.edna_erp.modules.tesoreria.repositories.query;

import com.cloud_technological.edna_erp.modules.tesoreria.dto.movimientocaja.MovimientoCajaTableDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class MovimientoCajaQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<MovimientoCajaTableDto> listar(PageableDto<?> pageable, Long aperturaId) {
        List<Object> params = new ArrayList<>();
        params.add(aperturaId);
        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "mc.id";
        String order = "ASC".equalsIgnoreCase(pageable.getOrder()) ? "ASC" : "DESC";
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT mc.id, mc.apertura_id, mc.tipo, mc.concepto, mc.valor, mc.referencia, mc.activo, " +
                "COUNT(*) OVER() AS total_rows " +
                "FROM movimientos_caja mc " +
                "WHERE mc.apertura_id = ? AND mc.activo = 1 " +
                "ORDER BY " + orderBy + " " + order + " LIMIT ? OFFSET ?";

        List<MovimientoCajaTableDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(MovimientoCajaTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }
}
