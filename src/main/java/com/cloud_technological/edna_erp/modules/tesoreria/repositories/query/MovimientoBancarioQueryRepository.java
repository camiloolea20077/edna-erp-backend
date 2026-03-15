package com.cloud_technological.edna_erp.modules.tesoreria.repositories.query;

import com.cloud_technological.edna_erp.modules.tesoreria.dto.movimientobancario.MovimientoBancarioTableDto;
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
public class MovimientoBancarioQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<MovimientoBancarioTableDto> listar(PageableDto<?> pageable, Long empresaId, Long cuentaBancariaId) {
        List<Object> params = new ArrayList<>();
        params.add(empresaId);
        StringBuilder where = new StringBuilder(
                "WHERE mb.cuenta_bancaria_id IN (SELECT id FROM cuentas_bancarias WHERE empresa_id = ?)");
        if (cuentaBancariaId != null) {
            where.append(" AND mb.cuenta_bancaria_id = ?");
            params.add(cuentaBancariaId);
        }
        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "mb.fecha_movimiento";
        String order = "ASC".equalsIgnoreCase(pageable.getOrder()) ? "ASC" : "DESC";
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT mb.id, mb.cuenta_bancaria_id, mb.tipo, mb.fecha_movimiento, mb.concepto, " +
                "mb.valor, mb.referencia, mb.conciliado, mb.activo, COUNT(*) OVER() AS total_rows " +
                "FROM movimientos_bancarios mb " +
                where + " ORDER BY " + orderBy + " " + order + " LIMIT ? OFFSET ?";

        List<MovimientoBancarioTableDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(MovimientoBancarioTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }
}
